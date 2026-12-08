package com.pemmob.schedulyy.ui.tasks

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pemmob.schedulyy.R
import com.pemmob.schedulyy.domain.model.DeadlineGroup
import com.pemmob.schedulyy.domain.model.TaskPriority
import com.pemmob.schedulyy.domain.model.TaskUiModel
import com.pemmob.schedulyy.ui.components.CozyCheckbox
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DeadlineGroupHeader(
    group: DeadlineGroup,
    count: Int,
    modifier: Modifier = Modifier
) {
    val ext = SchedulyyTheme.extendedColors
    val label = when (group) {
        DeadlineGroup.OVERDUE -> stringResource(R.string.group_overdue)
        DeadlineGroup.TODAY -> stringResource(R.string.group_today)
        DeadlineGroup.THIS_WEEK -> stringResource(R.string.group_this_week)
        DeadlineGroup.LATER -> stringResource(R.string.group_later)
        DeadlineGroup.NO_DEADLINE -> stringResource(R.string.group_no_deadline)
    }
    val textColor = when (group) {
        DeadlineGroup.OVERDUE -> ext.danger
        DeadlineGroup.TODAY -> ext.slateBlueDeep
        else -> ext.textSecondary
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "$label ($count)",
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textColor
        )
    }
}

@Composable
fun TaskRowCard(
    task: TaskUiModel,
    spaceName: String?,
    onToggleDone: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SchedulyyTheme.extendedColors
    val isOverdue = !task.isDone && task.deadlineGroup == DeadlineGroup.OVERDUE

    val targetBg = when {
        task.isDone -> Color(0xFFB5D7F2)
        isOverdue -> ext.alertRoseCard
        else -> ext.skyWash
    }
    val targetBorder = when {
        task.isDone -> ext.slateBlue
        isOverdue -> ext.alertRoseBorder
        else -> ext.skyBorder
    }

    val cardBg by animateColorAsState(targetValue = targetBg, animationSpec = spring(), label = "card_bg")
    val deadlineText = task.deadline?.let { formatDeadline(it, task.hasTime) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
            .border(1.dp, targetBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(start = 4.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CozyCheckbox(
            checked = task.isDone,
            onCheckedChange = { onToggleDone() },
            contentDescription = stringResource(R.string.cd_task_done)
        )

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (task.isDone) ext.ink.copy(alpha = 0.65f) else ext.ink,
                    textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (isOverdue || (!task.isDone && task.priority == TaskPriority.HIGH)) {
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ext.alertRoseBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (isOverdue) "Terlambat" else "Tinggi",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ext.danger
                        )
                    }
                }
            }

            if (deadlineText != null || spaceName != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = listOfNotNull(spaceName, deadlineText).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isOverdue) ext.danger else ext.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (task.subTasks.isNotEmpty() && !task.isDone) {
                Spacer(modifier = Modifier.height(6.dp))
                SubTaskProgressBar(
                    progress = task.subTaskProgress,
                    doneCount = task.subTasks.count { it.done },
                    totalCount = task.subTasks.size
                )
            }
        }
    }
}

@Composable
private fun SubTaskProgressBar(
    progress: Float,
    doneCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val ext = SchedulyyTheme.extendedColors
    val barWidth by animateFloatAsState(progress, label = "subtask_progress")
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.subtask_progress_label),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = ext.textSecondary
            )
            Text(
                text = "$doneCount/$totalCount",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = ext.textSecondary
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(Color.White)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(barWidth.coerceIn(0f, 1f))
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(ext.slateBlueDeep)
            )
        }
    }
}

@Composable
fun SpaceFilterChips(
    spaces: List<com.pemmob.schedulyy.data.local.entity.SpaceEntity>,
    selectedSpaceId: Long?,
    onSelect: (Long?) -> Unit,
    onAddSpace: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChipItem(
            label = stringResource(R.string.filter_all),
            selected = selectedSpaceId == null,
            onClick = { onSelect(null) }
        )
        spaces.forEach { space ->
            FilterChipItem(
                label = space.name,
                selected = selectedSpaceId == space.id,
                onClick = { onSelect(space.id) }
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
                .border(1.dp, SchedulyyTheme.extendedColors.borderWarm, RoundedCornerShape(10.dp))
                .clickable { onAddSpace() }
                .padding(horizontal = 12.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "+ Folder",
                style = MaterialTheme.typography.labelMedium,
                color = SchedulyyTheme.extendedColors.slateBlueDeep
            )
        }
    }
}

@Composable
private fun FilterChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val ext = SchedulyyTheme.extendedColors
    val bg by animateColorAsState(
        targetValue = if (selected) ext.ink else ext.paperMuted,
        label = "chip_bg"
    )
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(
                width = 1.dp,
                color = if (selected) ext.ink else ext.borderWarm,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            color = if (selected) Color.White else ext.ink
        )
    }
}

private val dateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale("id"))
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
private fun formatDeadline(instant: Instant, hasTime: Boolean): String {
    val zdt = instant.atZone(ZoneId.systemDefault())
    return if (hasTime) {
        "${zdt.format(dateFormatter)} · ${zdt.format(timeFormatter)}"
    } else {
        zdt.format(dateFormatter)
    }
}
