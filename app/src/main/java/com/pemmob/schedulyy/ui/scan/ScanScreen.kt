package com.pemmob.schedulyy.ui.scan

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.pemmob.schedulyy.ui.components.CalendarBuddyMascot
import com.pemmob.schedulyy.ui.components.CalendarBuddyMood
import com.pemmob.schedulyy.ui.components.NeoButton
import com.pemmob.schedulyy.ui.components.WavyDivider
import com.pemmob.schedulyy.ui.settings.components.NoApiKeyBottomSheet
import com.pemmob.schedulyy.ui.theme.PaperCream
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: ScanViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val ext = SchedulyyTheme.extendedColors
    val inkColor = ext.ink

    var showNoKeySheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.onImagesSelected(uris)
        }
    }

    LaunchedEffect(uiState.saveSummaryMessage) {
        uiState.saveSummaryMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSummaryMessage()
        }
    }

    if (uiState.reviewData != null) {
        BackHandler {
            viewModel.clearReview()
        }
        ScanReviewScreen(
            reviewData = uiState.reviewData!!,
            targetSpaceName = uiState.selectedSpace?.name ?: "Kuliah",
            onToggleSchedule = { viewModel.toggleScheduleSelection(it) },
            onUpdateSchedule = { viewModel.updateScheduleCandidate(it) },
            onToggleTask = { viewModel.toggleTaskSelection(it) },
            onUpdateTask = { viewModel.updateTaskCandidate(it) },
            onSave = {
                viewModel.saveSelectedCandidates {
                    onNavigateBack()
                }
            },
            onCancel = { viewModel.clearReview() }
        )
        return
    }

    if (showNoKeySheet) {
        NoApiKeyBottomSheet(
            onOpenSettings = {
                showNoKeySheet = false
                onNavigateToSettings()
            },
            onDismiss = { showNoKeySheet = false }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = PaperCream,
        contentWindowInsets = WindowInsets(0)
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
                        text = "Pindai Screenshot",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = inkColor
                    )
                }
                CalendarBuddyMascot(
                    mood = when {
                        uiState.errorMessage != null -> CalendarBuddyMood.GAGAL
                        uiState.isLoading -> CalendarBuddyMood.MENUNGGU
                        else -> CalendarBuddyMood.KAGUM
                    },
                    size = 40.dp,
                    capColor = if (uiState.errorMessage != null) ext.alertRoseBg else ext.skyPowder
                )
            }

            WavyDivider(color = ext.borderWarm)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White)
                            .border(1.dp, ext.borderWarm, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Simpan ke Folder",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.textSecondary
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(uiState.activeSpaces) { space ->
                                val isSelected = uiState.selectedSpace?.id == space.id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) ext.ink else ext.paperMuted)
                                        .border(
                                            width = if (isSelected) 0.dp else 1.dp,
                                            color = if (isSelected) Color.Transparent else ext.borderWarm,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { viewModel.onSelectSpace(space) }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = space.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) PaperCream else inkColor
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.isLoading) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White)
                                .border(1.dp, ext.skyBorder, RoundedCornerShape(20.dp))
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(ext.skyWash)
                                    .border(1.dp, ext.skyBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    strokeWidth = 3.dp,
                                    color = ext.slateBlueDeep,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Text(
                                text = uiState.loadingMessage,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = inkColor,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Mencocokkan nama mata kuliah, ruang kelas, dan tenggat tugas ke daftar kamu.",
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = ext.textSecondary,
                                textAlign = TextAlign.Center
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ext.skyWash)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.84f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ext.paperMuted)
                            )

                            NeoButton(
                                text = "Batalkan",
                                onClick = { viewModel.cancelExtraction() },
                                backgroundColor = PaperCream,
                                contentColor = inkColor,
                                modifier = Modifier.width(150.dp)
                            )
                        }
                    }
                } else if (uiState.errorMessage != null) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White)
                                .border(1.dp, ext.danger, RoundedCornerShape(20.dp))
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CalendarBuddyMascot(
                                mood = CalendarBuddyMood.GAGAL,
                                size = 60.dp,
                                capColor = ext.alertRoseBg
                            )
                            Text(
                                text = "Gagal membaca screenshot",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = inkColor,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = uiState.errorMessage ?: "",
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = ext.textSecondary,
                                textAlign = TextAlign.Center
                            )
                            NeoButton(
                                text = "Buka Pengaturan",
                                onClick = onNavigateToSettings,
                                backgroundColor = inkColor,
                                contentColor = PaperCream,
                                modifier = Modifier.fillMaxWidth()
                            )
                            NeoButton(
                                text = "Coba Lagi",
                                onClick = {
                                    viewModel.clearError()
                                    if (uiState.hasApiKey && uiState.processedImages.isNotEmpty()) {
                                        viewModel.startExtraction()
                                    }
                                },
                                backgroundColor = ext.paperMuted,
                                contentColor = inkColor,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                } else {
                    item {
                        if (uiState.processedImages.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White)
                                    .border(1.dp, ext.skyBorder, RoundedCornerShape(20.dp))
                                    .clickable {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(20.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(ext.skyWash)
                                            .border(1.dp, ext.skyBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.AddPhotoAlternate,
                                            contentDescription = null,
                                            tint = ext.slateBlueDeep,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Text(
                                        text = "Pilih Screenshot Jadwal atau Tugas",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = inkColor,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Ketuk untuk memilih hingga 5 gambar dari galeri.",
                                        fontSize = 12.sp,
                                        color = ext.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White)
                                    .border(1.dp, ext.skyBorder, RoundedCornerShape(20.dp))
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Gambar Dipilih (${uiState.processedImages.size}/5)",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = inkColor
                                    )

                                    if (uiState.processedImages.size < 5) {
                                        Text(
                                            text = "+ Tambah",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ext.slateBlueDeep,
                                            modifier = Modifier
                                                .clickable {
                                                    photoPickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                }
                                                .padding(4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    itemsIndexed(uiState.processedImages) { index, processed ->
                                        Box(
                                            modifier = Modifier
                                                .size(width = 104.dp, height = 144.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(ext.skyWash)
                                                .border(1.dp, ext.skyBorder, RoundedCornerShape(14.dp))
                                        ) {
                                            if (processed.previewBitmap != null) {
                                                Image(
                                                    bitmap = processed.previewBitmap.asImageBitmap(),
                                                    contentDescription = "Screenshot ${index + 1}",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier.fillMaxSize(),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.PhotoCamera,
                                                        contentDescription = null,
                                                        tint = inkColor
                                                    )
                                                }
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(6.dp)
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(inkColor)
                                                    .clickable { viewModel.onRemoveImage(index) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Close,
                                                    contentDescription = "Hapus gambar",
                                                    tint = PaperCream,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(ext.paperMuted)
                                .border(1.dp, ext.borderWarm, RoundedCornerShape(16.dp))
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "Mendukung tangkapan layar SIAKAD, KRS, chat WA dosen, dan poster kegiatan. Maksimal 5 gambar per pemindaian.",
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = inkColor
                            )
                        }
                    }

                    if (uiState.processedImages.isNotEmpty()) {
                        item {
                            NeoButton(
                                text = "Ekstrak Jadwal & Tugas",
                                onClick = {
                                    if (!uiState.hasApiKey) {
                                        showNoKeySheet = true
                                    } else {
                                        viewModel.startExtraction()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                backgroundColor = ext.slateBlueDeep,
                                contentColor = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
