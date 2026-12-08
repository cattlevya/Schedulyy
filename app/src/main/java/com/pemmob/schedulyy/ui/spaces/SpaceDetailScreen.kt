package com.pemmob.schedulyy.ui.spaces

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pemmob.schedulyy.R
import com.pemmob.schedulyy.domain.model.ProkerStatus
import com.pemmob.schedulyy.ui.components.CalendarBuddyMascot
import com.pemmob.schedulyy.ui.components.CalendarBuddyMood
import com.pemmob.schedulyy.ui.components.FolderCard
import com.pemmob.schedulyy.ui.components.WavyDivider
import com.pemmob.schedulyy.ui.theme.PaperCream
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme
import com.pemmob.schedulyy.ui.theme.getPastelColor

@Composable
fun SpaceDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToChildSpace: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SpaceDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val ext = SchedulyyTheme.extendedColors
    val inkColor = ext.ink
    val space = uiState.space

    if (space == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(PaperCream)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, ext.borderWarm, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = inkColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (uiState.isLoading) "Memuat detail folder..." else "Folder tidak ditemukan.",
                    fontSize = 14.sp,
                    color = ext.textSecondary
                )
            }
        }
        return
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = PaperCream,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.dp, ext.borderWarm, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = inkColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = space.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = inkColor
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ext.skyWash)
                            .border(1.dp, ext.skyBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = space.type.name.lowercase().replaceFirstChar { it.uppercase() },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = inkColor
                        )
                    }
                }

                CalendarBuddyMascot(
                    mood = CalendarBuddyMood.BANGGA,
                    size = 38.dp,
                    capColor = ext.skyPowder
                )
            }

            WavyDivider(color = ext.borderWarm)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                SpaceTabBar(
                    selectedTab = uiState.selectedTab,
                    onSelectTab = { viewModel.selectTab(it) }
                )

                Spacer(modifier = Modifier.height(14.dp))

            // Tab Contents
            when (uiState.selectedTab) {
                SpaceTab.SUMMARY -> {
                    SummaryTabContent(
                        uiState = uiState,
                        onAddDivision = { viewModel.openAddDivision() },
                        onAddChildSpace = { /* bisa buka create sheet child */ },
                        onChildSpaceClick = onNavigateToChildSpace
                    )
                }
                SpaceTab.PROKER -> {
                    ProkerTabContent(
                        uiState = uiState,
                        onStatusFilter = { viewModel.filterProkerStatus(it) },
                        onCycleStatus = { viewModel.cycleProkerStatus(it) },
                        onEditProker = { viewModel.openEditProker(it) },
                        onAddProker = { viewModel.openAddProker() }
                    )
                }
                SpaceTab.TASKS -> {
                    TasksTabContent(
                        uiState = uiState,
                        onToggleTaskDone = { viewModel.toggleTaskDone(it) },
                        onAddTask = { viewModel.openAddTask() }
                    )
                }
                SpaceTab.SCHEDULE -> {
                    ScheduleTabContent(
                        uiState = uiState,
                        onAddEvent = { viewModel.openAddEvent() }
                    )
                }
            }
            }
        }

        // Mount Sheets
        AddDivisionSheet(viewModel = viewModel)
        AddProkerSheet(viewModel = viewModel)
        AddSpaceTaskSheet(viewModel = viewModel)
        AddEventSheet(viewModel = viewModel)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SummaryTabContent(
    uiState: SpaceDetailUiState,
    onAddDivision: () -> Unit,
    onAddChildSpace: () -> Unit,
    onChildSpaceClick: (Long) -> Unit
) {
    val inkColor = SchedulyyTheme.extendedColors.ink

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Section Divisi
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.division_title),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = inkColor
                    )
                    Text(
                        text = stringResource(R.string.add_division),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = SchedulyyTheme.extendedColors.tintCobalt,
                        modifier = Modifier.clickable { onAddDivision() }
                    )
                }

                if (uiState.divisions.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        uiState.divisions.forEach { div ->
                            DivisionChip(division = div)
                        }
                    }
                } else {
                    Text(
                        text = "Belum ada divisi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SchedulyyTheme.extendedColors.textSecondary
                    )
                }
            }
        }

        // Section Sub-Folder / Kepanitiaan Anak
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.subfolder_title),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = inkColor
                    )
                }

                if (uiState.childSpaces.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        uiState.childSpaces.forEach { child ->
                            FolderCard(
                                title = child.name,
                                subtitle = child.type.name,
                                folderColor = getPastelColor(child.colorKey),
                                onClick = { onChildSpaceClick(child.id) }
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Belum ada kepanitiaan atau sub-folder.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SchedulyyTheme.extendedColors.textSecondary
                    )
                }
            }
        }

        // Statistik Ringkas
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "Proker",
                    value = "${uiState.prokers.size}",
                    bgColor = SchedulyyTheme.extendedColors.pastelSky,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Tugas",
                    value = "${uiState.tasks.count { it.status != com.pemmob.schedulyy.domain.model.TaskStatus.DONE }}",
                    bgColor = SchedulyyTheme.extendedColors.pastelButter,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Kegiatan",
                    value = "${uiState.events.size}",
                    bgColor = SchedulyyTheme.extendedColors.pastelMint,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    val ext = SchedulyyTheme.extendedColors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .border(1.dp, ext.borderWarm, RoundedCornerShape(14.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ext.ink
        )
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = ext.textSecondary
        )
    }
}

@Composable
private fun ProkerTabContent(
    uiState: SpaceDetailUiState,
    onStatusFilter: (ProkerStatus?) -> Unit,
    onCycleStatus: (com.pemmob.schedulyy.data.local.entity.ProkerEntity) -> Unit,
    onEditProker: (com.pemmob.schedulyy.data.local.entity.ProkerEntity) -> Unit,
    onAddProker: () -> Unit
) {
    val inkColor = SchedulyyTheme.extendedColors.ink

    val filteredProkers = if (uiState.selectedProkerStatusFilter != null) {
        uiState.prokers.filter { it.status == uiState.selectedProkerStatusFilter }
    } else uiState.prokers

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Status Filter Bar & Add Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val isAll = uiState.selectedProkerStatusFilter == null
                    val ext = SchedulyyTheme.extendedColors
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isAll) ext.ink else ext.paperMuted)
                            .border(
                                width = if (isAll) 0.dp else 1.dp,
                                color = if (isAll) Color.Transparent else ext.borderWarm,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onStatusFilter(null) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.filter_all),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isAll) PaperCream else ext.ink
                        )
                    }

                    listOf(
                        ProkerStatus.RENCANA to stringResource(R.string.status_rencana),
                        ProkerStatus.BERJALAN to stringResource(R.string.status_berjalan),
                        ProkerStatus.SELESAI to stringResource(R.string.status_selesai)
                    ).forEach { (st, label) ->
                        val isSelected = uiState.selectedProkerStatusFilter == st
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) ext.ink else ext.paperMuted)
                                .border(
                                    width = if (isSelected) 0.dp else 1.dp,
                                    color = if (isSelected) Color.Transparent else ext.borderWarm,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onStatusFilter(st) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) PaperCream else ext.ink
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(SchedulyyTheme.extendedColors.slateBlueDeep)
                        .clickable { onAddProker() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "+ Proker",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        // List of Prokers
        if (filteredProkers.isNotEmpty()) {
            items(filteredProkers, key = { it.id }) { proker ->
                val divName = uiState.divisions.firstOrNull { it.id == proker.divisionId }?.name
                ProkerCard(
                    proker = proker,
                    divisionName = divName,
                    onStatusClick = { onCycleStatus(proker) },
                    onClick = { onEditProker(proker) }
                )
            }
        } else {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.proker_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SchedulyyTheme.extendedColors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun TasksTabContent(
    uiState: SpaceDetailUiState,
    onToggleTaskDone: (com.pemmob.schedulyy.data.local.entity.TaskEntity) -> Unit,
    onAddTask: () -> Unit
) {
    val inkColor = SchedulyyTheme.extendedColors.ink

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${uiState.tasks.size} Tugas",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SchedulyyTheme.extendedColors.textSecondary
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(SchedulyyTheme.extendedColors.skyWash)
                        .border(1.dp, SchedulyyTheme.extendedColors.skyBorder, RoundedCornerShape(10.dp))
                        .clickable { onAddTask() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "+ Tugas",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = inkColor
                    )
                }
            }
        }

        if (uiState.tasks.isNotEmpty()) {
            items(uiState.tasks, key = { it.id }) { task ->
                val proker = uiState.prokers.firstOrNull { it.id == task.prokerId }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, SchedulyyTheme.extendedColors.borderWarm, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = inkColor
                            )
                            if (proker != null) {
                                Text(
                                    text = proker.name,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SchedulyyTheme.extendedColors.slateBlueDeep
                                )
                            }
                        }

                        // Checkbox
                        com.pemmob.schedulyy.ui.components.TaskCheckbox(
                            checked = task.status == com.pemmob.schedulyy.domain.model.TaskStatus.DONE,
                            onCheckedChange = { onToggleTaskDone(task) },
                            contentDescription = task.title
                        )
                    }
                }
            }
        } else {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada tugas di folder ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SchedulyyTheme.extendedColors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleTabContent(
    uiState: SpaceDetailUiState,
    onAddEvent: () -> Unit
) {
    val inkColor = SchedulyyTheme.extendedColors.ink

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${uiState.events.size} Agenda Kegiatan",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SchedulyyTheme.extendedColors.textSecondary
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(SchedulyyTheme.extendedColors.skyWash)
                        .border(1.dp, SchedulyyTheme.extendedColors.skyBorder, RoundedCornerShape(10.dp))
                        .clickable { onAddEvent() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "+ Kegiatan",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = inkColor
                    )
                }
            }
        }

        if (uiState.events.isNotEmpty()) {
            items(uiState.events, key = { it.id }) { event ->
                val proker = uiState.prokers.firstOrNull { it.id == event.prokerId }
                EventRowCard(
                    event = event,
                    prokerName = proker?.name
                )
            }
        } else {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.event_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SchedulyyTheme.extendedColors.textSecondary
                    )
                }
            }
        }
    }
}
