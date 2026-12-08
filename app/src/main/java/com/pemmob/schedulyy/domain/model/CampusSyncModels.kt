package com.pemmob.schedulyy.domain.model

enum class CampusPortal(
    val displayName: String,
    val loginUrl: String,
    val subtitle: String
) {
    ELDIRU(
        displayName = "eLDirU UNSOED",
        loginUrl = "https://eldiru.unsoed.ac.id/my/",
        subtitle = "Tarik daftar mata kuliah dan tenggat tugas Moodle"
    ),
    SIA(
        displayName = "SIA Akademik UNSOED",
        loginUrl = "https://sia.akademik.unsoed.ac.id",
        subtitle = "Tarik jadwal kuliah KRS dan profil KTM"
    ),
    TERAVERSA(
        displayName = "Teraversa UNSOED",
        loginUrl = "https://account.unsoed.ac.id/login",
        subtitle = "Login SSO UNSOED untuk nama, NIM, prodi, dan jadwal"
    );

    companion object {
        const val ACCOUNT_LOGIN_URL = "https://account.unsoed.ac.id/login"
        const val TERAVERSA_REDIRECT_URL = "https://teraversa.unsoed.ac.id/auth/unsoed/redirect"
        const val TERAVERSA_HOME_URL = "https://teraversa.unsoed.ac.id/mobile/homemhs"
        const val ELDIRU_MY_URL = "https://eldiru.unsoed.ac.id/my/"
        const val ELDIRU_CAS_LOGIN_URL = "https://eldiru.unsoed.ac.id/login/index.php?authCAS=CAS"
    }
}

data class SyncedProfileCandidate(
    val name: String? = null,
    val nim: String? = null,
    val major: String? = null,
    val university: String = "Universitas Jenderal Soedirman",
    val semester: String? = null
)

data class SyncedCourseCandidate(
    val id: String,
    val name: String,
    val code: String? = null,
    val classGroup: String? = null,
    val dayOfWeek: Int? = null,
    val startTime: String? = null,
    val endTime: String? = null,
    val room: String? = null,
    val lecturer: String? = null,
    val sks: Int? = null,
    val selected: Boolean = true
)

data class SyncedTaskCandidate(
    val id: String,
    val title: String,
    val courseName: String? = null,
    val deadlineEpochMs: Long? = null,
    val notes: String? = null,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val selected: Boolean = true
)

data class CampusSyncBundle(
    val portal: CampusPortal,
    val sessionExpired: Boolean = false,
    val profile: SyncedProfileCandidate? = null,
    val courses: List<SyncedCourseCandidate> = emptyList(),
    val tasks: List<SyncedTaskCandidate> = emptyList()
)
