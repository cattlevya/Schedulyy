package com.pemmob.schedulyy.domain.model

import java.util.UUID

// Model domain untuk kandidat hasil ekstraksi OCR AI Gemini sebelum disimpan ke database.
// Model ini menampung data jadwal dan tugas hasil parse AI, skor keyakinan (confidence),
// peringatan duplikasi, serta status centang (isSelected) oleh pengguna pada layar tinjauan (Review).

/**
 * Data class merepresentasikan satu kandidat jadwal perkuliahan yang diekstrak oleh Gemini AI.
 *
 * @property id Identifier unik kandidat di memori (UUID string).
 * @property courseName Nama mata kuliah yang terdeteksi (contoh: "Pemrograman Mobile").
 * @property courseCode Kode mata kuliah jika ada (contoh: "IF302").
 * @property dayOfWeek Hari perkuliahan dalam format integer ISO (1 = Senin .. 7 = Minggu).
 * @property startTime Waktu mulai kelas dalam format "HH:mm".
 * @property endTime Waktu selesai kelas dalam format "HH:mm".
 * @property room Nama atau nomor ruangan kuliah (contoh: "Lab Komputer 3").
 * @property lecturer Nama dosen pengampu jika terdeteksi.
 * @property confidence Nilai keyakinan AI antara 0.0f sampai 1.0f.
 * @property isDuplicate Flag penanda apakah jadwal ini terdeteksi ganda dengan yang ada di database.
 * @property duplicateWarning Pesan peringatan jika terjadi duplikasi.
 * @property isSelected Flag penanda apakah pengguna memilih untuk mengimpor item ini ke database.
 */
data class ScanScheduleCandidate(
    val id: String = UUID.randomUUID().toString(),
    val courseName: String,
    val courseCode: String? = null,
    val dayOfWeek: Int, // 1=Senin .. 7=Minggu
    val startTime: String, // HH:mm
    val endTime: String? = null,
    val room: String? = null,
    val lecturer: String? = null,
    val confidence: Float = 1.0f,
    val isDuplicate: Boolean = false,
    val duplicateWarning: String? = null,
    val isSelected: Boolean = true
) {
    /** Helper properti untuk mengecek apakah keyakinan AI rendah (< 75%), untuk menampilkan badge kuning pada UI. */
    val isLowConfidence: Boolean get() = confidence < 0.75f
}

/**
 * Data class merepresentasikan satu kandidat tugas yang diekstrak oleh Gemini AI.
 *
 * @property id Identifier unik kandidat di memori.
 * @property title Judul tugas yang terdeteksi (contoh: "Laporan Praktikum Modul 4").
 * @property courseName Nama mata kuliah terkait.
 * @property description Deskripsi atau rincian instruksi tugas.
 * @property deadlineDate Tanggal tenggat waktu ("YYYY-MM-DD").
 * @property deadlineTime Jam tenggat waktu ("HH:mm").
 * @property priority Tingkat prioritas tugas ([TaskPriority.LOW], [TaskPriority.MEDIUM], [TaskPriority.HIGH]).
 * @property sourceSnippet Cuplikan teks asli dari gambar/dokumen sumber.
 * @property confidence Nilai keyakinan AI.
 * @property isDuplicate Flag penanda apakah tugas sudah ada sebelumnya di database.
 * @property duplicateWarning Pesan peringatan duplikasi.
 * @property isSelected Flag apakah tugas ini dicentang untuk diimpor.
 */
data class ScanTaskCandidate(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val courseName: String? = null,
    val description: String? = null,
    val deadlineDate: String? = null, // YYYY-MM-DD
    val deadlineTime: String? = null, // HH:mm (null if none)
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val sourceSnippet: String? = null,
    val confidence: Float = 1.0f,
    val isDuplicate: Boolean = false,
    val duplicateWarning: String? = null,
    val isSelected: Boolean = true
) {
    /** Helper properti untuk mendeteksi tingkat keyakinan rendah (< 75%). */
    val isLowConfidence: Boolean get() = confidence < 0.75f
}

/**
 * Model pembungkus (wrapper) untuk seluruh hasil ekstraksi scan yang siap ditinjau di layar ScanReviewScreen.
 *
 * @property schedules Daftar kandidat jadwal kuliah yang ditemukan.
 * @property tasks Daftar kandidat tugas yang ditemukan.
 * @property warnings Daftar pesan peringatan global (misalnya: kualitas gambar buram, format parsial).
 */
data class ScanReviewData(
    val schedules: List<ScanScheduleCandidate> = emptyList(),
    val tasks: List<ScanTaskCandidate> = emptyList(),
    val warnings: List<String> = emptyList()
)
