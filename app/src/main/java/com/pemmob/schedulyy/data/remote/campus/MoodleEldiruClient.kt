package com.pemmob.schedulyy.data.remote.campus

import com.pemmob.schedulyy.domain.model.CampusPortal
import com.pemmob.schedulyy.domain.model.CampusSyncBundle
import com.pemmob.schedulyy.domain.model.SyncedCourseCandidate
import com.pemmob.schedulyy.domain.model.SyncedProfileCandidate
import com.pemmob.schedulyy.domain.model.SyncedTaskCandidate
import com.pemmob.schedulyy.domain.model.TaskPriority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MoodleEldiruClient @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json,
    private val icsParser: IcsCalendarParser
) {

    suspend fun syncWithToken(
        token: String,
        baseUrl: String = "https://eldiru.unsoed.ac.id"
    ): Result<CampusSyncBundle> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanToken = token.trim()
            require(cleanToken.isNotBlank()) { "Token eLDirU tidak boleh kosong" }

            val siteInfo = callRestFunction(
                baseUrl = baseUrl,
                token = cleanToken,
                wsFunction = "core_webservice_get_site_info"
            ).jsonObject

            val userId = siteInfo["userid"]?.jsonPrimitive?.longOrNull
                ?: error("Akun eLDirU tidak terdeteksi dari token")
            val fullName = siteInfo["fullname"]?.jsonPrimitive?.contentOrNull?.trim()
            val username = siteInfo["username"]?.jsonPrimitive?.contentOrNull?.trim()

            val nimGuess = username?.takeIf { it.any(Char::isDigit) && it.length in 6..16 }
            val profile = SyncedProfileCandidate(
                name = fullName?.takeIf { it.isNotBlank() },
                nim = nimGuess,
                university = "Universitas Jenderal Soedirman"
            )

            val coursesCall = runCatching {
                callRestFunction(
                    baseUrl = baseUrl,
                    token = cleanToken,
                    wsFunction = "core_enrol_get_users_courses",
                    extraParams = mapOf("userid" to userId.toString())
                ).jsonArray
            }

            val eventsCall = runCatching {
                val timesortFrom = Instant.now().minusSeconds(7L * 24 * 3600).epochSecond.toString()
                callRestFunction(
                    baseUrl = baseUrl,
                    token = cleanToken,
                    wsFunction = "core_calendar_get_action_events_by_timesort",
                    extraParams = mapOf(
                        "timesortfrom" to timesortFrom,
                        "limitnum" to "50"
                    )
                ).jsonObject["events"]?.jsonArray ?: JsonArray(emptyList())
            }

            if (coursesCall.isFailure && eventsCall.isFailure) {
                throw coursesCall.exceptionOrNull() ?: error("Gagal mengambil mata kuliah dan tugas dari eLDirU")
            }

            val courses = coursesCall.getOrDefault(JsonArray(emptyList())).mapIndexedNotNull { idx, elem ->
                val obj = elem as? JsonObject ?: return@mapIndexedNotNull null
                val courseName = obj["fullname"]?.jsonPrimitive?.contentOrNull?.trim()
                    ?: obj["displayname"]?.jsonPrimitive?.contentOrNull?.trim()
                if (courseName.isNullOrBlank()) return@mapIndexedNotNull null
                val courseId = obj["id"]?.jsonPrimitive?.contentOrNull ?: "moodle_c"
                val shortName = obj["shortname"]?.jsonPrimitive?.contentOrNull?.trim()
                SyncedCourseCandidate(
                    id = "eldiru_course_${courseId}_$idx",
                    name = courseName,
                    code = shortName
                )
            }

            val nowMs = System.currentTimeMillis()
            val urgentWindowMs = 48L * 3600L * 1000L
            val tasks = eventsCall.getOrDefault(JsonArray(emptyList())).mapIndexedNotNull { idx, elem ->
                val obj = elem as? JsonObject ?: return@mapIndexedNotNull null
                val title = obj["name"]?.jsonPrimitive?.contentOrNull?.trim()
                if (title.isNullOrBlank()) return@mapIndexedNotNull null
                val courseObj = obj["course"] as? JsonObject
                val courseName = courseObj?.get("fullname")?.jsonPrimitive?.contentOrNull?.trim()
                val deadlineMs = obj["timesort"]?.jsonPrimitive?.longOrNull?.times(1000L)
                val desc = obj["description"]?.jsonPrimitive?.contentOrNull
                    ?.replace(Regex("<[^>]+>"), " ")
                    ?.replace(Regex("\\s+"), " ")
                    ?.trim()
                    ?.ifBlank { null }
                val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: "ev"
                val isUrgent = deadlineMs != null && (deadlineMs - nowMs) in 0..urgentWindowMs
                SyncedTaskCandidate(
                    id = "eldiru_task_${id}_$idx",
                    title = title,
                    courseName = courseName,
                    deadlineEpochMs = deadlineMs,
                    notes = desc,
                    priority = if (isUrgent) TaskPriority.HIGH else TaskPriority.MEDIUM
                )
            }

            CampusSyncBundle(
                portal = CampusPortal.ELDIRU,
                profile = profile,
                courses = courses,
                tasks = tasks
            )
        }
    }

    suspend fun syncWithIcalUrl(icalUrl: String): Result<CampusSyncBundle> = withContext(Dispatchers.IO) {
        runCatching {
            val parsedUrl = icalUrl.trim().toHttpUrlOrNull()
                ?: error("URL kalender iCal tidak valid")
            require(parsedUrl.scheme == "https") {
                "URL iCal harus memakai koneksi aman https://"
            }

            val req = Request.Builder()
                .url(parsedUrl)
                .get()
                .build()

            val body = okHttpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error("Gagal mengunduh iCal eLDirU (HTTP ${resp.code})")
                }
                resp.body?.string() ?: error("Respon iCal kosong")
            }

            if (!body.contains("BEGIN:VCALENDAR", ignoreCase = true)) {
                error("Tautan tidak mengembalikan file kalender .ics (kemungkinan sesi token iCal kadaluarsa)")
            }

            val bundle = icsParser.parse(body, CampusPortal.ELDIRU)
            if (bundle.tasks.isEmpty() && bundle.courses.isEmpty()) {
                error("Kalender iCal valid tetapi belum ada agenda atau tugas yang terbaca")
            }
            bundle
        }
    }

    private fun callRestFunction(
        baseUrl: String,
        token: String,
        wsFunction: String,
        extraParams: Map<String, String> = emptyMap()
    ): JsonElement {
        val cleanBase = baseUrl.trimEnd('/')
        val urlBuilder = ("$cleanBase/webservice/rest/server.php").toHttpUrlOrNull()?.newBuilder()
            ?: error("URL server eLDirU tidak valid")

        urlBuilder
            .addQueryParameter("wstoken", token)
            .addQueryParameter("wsfunction", wsFunction)
            .addQueryParameter("moodlewsrestformat", "json")

        extraParams.forEach { (k, v) -> urlBuilder.addQueryParameter(k, v) }

        val request = Request.Builder()
            .url(urlBuilder.build())
            .get()
            .build()

        val raw = okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("Server eLDirU merespons HTTP ${response.code}")
            }
            response.body?.string() ?: error("Respon server eLDirU kosong")
        }

        val parsed = json.parseToJsonElement(raw)
        if (parsed is JsonObject && parsed.containsKey("exception")) {
            val msg = parsed["message"]?.jsonPrimitive?.contentOrNull ?: "Token eLDirU ditolak"
            error(msg)
        }
        return parsed
    }
}
