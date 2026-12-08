package com.pemmob.schedulyy.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pemmob.schedulyy.R
import com.pemmob.schedulyy.ui.navigation.Screen
import com.pemmob.schedulyy.ui.theme.BorderWarm
import com.pemmob.schedulyy.ui.theme.ButterWarm
import com.pemmob.schedulyy.ui.theme.InkCharcoal
import com.pemmob.schedulyy.ui.theme.Pacifico
import com.pemmob.schedulyy.ui.theme.PaperCream
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme
import com.pemmob.schedulyy.ui.theme.SkyPowder
import com.pemmob.schedulyy.ui.theme.SlateBlueDeep

@Composable
fun SchedulyyTopHeader(
    modifier: Modifier = Modifier
) {
    val ext = SchedulyyTheme.extendedColors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.app_name),
            fontFamily = Pacifico,
            fontSize = 24.sp,
            color = ext.slateBlue,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        WavyDivider(color = ext.borderWarm)
    }
}

@Composable
fun WavyDivider(
    modifier: Modifier = Modifier,
    color: Color = BorderWarm
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
    ) {
        val waveLength = 56.dp.toPx()
        val amplitude = 2.2.dp.toPx()
        val midY = size.height * 0.5f
        val path = Path().apply {
            moveTo(0f, midY)
            var x = 0f
            while (x < size.width) {
                val half = waveLength * 0.5f
                val q1x = x + half * 0.5f
                val q2x = x + half * 1.5f
                quadraticTo(q1x, midY - amplitude, x + half, midY)
                quadraticTo(q2x, midY + amplitude, x + waveLength, midY)
                x += waveLength
            }
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 1.3.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun FloatingBottomDock(
    currentRoute: String,
    onSelectTab: (Screen) -> Unit,
    onCenterAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val addDesc = stringResource(R.string.cd_fab_add)
    val leftTabs = listOf(Screen.Today, Screen.Schedule)
    val rightTabs = listOf(Screen.Tasks, Screen.Spaces)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .shadow(elevation = 10.dp, shape = RoundedCornerShape(18.dp), clip = false)
                .clip(RoundedCornerShape(18.dp))
                .background(InkCharcoal)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                leftTabs.forEach { screen ->
                    DockNavItem(
                        screen = screen,
                        selected = currentRoute == screen.route,
                        onClick = { onSelectTab(screen) }
                    )
                }
            }

            Spacer(modifier = Modifier.width(64.dp))

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                rightTabs.forEach { screen ->
                    DockNavItem(
                        screen = screen,
                        selected = currentRoute == screen.route,
                        onClick = { onSelectTab(screen) }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .offset(y = (-16).dp)
                .size(54.dp)
                .shadow(elevation = 6.dp, shape = CircleShape, clip = false)
                .clip(CircleShape)
                .background(SlateBlueDeep)
                .border(3.dp, PaperCream, CircleShape)
                .semantics { contentDescription = addDesc }
                .clickable(
                    role = Role.Button,
                    onClick = onCenterAddClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = PaperCream,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun DockNavItem(
    screen: Screen,
    selected: Boolean,
    onClick: () -> Unit
) {
    val label = stringResource(screen.contentDescriptionRes)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Color(0xFF2D333B) else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = if (selected) screen.selectedIcon else screen.icon,
                contentDescription = label,
                tint = if (selected) PaperCream else Color(0xFF8E95A0),
                modifier = Modifier.size(22.dp)
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(width = 16.dp, height = 3.dp)
                        .clip(CircleShape)
                        .background(SkyPowder)
                )
            }
        }
    }
}
