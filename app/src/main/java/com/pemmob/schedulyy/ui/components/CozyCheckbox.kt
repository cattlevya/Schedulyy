package com.pemmob.schedulyy.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pemmob.schedulyy.ui.theme.ButterWarm
import com.pemmob.schedulyy.ui.theme.PaperCream
import com.pemmob.schedulyy.ui.theme.SlateBlueDeep

@Composable
fun CozyCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val checkScale by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 600f),
        label = "cozy_check_scale"
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                role = Role.Checkbox,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PaperCream)
                    .border(1.8.dp, SlateBlueDeep, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(SlateBlueDeep),
                    contentAlignment = Alignment.Center
                ) {
                    if (checkScale > 0f) {
                        Canvas(
                            modifier = Modifier
                                .size(11.dp)
                                .scale(checkScale)
                        ) {
                            val checkPath = Path().apply {
                                moveTo(size.width * 0.1f, size.height * 0.54f)
                                lineTo(size.width * 0.39f, size.height * 0.84f)
                                lineTo(size.width * 0.92f, size.height * 0.18f)
                            }
                            drawPath(
                                path = checkPath,
                                color = ButterWarm,
                                style = Stroke(
                                    width = 2.1.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PaperCream)
                    .border(1.8.dp, SlateBlueDeep, RoundedCornerShape(8.dp))
            )
        }
    }
}
