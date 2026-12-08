package com.pemmob.schedulyy.data.backup

import androidx.room.withTransaction
import com.pemmob.schedulyy.data.local.SchedulyyDatabase
import com.pemmob.schedulyy.data.local.entity.ClassSessionEntity
import com.pemmob.schedulyy.data.local.entity.CourseEntity
import com.pemmob.schedulyy.data.local.entity.DivisionEntity
import com.pemmob.schedulyy.data.local.entity.EventEntity
import com.pemmob.schedulyy.data.local.entity.ProkerEntity
import com.pemmob.schedulyy.data.local.entity.SemesterEntity
import com.pemmob.schedulyy.data.local.entity.SpaceEntity
import com.pemmob.schedulyy.data.local.entity.SubTaskEntity
import com.pemmob.schedulyy.data.local.entity.TaskEntity
import com.pemmob.schedulyy.domain.model.EventType
import com.pemmob.schedulyy.domain.model.ProkerStatus
import com.pemmob.schedulyy.domain.model.SpaceType
import com.pemmob.schedulyy.domain.model.TaskPriority
import com.pemmob.schedulyy.domain.model.TaskSource
import com.pemmob.schedulyy.domain.model.TaskStatus
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataBackupManager @Inject constructor(
    private val database: SchedulyyDatabase
) {

    suspend fun exportToJson(): String = database.withTransaction {
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportedAt", Instant.now().toString())

        val spaces = database.spaceDao().getAllSpacesSync()
        val spacesArray = JSONArray()
        for (s in spaces) {
            val obj = JSONObject().apply {
                put("id", s.id)
                put("parentId", s.parentId ?: JSONObject.NULL)
                put("type", s.type.name)
                put("name", s.name)
                put("colorKey", s.colorKey)
                put("iconKey", s.iconKey)
                put("archived", s.archived)
                put("createdAt", s.createdAt.toString())
            }
            spacesArray.put(obj)
        }
        root.put("spaces", spacesArray)

        val semesters = database.semesterDao().getAllSemestersSync()
        val semestersArray = JSONArray()
        for (sm in semesters) {
            val obj = JSONObject().apply {
                put("id", sm.id)
                put("name", sm.name)
                put("startDate", sm.startDate.toString())
                put("endDate", sm.endDate.toString())
                put("active", sm.active)
            }
            semestersArray.put(obj)
        }
        root.put("semesters", semestersArray)

        val courses = database.courseDao().getAllCoursesSync()
        val coursesArray = JSONArray()
        for (c in courses) {
            val obj = JSONObject().apply {
                put("id", c.id)
                put("spaceId", c.spaceId)
                put("semesterId", c.semesterId ?: JSONObject.NULL)
                put("name", c.name)
                put("code", c.code ?: JSONObject.NULL)
                put("lecturer", c.lecturer ?: JSONObject.NULL)
                put("room", c.room ?: JSONObject.NULL)
                put("sks", c.sks ?: JSONObject.NULL)
                put("colorKey", c.colorKey)
                put("iconKey", c.iconKey)
                put("link", c.link ?: JSONObject.NULL)
            }
            coursesArray.put(obj)
        }
        root.put("courses", coursesArray)

        val sessions = database.classSessionDao().getAllSessionsSync()
        val sessionsArray = JSONArray()
        for (cs in sessions) {
            val obj = JSONObject().apply {
                put("id", cs.id)
                put("courseId", cs.courseId)
                put("dayOfWeek", cs.dayOfWeek)
                put("startTime", cs.startTime.toString())
                put("endTime", cs.endTime.toString())
                put("room", cs.room ?: JSONObject.NULL)
            }
            sessionsArray.put(obj)
        }
        root.put("sessions", sessionsArray)

        val divisions = database.divisionDao().getAllDivisionsSync()
        val divisionsArray = JSONArray()
        for (d in divisions) {
            val obj = JSONObject().apply {
                put("id", d.id)
                put("spaceId", d.spaceId)
                put("name", d.name)
                put("colorKey", d.colorKey ?: JSONObject.NULL)
            }
            divisionsArray.put(obj)
        }
        root.put("divisions", divisionsArray)

        val prokers = database.prokerDao().getAllProkersSync()
        val prokersArray = JSONArray()
        for (p in prokers) {
            val obj = JSONObject().apply {
                put("id", p.id)
                put("spaceId", p.spaceId)
                put("divisionId", p.divisionId ?: JSONObject.NULL)
                put("name", p.name)
                put("description", p.description ?: JSONObject.NULL)
                put("startDate", p.startDate?.toString() ?: JSONObject.NULL)
                put("endDate", p.endDate?.toString() ?: JSONObject.NULL)
                put("status", p.status.name)
            }
            prokersArray.put(obj)
        }
        root.put("prokers", prokersArray)

        val events = database.eventDao().getAllEventsSync()
        val eventsArray = JSONArray()
        for (e in events) {
            val obj = JSONObject().apply {
                put("id", e.id)
                put("spaceId", e.spaceId)
                put("prokerId", e.prokerId ?: JSONObject.NULL)
                put("title", e.title)
                put("start", e.start.toString())
                put("end", e.end?.toString() ?: JSONObject.NULL)
                put("location", e.location ?: JSONObject.NULL)
                put("type", e.type.name)
                put("notes", e.notes ?: JSONObject.NULL)
                put("repeatWeekly", e.repeatWeekly)
            }
            eventsArray.put(obj)
        }
        root.put("events", eventsArray)

        val tasks = database.taskDao().getAllTasksSync()
        val tasksArray = JSONArray()
        for (t in tasks) {
            val obj = JSONObject().apply {
                put("id", t.id)
                put("spaceId", t.spaceId)
                put("courseId", t.courseId ?: JSONObject.NULL)
                put("prokerId", t.prokerId ?: JSONObject.NULL)
                put("title", t.title)
                put("notes", t.notes ?: JSONObject.NULL)
                put("deadline", t.deadline?.toString() ?: JSONObject.NULL)
                put("hasTime", t.hasTime)
                put("priority", t.priority.name)
                put("status", t.status.name)
                put("source", t.source.name)
                put("assigneeLabel", t.assigneeLabel ?: JSONObject.NULL)
                put("createdAt", t.createdAt.toString())
                put("completedAt", t.completedAt?.toString() ?: JSONObject.NULL)
            }
            tasksArray.put(obj)
        }
        root.put("tasks", tasksArray)

        val subTasks = database.subTaskDao().getAllSubTasksSync()
        val subTasksArray = JSONArray()
        for (st in subTasks) {
            val obj = JSONObject().apply {
                put("id", st.id)
                put("taskId", st.taskId)
                put("title", st.title)
                put("done", st.done)
                put("position", st.position)
            }
            subTasksArray.put(obj)
        }
        root.put("subTasks", subTasksArray)

        root.toString(2)
    }

    private fun JSONObject.optStringOrNull(key: String): String? {
        if (!has(key) || isNull(key)) return null
        val value = optString(key, "").trim()
        return value.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
    }

    private fun sortSpacesTopologically(spaces: List<SpaceEntity>): List<SpaceEntity> {
        val remaining = spaces.toMutableList()
        val sorted = mutableListOf<SpaceEntity>()
        val insertedIds = mutableSetOf<Long>()
        while (remaining.isNotEmpty()) {
            val ready = remaining.filter { it.parentId == null || it.parentId in insertedIds }
            if (ready.isEmpty()) {
                // Break cycles or dangling parentIds gracefully by appending remainder
                sorted.addAll(remaining)
                break
            }
            sorted.addAll(ready)
            insertedIds.addAll(ready.map { it.id })
            remaining.removeAll(ready.toSet())
        }
        return sorted
    }

    suspend fun restoreFromJson(jsonString: String): Result<Int> = runCatching {
        val root = JSONObject(jsonString)

        val spaces = buildList {
            if (root.has("spaces")) {
                val array = root.getJSONArray("spaces")
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        SpaceEntity(
                            id = obj.optLong("id", 0L),
                            parentId = if (obj.isNull("parentId")) null else obj.optLong("parentId"),
                            type = SpaceType.valueOf(obj.optString("type", SpaceType.PRIBADI.name)),
                            name = obj.optStringOrNull("name") ?: "Space",
                            colorKey = obj.optStringOrNull("colorKey") ?: "pastelButter",
                            iconKey = obj.optStringOrNull("iconKey") ?: "folder",
                            archived = obj.optBoolean("archived", false),
                            createdAt = obj.optStringOrNull("createdAt")?.let { Instant.parse(it) } ?: Instant.now()
                        )
                    )
                }
            }
        }.let(::sortSpacesTopologically)

        val semesters = buildList {
            if (root.has("semesters")) {
                val array = root.getJSONArray("semesters")
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        SemesterEntity(
                            id = obj.optLong("id", 0L),
                            name = obj.optStringOrNull("name") ?: "Semester",
                            startDate = LocalDate.parse(obj.getString("startDate")),
                            endDate = LocalDate.parse(obj.getString("endDate")),
                            active = obj.optBoolean("active", false)
                        )
                    )
                }
            }
        }

        val courses = buildList {
            if (root.has("courses")) {
                val array = root.getJSONArray("courses")
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        CourseEntity(
                            id = obj.optLong("id", 0L),
                            spaceId = obj.optLong("spaceId", 1L),
                            semesterId = if (obj.isNull("semesterId")) null else obj.optLong("semesterId"),
                            name = obj.optStringOrNull("name") ?: "Matakuliah",
                            code = obj.optStringOrNull("code"),
                            lecturer = obj.optStringOrNull("lecturer"),
                            room = obj.optStringOrNull("room"),
                            sks = if (obj.isNull("sks")) null else obj.optInt("sks"),
                            colorKey = obj.optStringOrNull("colorKey") ?: "sky",
                            iconKey = obj.optStringOrNull("iconKey") ?: "school",
                            link = obj.optStringOrNull("link")
                        )
                    )
                }
            }
        }

        val sessions = buildList {
            if (root.has("sessions")) {
                val array = root.getJSONArray("sessions")
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        ClassSessionEntity(
                            id = obj.optLong("id", 0L),
                            courseId = obj.optLong("courseId", 0L),
                            dayOfWeek = obj.optInt("dayOfWeek", 1).coerceIn(1, 7),
                            startTime = LocalTime.parse(obj.getString("startTime")),
                            endTime = LocalTime.parse(obj.getString("endTime")),
                            room = obj.optStringOrNull("room")
                        )
                    )
                }
            }
        }

        val divisions = buildList {
            if (root.has("divisions")) {
                val array = root.getJSONArray("divisions")
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        DivisionEntity(
                            id = obj.optLong("id", 0L),
                            spaceId = obj.optLong("spaceId", 1L),
                            name = obj.optStringOrNull("name") ?: "Divisi",
                            colorKey = obj.optStringOrNull("colorKey")
                        )
                    )
                }
            }
        }

        val prokers = buildList {
            if (root.has("prokers")) {
                val array = root.getJSONArray("prokers")
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        ProkerEntity(
                            id = obj.optLong("id", 0L),
                            spaceId = obj.optLong("spaceId", 1L),
                            divisionId = if (obj.isNull("divisionId")) null else obj.optLong("divisionId"),
                            name = obj.optStringOrNull("name") ?: "Proker",
                            description = obj.optStringOrNull("description"),
                            startDate = obj.optStringOrNull("startDate")?.let { LocalDate.parse(it) },
                            endDate = obj.optStringOrNull("endDate")?.let { LocalDate.parse(it) },
                            status = ProkerStatus.valueOf(obj.optString("status", ProkerStatus.RENCANA.name))
                        )
                    )
                }
            }
        }

        val events = buildList {
            if (root.has("events")) {
                val array = root.getJSONArray("events")
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        EventEntity(
                            id = obj.optLong("id", 0L),
                            spaceId = obj.optLong("spaceId", 1L),
                            prokerId = if (obj.isNull("prokerId")) null else obj.optLong("prokerId"),
                            title = obj.optStringOrNull("title") ?: "Event",
                            start = Instant.parse(obj.getString("start")),
                            end = obj.optStringOrNull("end")?.let { Instant.parse(it) },
                            location = obj.optStringOrNull("location"),
                            type = EventType.valueOf(obj.optString("type", EventType.RAPAT.name)),
                            notes = obj.optStringOrNull("notes"),
                            repeatWeekly = obj.optBoolean("repeatWeekly", false)
                        )
                    )
                }
            }
        }

        val tasks = buildList {
            if (root.has("tasks")) {
                val array = root.getJSONArray("tasks")
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        TaskEntity(
                            id = obj.optLong("id", 0L),
                            spaceId = obj.optLong("spaceId", 1L),
                            courseId = if (obj.isNull("courseId")) null else obj.optLong("courseId"),
                            prokerId = if (obj.isNull("prokerId")) null else obj.optLong("prokerId"),
                            title = obj.optStringOrNull("title") ?: "Tugas",
                            notes = obj.optStringOrNull("notes"),
                            deadline = obj.optStringOrNull("deadline")?.let { Instant.parse(it) },
                            hasTime = obj.optBoolean("hasTime", false),
                            priority = TaskPriority.valueOf(obj.optString("priority", TaskPriority.MEDIUM.name)),
                            status = TaskStatus.valueOf(obj.optString("status", TaskStatus.TODO.name)),
                            source = TaskSource.valueOf(obj.optString("source", TaskSource.MANUAL.name)),
                            assigneeLabel = obj.optStringOrNull("assigneeLabel"),
                            createdAt = Instant.parse(obj.getString("createdAt")),
                            completedAt = obj.optStringOrNull("completedAt")?.let { Instant.parse(it) }
                        )
                    )
                }
            }
        }

        val subTasks = buildList {
            if (root.has("subTasks")) {
                val array = root.getJSONArray("subTasks")
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        SubTaskEntity(
                            id = obj.optLong("id", 0L),
                            taskId = obj.optLong("taskId", 0L),
                            title = obj.optStringOrNull("title") ?: "Subtugas",
                            done = obj.optBoolean("done", false),
                            position = obj.optInt("position", 0)
                        )
                    )
                }
            }
        }

        var totalRestored = 0
        database.withTransaction {
            database.subTaskDao().deleteAll()
            database.taskDao().deleteAll()
            database.eventDao().deleteAll()
            database.prokerDao().deleteAll()
            database.divisionDao().deleteAll()
            database.classSessionDao().deleteAll()
            database.courseDao().deleteAll()
            database.semesterDao().deleteAll()
            database.spaceDao().deleteAll()

            if (spaces.isNotEmpty()) {
                database.spaceDao().insertAll(spaces)
                totalRestored += spaces.size
            }
            if (semesters.isNotEmpty()) {
                database.semesterDao().insertAll(semesters)
                totalRestored += semesters.size
            }
            if (courses.isNotEmpty()) {
                database.courseDao().insertAll(courses)
                totalRestored += courses.size
            }
            if (sessions.isNotEmpty()) {
                database.classSessionDao().insertAll(sessions)
                totalRestored += sessions.size
            }
            if (divisions.isNotEmpty()) {
                database.divisionDao().insertAll(divisions)
                totalRestored += divisions.size
            }
            if (prokers.isNotEmpty()) {
                database.prokerDao().insertAll(prokers)
                totalRestored += prokers.size
            }
            if (events.isNotEmpty()) {
                database.eventDao().insertAll(events)
                totalRestored += events.size
            }
            if (tasks.isNotEmpty()) {
                database.taskDao().insertAll(tasks)
                totalRestored += tasks.size
            }
            if (subTasks.isNotEmpty()) {
                database.subTaskDao().insertAll(subTasks)
                totalRestored += subTasks.size
            }
        }

        totalRestored
    }
}
