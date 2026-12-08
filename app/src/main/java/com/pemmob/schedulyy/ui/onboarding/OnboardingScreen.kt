package com.pemmob.schedulyy.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pemmob.schedulyy.domain.model.CampusPortal
import com.pemmob.schedulyy.domain.repository.UserSettings
import com.pemmob.schedulyy.ui.campus.CampusSyncScreen
import com.pemmob.schedulyy.ui.components.CalendarBuddyMascot
import com.pemmob.schedulyy.ui.components.CalendarBuddyMood
import com.pemmob.schedulyy.ui.components.IdCard
import com.pemmob.schedulyy.ui.components.NeoButton
import com.pemmob.schedulyy.ui.theme.Pacifico
import com.pemmob.schedulyy.ui.theme.PaperCream
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme

@Composable
fun OnboardingScreen(
    userSettings: UserSettings = UserSettings(),
    onFinishManual: (name: String, nim: String, major: String, university: String, semester: String, colorKey: String) -> Unit,
    onFinishWithCampusSync: () -> Unit,
    onFinishAndOpenScan: () -> Unit
) {
    val ext = SchedulyyTheme.extendedColors
    var currentStep by remember { mutableIntStateOf(0) }
    var activePortal by remember { mutableStateOf<CampusPortal?>(null) }

    var inputName by remember { mutableStateOf(userSettings.studentName) }
    var inputNim by remember { mutableStateOf(userSettings.nim) }
    var inputMajor by remember { mutableStateOf(userSettings.major) }
    var inputUniversity by remember { mutableStateOf(userSettings.university) }
    var inputSemester by remember { mutableStateOf(userSettings.semesterName) }
    var selectedCardColorKey by remember { mutableStateOf(userSettings.cardColorKey) }

    // Refresh form inputs when Teraversa/eLDirU sync updates profile in DataStore.
    LaunchedEffect(
        userSettings.studentName,
        userSettings.nim,
        userSettings.major,
        userSettings.university,
        userSettings.semesterName
    ) {
        inputName = userSettings.studentName
        inputNim = userSettings.nim
        inputMajor = userSettings.major
        inputUniversity = userSettings.university
        inputSemester = userSettings.semesterName
    }

    if (currentStep == 3 && activePortal != null) {
        CampusSyncScreen(
            isOnboarding = true,
            initialPortal = activePortal,
            onNavigateBack = {
                activePortal = null
                currentStep = 1
            },
            onSyncComplete = {
                activePortal = null
                currentStep = 1
            }
        )
        return
    }

    BackHandler(enabled = currentStep > 0) {
        currentStep = (currentStep - 1).coerceAtLeast(0)
    }

    val containerColor = when (currentStep) {
        0 -> Color(0xFF4D6F8B)
        2 -> ext.skyPowder
        else -> PaperCream
    }

    Scaffold(containerColor = containerColor) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(
                targetState = currentStep,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { it } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it } + fadeOut())
                    } else {
                        (slideInHorizontally { -it } + fadeIn()) togetherWith
                            (slideOutHorizontally { it } + fadeOut())
                    }
                },
                label = "onboarding_step"
            ) { step ->
                when (step) {
                    0 -> OnboardingStepWelcome(
                        onStartClick = { currentStep = 1 },
                        onSkipClick = { currentStep = 2 }
                    )
                    1 -> OnboardingStepCampusInit(
                        teraversaConnected = userSettings.teraversaConnected,
                        eldiruConnected = userSettings.eldiruConnected,
                        onPickTeraversa = {
                            activePortal = CampusPortal.TERAVERSA
                            currentStep = 3
                        },
                        onPickEldiru = {
                            activePortal = CampusPortal.ELDIRU
                            currentStep = 3
                        },
                        onPickScanSchedule = onFinishAndOpenScan,
                        onBack = { currentStep = 0 },
                        onNextToProfile = { currentStep = 2 }
                    )
                    2 -> OnboardingStepProfile(
                        name = inputName,
                        onNameChange = { inputName = it },
                        nim = inputNim,
                        onNimChange = { inputNim = it },
                        major = inputMajor,
                        onMajorChange = { inputMajor = it },
                        university = inputUniversity,
                        onUniversityChange = { inputUniversity = it },
                        semester = inputSemester,
                        onSemesterChange = { inputSemester = it },
                        selectedColorKey = selectedCardColorKey,
                        onColorChange = { selectedCardColorKey = it },
                        onBack = { currentStep = 1 },
                        onFinish = {
                            if (userSettings.teraversaConnected || userSettings.eldiruConnected) {
                                onFinishManual(
                                    inputName.trim().ifEmpty { "Mahasiswa" },
                                    inputNim.trim().ifEmpty { "-" },
                                    inputMajor.trim().ifEmpty { "Informatika" },
                                    inputUniversity.trim().ifEmpty { "Universitas Jenderal Soedirman" },
                                    inputSemester.trim().ifEmpty { "1" },
                                    selectedCardColorKey
                                )
                                onFinishWithCampusSync()
                            } else {
                                onFinishManual(
                                    inputName.trim().ifEmpty { "Mahasiswa" },
                                    inputNim.trim().ifEmpty { "2310101049" },
                                    inputMajor.trim().ifEmpty { "Informatika" },
                                    inputUniversity.trim().ifEmpty { "Universitas Jenderal Soedirman" },
                                    inputSemester.trim().ifEmpty { "5" },
                                    selectedCardColorKey
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepWelcome(
    onStartClick: () -> Unit,
    onSkipClick: () -> Unit
) {
    val ext = SchedulyyTheme.extendedColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(ext.slateBlueDeep)
                    .clickable(onClick = onSkipClick)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Lewati",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PaperCream
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Text(
                text = "Schedulyy",
                fontFamily = Pacifico,
                fontSize = 42.sp,
                color = PaperCream,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Jadwal kuliah dan proker rapi di satu catatan hangat",
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PaperCream,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Masuk Teraversa & eLDirU di awal, pindai screenshot KRS, dan pantau tenggat tugas tanpa ribet.",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(PaperCream)
                    .border(1.dp, ext.borderWarm, RoundedCornerShape(18.dp))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Biar nggak kelewat kelas lagi!",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ext.ink
                )
            }

            CalendarBuddyMascot(
                mood = CalendarBuddyMood.SIAP,
                size = 188.dp,
                capColor = ext.skyPowder,
                showBlush = true
            )
        }

        NeoButton(
            text = "Mulai Login Portal UNSOED",
            onClick = onStartClick,
            backgroundColor = PaperCream,
            contentColor = ext.ink,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )
    }
}

@Composable
private fun OnboardingStepCampusInit(
    teraversaConnected: Boolean,
    eldiruConnected: Boolean,
    onPickTeraversa: () -> Unit,
    onPickEldiru: () -> Unit,
    onPickScanSchedule: () -> Unit,
    onBack: () -> Unit,
    onNextToProfile: () -> Unit
) {
    val ext = SchedulyyTheme.extendedColors
    val connectedCount = (if (teraversaConnected) 1 else 0) + (if (eldiruConnected) 1 else 0)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, ext.borderWarm, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = ext.ink,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(ext.skyWash)
                        .border(1.dp, ext.skyBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "$connectedCount/2 Portal Siap · Langkah 2 dari 3",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ext.slateBlueDeep
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Inisiasi Teraversa & eLDirU",
                        fontSize = 23.sp,
                        lineHeight = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ext.ink
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Masuk sekali di awal untuk menarik nama, KTM, jadwal kuliah, dan daftar tugas aktif.",
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = ext.textSecondary
                    )
                }
                CalendarBuddyMascot(
                    mood = if (connectedCount > 0) CalendarBuddyMood.BANGGA else CalendarBuddyMood.SEMANGAT,
                    size = 54.dp,
                    capColor = ext.skyPowder
                )
            }

            PortalInitCard(
                icon = Icons.Outlined.CalendarMonth,
                iconBg = ext.skyWash,
                title = "1. Login Teraversa UNSOED",
                subtitle = "Ambil nama lengkap, NIM, prodi, semester, dan jadwal kuliah mingguan.",
                isConnected = teraversaConnected,
                actionLabel = if (teraversaConnected) "Tersinkron" else "Hubungkan",
                onClick = onPickTeraversa
            )

            PortalInitCard(
                icon = Icons.Outlined.CloudSync,
                iconBg = ext.pastelButter,
                title = "2. Login eLDirU (KORI CAS)",
                subtitle = "Ambil daftar mata kuliah aktif dan tugas terbaru. Bisa disinkron ulang kapan saja saat sesi habis.",
                isConnected = eldiruConnected,
                actionLabel = if (eldiruConnected) "Tersinkron" else "Hubungkan",
                onClick = onPickEldiru
            )

            PortalInitCard(
                icon = Icons.Outlined.CameraAlt,
                iconBg = ext.paperMuted,
                title = "Atau Pindai Screenshot KRS",
                subtitle = "Unggah foto KRS atau chat dosen jika sedang ingin input cepat lewat gambar.",
                isConnected = false,
                actionLabel = "Pindai",
                onClick = onPickScanSchedule
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(1.dp, ext.borderWarm, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = ext.slateBlueDeep,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Autentikasi SSO berjalan langsung di halaman resmi UNSOED.",
                    fontSize = 12.sp,
                    color = ext.textSecondary
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NeoButton(
                text = if (connectedCount > 0) "Periksa Kartu Mahasiswa" else "Lanjut Isi Kartu Mahasiswa",
                onClick = onNextToProfile,
                backgroundColor = ext.ink,
                contentColor = PaperCream,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PortalInitCard(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    isConnected: Boolean,
    actionLabel: String,
    onClick: () -> Unit
) {
    val ext = SchedulyyTheme.extendedColors
    val cardBg = if (isConnected) ext.skyWash else Color.White
    val border = if (isConnected) ext.skyBorder else ext.borderWarm

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(cardBg)
            .border(1.dp, border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(iconBg)
                .border(1.dp, ext.borderWarm, RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isConnected) Icons.Outlined.CheckCircle else icon,
                contentDescription = null,
                tint = if (isConnected) ext.slateBlueDeep else ext.ink,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = title,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = ext.ink
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = ext.textSecondary
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (isConnected) Color.White else ext.slateBlueDeep)
                .border(1.dp, if (isConnected) ext.skyBorder else ext.slateBlueDeep, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = actionLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isConnected) ext.slateBlueDeep else Color.White
            )
        }
    }
}

@Composable
private fun OnboardingStepProfile(
    name: String,
    onNameChange: (String) -> Unit,
    nim: String,
    onNimChange: (String) -> Unit,
    major: String,
    onMajorChange: (String) -> Unit,
    university: String,
    onUniversityChange: (String) -> Unit,
    semester: String,
    onSemesterChange: (String) -> Unit,
    selectedColorKey: String,
    onColorChange: (String) -> Unit,
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    val ext = SchedulyyTheme.extendedColors
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PaperCream)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = ext.ink,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Langkah 3 dari 3",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.ink
                    )
                    Text(
                        text = "Atur kartu mahasiswamu",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ext.ink,
                        maxLines = 2
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            CalendarBuddyMascot(
                mood = CalendarBuddyMood.SEMANGAT,
                size = 50.dp,
                capColor = ext.slateBlue
            )
        }

        val previewBg = when (selectedColorKey) {
            "pastelPink" -> ext.pastelPink
            "pastelMint" -> ext.pastelMint
            "pastelSky" -> ext.skyWash
            else -> PaperCream
        }

        IdCard(
            name = name.ifBlank { "Nama Mahasiswa" },
            semester = semester.ifBlank { "1" },
            major = major.ifBlank { "Informatika" },
            nim = nim.ifBlank { "NIM" },
            university = university.ifBlank { "Universitas Jenderal Soedirman" },
            cardColor = previewBg,
            modifier = Modifier.fillMaxWidth()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(PaperCream)
                .border(1.dp, ext.borderWarm, RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Detail Profil KTM",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ext.ink
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "pastelButter" to PaperCream,
                        "pastelSky" to ext.skyWash,
                        "pastelMint" to ext.pastelMint
                    ).forEach { (key, color) ->
                        val isSelected = selectedColorKey == key
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) ext.slateBlueDeep else ext.borderWarm,
                                    shape = CircleShape
                                )
                                .clickable { onColorChange(key) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Nama lengkap") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ext.slateBlueDeep,
                    unfocusedBorderColor = ext.borderWarm,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nim,
                    onValueChange = onNimChange,
                    label = { Text("NIM") },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ext.slateBlueDeep,
                        unfocusedBorderColor = ext.borderWarm,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
                OutlinedTextField(
                    value = semester,
                    onValueChange = onSemesterChange,
                    label = { Text("Semester") },
                    singleLine = true,
                    modifier = Modifier.weight(0.7f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ext.slateBlueDeep,
                        unfocusedBorderColor = ext.borderWarm,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
            }

            OutlinedTextField(
                value = major,
                onValueChange = onMajorChange,
                label = { Text("Program studi") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ext.slateBlueDeep,
                    unfocusedBorderColor = ext.borderWarm,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            OutlinedTextField(
                value = university,
                onValueChange = onUniversityChange,
                label = { Text("Kampus / Universitas") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ext.slateBlueDeep,
                    unfocusedBorderColor = ext.borderWarm,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            NeoButton(
                text = "Masuk ke Beranda",
                onClick = onFinish,
                backgroundColor = ext.ink,
                contentColor = PaperCream,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
