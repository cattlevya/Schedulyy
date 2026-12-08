package com.pemmob.schedulyy.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.ui.graphics.vector.ImageVector
import com.pemmob.schedulyy.R

sealed class Screen(
    val route: String,
    @param:StringRes val titleRes: Int,
    @param:StringRes val contentDescriptionRes: Int,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    data object Today : Screen(
        route = "today",
        titleRes = R.string.nav_today,
        contentDescriptionRes = R.string.cd_nav_today,
        icon = Icons.Outlined.Home,
        selectedIcon = Icons.Filled.Home
    )

    data object Schedule : Screen(
        route = "schedule",
        titleRes = R.string.nav_schedule,
        contentDescriptionRes = R.string.cd_nav_schedule,
        icon = Icons.Outlined.CalendarToday,
        selectedIcon = Icons.Filled.CalendarToday
    )

    data object Tasks : Screen(
        route = "tasks",
        titleRes = R.string.nav_tasks,
        contentDescriptionRes = R.string.cd_nav_tasks,
        icon = Icons.Outlined.CheckCircle,
        selectedIcon = Icons.Filled.CheckCircle
    )

    data object Spaces : Screen(
        route = "spaces",
        titleRes = R.string.nav_folder,
        contentDescriptionRes = R.string.cd_nav_folder,
        icon = Icons.Outlined.Folder,
        selectedIcon = Icons.Filled.Folder
    )

    data object Settings : Screen(
        route = "settings",
        titleRes = R.string.settings_title,
        contentDescriptionRes = R.string.settings_title,
        icon = Icons.Outlined.Folder,
        selectedIcon = Icons.Outlined.Folder
    )

    data object Scan : Screen(
        route = "scan",
        titleRes = R.string.scan_title,
        contentDescriptionRes = R.string.scan_title,
        icon = Icons.Outlined.Folder,
        selectedIcon = Icons.Outlined.Folder
    )

    data object CampusSync : Screen(
        route = "campus_sync?mode={mode}",
        titleRes = R.string.campus_sync_title,
        contentDescriptionRes = R.string.campus_sync_title,
        icon = Icons.Outlined.Sync,
        selectedIcon = Icons.Outlined.Sync
    ) {
        fun createRoute(mode: String = "picker"): String = "campus_sync?mode=$mode"
    }

    companion object {
        val bottomNavItems: List<Screen>
            get() = listOf(Today, Schedule, Tasks, Spaces)
    }
}
