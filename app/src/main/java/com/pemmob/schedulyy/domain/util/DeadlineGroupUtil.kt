package com.pemmob.schedulyy.domain.util

import com.pemmob.schedulyy.domain.model.DeadlineGroup
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

/**
 * [Object: DeadlineGroupUtil]
 * Utilitas klasifikasi waktu tenggat (deadline grouping algorithm).
 * Mengelompokkan tugas mahasiswa ke dalam seksi daftar yang jelas secara visual:
 * - OVERDUE (Terlambat)
 * - TODAY (Hari Ini)
 * - THIS_WEEK (Minggu Ini, hingga hari Minggu)
 * - LATER (Mendatang / Nanti)
 * - NO_DEADLINE (Tugas tanpa batas waktu)
 */
object DeadlineGroupUtil {

    fun classify(
        deadline: Instant?,
        hasTime: Boolean,
        now: Instant = Instant.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): DeadlineGroup {
        if (deadline == null) return DeadlineGroup.NO_DEADLINE

        // Konversi Instant UTC ke LocalDate lokal
        val taskDate = deadline.atZone(zoneId).toLocalDate()
        val today = now.atZone(zoneId).toLocalDate()
        if (taskDate.isBefore(today)) {
            return DeadlineGroup.OVERDUE
        }
        if (taskDate.isEqual(today)) {
            // Jika ada jam dan jam tersebut sudah lewat dari 'now' -> TERLAMBAT. Jika tidak -> HARI INI
            return if (hasTime && deadline.isBefore(now)) {
                DeadlineGroup.OVERDUE
            } else {
                DeadlineGroup.TODAY
            }
        }
        val endOfWeek = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        return if (!taskDate.isAfter(endOfWeek)) {
            DeadlineGroup.THIS_WEEK
        } else {
            DeadlineGroup.LATER
        }
    }
}
