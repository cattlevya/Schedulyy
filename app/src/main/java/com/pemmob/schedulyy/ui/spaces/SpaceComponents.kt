package com.pemmob.schedulyy.ui.spaces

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pemmob.schedulyy.R
import com.pemmob.schedulyy.data.local.entity.DivisionEntity
import com.pemmob.schedulyy.data.local.entity.EventEntity
import com.pemmob.schedulyy.data.local.entity.ProkerEntity
import com.pemmob.schedulyy.domain.model.EventType
import com.pemmob.schedulyy.domain.model.ProkerStatus
import com.pemmob.schedulyy.domain.model.SpaceType
import com.pemmob.schedulyy.ui.theme.NunitoSans
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme
import com.pemmob.schedulyy.ui.theme.getPastelColor
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SpaceTabBar(
    selectedTab: SpaceTab,
    onSelectTab: (SpaceTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SchedulyyTheme.extendedColors

    val tabs = listOf(
        SpaceTab.SUMMARY to stringResource(R.string.tab_summary),
        SpaceTab.PROKER to stringResource(R.string.tab_proker),
        SpaceTab.TASKS to stringResource(R.string.tab_tasks),
        SpaceTab.SCHEDULE to stringResource(R.string.tab_schedule)
    )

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
            tabs.forEach { (tab, title) ->
                val isSelected = selectedTab == tab
                val bg by animateColorAsState(
                    targetValue = if (isSelected) ext.slateBlueDeep else Color.Transparent,
                    label = "tab_bg"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(bg)
                        .clickable(role = Role.Tab) { onSelectTab(tab) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else ext.ink,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun DivisionChip(
    division: DivisionEntity,
    selected: Boolean = false,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val inkColor = SchedulyyTheme.extendedColors.ink
    val color = division.colorKey?.let { getPastelColor(it) } ?: SchedulyyTheme.extendedColors.pastelSky

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) color else color.copy(alpha = 0.35f))
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) inkColor else inkColor.copy(alpha = 0.3f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
        Text(
            text = division.name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = inkColor
        )
    }
}

@Composable
fun ProkerCard(
    proker: ProkerEntity,
    divisionName: String?,
    onStatusClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = SchedulyyTheme.extendedColors
    val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale("id"))

    val (statusLabel, statusBg) = when (proker.status) {
        ProkerStatus.RENCANA  -> stringResource(R.string.status_rencana) to ext.pastelButter
        ProkerStatus.BERJALAN -> stringResource(R.string.status_berjalan) to ext.pastelSky
        ProkerStatus.SELESAI  -> stringResource(R.string.status_selesai) to ext.pastelLime
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, ext.borderWarm, RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = divisionName ?: stringResource(R.string.sheet_proker_division_none),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ext.slateBlueDeep
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(statusBg)
                    .border(1.dp, ext.borderWarm, RoundedCornerShape(8.dp))
                    .clickable { onStatusClick() }
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = statusLabel,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ext.ink
                )
            }
        }

        Text(
            text = proker.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ext.ink
        )

        proker.description?.takeIf { it.isNotBlank() }?.let { desc ->
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = ext.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (proker.startDate != null) {
            val dateStr = if (proker.endDate != null) {
                "${proker.startDate.format(dateFormatter)} - ${proker.endDate.format(dateFormatter)}"
            } else {
                proker.startDate.format(dateFormatter)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Event,
                    contentDescription = null,
                    tint = ext.textSecondary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = dateStr,
                    fontSize = 11.sp,
                    color = ext.textSecondary
                )
            }
        }
    }
}

@Composable
fun EventRowCard(
    event: EventEntity,
    prokerName: String?,
    modifier: Modifier = Modifier
) {
    val ext = SchedulyyTheme.extendedColors
    val zone = ZoneId.systemDefault()
    val startZdt = event.start.atZone(zone)
    val endZdt = event.end?.atZone(zone)
    val timeFmt = DateTimeFormatter.ofPattern("HH:mm")
    val dateFmt = DateTimeFormatter.ofPattern("d MMM", Locale("id"))

    val typeLabel = when (event.type) {
        EventType.RAPAT    -> stringResource(R.string.event_type_rapat)
        EventType.PROKER   -> stringResource(R.string.event_type_proker)
        EventType.ACARA    -> stringResource(R.string.event_type_acara)
        EventType.DEADLINE -> stringResource(R.string.event_type_deadline)
        EventType.LAINNYA  -> stringResource(R.string.event_type_lainnya)
    }

    val typeColor = when (event.type) {
        EventType.RAPAT    -> ext.pastelSky
        EventType.PROKER   -> ext.pastelMint
        EventType.ACARA    -> ext.pastelPink
        EventType.DEADLINE -> ext.pastelButter
        EventType.LAINNYA  -> ext.pastelLilac
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, ext.borderWarm, RoundedCornerShape(16.dp))
            .clickable {}
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(typeColor)
                    .border(1.dp, ext.borderWarm, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = typeLabel,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ext.ink
                )
            }

            val timeStr = if (endZdt != null) {
                "${startZdt.format(dateFmt)}, ${startZdt.format(timeFmt)} - ${endZdt.format(timeFmt)}"
            } else {
                "${startZdt.format(dateFmt)}, ${startZdt.format(timeFmt)}"
            }
            Text(
                text = timeStr,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ext.textSecondary
            )
        }

        Text(
            text = event.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = ext.ink
        )

        val metaList = listOfNotNull(
            event.location?.takeIf { it.isNotBlank() },
            prokerName?.takeIf { it.isNotBlank() }
        )
        if (metaList.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = ext.textSecondary,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = metaList.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = ext.textSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSpaceSheet(
    viewModel: SpacesViewModel,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val state by viewModel.createSheetState.collectAsState()
    if (!state.isVisible) return

    val inkColor = SchedulyyTheme.extendedColors.ink

    // Pilihan template organisasi siap pakai
    val templates = listOf(
        "HIMPUNAN" to stringResource(R.string.template_himpunan),
        "KEPANITIAAN" to stringResource(R.string.template_kepanitiaan),
        "UKM" to stringResource(R.string.template_ukm),
        "KOSONG" to stringResource(R.string.template_kosong)
    )

    // Pilihan tipe kategori
    val types = listOf(
        SpaceType.ORGANISASI to stringResource(R.string.space_type_organisasi),
        SpaceType.KEPANITIAAN to stringResource(R.string.space_type_kepanitiaan),
        SpaceType.KULIAH to stringResource(R.string.space_type_kuliah),
        SpaceType.CUSTOM to stringResource(R.string.space_type_custom)
    )

    // Palet warna pastel yang tersedia
    val pastelColors = listOf(
        "mint" to SchedulyyTheme.extendedColors.pastelMint,
        "sky" to SchedulyyTheme.extendedColors.pastelSky,
        "butter" to SchedulyyTheme.extendedColors.pastelButter,
        "bubblegum" to SchedulyyTheme.extendedColors.pastelPink,
        "lilac" to SchedulyyTheme.extendedColors.pastelLilac,
        "lime" to SchedulyyTheme.extendedColors.pastelLime
    )

    ModalBottomSheet(
        onDismissRequest = { viewModel.dismissCreateSheet() },
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(inkColor.copy(0.2f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding() // Mencegah konten tertutup bar navigasi sistem Android
                .imePadding(),           // Menyesuaikan posisi konten ke atas saat keyboard virtual HP terbuka
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Form
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.sheet_add_space),
                    fontFamily = NunitoSans,
                    fontSize = 26.sp,
                    color = inkColor
                )
                IconButton(onClick = { viewModel.dismissCreateSheet() }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = inkColor
                    )
                }
            }

            // Pesan Error Validasi (misal jika nama kosong)
            state.errorMessage?.let { error ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFFE5E5))
                        .border(1.dp, Color(0xFFE0243B), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE0243B),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Input Teks Nama Folder/Space
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.sheet_space_name),
                    fontFamily = NunitoSans,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = inkColor.copy(alpha = 0.6f)
                )
                OutlinedTextField(
                    value = state.name,
                    onValueChange = { viewModel.updateName(it) },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.sheet_space_name_placeholder),
                            color = inkColor.copy(0.35f)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = inkColor,
                        unfocusedBorderColor = inkColor.copy(0.25f),
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background
                    ),
                    singleLine = true
                )
            }

            // Pilihan Jenis Space (Organisasi, Kepanitiaan, Kuliah, Custom)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.sheet_space_type),
                    fontFamily = NunitoSans,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = inkColor.copy(alpha = 0.6f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    types.forEach { (type, label) ->
                        val isSelected = state.type == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) SchedulyyTheme.extendedColors.btnPeriwinkle
                                    else MaterialTheme.colorScheme.background
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) inkColor else inkColor.copy(0.2f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { viewModel.updateType(type) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = inkColor
                            )
                        }
                    }
                }
            }

            // Pilihan Template Organisasi (Otomatis membuat divisi bawaan)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.template_label),
                    fontFamily = NunitoSans,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = inkColor.copy(alpha = 0.6f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    templates.forEach { (key, label) ->
                        val isSelected = state.template == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) SchedulyyTheme.extendedColors.pastelSky
                                    else MaterialTheme.colorScheme.background
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) inkColor else inkColor.copy(0.2f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { viewModel.updateTemplate(key) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = inkColor
                            )
                        }
                    }
                }
            }

            // Pilihan Palet Warna Pastel
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.sheet_space_color),
                    fontFamily = NunitoSans,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = inkColor.copy(alpha = 0.6f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pastelColors.forEach { (key, color) ->
                        val isSelected = state.colorKey == key
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) inkColor else inkColor.copy(0.3f),
                                    shape = CircleShape
                                )
                                .clickable { viewModel.updateColorKey(key) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Tombol Simpan Folder Baru
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SchedulyyTheme.extendedColors.btnPeriwinkle)
                    .border(1.dp, SchedulyyTheme.extendedColors.borderWarm, RoundedCornerShape(14.dp))
                    .clickable { viewModel.saveSpace() }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.sheet_space_save),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = inkColor
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

