package com.pemmob.schedulyy.ui.scan.components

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pemmob.schedulyy.ui.components.CalendarBuddyMascot
import com.pemmob.schedulyy.ui.components.CalendarBuddyMood
import com.pemmob.schedulyy.ui.theme.PaperCream
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickActionSheet(
    sheetState: SheetState = rememberModalBottomSheetState(),
    onDismiss: () -> Unit,
    onCampusSyncClick: () -> Unit = {},
    onScanClick: () -> Unit,
    onAddTaskClick: () -> Unit,
    onAddCourseClick: () -> Unit,
    onAddEventClick: () -> Unit
) {
    val ext = SchedulyyTheme.extendedColors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        containerColor = PaperCream
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Tambah ke Schedulyy",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ext.ink
                    )
                    Text(
                        text = "Pilih cara cepat mengisi agenda kuliah dan tugas",
                        fontSize = 12.sp,
                        color = ext.textSecondary
                    )
                }
                CalendarBuddyMascot(
                    mood = CalendarBuddyMood.BANGGA,
                    size = 40.dp,
                    capColor = ext.skyPowder
                )
            }

            QuickActionItem(
                icon = Icons.Outlined.CloudSync,
                iconBg = ext.skyWash,
                title = "Sinkronkan eLDirU / Teraversa",
                subtitle = "Tarik jadwal kuliah dan deadline tugas langsung dari portal UNSOED",
                badge = "Portal Kampus",
                onClick = {
                    onDismiss()
                    onCampusSyncClick()
                }
            )

            QuickActionItem(
                icon = Icons.Outlined.CameraAlt,
                iconBg = ext.pastelButter,
                title = "Pindai Screenshot Jadwal",
                subtitle = "Ekstrak otomatis dari foto KRS, SIAKAD, atau pengumuman WA",
                onClick = {
                    onDismiss()
                    onScanClick()
                }
            )

            QuickActionItem(
                icon = Icons.Outlined.CheckCircleOutline,
                iconBg = ext.pastelMint,
                title = "Tugas Baru",
                subtitle = "Catat deadline kuliah atau kepanitiaan",
                onClick = {
                    onDismiss()
                    onAddTaskClick()
                }
            )

            QuickActionItem(
                icon = Icons.Outlined.CalendarMonth,
                iconBg = ext.paperMuted,
                title = "Sesi Kuliah Baru",
                subtitle = "Tambah jadwal mata kuliah mingguan manual",
                onClick = {
                    onDismiss()
                    onAddCourseClick()
                }
            )

            QuickActionItem(
                icon = Icons.Outlined.Groups,
                iconBg = Color.White,
                title = "Agenda Kegiatan",
                subtitle = "Jadwalkan rapat atau proker organisasi",
                onClick = {
                    onDismiss()
                    onAddEventClick()
                }
            )
        }
    }
}

@Composable
private fun QuickActionItem(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    badge: String? = null,
    onClick: () -> Unit
) {
    val ext = SchedulyyTheme.extendedColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, ext.borderWarm, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg)
                .border(1.dp, ext.borderWarm, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ext.ink,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    ),
                    color = ext.ink,
                    modifier = Modifier.weight(1f)
                )

                if (badge != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ext.skyWash)
                            .border(1.dp, ext.skyBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = ext.slateBlueDeep,
                            softWrap = false,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                ),
                color = ext.textSecondary
            )
        }
    }
}
