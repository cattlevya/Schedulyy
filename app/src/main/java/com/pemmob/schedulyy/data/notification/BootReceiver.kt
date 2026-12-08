package com.pemmob.schedulyy.data.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    /**
     * [Interface: BootReceiverEntryPoint]
     * Menggunakan Hilt @EntryPoint karena BroadcastReceiver diinisiasi oleh sistem operasi Android
     * (bukan oleh constructor injection Hilt biasa), sehingga kita perlu EntryPointAccessors
     * untuk mengambil instance ReminderScheduler dari SingletonComponent.
     */
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface BootReceiverEntryPoint {
        fun reminderScheduler(): ReminderScheduler
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            // Keep receiver alive until coroutine finishes rescheduling
            val pendingResult = goAsync()
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

            scope.launch {
                try {
                    // Mengakses ReminderScheduler via Hilt EntryPoint
                    val entryPoint = EntryPointAccessors.fromApplication(
                        context.applicationContext,
                        BootReceiverEntryPoint::class.java
                    )
                    // Menjadwalkan ulang seluruh alarm ke sistem Android AlarmManager
                    entryPoint.reminderScheduler().scheduleAll()
                } catch (e: Exception) {
                    // Abaikan atau catat log jika terjadi kendala saat reboot
                } finally {
                    // Wajib memanggil finish() untuk memberitahu OS bahwa pekerjaan asinkron receiver telah selesai
                    pendingResult.finish()
                }
            }
        }
    }
}
