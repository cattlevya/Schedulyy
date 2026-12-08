package com.pemmob.schedulyy.data.local.converters

import androidx.room.TypeConverter
import com.pemmob.schedulyy.domain.model.EventType
import com.pemmob.schedulyy.domain.model.ProkerStatus
import com.pemmob.schedulyy.domain.model.ReminderTargetType
import com.pemmob.schedulyy.domain.model.SpaceType
import com.pemmob.schedulyy.domain.model.TaskPriority
import com.pemmob.schedulyy.domain.model.TaskSource
import com.pemmob.schedulyy.domain.model.TaskStatus
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class Converters {

    // Format standar ISO untuk waktu (contoh: "14:30:00")
    private val timeFormatter = DateTimeFormatter.ISO_LOCAL_TIME
    // Format standar ISO untuk tanggal (contoh: "2026-10-09")
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    // Mengubah Instant menjadi Long milidetik epoch agar tersimpan sebagai INTEGER di SQLite
    @TypeConverter
    fun fromInstant(value: Instant?): Long? = value?.toEpochMilli()

    // Mengubah Long milidetik epoch kembali menjadi objek Instant UTC
    @TypeConverter
    fun toInstant(value: Long?): Instant? = value?.let { Instant.ofEpochMilli(it) }

    // Mengubah LocalDate menjadi String format ISO agar tersimpan sebagai TEXT di SQLite
    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? = value?.format(dateFormatter)

    // Membaca String format ISO dari database dan mengubahnya kembali menjadi LocalDate
    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it, dateFormatter) }

    // Mengubah LocalTime menjadi String waktu (TEXT di SQLite)
    @TypeConverter
    fun fromLocalTime(value: LocalTime?): String? = value?.format(timeFormatter)

    // Membaca String waktu dari SQLite dan mengubahnya kembali menjadi LocalTime
    @TypeConverter
    fun toLocalTime(value: String?): LocalTime? = value?.let { LocalTime.parse(it, timeFormatter) }

    // Mengubah enum SpaceType menjadi String (contoh: "KULIAH")
    @TypeConverter
    fun fromSpaceType(value: SpaceType?): String? = value?.name

    // Membaca String dari database dan mencocokkannya ke enum SpaceType
    @TypeConverter
    fun toSpaceType(value: String?): SpaceType? = value?.let { enumValueOf<SpaceType>(it) }

    // Mengubah enum status proker (RENCANA/BERJALAN/SELESAI) menjadi String
    @TypeConverter
    fun fromProkerStatus(value: ProkerStatus?): String? = value?.name

    @TypeConverter
    fun toProkerStatus(value: String?): ProkerStatus? = value?.let { enumValueOf<ProkerStatus>(it) }

    // Mengubah enum tipe acara (RAPAT/PROKER/dll) menjadi String
    @TypeConverter
    fun fromEventType(value: EventType?): String? = value?.name

    @TypeConverter
    fun toEventType(value: String?): EventType? = value?.let { enumValueOf<EventType>(it) }

    // Mengubah prioritas tugas (LOW/MEDIUM/HIGH) menjadi String
    @TypeConverter
    fun fromTaskPriority(value: TaskPriority?): String? = value?.name

    @TypeConverter
    fun toTaskPriority(value: String?): TaskPriority? = value?.let { enumValueOf<TaskPriority>(it) }

    // Mengubah status tugas (TODO/IN_PROGRESS/DONE) menjadi String
    @TypeConverter
    fun fromTaskStatus(value: TaskStatus?): String? = value?.name

    @TypeConverter
    fun toTaskStatus(value: String?): TaskStatus? = value?.let { enumValueOf<TaskStatus>(it) }

    // Mengubah sumber tugas (MANUAL/AI_SCAN) menjadi String
    @TypeConverter
    fun fromTaskSource(value: TaskSource?): String? = value?.name

    @TypeConverter
    fun toTaskSource(value: String?): TaskSource? = value?.let { enumValueOf<TaskSource>(it) }

    // Mengubah target notifikasi (TASK/CLASS_SESSION/EVENT) menjadi String
    @TypeConverter
    fun fromReminderTargetType(value: ReminderTargetType?): String? = value?.name

    @TypeConverter
    fun toReminderTargetType(value: String?): ReminderTargetType? = value?.let { enumValueOf<ReminderTargetType>(it) }
}

