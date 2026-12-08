package com.pemmob.schedulyy.ui.scan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pemmob.schedulyy.domain.model.ScanReviewData
import com.pemmob.schedulyy.domain.model.ScanScheduleCandidate
import com.pemmob.schedulyy.domain.model.ScanTaskCandidate
import com.pemmob.schedulyy.ui.components.CalendarBuddyMascot
import com.pemmob.schedulyy.ui.components.CalendarBuddyMood
import com.pemmob.schedulyy.ui.components.NeoButton
import com.pemmob.schedulyy.ui.components.WavyDivider
import com.pemmob.schedulyy.ui.scan.components.ScanScheduleReviewCard
import com.pemmob.schedulyy.ui.scan.components.ScanTaskReviewCard
import com.pemmob.schedulyy.ui.theme.PaperCream
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme

@Composable
fun ScanReviewScreen(
    reviewData: ScanReviewData,
    targetSpaceName: String,
    onToggleSchedule: (String) -> Unit,
    onUpdateSchedule: (ScanScheduleCandidate) -> Unit,
    onToggleTask: (String) -> Unit,
    onUpdateTask: (ScanTaskCandidate) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val ext = SchedulyyTheme.extendedColors
    val selectedSchedulesCount = reviewData.schedules.count { it.isSelected }
    val selectedTasksCount = reviewData.tasks.count { it.isSelected }
    val totalSelected = selectedSchedulesCount + selectedTasksCount

    Scaffold(
        containerColor = PaperCream,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            Surface(
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, ext.borderWarm),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeoButton(
                        text = "Batal",
                        onClick = onCancel,
                        modifier = Modifier.weight(0.75f),
                        backgroundColor = ext.paperMuted,
                        contentColor = ext.ink
                    )

                    NeoButton(
                        text = if (totalSelected > 0) "Simpan $totalSelected Item" else "Pilih Item",
                        onClick = onSave,
                        enabled = totalSelected > 0,
                        modifier = Modifier.weight(1.25f),
                        backgroundColor = ext.ink,
                        contentColor = PaperCream
                    )
                }
            }
        }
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
                        onClick = onCancel,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.dp, ext.borderWarm, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Batal",
                            tint = ext.ink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Periksa Hasil Pindai",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ext.ink
                        )
                        Text(
                            text = "Folder tujuan: $targetSpaceName",
                            fontSize = 12.sp,
                            color = ext.textSecondary
                        )
                    }
                }
                CalendarBuddyMascot(
                    mood = CalendarBuddyMood.BANGGA,
                    size = 40.dp,
                    capColor = ext.skyPowder
                )
            }

            WavyDivider(color = ext.borderWarm)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (reviewData.warnings.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(ext.pastelButter)
                                .border(1.dp, ext.borderWarm, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            reviewData.warnings.forEach { warning ->
                                Text(
                                    text = warning,
                                    fontSize = 12.5.sp,
                                    lineHeight = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ext.ink
                                )
                            }
                        }
                    }
                }

                if (reviewData.schedules.isNotEmpty()) {
                    item {
                        Text(
                            text = "Jadwal Kelas (${reviewData.schedules.size})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ext.ink,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(reviewData.schedules, key = { it.id }) { scheduleCandidate ->
                        ScanScheduleReviewCard(
                            candidate = scheduleCandidate,
                            onToggleSelect = { onToggleSchedule(scheduleCandidate.id) },
                            onUpdate = onUpdateSchedule
                        )
                    }
                }

                if (reviewData.tasks.isNotEmpty()) {
                    item {
                        Text(
                            text = "Tugas & Deadline (${reviewData.tasks.size})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ext.ink,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    items(reviewData.tasks, key = { it.id }) { taskCandidate ->
                        ScanTaskReviewCard(
                            candidate = taskCandidate,
                            onToggleSelect = { onToggleTask(taskCandidate.id) },
                            onUpdate = onUpdateTask
                        )
                    }
                }

                if (reviewData.schedules.isEmpty() && reviewData.tasks.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tidak ditemukan jadwal atau tugas yang jelas pada screenshot ini.",
                                fontSize = 14.sp,
                                color = ext.textSecondary
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
