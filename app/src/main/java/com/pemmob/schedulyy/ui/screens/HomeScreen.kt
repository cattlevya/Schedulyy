package com.pemmob.schedulyy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pemmob.schedulyy.R
import com.pemmob.schedulyy.domain.model.DeadlineGroup
import com.pemmob.schedulyy.domain.model.TaskUiModel
import com.pemmob.schedulyy.domain.repository.UserSettings
import com.pemmob.schedulyy.ui.components.CalendarBuddyMood
import com.pemmob.schedulyy.ui.components.IdCard
import com.pemmob.schedulyy.ui.components.NextClassCard
import com.pemmob.schedulyy.ui.components.SchedulyyTopHeader
import com.pemmob.schedulyy.ui.components.TodoTaskCard
import com.pemmob.schedulyy.ui.schedule.ScheduleUiState
import com.pemmob.schedulyy.ui.schedule.ScheduleViewModel
import com.pemmob.schedulyy.ui.settings.SettingsViewModel
import com.pemmob.schedulyy.ui.tasks.TaskViewModel
import com.pemmob.schedulyy.ui.tasks.TasksUiState
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onNavigateToSettings: () -> Unit = {},
    onNavigateToScan: () -> Unit = {},
    onNavigateToCampusSync: () -> Unit = {},
    onNavigateToTasks: () -> Unit = {},
    scheduleViewModel: ScheduleViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel(),
    taskViewModel: TaskViewModel = hiltViewModel()
) {
    val scheduleState by scheduleViewModel.uiState.collectAsState()
    val settingsState by settingsViewModel.uiState.collectAsState()
    val tasksState by taskViewModel.uiState.collectAsState()

    HomeScreenContent(
        modifier = modifier,
        onNavigateToSettings = onNavigateToSettings,
        onNavigateToScan = onNavigateToScan,
        onNavigateToCampusSync = onNavigateToCampusSync,
        onNavigateToTasks = onNavigateToTasks,
        onToggleTaskDone = { taskViewModel.toggleDone(it) },
        scheduleState = scheduleState,
        userSettings = settingsState.userSettings,
        tasksState = tasksState
    )
}

@Composable
fun HomeScreenContent(
    modifier: Modifier = Modifier,
    onNavigateToSettings: () -> Unit = {},
    onNavigateToScan: () -> Unit = {},
    onNavigateToCampusSync: () -> Unit = {},
    onNavigateToTasks: () -> Unit = {},
    onToggleTaskDone: (TaskUiModel) -> Unit = {},
    scheduleState: ScheduleUiState = ScheduleUiState(),
    userSettings: UserSettings = UserSettings(),
    tasksState: TasksUiState = TasksUiState()
) {
    val ext = SchedulyyTheme.extendedColors
    val today = remember { LocalDate.now() }
    var selectedDate by remember { mutableStateOf(today) }

    val todayFormatted = remember(today) {
        today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("id")))
    }

    val weekDays = remember(today) {
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        (0L..6L).map { monday.plusDays(it) }
    }

    val allTasks = remember(tasksState.groupedTasks) {
        tasksState.groupedTasks.values.flatten()
    }
    val completionPct = remember(allTasks) {
        if (allTasks.isEmpty()) 0 else (allTasks.count { it.isDone } * 100) / allTasks.size
    }

    val homeTasks = remember(tasksState.groupedTasks) {
        val orderedGroups = listOf(
            DeadlineGroup.OVERDUE,
            DeadlineGroup.TODAY,
            DeadlineGroup.THIS_WEEK,
            DeadlineGroup.LATER,
            DeadlineGroup.NO_DEADLINE
        )
        orderedGroups.flatMap { tasksState.groupedTasks[it].orEmpty() }.take(5)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 136.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SchedulyyTopHeader()
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = todayFormatted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.textSecondary
                    )
                    val firstName = userSettings.studentName
                        .split(" ")
                        .firstOrNull()
                        ?.ifBlank { "Mahasiswa" } ?: "Mahasiswa"
                    Text(
                        text = "Halo, $firstName",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ext.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(ext.skyWash)
                            .border(2.5.dp, ext.skyPowder, CircleShape)
                            .clickable(onClick = onNavigateToTasks),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$completionPct%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ext.ink
                        )
                    }

                    IconButton(
                        onClick = onNavigateToSettings,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.dp, ext.borderWarm, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.settings_title),
                            tint = ext.ink,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        item {
            val dayLabels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                weekDays.forEachIndexed { idx, date ->
                    val isSelected = date == selectedDate
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) ext.paperMuted else Color.Transparent)
                            .border(
                                width = if (isSelected) 1.dp else 0.dp,
                                color = if (isSelected) ext.borderWarm else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { selectedDate = date }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = date.dayOfMonth.toString(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ext.ink
                        )
                        Text(
                            text = dayLabels[idx],
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) ext.slateBlueDeep else ext.textSecondary
                        )
                    }
                }
            }
        }

        item {
            val cardBgColor = when (userSettings.cardColorKey) {
                "pastelPink" -> ext.pastelPink
                "pastelMint" -> ext.pastelMint
                "pastelSky" -> ext.skyWash
                else -> Color.White
            }

            IdCard(
                name = userSettings.studentName,
                semester = scheduleState.activeSemester?.name ?: userSettings.semesterName,
                major = userSettings.major,
                nim = userSettings.nim,
                university = userSettings.university,
                cardColor = cardBgColor,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        item {
            val selectedDaySessions = remember(scheduleState.weekSessions, selectedDate) {
                scheduleState.weekSessions[selectedDate.dayOfWeek.value]
                    .orEmpty()
                    .sortedBy { it.startTime }
            }
            var sessionCursor by remember(selectedDate, selectedDaySessions.size) {
                val initialIndex = if (selectedDate == today) {
                    val now = LocalTime.now()
                    selectedDaySessions.indexOfFirst { it.endTime.isAfter(now) }.coerceAtLeast(0)
                } else {
                    0
                }
                androidx.compose.runtime.mutableIntStateOf(initialIndex)
            }
            val safeIdx = sessionCursor.coerceIn(0, (selectedDaySessions.size - 1).coerceAtLeast(0))
            val displayedSession = selectedDaySessions.getOrNull(safeIdx)
            val timeFmt = DateTimeFormatter.ofPattern("HH:mm")
            val dayLabel = selectedDate.format(DateTimeFormatter.ofPattern("EEEE", Locale("id")))

            if (displayedSession != null) {
                val now = LocalTime.now()
                val totalSeconds = (displayedSession.endTime.toSecondOfDay() - displayedSession.startTime.toSecondOfDay()).toFloat()
                val elapsedSeconds = (now.toSecondOfDay() - displayedSession.startTime.toSecondOfDay()).toFloat()
                val progress = if (selectedDate == today && totalSeconds > 0f) {
                    (elapsedSeconds / totalSeconds).coerceIn(0.08f, 1f)
                } else {
                    0.35f
                }

                val countdownText = if (selectedDate == today) {
                    val minsUntilStart = ((displayedSession.startTime.toSecondOfDay() - now.toSecondOfDay()) / 60)
                    when {
                        minsUntilStart > 60 -> "Mulai ${minsUntilStart / 60} jam ${minsUntilStart % 60} menit lagi"
                        minsUntilStart > 0 -> "Mulai $minsUntilStart menit lagi"
                        displayedSession.endTime.isAfter(now) -> "Sedang berlangsung"
                        else -> "Sudah selesai"
                    }
                } else {
                    "$dayLabel · ${safeIdx + 1}/${selectedDaySessions.size}"
                }

                val metaParts = listOfNotNull(
                    "${displayedSession.startTime.format(timeFmt)} - ${displayedSession.endTime.format(timeFmt)}",
                    displayedSession.room?.takeIf { it.isNotBlank() },
                    displayedSession.sks?.let { "$it SKS" }
                ).joinToString(" · ")

                NextClassCard(
                    courseName = displayedSession.courseName,
                    roomAndTime = metaParts,
                    startTime = displayedSession.startTime.format(timeFmt),
                    endTime = displayedSession.endTime.format(timeFmt),
                    progress = progress,
                    mood = CalendarBuddyMood.SEMANGAT,
                    badgeLabel = if (selectedDate == today) "Kelas berikutnya" else "Jadwal $dayLabel",
                    countdownText = countdownText,
                    hasMultiple = selectedDaySessions.size > 1,
                    onPreviousClick = {
                        sessionCursor = if (safeIdx > 0) safeIdx - 1 else selectedDaySessions.lastIndex
                    },
                    onNextClick = {
                        sessionCursor = (safeIdx + 1) % selectedDaySessions.size
                    },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            } else if (scheduleState.coursesWithSessions.isNotEmpty()) {
                NextClassCard(
                    courseName = stringResource(R.string.home_no_class_title),
                    roomAndTime = stringResource(R.string.home_no_class_sub),
                    startTime = "--:--",
                    endTime = "--:--",
                    progress = 1f,
                    mood = CalendarBuddyMood.SANTAI,
                    badgeLabel = if (selectedDate == today) "Hari ini" else dayLabel,
                    countdownText = "Hari ini beres",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            } else {
                NextClassCard(
                    courseName = "Belum ada jadwal kelas",
                    roomAndTime = "Tarik dari eLDirU / Teraversa atau pindai KRS",
                    startTime = "00:00",
                    endTime = "00:00",
                    progress = 0.25f,
                    mood = CalendarBuddyMood.SIAP,
                    badgeLabel = "Siap diisi",
                    countdownText = "Kosong",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val eldiruSub = when {
                    userSettings.eldiruSessionExpired -> "Sesi habis · Login ulang"
                    userSettings.eldiruConnected -> "Tersinkron · Tarik tugas"
                    else -> null
                }
                HomeShortcutPill(
                    icon = Icons.Outlined.CloudSync,
                    label = "Sync eLDirU",
                    subtitle = eldiruSub,
                    iconBg = if (userSettings.eldiruSessionExpired) ext.alertRoseBg else ext.skyWash,
                    onClick = onNavigateToCampusSync,
                    modifier = Modifier.weight(1f)
                )
                HomeShortcutPill(
                    icon = Icons.Outlined.CameraAlt,
                    label = "Pindai Jadwal",
                    subtitle = null,
                    iconBg = ext.pastelButter,
                    onClick = onNavigateToScan,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tugas Aktif",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ext.ink
                )
                Text(
                    text = "Lihat semua",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ext.slateBlueDeep,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onNavigateToTasks)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }

        if (homeTasks.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(1.dp, ext.borderWarm, RoundedCornerShape(16.dp))
                        .clickable(onClick = onNavigateToTasks)
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Belum ada tugas aktif",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ext.ink
                    )
                    Text(
                        text = "Tarik tugas dari eLDirU atau ketuk + di bawah untuk menambah.",
                        fontSize = 12.sp,
                        color = ext.textSecondary
                    )
                }
            }
        } else {
            val dateFmt = DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale("id"))
            items(homeTasks, key = { "home_task_${it.id}" }) { task ->
                val spaceName = tasksState.spaces.find { it.id == task.spaceId }?.name ?: "Tugas"
                val deadlineText = task.deadline?.let {
                    it.atZone(ZoneId.systemDefault()).format(dateFmt)
                }
                val subtitle = listOfNotNull(spaceName, deadlineText).joinToString(" · ")
                val isUrgent = task.deadlineGroup == DeadlineGroup.OVERDUE ||
                    task.priority == com.pemmob.schedulyy.domain.model.TaskPriority.HIGH
                val badgeText = when {
                    task.deadlineGroup == DeadlineGroup.OVERDUE -> "Terlambat"
                    task.priority == com.pemmob.schedulyy.domain.model.TaskPriority.HIGH -> "Tinggi"
                    else -> spaceName.trim().take(2).uppercase().ifEmpty { "TG" }
                }
                val badgeBg = when {
                    isUrgent -> ext.alertRoseBg
                    task.deadlineGroup == DeadlineGroup.TODAY -> ext.pastelButter
                    else -> ext.skyWash
                }
                val badgeFg = if (isUrgent) ext.danger else ext.ink

                TodoTaskCard(
                    title = task.title,
                    subtitle = subtitle,
                    badgeColor = badgeBg,
                    badgeTextColor = badgeFg,
                    badgeText = badgeText,
                    done = task.isDone,
                    onToggleDone = { onToggleTaskDone(task) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeShortcutPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    subtitle: String? = null,
    iconBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SchedulyyTheme.extendedColors
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(1.dp, ext.borderWarm, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ext.ink,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = ext.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
