package com.pemmob.schedulyy

import android.app.Application
import com.pemmob.schedulyy.data.notification.NotificationHelper
import com.pemmob.schedulyy.data.notification.ReminderScheduler
import com.pemmob.schedulyy.di.SpaceSeeder
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class SchedulyyApp : Application() {

    @Inject
    lateinit var spaceSeeder: SpaceSeeder

    @Inject
    lateinit var reminderScheduler: ReminderScheduler

    override fun onCreate() {
        // Memanggil implementasi onCreate() bawaan dari superclass (Application) agar inisialisasi dasar OS tetap berjalan
        super.onCreate()

        // Memanggil method static untuk membuat Notification Channel
        // Fungsi: Sejak Android 8.0 (API 26), semua notifikasi wajib memiliki Channel agar bisa muncul
        NotificationHelper.createNotificationChannels(this)

        /**
         * Inisialisasi CoroutineScope:
         * - CoroutineScope: Konteks untuk meluncurkan coroutine (pekerjaan background/asinkron).
         * - SupervisorJob(): Memastikan jika ada tugas gagal/exception di dalam scope ini, tidak akan membatalkan coroutine lainnya.
         * - Dispatchers.IO: Menjalankan pekerjaan di thread pool yang dioptimalkan untuk I/O (akses database, disk, jaringan),
         *   sehingga TIDAK membebani Main Thread / UI Thread (mencegah aplikasi freeze/ANR).
         */
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        scope.launch {
            // Blok penanganan error (Exception Handling)
            try {
                // Menjadwalkan ulang semua reminder agenda/tugas yang tersimpan di database
                reminderScheduler.scheduleAll()
            } catch (e: Exception) {
                // Blok catch: Menangkap Exception jika penjadwalan gagal agar aplikasi TIDAK crash/force close saat baru dibuka
                // Ignore initial schedule failure
            }
        }
    }
}

