package com.pemmob.schedulyy.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pemmob.schedulyy.ui.campus.CampusSyncScreen
import com.pemmob.schedulyy.ui.components.FloatingBottomDock
import com.pemmob.schedulyy.ui.onboarding.OnboardingScreen
import com.pemmob.schedulyy.ui.scan.ScanScreen
import com.pemmob.schedulyy.ui.scan.components.QuickActionSheet
import com.pemmob.schedulyy.ui.schedule.ScheduleScreen
import com.pemmob.schedulyy.ui.screens.HomeScreen
import com.pemmob.schedulyy.ui.settings.SettingsScreen
import com.pemmob.schedulyy.ui.settings.SettingsViewModel
import com.pemmob.schedulyy.ui.spaces.SpaceDetailScreen
import com.pemmob.schedulyy.ui.spaces.SpacesScreen
import com.pemmob.schedulyy.ui.tasks.TasksScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    modifier: Modifier = Modifier,
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val settingsState by settingsViewModel.uiState.collectAsState()
    var pendingStartRoute by remember { mutableStateOf<String?>(null) }

    if (!settingsState.userSettings.hasCompletedOnboarding) {
        OnboardingScreen(
            userSettings = settingsState.userSettings,
            onFinishManual = { name, nim, major, university, semester, colorKey ->
                settingsViewModel.updateProfile(name, nim, major, university, semester, colorKey)
                settingsViewModel.setOnboardingCompleted(true)
            },
            onFinishWithCampusSync = {
                settingsViewModel.setOnboardingCompleted(true)
            },
            onFinishAndOpenScan = {
                pendingStartRoute = Screen.Scan.route
                settingsViewModel.setOnboardingCompleted(true)
            }
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Today.route
    val showDock = currentRoute in Screen.bottomNavItems.map { it.route }

    var showQuickActionSheet by remember { mutableStateOf(false) }
    var tasksQuickAddNonce by remember { mutableIntStateOf(0) }
    var scheduleQuickAddNonce by remember { mutableIntStateOf(0) }
    var spacesQuickAddNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(pendingStartRoute) {
        val target = pendingStartRoute
        if (target != null) {
            pendingStartRoute = null
            navController.navigate(target)
        }
    }

    val navigateToTab: (Screen) -> Unit = { screen ->
        navController.navigate(screen.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (showQuickActionSheet) {
        QuickActionSheet(
            onDismiss = { showQuickActionSheet = false },
            onCampusSyncClick = { navController.navigate(Screen.CampusSync.createRoute("eldiru_quick")) },
            onScanClick = { navController.navigate(Screen.Scan.route) },
            onAddTaskClick = {
                tasksQuickAddNonce++
                navigateToTab(Screen.Tasks)
            },
            onAddCourseClick = {
                scheduleQuickAddNonce++
                navigateToTab(Screen.Schedule)
            },
            onAddEventClick = {
                spacesQuickAddNonce++
                navigateToTab(Screen.Spaces)
            }
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Today.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
            ) {
                composable(Screen.Today.route) {
                    HomeScreen(
                        onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                        onNavigateToScan = { navController.navigate(Screen.Scan.route) },
                        onNavigateToCampusSync = { navController.navigate(Screen.CampusSync.createRoute("eldiru_quick")) },
                        onNavigateToTasks = { navigateToTab(Screen.Tasks) }
                    )
                }
                composable(Screen.Schedule.route) {
                    ScheduleScreen(
                        quickAddNonce = scheduleQuickAddNonce,
                        onNavigateToScan = { navController.navigate(Screen.Scan.route) }
                    )
                }
                composable(Screen.Scan.route) {
                    ScanScreen(
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
                    )
                }
                composable(
                    route = Screen.CampusSync.route,
                    arguments = listOf(navArgument("mode") { defaultValue = "picker" })
                ) { backStackEntry ->
                    val mode = backStackEntry.arguments?.getString("mode") ?: "picker"
                    CampusSyncScreen(
                        initialMode = mode,
                        onNavigateBack = { navController.popBackStack() },
                        onSyncComplete = { navController.popBackStack() }
                    )
                }
                composable(Screen.Tasks.route) {
                    TasksScreen(
                        quickAddNonce = tasksQuickAddNonce,
                        onNavigateToCampusSync = { navController.navigate(Screen.CampusSync.createRoute("eldiru_quick")) }
                    )
                }
                composable(Screen.Spaces.route) {
                    SpacesScreen(
                        quickAddNonce = spacesQuickAddNonce,
                        onNavigateToDetail = { spaceId ->
                            navController.navigate("space_detail/$spaceId")
                        }
                    )
                }
                composable(
                    route = "space_detail/{spaceId}",
                    arguments = listOf(navArgument("spaceId") { type = NavType.LongType })
                ) {
                    SpaceDetailScreen(
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToChildSpace = { childId ->
                            navController.navigate("space_detail/$childId")
                        }
                    )
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToCampusSync = { navController.navigate(Screen.CampusSync.createRoute("picker")) }
                    )
                }
            }
        }

        if (showDock) {
            FloatingBottomDock(
                currentRoute = currentRoute,
                onSelectTab = navigateToTab,
                onCenterAddClick = { showQuickActionSheet = true },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
