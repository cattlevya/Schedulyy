package com.pemmob.schedulyy.ui.campus

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.pemmob.schedulyy.data.remote.campus.CampusWebExtractors
import com.pemmob.schedulyy.domain.model.CampusPortal
import com.pemmob.schedulyy.ui.components.CalendarBuddyMascot
import com.pemmob.schedulyy.ui.components.CalendarBuddyMood
import com.pemmob.schedulyy.ui.components.CozyCheckbox
import com.pemmob.schedulyy.ui.components.NeoButton
import com.pemmob.schedulyy.ui.components.WavyDivider
import com.pemmob.schedulyy.ui.theme.SchedulyyTheme
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CampusSyncScreen(
    onNavigateBack: () -> Unit,
    onSyncComplete: (savedCount: Int) -> Unit,
    initialMode: String = "picker",
    initialPortal: CampusPortal? = null,
    isOnboarding: Boolean = false,
    viewModel: CampusSyncViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val ext = SchedulyyTheme.extendedColors
    var initialized by rememberSaveable(initialMode, initialPortal) { mutableStateOf(false) }

    LaunchedEffect(initialMode, initialPortal) {
        if (!initialized) {
            initialized = true
            when {
                initialPortal != null -> viewModel.startWebLogin(initialPortal)
                initialMode != "picker" -> viewModel.applyInitialMode(initialMode)
            }
        }
    }

    val skipPicker = initialMode != "picker" || initialPortal != null

    BackHandler(enabled = uiState.step != CampusSyncStep.PICK_PORTAL && !skipPicker) {
        viewModel.backToPortalPicker()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = if (isOnboarding) ScaffoldDefaults.contentWindowInsets else WindowInsets(0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (uiState.step == CampusSyncStep.PICK_PORTAL || skipPicker) onNavigateBack()
                            else viewModel.backToPortalPicker()
                        },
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
                    Text(
                        text = when (uiState.step) {
                            CampusSyncStep.PICK_PORTAL -> "Portal Kampus"
                            CampusSyncStep.WEB_LOGIN -> uiState.selectedPortal.displayName
                            CampusSyncStep.TOKEN_OR_ICAL -> "Token & iCal eLDirU"
                            CampusSyncStep.REVIEW -> "Tinjau Data Kampus"
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ext.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isOnboarding && uiState.step == CampusSyncStep.PICK_PORTAL) {
                    TextButton(onClick = onNavigateBack) {
                        Text(
                            text = "Lewati",
                            fontWeight = FontWeight.Bold,
                            color = ext.slateBlueDeep
                        )
                    }
                } else {
                    CalendarBuddyMascot(
                        mood = if (uiState.sessionExpiredNotice != null) CalendarBuddyMood.TELAT else CalendarBuddyMood.SIAP,
                        size = 40.dp,
                        capColor = ext.skyPowder
                    )
                }
            }

            WavyDivider(color = ext.borderWarm)

            when (uiState.step) {
                CampusSyncStep.PICK_PORTAL -> PortalPickerStep(
                    onPickWebPortal = { viewModel.startWebLogin(it) },
                    onPickTokenOrIcal = { viewModel.openTokenOrIcal() }
                )
                CampusSyncStep.WEB_LOGIN -> PortalWebLoginStep(
                    uiState = uiState,
                    onSwitchUrl = { viewModel.switchWebUrl(it) },
                    onStartExtract = { viewModel.setExtracting(true) },
                    onStopExtract = { viewModel.setExtracting(false) },
                    onSessionExpired = { viewModel.onWebSessionExpiredDetected(uiState.selectedPortal) },
                    onExtractedJson = { json, auto -> viewModel.onWebExtractionReceived(json, auto) },
                    onOpenTokenFallback = { viewModel.openTokenOrIcal() }
                )
                CampusSyncStep.TOKEN_OR_ICAL -> TokenOrIcalStep(
                    uiState = uiState,
                    onTokenChanged = viewModel::onTokenChanged,
                    onIcalChanged = viewModel::onIcalUrlChanged,
                    onSyncToken = viewModel::syncWithEldiruToken,
                    onSyncIcal = viewModel::syncWithEldiruIcal
                )
                CampusSyncStep.REVIEW -> SyncReviewStep(
                    uiState = uiState,
                    onToggleApplyProfile = viewModel::setApplyProfile,
                    onToggleCourse = viewModel::toggleCourse,
                    onToggleTask = viewModel::toggleTask,
                    onConfirmSave = { viewModel.commitSelectedSync(onSyncComplete) }
                )
            }
        }
    }
}

@Composable
private fun PortalPickerStep(
    onPickWebPortal: (CampusPortal) -> Unit,
    onPickTokenOrIcal: () -> Unit
) {
    val ext = SchedulyyTheme.extendedColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(ext.skyWash)
                .border(1.dp, ext.skyBorder, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CalendarBuddyMascot(
                mood = CalendarBuddyMood.KAGUM,
                size = 50.dp,
                capColor = ext.slateBlue
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tarik Jadwal & Tugas UNSOED",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ext.ink
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Teraversa mengisi profil KTM & jadwal kuliah, sedangkan eLDirU menarik tugas terbaru meski sesi kadaluarsa.",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = ext.textSecondary
                )
            }
        }

        PortalChoiceCard(
            icon = Icons.Outlined.CalendarMonth,
            iconBg = ext.skyWash,
            title = CampusPortal.TERAVERSA.displayName,
            badge = "Profil & Jadwal",
            subtitle = CampusPortal.TERAVERSA.subtitle,
            onClick = { onPickWebPortal(CampusPortal.TERAVERSA) }
        )

        PortalChoiceCard(
            icon = Icons.Outlined.CloudSync,
            iconBg = ext.pastelButter,
            title = CampusPortal.ELDIRU.displayName,
            badge = "Sync Tugas",
            subtitle = CampusPortal.ELDIRU.subtitle,
            onClick = { onPickWebPortal(CampusPortal.ELDIRU) }
        )

        PortalChoiceCard(
            icon = Icons.Outlined.School,
            iconBg = ext.pastelMint,
            title = CampusPortal.SIA.displayName,
            badge = "KRS & KTM",
            subtitle = CampusPortal.SIA.subtitle,
            onClick = { onPickWebPortal(CampusPortal.SIA) }
        )

        PortalChoiceCard(
            icon = Icons.Outlined.Key,
            iconBg = ext.paperMuted,
            title = "Token / Feed iCal eLDirU",
            badge = "Tanpa Login Ulang",
            subtitle = "Pakai Moodle Security Key atau URL ekspor kalender .ics dari eLDirU.",
            onClick = onPickTokenOrIcal
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .border(1.dp, ext.borderWarm, RoundedCornerShape(14.dp))
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = ext.slateBlueDeep,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Login berlangsung langsung di halaman resmi UNSOED. Sesi cookie disimpan oleh WebView Android agar sinkronisasi berikutnya lebih cepat.",
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = ext.textSecondary
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun PortalChoiceCard(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    badge: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val ext = SchedulyyTheme.extendedColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(1.dp, ext.borderWarm, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(iconBg)
                .border(1.dp, ext.borderWarm, RoundedCornerShape(13.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = ext.ink, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = ext.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(ext.paperMuted)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = ext.slateBlueDeep
                    )
                }
            }
            Text(
                text = subtitle,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = ext.textSecondary
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun PortalWebLoginStep(
    uiState: CampusSyncUiState,
    onSwitchUrl: (String) -> Unit,
    onStartExtract: () -> Unit,
    onStopExtract: () -> Unit,
    onSessionExpired: () -> Unit,
    onExtractedJson: (String, Boolean) -> Unit,
    onOpenTokenFallback: () -> Unit
) {
    val ext = SchedulyyTheme.extendedColors
    val scope = rememberCoroutineScope()
    var pageProgress by remember { mutableIntStateOf(0) }
    var currentUrl by remember { mutableStateOf(uiState.activeWebUrl) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var autoExtractedForUrl by remember { mutableStateOf<String?>(null) }
    var lastExtractWasAuto by remember { mutableStateOf(false) }
    var casRedirectAttempted by remember { mutableStateOf(false) }
    var mainFrameError by remember { mutableStateOf(false) }

    val currentPortal by rememberUpdatedState(uiState.selectedPortal)
    val latestOnStartExtract by rememberUpdatedState(onStartExtract)
    val latestOnStopExtract by rememberUpdatedState(onStopExtract)
    val latestOnSessionExpired by rememberUpdatedState(onSessionExpired)
    val latestOnExtractedJson by rememberUpdatedState(onExtractedJson)

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                removeJavascriptInterface("SchedulyyBridge")
                webViewClient = WebViewClient()
                webChromeClient = null
                (parent as? ViewGroup)?.removeView(this)
                destroy()
            }
            webViewRef = null
        }
    }

    Column(modifier = Modifier.fillMaxSize().imePadding()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(2f)
                .background(ext.paperMuted)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = currentUrl,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ext.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (uiState.selectedPortal == CampusPortal.ELDIRU) {
                    Text(
                        text = "KORI Login",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ext.ink,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(ext.pastelButter)
                            .clickable {
                                autoExtractedForUrl = null
                                casRedirectAttempted = false
                                onSwitchUrl(CampusPortal.ELDIRU_CAS_LOGIN_URL)
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Token / iCal",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ext.slateBlueDeep,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ext.skyWash)
                        .clickable(onClick = onOpenTokenFallback)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, ext.borderWarm, CircleShape)
                        .clickable {
                            autoExtractedForUrl = null
                            casRedirectAttempted = false
                            webViewRef?.reload()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Muat ulang",
                        tint = ext.ink,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        if (uiState.sessionExpiredNotice != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ext.pastelButter)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CalendarBuddyMascot(mood = CalendarBuddyMood.TELAT, size = 30.dp, capColor = ext.alertRoseBg)
                Text(
                    text = uiState.sessionExpiredNotice,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ext.ink,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (pageProgress in 1..99) {
            LinearProgressIndicator(
                progress = { pageProgress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = ext.slateBlueDeep,
                trackColor = ext.paperMuted
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clipToBounds()
        ) {
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        val webView = this
                        CookieManager.getInstance().apply {
                            setAcceptCookie(true)
                            setAcceptThirdPartyCookies(webView, true)
                        }
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.loadsImagesAutomatically = true
                        addJavascriptInterface(
                            object {
                                @JavascriptInterface
                                fun onExtracted(json: String) {
                                    scope.launch {
                                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                            CookieManager.getInstance().flush()
                                        }
                                        latestOnExtractedJson(json, lastExtractWasAuto)
                                    }
                                }
                            },
                            "SchedulyyBridge"
                        )
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                pageProgress = newProgress
                            }
                        }
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val scheme = request?.url?.scheme?.lowercase().orEmpty()
                                return scheme != "http" && scheme != "https"
                            }

                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                mainFrameError = false
                                super.onPageStarted(view, url, favicon)
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                super.onReceivedError(view, request, error)
                                if (request?.isForMainFrame == true) {
                                    mainFrameError = true
                                    latestOnStopExtract()
                                }
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                val loadedUrl = url ?: return
                                currentUrl = loadedUrl
                                if (mainFrameError) {
                                    latestOnStopExtract()
                                    return
                                }
                                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                                    CookieManager.getInstance().flush()
                                }

                                // Step 1 of Nomi SSO flow: after logging into account.unsoed.ac.id, chain straight into Teraversa OAuth redirect.
                                if (currentPortal == CampusPortal.TERAVERSA &&
                                    loadedUrl.contains("account.unsoed.ac.id/user/", ignoreCase = true)
                                ) {
                                    autoExtractedForUrl = null
                                    view?.loadUrl(CampusPortal.TERAVERSA_REDIRECT_URL)
                                    return
                                }

                                // Auto-extract on authenticated portal landing so users do not hunt for manual buttons.
                                if (currentPortal == CampusPortal.TERAVERSA &&
                                    CampusWebExtractors.isTeraversaHomeUrl(loadedUrl) &&
                                    autoExtractedForUrl != loadedUrl
                                ) {
                                    autoExtractedForUrl = loadedUrl
                                    lastExtractWasAuto = true
                                    latestOnStartExtract()
                                    view?.evaluateJavascript(CampusWebExtractors.TERAVERSA_EXTRACTOR_JS, null)
                                    return
                                }

                                if (currentPortal == CampusPortal.ELDIRU) {
                                    if (CampusWebExtractors.isEldiruLoginRedirectUrl(loadedUrl)) {
                                        latestOnSessionExpired()
                                        if (!casRedirectAttempted &&
                                            loadedUrl.contains("eldiru.unsoed.ac.id/login", ignoreCase = true) &&
                                            !loadedUrl.contains("authCAS=CAS", ignoreCase = true)
                                        ) {
                                            casRedirectAttempted = true
                                            view?.loadUrl(CampusPortal.ELDIRU_CAS_LOGIN_URL)
                                        }
                                        return
                                    }
                                    if (CampusWebExtractors.isEldiruAuthenticatedUrl(loadedUrl) &&
                                        autoExtractedForUrl != loadedUrl
                                    ) {
                                        autoExtractedForUrl = loadedUrl
                                        lastExtractWasAuto = true
                                        latestOnStartExtract()
                                        view?.evaluateJavascript(CampusWebExtractors.ELDIRU_EXTRACTOR_JS, null)
                                    }
                                }
                            }
                        }
                        tag = uiState.activeWebUrl to uiState.webLoadNonce
                        loadUrl(uiState.activeWebUrl)
                        webViewRef = this
                    }
                },
                update = { view ->
                    val targetKey = uiState.activeWebUrl to uiState.webLoadNonce
                    if (view.tag != targetKey) {
                        view.tag = targetKey
                        autoExtractedForUrl = null
                        casRedirectAttempted = false
                        view.loadUrl(uiState.activeWebUrl)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(1.dp, ext.borderWarm)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (uiState.errorMessage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ext.alertRoseCard)
                        .border(1.dp, ext.alertRoseBorder, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CalendarBuddyMascot(mood = CalendarBuddyMood.GAGAL, size = 34.dp)
                    Text(
                        text = uiState.errorMessage,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = ext.danger,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Text(
                    text = when (uiState.selectedPortal) {
                        CampusPortal.TERAVERSA ->
                            "Masuk memakai UNSOED Account. Setelah beranda Teraversa terbuka, profil KTM & jadwal kuliah ditarik otomatis."
                        CampusPortal.ELDIRU ->
                            "Jika sesi masih aktif, tugas terbaru langsung ditarik. Jika diminta login KORI CAS, masuk sekali dan tunggu sebentar."
                        CampusPortal.SIA ->
                            "Masuk akun SSO UNSOED lalu buka halaman Jadwal KRS, kemudian ketuk tombol di bawah."
                    },
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = ext.textSecondary
                )
            }

            NeoButton(
                text = if (uiState.isLoading) "Membaca data portal..." else "Ambil Data Sekarang",
                enabled = !uiState.isLoading,
                backgroundColor = ext.slateBlueDeep,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    val webView = webViewRef ?: return@NeoButton
                    lastExtractWasAuto = false
                    onStartExtract()
                    val script = when {
                        currentUrl.contains("eldiru", ignoreCase = true) ||
                            uiState.selectedPortal == CampusPortal.ELDIRU -> CampusWebExtractors.ELDIRU_EXTRACTOR_JS
                        currentUrl.contains("teraversa", ignoreCase = true) ||
                            uiState.selectedPortal == CampusPortal.TERAVERSA -> CampusWebExtractors.TERAVERSA_EXTRACTOR_JS
                        else -> CampusWebExtractors.SIA_TABLE_EXTRACTOR_JS
                    }
                    webView.evaluateJavascript(script, null)
                }
            )
        }
    }
}

@Composable
private fun TokenOrIcalStep(
    uiState: CampusSyncUiState,
    onTokenChanged: (String) -> Unit,
    onIcalChanged: (String) -> Unit,
    onSyncToken: () -> Unit,
    onSyncIcal: () -> Unit
) {
    val ext = SchedulyyTheme.extendedColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (uiState.errorMessage != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ext.alertRoseCard)
                    .border(1.dp, ext.alertRoseBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CalendarBuddyMascot(mood = CalendarBuddyMood.GAGAL, size = 38.dp)
                Text(
                    text = uiState.errorMessage,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = ext.danger
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White)
                .border(1.dp, ext.borderWarm, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "1. Link Kalender iCal eLDirU",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = ext.ink
            )
            Text(
                text = "Buka eLDirU > Kalender > Ekspor Kalender > pilih Semua Acara & Minggu Terdekat > Dapatkan URL kalender, lalu tempel di sini.",
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = ext.textSecondary
            )
            OutlinedTextField(
                value = uiState.icalUrlInput,
                onValueChange = onIcalChanged,
                placeholder = { Text("https://eldiru.unsoed.ac.id/calendar/export_execute.php?...", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ext.slateBlueDeep,
                    unfocusedBorderColor = ext.borderWarm
                )
            )
            NeoButton(
                text = if (uiState.isLoading) "Mengunduh kalender..." else "Tarik Tugas dari Link iCal",
                enabled = !uiState.isLoading,
                backgroundColor = ext.slateBlueDeep,
                modifier = Modifier.fillMaxWidth(),
                onClick = onSyncIcal
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White)
                .border(1.dp, ext.borderWarm, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "2. Moodle Web Service Token",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = ext.ink
            )
            Text(
                text = "Tarik mata kuliah yang diikuti dan daftar tenggat tugas melalui token keamanan Moodle eLDirU.",
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = ext.textSecondary
            )
            OutlinedTextField(
                value = uiState.tokenInput,
                onValueChange = onTokenChanged,
                placeholder = { Text("Tempel token 32 karakter eLDirU...", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ext.slateBlueDeep,
                    unfocusedBorderColor = ext.borderWarm
                )
            )
            NeoButton(
                text = if (uiState.isLoading) "Menghubungkan eLDirU..." else "Tarik via Token eLDirU",
                enabled = !uiState.isLoading,
                backgroundColor = ext.skyWash,
                contentColor = ext.ink,
                modifier = Modifier.fillMaxWidth(),
                onClick = onSyncToken
            )
        }
    }
}

@Composable
private fun SyncReviewStep(
    uiState: CampusSyncUiState,
    onToggleApplyProfile: (Boolean) -> Unit,
    onToggleCourse: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onConfirmSave: () -> Unit
) {
    val ext = SchedulyyTheme.extendedColors
    val bundle = uiState.bundle ?: return
    val dateFmt = remember { DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale("id")) }

    val selectedCount = bundle.courses.count { it.selected } + bundle.tasks.count { it.selected }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(ext.skyWash)
                        .border(1.dp, ext.skyBorder, RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CalendarBuddyMascot(
                        mood = CalendarBuddyMood.BANGGA,
                        size = 46.dp,
                        capColor = ext.slateBlue
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Data siap disimpan dari ${bundle.portal.displayName}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ext.ink
                        )
                        Text(
                            text = "${bundle.courses.size} mata kuliah · ${bundle.tasks.size} tugas ditemukan",
                            fontSize = 12.sp,
                            color = ext.textSecondary
                        )
                    }
                }
            }

            if (bundle.profile != null) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(1.dp, ext.borderWarm, RoundedCornerShape(16.dp))
                            .clickable { onToggleApplyProfile(!uiState.applyProfile) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Perbarui Kartu Mahasiswa",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ext.ink
                            )
                            Text(
                                text = listOfNotNull(
                                    bundle.profile.name,
                                    bundle.profile.nim,
                                    bundle.profile.major,
                                    bundle.profile.semester?.let { "Sem $it" }
                                ).joinToString(" · ").ifBlank { bundle.profile.university },
                                fontSize = 12.sp,
                                color = ext.textSecondary
                            )
                        }
                        CozyCheckbox(
                            checked = uiState.applyProfile,
                            onCheckedChange = onToggleApplyProfile,
                            contentDescription = "Terapkan ke Kartu Mahasiswa"
                        )
                    }
                }
            }

            if (bundle.courses.isNotEmpty()) {
                item {
                    Text(
                        text = "Mata Kuliah & Jadwal (${bundle.courses.size})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ext.slateBlueDeep,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(bundle.courses, key = { it.id }) { course ->
                    val scheduleText = listOfNotNull(
                        course.code,
                        course.classGroup?.let { "Kls $it" },
                        dayIntToLabel(course.dayOfWeek),
                        if (course.startTime != null && course.endTime != null) "${course.startTime}-${course.endTime}" else null,
                        course.room
                    ).joinToString(" · ").ifBlank { "Terhubung ke folder Kuliah" }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .border(1.dp, ext.borderWarm, RoundedCornerShape(14.dp))
                            .clickable { onToggleCourse(course.id) }
                            .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = course.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = ext.ink,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = scheduleText,
                                fontSize = 12.sp,
                                color = ext.textSecondary
                            )
                        }
                        CozyCheckbox(
                            checked = course.selected,
                            onCheckedChange = { onToggleCourse(course.id) },
                            contentDescription = course.name
                        )
                    }
                }
            }

            if (bundle.tasks.isNotEmpty()) {
                item {
                    Text(
                        text = "Tugas & Tenggat (${bundle.tasks.size})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ext.slateBlueDeep,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(bundle.tasks, key = { it.id }) { task ->
                    val deadlineText = task.deadlineEpochMs?.let {
                        Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).format(dateFmt)
                    }
                    val sub = listOfNotNull(task.courseName, deadlineText)
                        .joinToString(" · ")
                        .ifBlank { "Tanpa tenggat waktu" }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .border(1.dp, ext.borderWarm, RoundedCornerShape(14.dp))
                            .clickable { onToggleTask(task.id) }
                            .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = ext.ink,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = sub,
                                fontSize = 12.sp,
                                color = ext.textSecondary
                            )
                        }
                        CozyCheckbox(
                            checked = task.selected,
                            onCheckedChange = { onToggleTask(task.id) },
                            contentDescription = task.title
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .border(1.dp, ext.borderWarm)
                .padding(16.dp)
        ) {
            if (uiState.isSaving) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ext.slateBlueDeep, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Menyimpan ke Schedulyy...", fontWeight = FontWeight.Bold, color = ext.ink)
                }
            } else {
                NeoButton(
                    text = "Simpan ke Schedulyy ($selectedCount)",
                    enabled = selectedCount > 0 || (uiState.applyProfile && bundle.profile != null),
                    backgroundColor = ext.slateBlueDeep,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onConfirmSave
                )
            }
        }
    }
}

private fun dayIntToLabel(day: Int?): String? = when (day) {
    1 -> "Senin"
    2 -> "Selasa"
    3 -> "Rabu"
    4 -> "Kamis"
    5 -> "Jumat"
    6 -> "Sabtu"
    7 -> "Minggu"
    else -> null
}
