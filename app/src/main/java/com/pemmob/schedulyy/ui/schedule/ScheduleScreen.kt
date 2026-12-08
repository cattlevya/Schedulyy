package com.pemmob.schedulyy.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pemmob.schedulyy.R
import com.pemmob.schedulyy.domain.model.ScheduleViewMode
import com.pemmob.schedulyy.ui.components.CalendarBuddyMascot
import com.pemmob.schedulyy.ui.components.CalendarBuddyMood
import com.pemmob.schedulyy.ui.components.SchedulyyTopHeader
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    modifier: Modifier = Modifier,
    quickAddNonce: Int = 0,
    onNavigateToScan: () -> Unit = {},
    viewModel: ScheduleViewModel = hiltViewModel() // Di-inject secara otomatis oleh Dagger-Hilt
) {
    val uiState by viewModel.uiState.collectAsState()
    val courseSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semesterSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(quickAddNonce) {
        if (quickAddNonce > 0) {
            viewModel.openAddCourse()
        }
    }

    // Memanggil Stateless Composable Content (State Hoisting Pattern)
    ScheduleScreenContent(
        uiState = uiState,
        onSetViewMode = { viewModel.setViewMode(it) },
        onSetSelectedDate = { viewModel.setSelectedDate(it) },
        onOpenAddCourse = { viewModel.openAddCourse() },
        onOpenSemesterSheet = { viewModel.openSemesterSheet() },
        onOpenEditCourse = { viewModel.openEditCourse(it) },
        onNavigateToScan = onNavigateToScan,
        modifier = modifier
    )
    AddCourseSheet(
        viewModel = viewModel,
        sheetState = courseSheetState
    )
    SemesterSheet(
        viewModel = viewModel,
        sheetState = semesterSheetState
    )
}

@Composable
fun ScheduleScreenContent(
    uiState: ScheduleUiState,
    onSetViewMode: (ScheduleViewMode) -> Unit,
    onSetSelectedDate: (java.time.LocalDate) -> Unit,
    onOpenAddCourse: () -> Unit,
    onOpenSemesterSheet: () -> Unit,
    onOpenEditCourse: (Long) -> Unit,
    onNavigateToScan: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ext = SchedulyyTheme.extendedColors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        SchedulyyTopHeader()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp)
        ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.schedule_title),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ext.ink
                        )

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(ext.pastelButter)
                                .border(1.dp, ext.borderWarm, RoundedCornerShape(8.dp))
                                .clickable { onOpenSemesterSheet() }
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DateRange,
                                contentDescription = null,
                                tint = ext.ink,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = uiState.activeSemester?.name
                                    ?: stringResource(R.string.schedule_no_semester),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ext.ink
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalendarBuddyMascot(
                            mood = if (uiState.viewMode == ScheduleViewMode.DAY) CalendarBuddyMood.FOKUS else CalendarBuddyMood.SIAP,
                            size = 38.dp
                        )

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ext.pastelButter)
                                .border(1.dp, ext.borderWarm, CircleShape)
                                .clickable { onNavigateToScan() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CameraAlt,
                                contentDescription = stringResource(R.string.scan_fab_tooltip),
                                tint = ext.ink,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ext.slateBlueDeep)
                                .clickable { onOpenAddCourse() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = stringResource(R.string.sheet_add_course_title),
                                tint = androidx.compose.ui.graphics.Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                ScheduleSegmentedControl(
                    selectedMode = uiState.viewMode,
                    onSelectMode = onSetViewMode
                )

                Spacer(modifier = Modifier.height(12.dp))

                when (uiState.viewMode) {
                    ScheduleViewMode.DAY -> {
                        DateStrip(
                            selectedDate = uiState.selectedDate,
                            onSelectDate = onSetSelectedDate,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        DayTimelineView(
                            sessions = uiState.daySessions,
                            selectedDate = uiState.selectedDate,
                            onSessionClick = { onOpenEditCourse(it.courseId) },
                            onAddClick = onOpenAddCourse,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    ScheduleViewMode.WEEK -> {
                        WeekGridView(
                            weekSessions = uiState.weekSessions,
                            onSessionClick = { onOpenEditCourse(it.courseId) },
                            onAddClick = onOpenAddCourse,
                            onDayHeaderClick = { targetDow ->
                                val currentMonday = uiState.selectedDate.with(
                                    TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
                                )
                                val targetDate = currentMonday.plusDays((targetDow - 1).toLong())
                                onSetSelectedDate(targetDate)
                                onSetViewMode(ScheduleViewMode.DAY)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
        }
    }
}

/**
 * [Preview Composable]
 * Untuk melihat tampilan UI ScheduleScreenContent di Android Studio Design Preview.
 */
@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun ScheduleScreenPreview() {
    SchedulyyTheme {
        ScheduleScreenContent(
            uiState = ScheduleUiState(),
            onSetViewMode = {},
            onSetSelectedDate = {},
            onOpenAddCourse = {},
            onOpenSemesterSheet = {},
            onOpenEditCourse = {}
        )
    }
}
