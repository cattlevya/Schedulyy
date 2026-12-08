package com.pemmob.schedulyy.ui.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pemmob.schedulyy.R
import com.pemmob.schedulyy.domain.model.DeadlineGroup
import com.pemmob.schedulyy.domain.model.TaskUiModel
import com.pemmob.schedulyy.ui.components.CalendarBuddyMascot
import com.pemmob.schedulyy.ui.components.CalendarBuddyMood
import com.pemmob.schedulyy.ui.components.NeoButton
import com.pemmob.schedulyy.ui.components.SchedulyyTopHeader
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme

private val ACTIVE_GROUP_ORDER = listOf(
    DeadlineGroup.OVERDUE,
    DeadlineGroup.TODAY,
    DeadlineGroup.THIS_WEEK,
    DeadlineGroup.LATER,
    DeadlineGroup.NO_DEADLINE
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    modifier: Modifier = Modifier,
    quickAddNonce: Int = 0,
    onNavigateToCampusSync: () -> Unit = {},
    viewModel: TaskViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val ext = SchedulyyTheme.extendedColors
    val snackbarHostState = remember { SnackbarHostState() }
    val sheetBsState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val spaceSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val undoLabel = stringResource(R.string.action_undo)
    val doneMessage = stringResource(R.string.task_marked_done)

    LaunchedEffect(quickAddNonce) {
        if (quickAddNonce > 0) {
            viewModel.openAddSheet()
        }
    }

    LaunchedEffect(uiState.undoTask) {
        if (uiState.undoTask != null) {
            val result = snackbarHostState.showSnackbar(
                message = doneMessage,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoComplete()
            } else {
                viewModel.dismissUndo()
            }
        }
    }

    val allTasks = remember(uiState.groupedTasks) {
        uiState.groupedTasks.values.flatten()
    }
    val doneTodayTasks = remember(allTasks) {
        allTasks.filter { it.isDone }
    }
    val activeByGroup = remember(uiState.groupedTasks) {
        uiState.groupedTasks.mapValues { (_, list) -> list.filter { !it.isDone } }
            .filterValues { it.isNotEmpty() }
    }
    val hasOverdue = (activeByGroup[DeadlineGroup.OVERDUE]?.isNotEmpty() == true)
    val completionPct = remember(allTasks) {
        if (allTasks.isEmpty()) 0 else (doneTodayTasks.size * 100) / allTasks.size
    }

    val headerMascotMood = when {
        hasOverdue -> CalendarBuddyMood.TELAT
        allTasks.isNotEmpty() && doneTodayTasks.size == allTasks.size -> CalendarBuddyMood.BANGGA
        else -> CalendarBuddyMood.SIAP
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 136.dp)
        ) {
            item {
                SchedulyyTopHeader()
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.nav_tasks),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ext.ink
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalendarBuddyMascot(
                            mood = headerMascotMood,
                            size = 40.dp
                        )

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ext.skyWash)
                                .border(2.5.dp, ext.skyPowder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$completionPct%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ext.ink
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ext.paperMuted)
                                .border(1.dp, ext.borderWarm, CircleShape)
                                .clickable { onNavigateToCampusSync() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudSync,
                                contentDescription = "Sync eLDirU",
                                tint = ext.ink,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ext.slateBlueDeep)
                                .clickable { viewModel.openAddSheet() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = stringResource(R.string.cd_fab_add),
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = uiState.query,
                    onValueChange = { viewModel.setQuery(it) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, null, tint = ext.textSecondary, modifier = Modifier.size(20.dp))
                    },
                    placeholder = {
                        Text(
                            stringResource(R.string.tasks_search_placeholder),
                            color = ext.textSecondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ext.slateBlueDeep,
                        unfocusedBorderColor = ext.borderWarm,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedTextColor = ext.ink,
                        unfocusedTextColor = ext.ink
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (uiState.spaces.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpaceFilterChips(
                            spaces = uiState.spaces,
                            selectedSpaceId = uiState.filterSpaceId,
                            onSelect = { viewModel.setFilterSpace(it) },
                            onAddSpace = { viewModel.openSpaceSheet() }
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            if (!uiState.isLoading && activeByGroup.isEmpty() && doneTodayTasks.isEmpty()) {
                item {
                    TasksEmptyState(onAddTask = { viewModel.openAddSheet() })
                }
            }

            ACTIVE_GROUP_ORDER.forEach { group ->
                val tasks = activeByGroup[group] ?: return@forEach
                if (tasks.isEmpty()) return@forEach

                item(key = "header_${group.name}") {
                    DeadlineGroupHeader(
                        group = group,
                        count = tasks.size,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                items(items = tasks, key = { "task_${it.id}" }) { task ->
                    val spaceName = uiState.spaces.find { s -> s.id == task.spaceId }?.name
                    TaskRowCard(
                        task = task,
                        spaceName = spaceName,
                        onToggleDone = { viewModel.toggleDone(task) },
                        onClick = { viewModel.openEditSheet(task) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                }

                item(key = "spacer_${group.name}") {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            if (doneTodayTasks.isNotEmpty()) {
                item(key = "completed_drawer") {
                    Spacer(modifier = Modifier.height(10.dp))
                    CompletedTodayCard(
                        tasks = doneTodayTasks,
                        spaces = uiState.spaces,
                        onToggleDone = { viewModel.toggleDone(it) },
                        onClickTask = { viewModel.openEditSheet(it) },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 96.dp)
        )
    }

    AddEditTaskSheet(viewModel = viewModel, sheetState = sheetBsState)
    AddSpaceSheet(viewModel = viewModel, sheetState = spaceSheetState)
}

@Composable
private fun CompletedTodayCard(
    tasks: List<TaskUiModel>,
    spaces: List<com.pemmob.schedulyy.data.local.entity.SpaceEntity>,
    onToggleDone: (TaskUiModel) -> Unit,
    onClickTask: (TaskUiModel) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SchedulyyTheme.extendedColors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(ext.skyPowder)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(width = 44.dp, height = 4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(ext.slateBlueDeep)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Selesai Hari Ini (${tasks.size})",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ext.ink
            )
            CalendarBuddyMascot(
                mood = CalendarBuddyMood.BANGGA,
                size = 38.dp,
                capColor = ext.slateBlue
            )
        }

        tasks.forEach { task ->
            val spaceName = spaces.find { it.id == task.spaceId }?.name
            TaskRowCard(
                task = task,
                spaceName = spaceName,
                onToggleDone = { onToggleDone(task) },
                onClick = { onClickTask(task) }
            )
        }
    }
}

@Composable
private fun TasksEmptyState(onAddTask: () -> Unit) {
    val ext = SchedulyyTheme.extendedColors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CalendarBuddyMascot(
            mood = CalendarBuddyMood.PENASARAN,
            size = 86.dp,
            capColor = ext.skyPowder,
            showBlush = true
        )
        Text(
            text = stringResource(R.string.tasks_empty_title),
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ext.ink,
            textAlign = TextAlign.Center
        )
        Text(
            text = stringResource(R.string.tasks_empty_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = ext.textSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        NeoButton(
            text = stringResource(R.string.tasks_add_first),
            onClick = onAddTask,
            backgroundColor = ext.slateBlueDeep
        )
    }
}
