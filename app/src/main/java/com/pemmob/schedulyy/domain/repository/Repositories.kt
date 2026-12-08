package com.pemmob.schedulyy.domain.repository

import com.pemmob.schedulyy.data.local.dao.CourseWithSessions
import com.pemmob.schedulyy.data.local.dao.TaskWithSubTasks
import com.pemmob.schedulyy.data.local.entity.ClassSessionEntity
import com.pemmob.schedulyy.data.local.entity.CourseEntity
import com.pemmob.schedulyy.data.local.entity.DivisionEntity
import com.pemmob.schedulyy.data.local.entity.EventEntity
import com.pemmob.schedulyy.data.local.entity.ProkerEntity
import com.pemmob.schedulyy.data.local.entity.SpaceEntity
import com.pemmob.schedulyy.data.local.entity.SubTaskEntity
import com.pemmob.schedulyy.data.local.entity.TaskEntity
import com.pemmob.schedulyy.domain.model.TaskStatus
import kotlinx.coroutines.flow.Flow
// Kontrak Abstraksi Repositori (Repository Interfaces) pada Lapisan Domain (Clean Architecture).
// Mengikuti prinsip Dependency Inversion (SOLID): ViewModel dan UseCase hanya bergantung pada
// antarmuka (interface) ini, sedangkan implementasi data konkret (Room Database, DataStore, API)
// diisolasi di lapisan Data Layer (RepositoryImpls.kt).

import java.time.Instant

interface TaskRepository {
    /** Mengamati seluruh daftar tugas beserta relasi sub-tugasnya secara realtime via [Flow]. */
    fun getAllTasksWithSubTasks(): Flow<List<TaskWithSubTasks>>

    /** Mengambil daftar tugas yang terikat pada space/kategori tertentu (misal: "Akademik", "BEM"). */
    fun getTasksBySpace(spaceId: Long): Flow<List<TaskEntity>>

    /** Mengambil 1 tugas spesifik berdasarkan ID untuk keperluan edit / detail. */
    suspend fun getTaskById(id: Long): TaskWithSubTasks?

    /** Menyimpan tugas baru beserta daftar sub-tugasnya secara atomik dalam satu transaksi database. */
    suspend fun insertTask(task: TaskEntity, subTasks: List<SubTaskEntity> = emptyList()): Long

    /** Memperbarui data tugas (judul, deadline, prioritas, dll). */
    suspend fun updateTask(task: TaskEntity)

    /** Memperbarui data tugas beserta daftar sub-tugasnya secara atomik dalam satu transaksi database. */
    suspend fun updateTaskWithSubTasks(task: TaskEntity, subTasks: List<SubTaskEntity>)

    /** Mengubah status pengerjaan tugas (TODO, IN_PROGRESS, DONE). */
    suspend fun setTaskStatus(id: Long, status: TaskStatus)

    /** Menghapus tugas dari database. */
    suspend fun deleteTask(task: TaskEntity)

    /** Menandai sub-tugas spesifik apakah sudah selesai atau belum. */
    suspend fun setSubTaskDone(subTaskId: Long, done: Boolean)
}

interface ScheduleRepository {
    /** Mengamati semua mata kuliah beserta sesi-sesi pertemuannya. */
    fun getAllCoursesWithSessions(): Flow<List<CourseWithSessions>>

    /** Mengambil daftar mata kuliah pada space tertentu. */
    fun getCoursesBySpace(spaceId: Long): Flow<List<CourseEntity>>

    /** Mengambil semua sesi kelas perkuliahan pada hari tertentu (1=Senin .. 7=Minggu). */
    fun getSessionsByDay(dayOfWeek: Int): Flow<List<ClassSessionEntity>>

    /** Mengamati seluruh sesi perkuliahan aktif. */
    fun getAllSessions(): Flow<List<ClassSessionEntity>>

    /** Mengambil satu data mata kuliah beserta sesi pertemuannya berdasarkan ID. */
    suspend fun getCourseWithSessions(courseId: Long): CourseWithSessions?

    /** Menyimpan mata kuliah baru beserta sesi-sesi kelasnya. */
    suspend fun insertCourse(course: CourseEntity, sessions: List<ClassSessionEntity>): Long

    /** Memperbarui informasi mata kuliah dan daftar sesi kelasnya. */
    suspend fun updateCourse(course: CourseEntity, sessions: List<ClassSessionEntity>)

    /** Menghapus entitas mata kuliah. */
    suspend fun deleteCourse(course: CourseEntity)

    /** Menghapus mata kuliah berdasarkan ID. */
    suspend fun deleteCourseById(courseId: Long)

    /** Mengamati semester aktif yang sedang dijalani mahasiswa saat ini. */
    fun getActiveSemester(): Flow<com.pemmob.schedulyy.data.local.entity.SemesterEntity?>

    /** Mengamati daftar seluruh semester yang tersimpan di riwayat. */
    fun getAllSemesters(): Flow<List<com.pemmob.schedulyy.data.local.entity.SemesterEntity>>

    /** Menyimpan atau memperbarui data semester. */
    suspend fun saveSemester(semester: com.pemmob.schedulyy.data.local.entity.SemesterEntity): Long

    /** Menghapus entitas semester. */
    suspend fun deleteSemester(semester: com.pemmob.schedulyy.data.local.entity.SemesterEntity)

    /** Menghapus semester berdasarkan ID. */
    suspend fun deleteSemesterById(id: Long)
}

interface SpaceRepository {
    /** Mengamati semua Space aktif yang tidak diarsipkan. */
    fun getAllActiveSpaces(): Flow<List<SpaceEntity>>

    /** Mengambil Space tingkat atas (root spaces yang tidak memiliki parent). */
    fun getRootSpaces(): Flow<List<SpaceEntity>>

    /** Mengambil daftar sub-space di bawah Space induk tertentu. */
    fun getChildSpaces(parentId: Long): Flow<List<SpaceEntity>>

    /** Mengambil data Space berdasarkan ID. */
    suspend fun getSpaceById(id: Long): SpaceEntity?

    /** Menyimpan Space baru ke database. */
    suspend fun insertSpace(space: SpaceEntity): Long

    /** Menyimpan Space baru dengan template awal (misal template Organisasi Mahasiswa). */
    suspend fun insertSpaceWithTemplate(space: SpaceEntity, template: String): Long

    /** Mengarsipkan atau mengaktifkan kembali suatu Space. */
    suspend fun archiveSpace(id: Long, archived: Boolean)

    /** Menghapus Space secara permanen. */
    suspend fun deleteSpace(space: SpaceEntity)

    /** Mengamati daftar divisi kepengurusan dalam Space tertentu. */
    fun getDivisionsBySpace(spaceId: Long): Flow<List<DivisionEntity>>

    /** Menyimpan data divisi baru. */
    suspend fun insertDivision(division: DivisionEntity): Long

    /** Menghapus data divisi. */
    suspend fun deleteDivision(division: DivisionEntity)

    /** Mengamati daftar program kerja dalam Space tertentu. */
    fun getProkersBySpace(spaceId: Long): Flow<List<ProkerEntity>>

    /** Menyimpan proker baru. */
    suspend fun insertProker(proker: ProkerEntity): Long

    /** Memperbarui data proker (status, deskripsi, progress). */
    suspend fun updateProker(proker: ProkerEntity)

    /** Menghapus proker. */
    suspend fun deleteProker(proker: ProkerEntity)

    /** Mengamati acara yang terkait dengan Space tertentu. */
    fun getEventsBySpace(spaceId: Long): Flow<List<EventEntity>>

    /** Mengamati seluruh acara organisasi secara global. */
    fun getAllEvents(): Flow<List<EventEntity>>

    /** Mengambil acara dalam rentang waktu tanggal tertentu. */
    fun getEventsInRange(from: Instant, to: Instant): Flow<List<EventEntity>>

    /** Menyimpan acara baru. */
    suspend fun insertEvent(event: EventEntity): Long

    /** Menghapus acara. */
    suspend fun deleteEvent(event: EventEntity)
}

/**
 * Model data pengaturan pengguna (User Preferences) yang disimpan di Jetpack DataStore.
 *
 * @property hasApiKey Apakah API Key Gemini sudah disimpan di aplikasi.
 * @property maskedApiKey Tampilan API Key tersensor (contoh: "AIza...9xQ") demi keamanan UI.
 * @property selectedModel Model Gemini AI yang dipilih pengguna (default: "gemini-1.5-flash").
 * @property defaultReminderMinutes Waktu pengingat default sebelum jadwal/deadline tiba (dalam menit).
 * @property notificationsEnabled Toggle izin notifikasi aplikasi.
 * @property studentName Nama lengkap mahasiswa untuk kartu tanda mahasiswa (KTM virtual).
 * @property nim Nomor Induk Mahasiswa.
 * @property major Program studi / jurusan.
 * @property university Nama perguruan tinggi / universitas.
 * @property semesterName Semester yang sedang ditempuh saat ini.
 * @property cardColorKey Tema warna KTM virtual (misal pastelButter, pastelMint).
 * @property hasCompletedOnboarding Status apakah pengguna sudah melewati tutorial awal.
 */
data class UserSettings(
    val hasApiKey: Boolean = false,
    val maskedApiKey: String = "",
    val selectedModel: String = "gemini-2.5-flash",
    val defaultReminderMinutes: Int = 60,
    val notificationsEnabled: Boolean = true,
    val studentName: String = "Dimas Pratama",
    val nim: String = "2310101049",
    val major: String = "Informatika",
    val university: String = "Universitas Jenderal Soedirman",
    val semesterName: String = "5",
    val cardColorKey: String = "pastelButter",
    val hasCompletedOnboarding: Boolean = false,
    val campusPortalConnected: Boolean = false,
    val campusPortalName: String = "",
    val lastCampusSyncEpochMs: Long = 0L,
    val teraversaConnected: Boolean = false,
    val lastTeraversaSyncEpochMs: Long = 0L,
    val eldiruConnected: Boolean = false,
    val lastEldiruSyncEpochMs: Long = 0L,
    val eldiruSessionExpired: Boolean = false,
    val hasEldiruToken: Boolean = false,
    val hasEldiruIcalUrl: Boolean = false
)

interface SettingsRepository {
    /** Mengamati perubahan konfigurasi pengguna secara reaktif via [Flow]. */
    fun getUserSettings(): Flow<UserSettings>

    /** Mendekripsi dan mengambil API Key Gemini plaintext untuk request HTTP. */
    suspend fun getDecryptedApiKey(): String

    /** Mengenkripsi (AES-256 GCM) dan menyimpan API Key Gemini ke DataStore. */
    suspend fun saveApiKey(apiKey: String)

    /** Menghapus API Key Gemini yang tersimpan. */
    suspend fun clearApiKey()

    /** Mengubah model Gemini AI default. */
    suspend fun setSelectedModel(model: String)

    /** Mengubah waktu notifikasi sebelum acara/jadwal dimulai (dalam menit). */
    suspend fun setDefaultReminderMinutes(minutes: Int)

    /** Mengaktifkan atau menonaktifkan notifikasi sistem. */
    suspend fun setNotificationsEnabled(enabled: Boolean)

    /** Memperbarui profil mahasiswa (nama, nim, jurusan, universitas, semester, warna KTM). */
    suspend fun updateProfile(
        name: String,
        nim: String,
        major: String,
        university: String,
        semester: String,
        cardColorKey: String
    )

    /** Menandai bahwa onboarding tutorial telah diselesaikan. */
    suspend fun setOnboardingCompleted(completed: Boolean)

    suspend fun saveCampusConnection(portalName: String, lastSyncEpochMs: Long)

    suspend fun markEldiruSessionExpired(expired: Boolean)

    suspend fun saveEldiruToken(token: String)

    suspend fun getDecryptedEldiruToken(): String

    suspend fun saveEldiruIcalUrl(url: String)

    suspend fun getDecryptedEldiruIcalUrl(): String

    suspend fun disconnectCampusPortal()

    /** Menghapus seluruh data aplikasi (database Room + DataStore preferences) untuk reset total. */
    suspend fun clearAllData()
}
