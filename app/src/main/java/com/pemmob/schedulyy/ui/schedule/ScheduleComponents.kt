package com.pemmob.schedulyy.ui.schedule

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pemmob.schedulyy.R
import com.pemmob.schedulyy.domain.model.ClassSessionUiModel
import com.pemmob.schedulyy.domain.model.ScheduleViewMode
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme
import com.pemmob.schedulyy.ui.theme.getPastelColor
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

// Segmented Control (Hari / Minggu)

@Composable
fun ScheduleSegmentedControl(
    selectedMode: ScheduleViewMode,
    onSelectMode: (ScheduleViewMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SchedulyyTheme.extendedColors

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(1.dp, ext.borderWarm, RoundedCornerShape(14.dp))
            .padding(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val modes = listOf(
                ScheduleViewMode.DAY to stringResource(R.string.schedule_tab_day),
                ScheduleViewMode.WEEK to stringResource(R.string.schedule_tab_week)
            )

            modes.forEach { (mode, title) ->
                val isSelected = selectedMode == mode
                val bg by animateColorAsState(
                    targetValue = if (isSelected) ext.pastelButter else ext.skyWash,
                    label = "segment_bg"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bg)
                        .clickable(role = Role.Tab) { onSelectMode(mode) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (isSelected) ext.ink else ext.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun DateStrip(
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val inkColor = SchedulyyTheme.extendedColors.ink
    val today = LocalDate.now()

    // Ambil Senin dari minggu tanggal yang terpilih
    val startOfWeek = selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val weekDays = (0..6).map { startOfWeek.plusDays(it.toLong()) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        weekDays.forEach { date ->
            val isSelected = date == selectedDate
            val isToday = date == today
            val dayAbbr = when (date.dayOfWeek) {
                DayOfWeek.MONDAY    -> stringResource(R.string.day_mon_short)
                DayOfWeek.TUESDAY   -> stringResource(R.string.day_tue_short)
                DayOfWeek.WEDNESDAY -> stringResource(R.string.day_wed_short)
                DayOfWeek.THURSDAY  -> stringResource(R.string.day_thu_short)
                DayOfWeek.FRIDAY    -> stringResource(R.string.day_fri_short)
                DayOfWeek.SATURDAY  -> stringResource(R.string.day_sat_short)
                DayOfWeek.SUNDAY    -> stringResource(R.string.day_sun_short)
            }

            DateStripPill(
                dayAbbr = dayAbbr,
                dayNumber = date.dayOfMonth.toString(),
                isSelected = isSelected,
                isToday = isToday,
                onClick = { onSelectDate(date) }
            )
        }
    }
}

@Composable
private fun DateStripPill(
    dayAbbr: String,
    dayNumber: String,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit
) {
    val ext = SchedulyyTheme.extendedColors

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) ext.paperMuted else Color.Transparent)
            .border(
                width = if (isSelected) 1.dp else 0.dp,
                color = if (isSelected) ext.borderWarm else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = dayNumber,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ext.ink
        )
        Text(
            text = dayAbbr,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isSelected || isToday) ext.slateBlueDeep else ext.textSecondary
        )
    }
}

@Composable
fun ScheduleSessionCard(
    session: ClassSessionUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SchedulyyTheme.extendedColors
    val cardColor = getPastelColor(session.colorKey)
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    val borderColor = if (session.isConflict) ext.danger else ext.skyBorder

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cardColor)
            .border(if (session.isConflict) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${session.startTime.format(timeFormatter)} - ${session.endTime.format(timeFormatter)}",
                fontSize = if (session.totalConflicts > 1) 10.sp else 11.sp,
                fontWeight = FontWeight.Bold,
                color = ext.ink.copy(alpha = 0.8f),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (session.isConflict) {
                    ConflictBadge(compact = session.totalConflicts > 1)
                }
                if (session.sks != null && session.totalConflicts <= 1) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White.copy(alpha = 0.85f))
                            .border(1.dp, ext.borderWarm, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.schedule_sks_suffix, session.sks),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ext.ink,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = session.courseName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.5.sp,
            color = ext.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        val details = listOfNotNull(
            session.room?.takeIf { it.isNotBlank() },
            session.courseCode?.takeIf { it.isNotBlank() },
            session.lecturer?.takeIf { it.isNotBlank() }
        ).joinToString(" · ")

        if (details.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = details,
                fontSize = 11.sp,
                color = ext.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ConflictBadge(
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val ext = SchedulyyTheme.extendedColors

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(ext.alertRoseBg)
            .border(1.dp, ext.danger, RoundedCornerShape(6.dp))
            .padding(horizontal = if (compact) 4.dp else 5.dp, vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = Icons.Default.WarningAmber,
            contentDescription = stringResource(R.string.schedule_conflict_badge),
            tint = ext.danger,
            modifier = Modifier.size(10.dp)
        )
        if (!compact) {
            Text(
                text = stringResource(R.string.schedule_conflict_badge),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = ext.danger,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScheduleComponentsPreview() {
    SchedulyyTheme {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ScheduleSegmentedControl(
                selectedMode = ScheduleViewMode.DAY,
                onSelectMode = {}
            )
            DateStrip(
                selectedDate = LocalDate.now(),
                onSelectDate = {}
            )
            ScheduleSessionCard(
                session = ClassSessionUiModel(
                    sessionId = 1,
                    courseId = 1,
                    courseName = "Pemrograman Mobile",
                    courseCode = "IF301",
                    lecturer = "Dr. Budi Santoso",
                    room = "Lab 3",
                    sks = 3,
                    colorKey = "sky",
                    dayOfWeek = 1,
                    startTime = LocalTime.of(8, 0),
                    endTime = LocalTime.of(9, 40),
                    isConflict = true
                ),
                onClick = {}
            )
        }
    }
}
