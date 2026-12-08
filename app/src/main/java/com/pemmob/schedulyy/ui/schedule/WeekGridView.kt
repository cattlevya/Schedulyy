package com.pemmob.schedulyy.ui.schedule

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pemmob.schedulyy.domain.model.ClassSessionUiModel
import com.pemmob.schedulyy.ui.components.NeoButton
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme
import com.pemmob.schedulyy.ui.theme.getPastelColor
import java.time.LocalDate

private const val GRID_START_HOUR = 7
private const val GRID_END_HOUR = 18
private val GRID_HOUR_HEIGHT = 42.dp

@Composable
fun WeekGridView(
    weekSessions: Map<Int, List<ClassSessionUiModel>>,
    onSessionClick: (ClassSessionUiModel) -> Unit,
    onAddClick: () -> Unit,
    onDayHeaderClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SchedulyyTheme.extendedColors
    val todayDow = LocalDate.now().dayOfWeek.value
    val dayColumns = listOf(
        1 to "Sen",
        2 to "Sel",
        3 to "Rab",
        4 to "Kam",
        5 to "Jum",
        6 to "Sab"
    )
    val hourMarks = listOf(8, 10, 12, 14, 16)
    val totalGridHeight = (GRID_END_HOUR - GRID_START_HOUR) * GRID_HOUR_HEIGHT.value
    val hasAnySession = dayColumns.any { (dow, _) -> weekSessions[dow].orEmpty().isNotEmpty() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .border(1.dp, ext.borderWarm, RoundedCornerShape(18.dp))
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(28.dp))
                    dayColumns.forEach { (dow, label) ->
                        val isToday = dow == todayDow
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 2.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isToday) ext.paperMuted else Color.Transparent)
                                .then(
                                    if (isToday) Modifier.border(1.dp, ext.borderWarm, RoundedCornerShape(8.dp))
                                    else Modifier
                                )
                                .clickable(role = Role.Button) { onDayHeaderClick(dow) }
                                .padding(vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isToday) ext.ink else ext.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = ext.borderWarm.copy(alpha = 0.6f))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(totalGridHeight.dp)
                ) {
                    hourMarks.forEach { hour ->
                        val offsetY = (hour - GRID_START_HOUR) * GRID_HOUR_HEIGHT.value
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = offsetY.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format("%02d", hour),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ext.textSecondary,
                                modifier = Modifier.width(28.dp)
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                thickness = 0.8.dp,
                                color = ext.borderWarm.copy(alpha = 0.45f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 28.dp)
                    ) {
                        dayColumns.forEach { (dow, _) ->
                            val sessions = weekSessions[dow].orEmpty()
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(totalGridHeight.dp)
                                    .padding(horizontal = 2.dp)
                            ) {
                                sessions.forEach { session ->
                                    val startMin = ((session.startTime.hour - GRID_START_HOUR) * 60 + session.startTime.minute)
                                        .coerceIn(0, (GRID_END_HOUR - GRID_START_HOUR) * 60 - 30)
                                    val endMin = ((session.endTime.hour - GRID_START_HOUR) * 60 + session.endTime.minute)
                                        .coerceIn(startMin + 45, (GRID_END_HOUR - GRID_START_HOUR) * 60)
                                    val blockY = (startMin / 60f) * GRID_HOUR_HEIGHT.value
                                    val blockH = (((endMin - startMin) / 60f) * GRID_HOUR_HEIGHT.value).coerceAtLeast(42f)
                                    val blockColor = if (session.isConflict) ext.alertRoseCard else getPastelColor(session.colorKey)
                                    val blockBorder = if (session.isConflict) ext.danger else ext.skyBorder
                                    val shortTitle = session.courseCode?.takeIf { it.length <= 6 }
                                        ?: session.courseName.split(" ")
                                            .filter { it.isNotBlank() }
                                            .take(2)
                                            .joinToString("") { it.take(1).uppercase() }
                                            .ifBlank { session.courseName.take(4) }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .offset(y = blockY.dp)
                                            .height(blockH.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(blockColor)
                                            .border(1.dp, blockBorder, RoundedCornerShape(8.dp))
                                            .clickable(role = Role.Button) { onSessionClick(session) }
                                            .padding(horizontal = 4.dp, vertical = 4.dp),
                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                    ) {
                                        Text(
                                            text = shortTitle,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = ext.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val meta = session.room?.takeIf { it.isNotBlank() } ?: ""
                                        if (meta.isNotBlank()) {
                                            Text(
                                                text = meta,
                                                fontSize = 9.sp,
                                                color = ext.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Ketuk hari untuk lihat rincian jam dan ruang.",
                fontSize = 12.sp,
                color = ext.textSecondary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        val sundaySessions = weekSessions[7].orEmpty()
        if (sundaySessions.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Minggu",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = ext.ink
                    )
                    sundaySessions.forEach { session ->
                        ScheduleSessionCard(
                            session = session,
                            onClick = { onSessionClick(session) }
                        )
                    }
                }
            }
        }

        if (!hasAnySession) {
            item {
                NeoButton(
                    text = "+ Tambah Jadwal Kelas",
                    onClick = onAddClick,
                    backgroundColor = ext.slateBlueDeep,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
