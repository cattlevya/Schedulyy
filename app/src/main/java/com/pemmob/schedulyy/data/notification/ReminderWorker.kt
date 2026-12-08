package com.pemmob.schedulyy.data.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.time.LocalTime

// Worker latar belakang (background worker) berbasis Android WorkManager (CoroutineWorker).
// Berfungsi untuk mengeksekusi aksi penayangan notifikasi saat alarm/jadwal pengingat jatuh tempo,
// bahkan saat aplikasi sedang ditutup, layar mati, atau dalam mode Doze (hemat baterai).

class ReminderWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    /**
     * Objek pendamping (Companion Object) yang menyimpan konstanta kunci data dan jenis pengingat.
     * Konstanta ini dipasangkan dengan Data bundle di ReminderScheduler.
     */
    companion object {
        const val KEY_TYPE = "key_type"
        const val KEY_ID = "key_id"
        const val KEY_TITLE = "key_title"
        const val KEY_MESSAGE = "key_message"
        const val KEY_SESSION_ID = "key_session_id"
        const val KEY_DAY_OF_WEEK = "key_day_of_week"
        const val KEY_START_HOUR = "key_start_hour"
        const val KEY_START_MINUTE = "key_start_minute"
        const val KEY_COURSE_NAME = "key_course_name"
        const val KEY_ROOM = "key_room"

        // Tipe entitas yang didukung
        const val TYPE_TASK = "TASK"         // Pengingat tenggat waktu Tugas
        const val TYPE_SCHEDULE = "SCHEDULE" // Pengingat kelas perkuliahan
        const val TYPE_EVENT = "EVENT"       // Pengingat acara/kegiatan organisasi
    }

    override suspend fun doWork(): Result {
        val type = inputData.getString(KEY_TYPE) ?: return Result.failure()
        
        val id = inputData.getInt(KEY_ID, (System.currentTimeMillis() % 10000).toInt())
        
        val title = inputData.getString(KEY_TITLE) ?: "Pengingat"
        val message = inputData.getString(KEY_MESSAGE) ?: ""

        when (type) {
            TYPE_TASK -> {
                // Tampilkan notifikasi tugas melalui NotificationHelper
                NotificationHelper.showTaskNotification(
                    context = context,
                    notificationId = id,
                    title = title,
                    message = message
                )
            }
            TYPE_SCHEDULE -> {
                NotificationHelper.showScheduleNotification(
                    context = context,
                    notificationId = id,
                    courseName = title,
                    roomAndTime = message
                )
                val sessionId = inputData.getLong(KEY_SESSION_ID, -1L)
                val dayOfWeek = inputData.getInt(KEY_DAY_OF_WEEK, 1)
                val hour = inputData.getInt(KEY_START_HOUR, -1)
                val minute = inputData.getInt(KEY_START_MINUTE, -1)
                if (sessionId > 0L && hour in 0..23 && minute in 0..59) {
                    ReminderScheduler.enqueueSessionWork(
                        workManager = WorkManager.getInstance(context),
                        sessionId = sessionId,
                        courseName = inputData.getString(KEY_COURSE_NAME) ?: title,
                        room = inputData.getString(KEY_ROOM)?.takeIf { it.isNotBlank() },
                        dayOfWeek = dayOfWeek,
                        startTime = LocalTime.of(hour, minute)
                    )
                }
            }
            TYPE_EVENT -> {
                // Tampilkan notifikasi acara organisasi melalui NotificationHelper
                NotificationHelper.showEventNotification(
                    context = context,
                    notificationId = id,
                    eventTitle = title,
                    message = message
                )
            }
        }

        // Kembalikan status sukses ke WorkManager agar tugas ditandai rampung (COMPLETED)
        return Result.success()
    }
}
