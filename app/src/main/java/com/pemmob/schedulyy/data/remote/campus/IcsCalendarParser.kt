package com.pemmob.schedulyy.data.remote.campus

import com.pemmob.schedulyy.domain.model.CampusPortal
import com.pemmob.schedulyy.domain.model.CampusSyncBundle
import com.pemmob.schedulyy.domain.model.SyncedCourseCandidate
import com.pemmob.schedulyy.domain.model.SyncedTaskCandidate
import com.pemmob.schedulyy.domain.model.TaskPriority
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IcsCalendarParser @Inject constructor() {

    private val defaultZone: ZoneId = ZoneId.of("Asia/Jakarta")
    private val basicDateTimeFmt = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss", Locale.US)
    private val basicDateFmt = DateTimeFormatter.ofPattern("yyyyMMdd", Locale.US)

    fun parse(rawIcs: String, portal: CampusPortal = CampusPortal.ELDIRU): CampusSyncBundle {
        val unfolded = unfoldLines(rawIcs)
        val tasks = mutableListOf<SyncedTaskCandidate>()
        val courseNames = linkedSetOf<String>()

        var inEvent = false
        val fields = mutableMapOf<String, String>()
        var index = 0

        for (line in unfolded) {
            when {
                line.equals("BEGIN:VEVENT", ignoreCase = true) -> {
                    inEvent = true
                    fields.clear()
                }
                line.equals("END:VEVENT", ignoreCase = true) -> {
                    if (inEvent) {
                        buildTaskFromFields(fields, index++)?.let { task ->
                            tasks.add(task)
                            task.courseName?.takeIf { it.isNotBlank() }?.let { courseNames.add(it) }
                        }
                    }
                    inEvent = false
                    fields.clear()
                }
                inEvent -> {
                    val colonIdx = findUnquotedColon(line)
                    if (colonIdx > 0) {
                        val rawHeader = line.substring(0, colonIdx)
                        val baseKey = rawHeader.substringBefore(';').uppercase(Locale.US)
                        val params = rawHeader.substringAfter(';', "")
                        val value = line.substring(colonIdx + 1)
                        val normalizedKey = if (params.isBlank()) baseKey else "$baseKey;$params"
                        fields[normalizedKey] = value
                        if (!fields.containsKey(baseKey)) {
                            fields[baseKey] = value
                        }
                    }
                }
            }
        }

        val courses = courseNames.mapIndexed { i, name ->
            SyncedCourseCandidate(
                id = "ics_course_$i",
                name = name
            )
        }

        return CampusSyncBundle(
            portal = portal,
            courses = courses,
            tasks = tasks
        )
    }

    private fun findUnquotedColon(line: String): Int {
        var inQuotes = false
        for (i in line.indices) {
            val ch = line[i]
            if (ch == '"') inQuotes = !inQuotes
            else if (ch == ':' && !inQuotes) return i
        }
        return -1
    }

    private fun buildTaskFromFields(fields: Map<String, String>, index: Int): SyncedTaskCandidate? {
        val summary = unescapeIcsText(fields["SUMMARY"].orEmpty()).trim()
        if (summary.isBlank()) return null

        val rawCourse = unescapeIcsText(fields["CATEGORIES"].orEmpty()).trim().ifBlank { null }
        val rawDesc = unescapeIcsText(fields["DESCRIPTION"].orEmpty()).trim().ifBlank { null }
        val uid = fields["UID"]?.trim()?.ifBlank { null } ?: "ics_event"

        val dueKey = fields.keys.firstOrNull { it.startsWith("DUE") }
        val endKey = fields.keys.firstOrNull { it.startsWith("DTEND") }
        val startKey = fields.keys.firstOrNull { it.startsWith("DTSTART") }

        val deadlineEpochMs = (dueKey ?: endKey ?: startKey)?.let { key ->
            parseIcsDateToEpochMs(key, fields[key].orEmpty())
        }

        val urgentKeyword = listOf("uts", "uas", "kuis", "quiz", "ujian", "deadline")
            .any { summary.contains(it, ignoreCase = true) }
        val dueSoon = deadlineEpochMs?.let { epoch ->
            val hoursLeft = Duration.between(Instant.now(), Instant.ofEpochMilli(epoch)).toHours()
            hoursLeft in -24..48
        } ?: false

        val priority = if (urgentKeyword || dueSoon) TaskPriority.HIGH else TaskPriority.MEDIUM

        return SyncedTaskCandidate(
            id = "${uid}_$index",
            title = summary,
            courseName = rawCourse,
            deadlineEpochMs = deadlineEpochMs,
            notes = rawDesc,
            priority = priority
        )
    }

    internal fun parseIcsDateToEpochMs(rawKey: String, rawValue: String): Long? {
        val v = rawValue.trim()
        if (v.isBlank()) return null

        val tzId = Regex("TZID=([^;]+)", RegexOption.IGNORE_CASE)
            .find(rawKey)
            ?.groupValues
            ?.getOrNull(1)
            ?.trim('"')
            ?.takeIf { it.isNotBlank() }
        val zone = runCatching { if (tzId != null) ZoneId.of(tzId) else defaultZone }.getOrDefault(defaultZone)

        return runCatching {
            when {
                v.endsWith("Z") && v.length >= 16 -> {
                    val ldt = LocalDateTime.parse(v.removeSuffix("Z").take(15), basicDateTimeFmt)
                    ldt.atZone(ZoneId.of("UTC")).toInstant().toEpochMilli()
                }
                v.contains("T") && v.length >= 15 -> {
                    val ldt = LocalDateTime.parse(v.take(15), basicDateTimeFmt)
                    ldt.atZone(zone).toInstant().toEpochMilli()
                }
                v.length >= 8 -> {
                    val ld = LocalDate.parse(v.take(8), basicDateFmt)
                    ld.atTime(23, 59).atZone(zone).toInstant().toEpochMilli()
                }
                else -> null
            }
        }.getOrNull()
    }

    // RFC-5545 allows long content lines to wrap onto lines prefixed with a single space or tab.
    private fun unfoldLines(raw: String): List<String> {
        val normalized = raw.replace("\r\n", "\n").replace("\r", "\n")
        val rawLines = normalized.split("\n")
        val result = ArrayList<String>(rawLines.size)
        for (line in rawLines) {
            if ((line.startsWith(" ") || line.startsWith("\t")) && result.isNotEmpty()) {
                result[result.lastIndex] = result.last() + line.drop(1)
            } else if (line.isNotBlank()) {
                result.add(line)
            }
        }
        return result
    }

    private fun unescapeIcsText(text: String): String {
        val sb = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            if (text[i] == '\\' && i + 1 < text.length) {
                when (text[i + 1]) {
                    'n', 'N' -> { sb.append('\n'); i += 2 }
                    '\\' -> { sb.append('\\'); i += 2 }
                    ',' -> { sb.append(','); i += 2 }
                    ';' -> { sb.append(';'); i += 2 }
                    else -> { sb.append(text[i]); i++ }
                }
            } else {
                sb.append(text[i])
                i++
            }
        }
        return sb.toString()
    }
}
