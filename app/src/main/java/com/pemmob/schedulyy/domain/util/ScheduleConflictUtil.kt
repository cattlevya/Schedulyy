package com.pemmob.schedulyy.domain.util

import com.pemmob.schedulyy.domain.model.ClassSessionUiModel
import java.time.LocalTime

/**
 * [Object: ScheduleConflictUtil]
 * Objek utilitas domain murni (Domain Layer Business Logic).
 * Mengimplementasikan algoritma Interval Scheduling / Greedy Track Coloring
 * untuk mendeteksi sesi kuliah yang bertabrakan waktu (conflict/overlap)
 * dan menempatkannya secara visual berdampingan (side-by-side) pada kalender mingguan.
 */
object ScheduleConflictUtil {

    fun calculateConflicts(sessions: List<ClassSessionUiModel>): List<ClassSessionUiModel> {
        if (sessions.isEmpty()) return emptyList()
        val sessionsByDay = sessions.groupBy { it.dayOfWeek }
        val result = mutableListOf<ClassSessionUiModel>()

        // Iterasi setiap hari secara terpisah
        for ((_, daySessions) in sessionsByDay) {
            val sorted = daySessions.sortedWith(
                compareBy<ClassSessionUiModel> { it.startTime }
                    .thenBy { it.endTime }
            )
            val clusters = mutableListOf<MutableList<ClassSessionUiModel>>()
            var currentCluster = mutableListOf<ClassSessionUiModel>()
            var clusterEnd: LocalTime? = null

            for (session in sorted) {
                if (currentCluster.isEmpty()) {
                    currentCluster.add(session)
                    clusterEnd = session.endTime
                } else {
                    val end = clusterEnd ?: session.endTime
                    // Overlap terjadi jika jam mulai sesi berikutnya lebih awal dari jam selesai batas cluster saat ini
                    if (session.startTime < end) {
                        currentCluster.add(session)
                        // Perlebar batas cluster jika sesi baru berakhir lebih lambat
                        if (session.endTime > end) {
                            clusterEnd = session.endTime
                        }
                    } else {
                        // Tidak bentrok dengan cluster sebelumnya -> tutup cluster lama dan buat cluster baru
                        clusters.add(currentCluster)
                        currentCluster = mutableListOf(session)
                        clusterEnd = session.endTime
                    }
                }
            }
            if (currentCluster.isNotEmpty()) {
                clusters.add(currentCluster)
            }
            // Menghitung track index (nomor kolom 0..N) untuk tiap sesi dalam cluster
            for (cluster in clusters) {
                if (cluster.size == 1) {
                    // Jika hanya ada 1 sesi dalam cluster, tidak ada konflik
                    result.add(
                        cluster[0].copy(
                            isConflict = false,
                            conflictIndex = 0,
                            totalConflicts = 1
                        )
                    )
                } else {
                    // Algoritma greedy track assignment: cari track kosong pertama yang jam selesainya <= jam mulai sesi ini
                    val trackEndTimes = mutableListOf<LocalTime>()
                    val assignments = mutableListOf<Pair<ClassSessionUiModel, Int>>()

                    for (session in cluster) {
                        var assignedTrack = -1
                        for (i in trackEndTimes.indices) {
                            if (!session.startTime.isBefore(trackEndTimes[i])) { // startTime >= trackEndTime
                                assignedTrack = i
                                trackEndTimes[i] = session.endTime
                                break
                            }
                        }
                        // Jika seluruh track yang ada masih penuh, buat track baru (kolom baru ke kanan)
                        if (assignedTrack == -1) {
                            assignedTrack = trackEndTimes.size
                            trackEndTimes.add(session.endTime)
                        }
                        assignments.add(session to assignedTrack)
                    }

                    val totalTracks = trackEndTimes.size
                    val hasActualOverlap = totalTracks > 1
                    for ((session, trackIndex) in assignments) {
                        result.add(
                            session.copy(
                                isConflict = hasActualOverlap,
                                conflictIndex = if (hasActualOverlap) trackIndex else 0,
                                totalConflicts = if (hasActualOverlap) totalTracks else 1
                            )
                        )
                    }
                }
            }
        }
        return result.sortedWith(
            compareBy<ClassSessionUiModel> { it.dayOfWeek }
                .thenBy { it.startTime }
                .thenBy { it.conflictIndex }
        )
    }
}
