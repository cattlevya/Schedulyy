package com.pemmob.schedulyy.ui.campus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pemmob.schedulyy.data.local.entity.ClassSessionEntity
import com.pemmob.schedulyy.data.local.entity.CourseEntity
import com.pemmob.schedulyy.data.local.entity.SpaceEntity
import com.pemmob.schedulyy.data.local.entity.TaskEntity
import com.pemmob.schedulyy.data.notification.ReminderScheduler
import com.pemmob.schedulyy.data.remote.campus.CampusWebExtractors
import com.pemmob.schedulyy.data.remote.campus.MoodleEldiruClient
import com.pemmob.schedulyy.domain.model.CampusPortal
import com.pemmob.schedulyy.domain.model.CampusSyncBundle
import com.pemmob.schedulyy.domain.model.SpaceType
import com.pemmob.schedulyy.domain.model.TaskSource
import com.pemmob.schedulyy.domain.model.TaskStatus
import com.pemmob.schedulyy.domain.repository.ScheduleRepository
import com.pemmob.schedulyy.domain.repository.SettingsRepository
import com.pemmob.schedulyy.domain.repository.SpaceRepository
import com.pemmob.schedulyy.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject

enum class CampusSyncStep {
    PICK_PORTAL,
    WEB_LOGIN,
    TOKEN_OR_ICAL,
    REVIEW
}

data class CampusSyncUiState(
    val step: CampusSyncStep = CampusSyncStep.PICK_PORTAL,
    val selectedPortal: CampusPortal = CampusPortal.ELDIRU,
    val activeWebUrl: String = CampusPortal.ELDIRU_MY_URL,
    val webLoadNonce: Int = 0,
    val tokenInput: String = "",
    val icalUrlInput: String = "",
    val bundle: CampusSyncBundle? = null,
    val applyProfile: Boolean = true,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val sessionExpiredNotice: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class CampusSyncViewModel @Inject constructor(
    private val moodleClient: MoodleEldiruClient,
    private val scheduleRepository: ScheduleRepository,
    private val taskRepository: TaskRepository,
    private val spaceRepository: SpaceRepository,
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(CampusSyncUiState())
    val uiState: StateFlow<CampusSyncUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val savedToken = settingsRepository.getDecryptedEldiruToken()
            val savedIcal = settingsRepository.getDecryptedEldiruIcalUrl()
            _uiState.update { state ->
                state.copy(
                    tokenInput = state.tokenInput.ifBlank { savedToken },
                    icalUrlInput = state.icalUrlInput.ifBlank { savedIcal }
                )
            }
        }
    }

    fun applyInitialMode(mode: String) {
        when (mode) {
            "eldiru_quick" -> startWebLogin(CampusPortal.ELDIRU)
            "teraversa" -> startWebLogin(CampusPortal.TERAVERSA)
            else -> Unit
        }
    }

    fun startWebLogin(portal: CampusPortal) {
        val startUrl = when (portal) {
            CampusPortal.ELDIRU -> CampusPortal.ELDIRU_MY_URL
            CampusPortal.TERAVERSA -> CampusPortal.ACCOUNT_LOGIN_URL
            CampusPortal.SIA -> portal.loginUrl
        }
        _uiState.update {
            it.copy(
                step = CampusSyncStep.WEB_LOGIN,
                selectedPortal = portal,
                activeWebUrl = startUrl,
                webLoadNonce = it.webLoadNonce + 1,
                isLoading = false,
                sessionExpiredNotice = null,
                errorMessage = null
            )
        }
    }

    fun switchWebUrl(url: String) {
        _uiState.update {
            it.copy(
                activeWebUrl = url,
                webLoadNonce = it.webLoadNonce + 1,
                errorMessage = null
            )
        }
    }

    fun openTokenOrIcal() {
        _uiState.update {
            it.copy(
                step = CampusSyncStep.TOKEN_OR_ICAL,
                selectedPortal = CampusPortal.ELDIRU,
                isLoading = false,
                errorMessage = null
            )
        }
    }

    fun backToPortalPicker() {
        _uiState.update {
            it.copy(
                step = CampusSyncStep.PICK_PORTAL,
                isLoading = false,
                sessionExpiredNotice = null,
                errorMessage = null
            )
        }
    }

    fun onTokenChanged(value: String) {
        _uiState.update { it.copy(tokenInput = value, errorMessage = null) }
    }

    fun onIcalUrlChanged(value: String) {
        _uiState.update { it.copy(icalUrlInput = value, errorMessage = null) }
    }

    fun setExtracting(loading: Boolean) {
        _uiState.update { it.copy(isLoading = loading, errorMessage = null) }
    }

    fun onWebSessionExpiredDetected(portal: CampusPortal) {
        val message = when (portal) {
            CampusPortal.ELDIRU ->
                "Sesi eLDirU kadaluarsa. Masuk ulang lewat KORI CAS di bawah untuk mengambil tugas terbaru."
            CampusPortal.TERAVERSA ->
                "Sesi SSO Teraversa kadaluarsa. Masuk memakai UNSOED Account di bawah."
            CampusPortal.SIA ->
                "Sesi SIA kadaluarsa. Silakan login kembali di halaman di atas."
        }
        if (portal == CampusPortal.ELDIRU) {
            viewModelScope.launch { settingsRepository.markEldiruSessionExpired(true) }
        }
        _uiState.update { it.copy(isLoading = false, sessionExpiredNotice = message) }
    }

    fun onWebExtractionReceived(rawJson: String, autoTriggered: Boolean = false) {
        val currentState = _uiState.value
        if (currentState.step != CampusSyncStep.WEB_LOGIN) return
        val portal = currentState.selectedPortal
        val parsed = runCatching { CampusWebExtractors.parseWebExtractionJson(portal, rawJson) }.getOrNull()
        if (parsed == null) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = if (autoTriggered) null else "Gagal membaca halaman portal. Pastikan halaman selesai dimuat lalu coba lagi."
                )
            }
            return
        }

        if (parsed.sessionExpired) {
            onWebSessionExpiredDetected(portal)
            return
        }

        val hasAnyData = parsed.profile != null || parsed.courses.isNotEmpty() || parsed.tasks.isNotEmpty()
        if (!hasAnyData) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = if (autoTriggered) null else "Jadwal atau tugas belum ditemukan di halaman ini. Pastikan kamu sudah login penuh."
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                step = CampusSyncStep.REVIEW,
                bundle = parsed,
                applyProfile = parsed.profile != null,
                isLoading = false,
                sessionExpiredNotice = null,
                errorMessage = null
            )
        }
    }

    fun syncWithEldiruToken() {
        val state = _uiState.value
        if (state.isLoading) return
        val token = state.tokenInput.trim()
        if (token.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Masukkan token Moodle eLDirU terlebih dahulu.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            moodleClient.syncWithToken(token)
                .onSuccess { bundle ->
                    settingsRepository.saveEldiruToken(token)
                    _uiState.update { cur ->
                        if (cur.step != CampusSyncStep.TOKEN_OR_ICAL) cur.copy(isLoading = false)
                        else cur.copy(
                            step = CampusSyncStep.REVIEW,
                            bundle = bundle,
                            applyProfile = bundle.profile != null,
                            isLoading = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Gagal menarik data dari eLDirU.")
                    }
                }
        }
    }

    fun syncWithEldiruIcal() {
        val state = _uiState.value
        if (state.isLoading) return
        val url = state.icalUrlInput.trim()
        if (url.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Tempel URL kalender iCal dari eLDirU.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            moodleClient.syncWithIcalUrl(url)
                .onSuccess { bundle ->
                    settingsRepository.saveEldiruIcalUrl(url)
                    _uiState.update { cur ->
                        if (cur.step != CampusSyncStep.TOKEN_OR_ICAL) cur.copy(isLoading = false)
                        else cur.copy(
                            step = CampusSyncStep.REVIEW,
                            bundle = bundle,
                            applyProfile = false,
                            isLoading = false
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = err.message ?: "Gagal membaca feed iCal eLDirU.")
                    }
                }
        }
    }

    fun toggleCourse(id: String) {
        _uiState.update { cur ->
            val b = cur.bundle ?: return@update cur
            cur.copy(
                bundle = b.copy(
                    courses = b.courses.map { if (it.id == id) it.copy(selected = !it.selected) else it }
                )
            )
        }
    }

    fun toggleTask(id: String) {
        _uiState.update { cur ->
            val b = cur.bundle ?: return@update cur
            cur.copy(
                bundle = b.copy(
                    tasks = b.tasks.map { if (it.id == id) it.copy(selected = !it.selected) else it }
                )
            )
        }
    }

    fun setApplyProfile(apply: Boolean) {
        _uiState.update { it.copy(applyProfile = apply) }
    }

    fun commitSelectedSync(onComplete: (Int) -> Unit) {
        val snapshot = _uiState.value
        if (snapshot.isSaving) return
        val bundle = snapshot.bundle ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            try {
                val kuliahSpaceId = ensureKuliahSpaceId()
                val existingCourses = scheduleRepository.getAllCoursesWithSessions().first()
                val existingByName = existingCourses.associateBy {
                    it.course.name.trim().lowercase()
                }.toMutableMap()
                val courseIdByName = existingByName.mapValues { it.value.course.id }.toMutableMap()

                val palette = listOf("pastelSky", "pastelButter", "pastelMint", "pastelLilac")
                var savedCount = 0

                val groupedCourses = bundle.courses
                    .filter { it.selected }
                    .groupBy { it.name.trim().lowercase() }

                groupedCourses.values.forEachIndexed { idx, candidates ->
                    val primary = candidates.first()
                    val normalizedName = primary.name.trim().lowercase()
                    val incomingSessions = candidates.mapNotNull { candidate ->
                        val start = candidate.startTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
                        val end = candidate.endTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
                        val day = candidate.dayOfWeek
                        if (day != null && start != null && end != null && end.isAfter(start)) {
                            ClassSessionEntity(
                                courseId = 0L,
                                dayOfWeek = day,
                                startTime = start,
                                endTime = end,
                                room = candidate.room
                            )
                        } else {
                            null
                        }
                    }.distinctBy { Triple(it.dayOfWeek, it.startTime, it.endTime) }

                    val existing = existingByName[normalizedName]
                    if (existing == null) {
                        val newId = scheduleRepository.insertCourse(
                            CourseEntity(
                                spaceId = kuliahSpaceId,
                                name = primary.name.trim(),
                                code = primary.code,
                                lecturer = primary.lecturer,
                                room = primary.room,
                                sks = primary.sks,
                                colorKey = palette[idx % palette.size],
                                iconKey = "school"
                            ),
                            incomingSessions
                        )
                        courseIdByName[normalizedName] = newId
                        savedCount++
                    } else if (incomingSessions.isNotEmpty()) {
                        val currentKeys = existing.sessions.map {
                            Triple(it.dayOfWeek, it.startTime, it.endTime)
                        }.toSet()
                        val newSessions = incomingSessions.filter {
                            Triple(it.dayOfWeek, it.startTime, it.endTime) !in currentKeys
                        }
                        if (newSessions.isNotEmpty()) {
                            val merged = existing.sessions + newSessions.map { it.copy(courseId = existing.course.id) }
                            scheduleRepository.updateCourse(existing.course, merged)
                            savedCount++
                        }
                    }
                }

                val existingTasks = taskRepository.getAllTasksWithSubTasks().first()
                val zone = ZoneId.systemDefault()
                val existingKeys = existingTasks.map {
                    val datePart = it.task.deadline?.atZone(zone)?.toLocalDate()?.toString() ?: "none"
                    "${it.task.title.trim().lowercase()}|$datePart"
                }.toMutableSet()

                bundle.tasks.filter { it.selected }.forEach { candidate ->
                    val deadlineInstant = candidate.deadlineEpochMs?.let { Instant.ofEpochMilli(it) }
                    val datePart = deadlineInstant?.atZone(zone)?.toLocalDate()?.toString() ?: "none"
                    val key = "${candidate.title.trim().lowercase()}|$datePart"
                    if (existingKeys.add(key)) {
                        val linkedCourseId = candidate.courseName?.trim()?.lowercase()?.let { courseIdByName[it] }
                        val notes = listOfNotNull(
                            candidate.courseName?.takeIf { it.isNotBlank() }?.let { "Matkul: $it" },
                            candidate.notes?.takeIf { it.isNotBlank() }
                        ).joinToString("\n").ifBlank { null }

                        taskRepository.insertTask(
                            TaskEntity(
                                spaceId = kuliahSpaceId,
                                courseId = linkedCourseId,
                                title = candidate.title.trim(),
                                notes = notes,
                                deadline = deadlineInstant,
                                hasTime = deadlineInstant != null,
                                priority = candidate.priority,
                                status = TaskStatus.TODO,
                                source = TaskSource.CAMPUS_SYNC
                            )
                        )
                        savedCount++
                    }
                }

                if (snapshot.applyProfile && bundle.profile != null) {
                    val current = settingsRepository.getUserSettings().first()
                    settingsRepository.updateProfile(
                        name = bundle.profile.name?.ifBlank { null } ?: current.studentName,
                        nim = bundle.profile.nim?.ifBlank { null } ?: current.nim,
                        major = bundle.profile.major?.ifBlank { null } ?: current.major,
                        university = bundle.profile.university.ifBlank { current.university },
                        semester = bundle.profile.semester?.ifBlank { null } ?: current.semesterName,
                        cardColorKey = current.cardColorKey
                    )
                }

                settingsRepository.saveCampusConnection(
                    portalName = bundle.portal.displayName,
                    lastSyncEpochMs = System.currentTimeMillis()
                )
                reminderScheduler.scheduleAll()
                onComplete(savedCount)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = e.message ?: "Gagal menyimpan data ke database.")
                }
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    private suspend fun ensureKuliahSpaceId(): Long {
        val spaces = spaceRepository.getAllActiveSpaces().first()
        val existing = spaces.firstOrNull { it.type == SpaceType.KULIAH }
        if (existing != null) return existing.id
        return spaceRepository.insertSpace(
            SpaceEntity(
                type = SpaceType.KULIAH,
                name = "Kuliah",
                colorKey = "pastelSky",
                iconKey = "school"
            )
        )
    }
}
