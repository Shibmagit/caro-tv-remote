package com.uistb.remote.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsInputAntenna
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.uistb.remote.adb.DiscoveredBox
import com.uistb.remote.bt.BtConnectionStatus
import com.uistb.remote.ir.NecIrEncoder
import com.uistb.remote.model.RemoteButton
import com.uistb.remote.model.UiStbButtons
import com.uistb.remote.ui.components.AirMouseCard
import com.uistb.remote.ui.components.AmbientBackdrop
import com.uistb.remote.ui.components.FullScreenPointerOverlay
import com.uistb.remote.ui.components.KeyboardInputDialog
import com.uistb.remote.ui.components.LocalAmbientBackdropLayer
import com.uistb.remote.ui.components.LocalAmbientRootCoords
import com.uistb.remote.ui.components.LocalPageBackdropLayer
import com.uistb.remote.ui.components.LocalPageRootCoords
import com.uistb.remote.ui.components.SpringHoldButton
import com.uistb.remote.ui.components.ThemedPanel
import com.uistb.remote.ui.components.TouchpadCard
import com.uistb.remote.ui.components.VoiceListeningDialog
import com.uistb.remote.ui.components.captureGlassBackdrop
import com.uistb.remote.ui.components.liveLiquidGlass
import com.uistb.remote.ui.components.progressiveBlurStrip
import com.uistb.remote.ui.theme.LocalRemoteVisualTokens
import kotlin.math.roundToInt

private enum class AppPage(val isRootTab: Boolean, val dockIndex: Int) {
    REMOTE(true, 0),
    POINTER(true, 1),
    TOOLS(true, 2),
    SETTINGS(true, 3),
    MEDIA(false, -1),
    NUMPAD(false, -1),
    SHORTCUTS(false, -1),
    HEX_CODES(false, -1),
    SETTINGS_DETAIL(false, -1)
}

private enum class PointerMode {
    TOUCHPAD,
    AIR_MOUSE
}

@Composable
fun RemoteScreen(viewModel: RemoteViewModel) {
    val state by viewModel.uiState.collectAsState()
    val btStatus by viewModel.btStatus.collectAsState()
    val airStatus by viewModel.airMouseStatus.collectAsState()
    val tokens = LocalRemoteVisualTokens.current

    val context = LocalContext.current
    var currentPage by remember { mutableStateOf(AppPage.REMOTE) }
    var parentPage by remember { mutableStateOf(AppPage.REMOTE) }
    var activeSettingsSection by remember { mutableStateOf(SettingsSection.APPEARANCE) }
    var pointerMode by remember { mutableStateOf(PointerMode.TOUCHPAD) }
    var showFullScreenPointer by remember { mutableStateOf(false) }
    var showConnectionSheet by remember { mutableStateOf(false) }
    var showNetworkDialog by remember { mutableStateOf(false) }
    var showBluetoothDialog by remember { mutableStateOf(false) }
    var showKeyboardDialog by remember { mutableStateOf(false) }

    fun navigateToSubPage(page: AppPage, from: AppPage = currentPage) {
        viewModel.performButtonHaptic()
        if (from.isRootTab) parentPage = from
        currentPage = page
    }

    fun navigateBack() {
        viewModel.performButtonHaptic()
        currentPage = when {
            currentPage == AppPage.SETTINGS_DETAIL -> AppPage.SETTINGS
            !currentPage.isRootTab -> parentPage
            else -> AppPage.REMOTE
        }
    }

    BackHandler(enabled = showFullScreenPointer || !currentPage.isRootTab) {
        if (showFullScreenPointer) {
            showFullScreenPointer = false
        } else {
            navigateBack()
        }
    }

    DisposableEffect(currentPage, pointerMode, state.mode, state.settings.shibmaBridgeEnabled, context) {
        val wantAirMouse = currentPage == AppPage.POINTER && pointerMode == PointerMode.AIR_MOUSE
        if (wantAirMouse) {
            val started = viewModel.startAirMouse()
            if (!started) {
                viewModel.stopAirMouse()
            }
        } else {
            viewModel.stopAirMouse()
            if (currentPage != AppPage.POINTER && state.isDragHeld) {
                viewModel.setDragHeld(false)
            }
        }

        val owner = context as? LifecycleOwner
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> viewModel.stopAirMouse()
                Lifecycle.Event.ON_RESUME -> {
                    if (currentPage == AppPage.POINTER && pointerMode == PointerMode.AIR_MOUSE) {
                        viewModel.startAirMouse()
                    }
                }
                else -> Unit
            }
        }
        owner?.lifecycle?.addObserver(observer)
        onDispose {
            owner?.lifecycle?.removeObserver(observer)
            viewModel.stopAirMouse()
        }
    }

    val btPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.initAndRefreshBluetooth()
        showBluetoothDialog = true
    }

    val fallbackSpeechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()
            if (spoken.isNotBlank()) {
                viewModel.handleRecognizedSpeech(spoken)
            }
        }
    }

    fun launchSystemSpeechPrompt() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to type on CARO TV")
        }
        runCatching { fallbackSpeechLauncher.launch(intent) }.onFailure {
            viewModel.showNotice(
                title = "Voice Recognition Unavailable",
                message = "No speech recognition service is available on this phone. Use the Keyboard button to type.",
                isError = false
            )
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startLiveVoiceInput { launchSystemSpeechPrompt() }
        } else {
            launchSystemSpeechPrompt()
        }
    }

    fun triggerVoiceTyping() {
        viewModel.performButtonHaptic()
        val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (hasMic) {
            viewModel.startLiveVoiceInput { launchSystemSpeechPrompt() }
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun requestBluetoothDevicesDialog() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !btStatus.hasPermission) {
            btPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.BLUETOOTH_ADVERTISE
                )
            )
        } else {
            viewModel.initAndRefreshBluetooth()
            showBluetoothDialog = true
        }
    }

    val ambientLayer = rememberGraphicsLayer()
    val pageLayer = rememberGraphicsLayer()
    var ambientCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var pageCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val captureGlassLayers = tokens.isGlass && !tokens.reduceDynamicBlur

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // When immersive mode hides the nav bar, navBarBottom is 0.dp so the dock sits flush near the bottom edge.
    // When visible (user preference or OEM lock), add just 4.dp above the system bar so it never hovers awkwardly high.
    val dockBottomPadding = if (navBarBottom > 0.dp) navBarBottom + 4.dp else 12.dp
    val showDock = currentPage.isRootTab
    val contentPadding = PaddingValues(
        start = 14.dp,
        end = 14.dp,
        top = statusTop + 74.dp,
        bottom = if (showDock) dockBottomPadding + 80.dp else navBarBottom + 24.dp
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Layer 0: Ambient backdrop
        Box(
            modifier = if (captureGlassLayers) {
                Modifier
                    .fillMaxSize()
                    .captureGlassBackdrop(ambientLayer) { ambientCoords = it }
            } else {
                Modifier.fillMaxSize()
            }
        ) {
            AmbientBackdrop()
        }

        // Layer 1: Active page content
        CompositionLocalProvider(
            LocalAmbientBackdropLayer provides if (captureGlassLayers) ambientLayer else null,
            LocalAmbientRootCoords provides if (captureGlassLayers) ambientCoords else null
        ) {
            Box(
                modifier = if (captureGlassLayers) {
                    Modifier
                        .fillMaxSize()
                        .captureGlassBackdrop(pageLayer) { pageCoords = it }
                } else {
                    Modifier.fillMaxSize()
                }
            ) {
                AnimatedContent(
                    targetState = Pair(currentPage, activeSettingsSection),
                    transitionSpec = {
                        fadeIn(spring(stiffness = Spring.StiffnessMedium)) togetherWith
                            fadeOut(spring(stiffness = Spring.StiffnessMedium))
                    },
                    label = "page_content",
                    modifier = Modifier.fillMaxSize()
                ) { (page, section) ->
                    when (page) {
                        AppPage.REMOTE -> MainRemoteTab(
                            state = state,
                            viewModel = viewModel,
                            contentPadding = contentPadding,
                            onOpenMedia = { navigateToSubPage(AppPage.MEDIA, AppPage.REMOTE) },
                            onOpenNumpad = { navigateToSubPage(AppPage.NUMPAD, AppPage.REMOTE) }
                        )
                        AppPage.POINTER -> PointerTab(
                            state = state,
                            viewModel = viewModel,
                            pointerMode = pointerMode,
                            airStatus = airStatus,
                            contentPadding = contentPadding,
                            onPointerModeChange = { next ->
                                viewModel.performButtonHaptic()
                                pointerMode = next
                                if (next == PointerMode.TOUCHPAD) viewModel.onTouchpadSelected()
                            },
                            onExpandFullScreen = {
                                viewModel.performButtonHaptic()
                                showFullScreenPointer = true
                            },
                            onVoiceType = { triggerVoiceTyping() },
                            onOpenKeyboard = { showKeyboardDialog = true }
                        )
                        AppPage.TOOLS -> ToolsHomeTab(
                            state = state,
                            contentPadding = contentPadding,
                            onOpenMedia = { navigateToSubPage(AppPage.MEDIA, AppPage.TOOLS) },
                            onOpenNumpad = { navigateToSubPage(AppPage.NUMPAD, AppPage.TOOLS) },
                            onOpenShortcuts = { navigateToSubPage(AppPage.SHORTCUTS, AppPage.TOOLS) },
                            onOpenHexCodes = { navigateToSubPage(AppPage.HEX_CODES, AppPage.TOOLS) },
                            onOpenConnection = {
                                viewModel.performButtonHaptic()
                                showConnectionSheet = true
                            }
                        )
                        AppPage.SETTINGS -> SettingsHomeTab(
                            state = state,
                            contentPadding = contentPadding,
                            onOpenSection = { sec ->
                                activeSettingsSection = sec
                                navigateToSubPage(AppPage.SETTINGS_DETAIL, AppPage.SETTINGS)
                            },
                            onOpenConnectionSheet = {
                                viewModel.performButtonHaptic()
                                showConnectionSheet = true
                            }
                        )
                        AppPage.MEDIA -> MediaPage(
                            state = state,
                            viewModel = viewModel,
                            contentPadding = contentPadding
                        )
                        AppPage.NUMPAD -> NumpadPage(
                            state = state,
                            viewModel = viewModel,
                            contentPadding = contentPadding
                        )
                        AppPage.SHORTCUTS -> ShortcutsPage(
                            state = state,
                            viewModel = viewModel,
                            contentPadding = contentPadding
                        )
                        AppPage.HEX_CODES -> HexCodesPage(
                            viewModel = viewModel,
                            contentPadding = contentPadding
                        )
                        AppPage.SETTINGS_DETAIL -> SettingsDetailPage(
                            section = section,
                            state = state,
                            viewModel = viewModel,
                            contentPadding = contentPadding,
                            onOpenConnectionSheet = {
                                viewModel.performButtonHaptic()
                                showConnectionSheet = true
                            }
                        )
                    }
                }
            }
        }

        // Layer 2: Progressive blur strips + compact single-row top bar + floating dock
        CompositionLocalProvider(
            LocalAmbientBackdropLayer provides if (captureGlassLayers) ambientLayer else null,
            LocalAmbientRootCoords provides if (captureGlassLayers) ambientCoords else null,
            LocalPageBackdropLayer provides if (captureGlassLayers) pageLayer else null,
            LocalPageRootCoords provides if (captureGlassLayers) pageCoords else null
        ) {
            if (captureGlassLayers && tokens.progressiveBlur) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(statusTop + 82.dp)
                        .align(Alignment.TopCenter)
                        .progressiveBlurStrip(
                            isTop = true,
                            blurRadius = (tokens.glassBlurRadiusDp * 1.4f + 4f).dp,
                            enabled = true
                        )
                )
                if (showDock) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dockBottomPadding + 78.dp)
                            .align(Alignment.BottomCenter)
                            .progressiveBlurStrip(
                                isTop = false,
                                blurRadius = (tokens.glassBlurRadiusDp * 1.4f + 4f).dp,
                                enabled = true
                            )
                    )
                }
            }

            // Single sleek floating top capsule
            ThemedPanel(
                shape = RoundedCornerShape(24.dp),
                elevated = true,
                usePageBackdrop = true,
                cornerRadiusHint = 24.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                if (currentPage.isRootTab) {
                    RootTopBarContent(
                        state = state,
                        btStatus = btStatus,
                        onOpenConnection = {
                            viewModel.performButtonHaptic()
                            showConnectionSheet = true
                        },
                        onVoiceType = { triggerVoiceTyping() },
                        onOpenKeyboard = { showKeyboardDialog = true }
                    )
                } else {
                    val subTitle = when (currentPage) {
                        AppPage.MEDIA -> "Media & Colors"
                        AppPage.NUMPAD -> "Number Pad"
                        AppPage.SHORTCUTS -> "TV Shortcuts"
                        AppPage.HEX_CODES -> "IR Hex Codes"
                        AppPage.SETTINGS_DETAIL -> activeSettingsSection.title
                        else -> "CARO TV"
                    }
                    SubPageTopBarContent(
                        title = subTitle,
                        showInputActions = currentPage != AppPage.SETTINGS_DETAIL,
                        mode = state.mode,
                        onBack = { navigateBack() },
                        onOpenConnection = {
                            viewModel.performButtonHaptic()
                            showConnectionSheet = true
                        },
                        onVoiceType = { triggerVoiceTyping() },
                        onOpenKeyboard = { showKeyboardDialog = true }
                    )
                }
            }

            if (showDock) {
                FloatingBottomDock(
                    selectedTab = currentPage.dockIndex,
                    onSelectTab = { idx ->
                        val nextPage = when (idx) {
                            0 -> AppPage.REMOTE
                            1 -> AppPage.POINTER
                            2 -> AppPage.TOOLS
                            else -> AppPage.SETTINGS
                        }
                        if (currentPage != nextPage) {
                            viewModel.performButtonHaptic()
                            currentPage = nextPage
                        } else {
                            viewModel.performButtonHaptic()
                        }
                    },
                    onTickHaptic = { viewModel.performButtonHaptic() },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = dockBottomPadding)
                )
            }
        }
    }

    if (showFullScreenPointer && currentPage == AppPage.POINTER) {
        FullScreenPointerOverlay(
            isAirMouse = pointerMode == PointerMode.AIR_MOUSE,
            mode = state.mode,
            bridgeEnabled = state.settings.shibmaBridgeEnabled,
            bridgePort = state.settings.shibmaBridgePort,
            airStatus = airStatus,
            touchpadSensitivity = state.settings.touchpadSensitivity,
            airSensitivity = state.settings.airMouseSensitivity,
            scrollSpeed = state.settings.scrollSpeed,
            hapticsEnabled = state.settings.touchpadHapticsEnabled,
            isDragHeld = state.isDragHeld,
            onSwitchPointerMode = { toAir ->
                viewModel.performButtonHaptic()
                pointerMode = if (toAir) PointerMode.AIR_MOUSE else PointerMode.TOUCHPAD
                if (!toAir) viewModel.onTouchpadSelected()
            },
            onExitFullScreen = {
                viewModel.performButtonHaptic()
                showFullScreenPointer = false
            },
            onTogglePause = { viewModel.toggleAirMousePause() },
            onRecenter = { viewModel.recenterAirMouse() },
            onToggleDragHeld = { viewModel.toggleDragHeld() },
            onDoubleTapDragChange = { held -> viewModel.setDragHeld(held) },
            onMove = { dx, dy -> viewModel.sendMouseMove(dx, dy) },
            onDragEnd = { viewModel.resetMouseQueue() },
            onClick = {
                if (pointerMode == PointerMode.AIR_MOUSE) viewModel.sendAirMouseClick() else viewModel.sendMouseClick()
            },
            onRightClick = { viewModel.sendAirMouseBackClick() },
            onHomeGesture = { viewModel.sendGestureAction("home") },
            onScroll = { delta -> viewModel.sendMouseScroll(delta) },
            onHorizontalScroll = { dx -> viewModel.sendHorizontalScroll(dx) },
            onScrollHoldStart = { dir -> viewModel.startScrollHold(dir) },
            onScrollHoldEnd = { viewModel.stopScrollHold() },
            onVoiceType = { triggerVoiceTyping() },
            onOpenKeyboard = { showKeyboardDialog = true }
        )
    }

    if (showConnectionSheet) {
        ConnectionModeDialog(
            state = state,
            btStatus = btStatus,
            onDismiss = { showConnectionSheet = false },
            onSelectMode = { mode ->
                if (mode == TransportMode.BLUETOOTH_HID && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !btStatus.hasPermission) {
                    showConnectionSheet = false
                    requestBluetoothDevicesDialog()
                } else {
                    viewModel.setMode(mode)
                }
            },
            onToggleAdbConnection = {
                if (state.isConnected) viewModel.disconnectAdb() else viewModel.connectAdb()
            },
            onOpenWifiScanner = {
                showConnectionSheet = false
                showNetworkDialog = true
            },
            onOpenBluetoothDevices = {
                showConnectionSheet = false
                requestBluetoothDevicesDialog()
            }
        )
    }

    if (showKeyboardDialog) {
        KeyboardInputDialog(
            mode = state.mode,
            voiceTextDraft = state.voiceTextDraft,
            onVoiceDraftConsumed = { viewModel.consumeVoiceDraft() },
            onOpenVoiceTyping = { triggerVoiceTyping() },
            onDismiss = { showKeyboardDialog = false },
            onSendText = { txt, enter -> viewModel.sendText(txt, enter) },
            onBackspace = { viewModel.sendBackspace() }
        )
    }

    if (state.isVoiceListening) {
        VoiceListeningDialog(
            partialText = state.voicePartialText,
            mode = state.mode,
            onStop = { viewModel.stopLiveVoiceInput() },
            onCancel = { viewModel.cancelLiveVoiceInput() }
        )
    }

    if (showNetworkDialog) {
        NetworkSettingsDialog(
            initialHost = state.settings.host,
            initialPort = state.settings.port,
            isScanning = state.isScanningLan,
            scanMessage = state.lanScanMessage,
            discoveredBoxes = state.discoveredBoxes,
            onScanLan = { viewModel.scanLanForBoxes() },
            onDismiss = { showNetworkDialog = false },
            onSave = { host, port ->
                showNetworkDialog = false
                viewModel.updateTarget(host, port)
            }
        )
    }

    if (showBluetoothDialog) {
        BluetoothDevicesDialog(
            btStatus = btStatus,
            onDismiss = { showBluetoothDialog = false },
            onRefresh = { viewModel.initAndRefreshBluetooth() },
            onDisconnect = { viewModel.disconnectBluetooth() },
            onConnectDevice = { mac ->
                viewModel.connectBluetoothDevice(mac)
                showBluetoothDialog = false
            }
        )
    }

    state.activeNotice?.let { notice ->
        AppNoticeDialog(
            notice = notice,
            onDismiss = { viewModel.dismissNotice() },
            onPrimaryAction = { action ->
                viewModel.dismissNotice()
                when (action) {
                    NoticeAction.SWITCH_TO_WIFI_ADB -> viewModel.setMode(TransportMode.WIFI_ADB)
                    NoticeAction.OPEN_WIFI_DIALOG -> showNetworkDialog = true
                    NoticeAction.OPEN_BT_DIALOG -> requestBluetoothDevicesDialog()
                    NoticeAction.TRIGGER_IR_MOUSE_TOGGLE -> viewModel.press(UiStbButtons.MOUSE_TOGGLE)
                }
            }
        )
    }
}

@Composable
private fun RootTopBarContent(
    state: RemoteUiState,
    btStatus: BtConnectionStatus,
    onOpenConnection: () -> Unit,
    onVoiceType: () -> Unit,
    onOpenKeyboard: () -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current
    val indicatorColor = when {
        state.mode == TransportMode.WIFI_ADB && state.isConnected -> Color(0xFF4ADE80)
        state.mode == TransportMode.BLUETOOTH_HID && btStatus.connectedDeviceName != null -> Color(0xFF4ADE80)
        state.mode == TransportMode.IR_BLASTER -> tokens.accent
        else -> Color(0xFFF59E0B)
    }
    val modeShort = when (state.mode) {
        TransportMode.WIFI_ADB -> if (state.isConnected) "Wi-Fi Live" else "Wi-Fi"
        TransportMode.BLUETOOTH_HID -> if (btStatus.connectedDeviceName != null) "BT Live" else "BT"
        TransportMode.IR_BLASTER -> "IR"
    }
    val modeIcon = when (state.mode) {
        TransportMode.WIFI_ADB -> Icons.Default.Wifi
        TransportMode.BLUETOOTH_HID -> if (btStatus.connectedDeviceName != null) Icons.Default.BluetoothConnected else Icons.Default.Bluetooth
        TransportMode.IR_BLASTER -> Icons.Default.SettingsInputAntenna
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(indicatorColor)
        )
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "CARO TV",
                fontWeight = FontWeight.Bold,
                letterSpacing = if (tokens.isNothing) 1.2.sp else 0.4.sp,
                fontFamily = tokens.fontFamily,
                fontSize = 15.sp,
                maxLines = 1
            )
            Text(
                state.lastCodeText.ifBlank { state.statusText },
                fontSize = 10.5.sp,
                fontFamily = tokens.fontFamily,
                color = if (state.lastCodeText.isNotBlank()) tokens.accent
                else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(6.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(indicatorColor.copy(alpha = 0.16f))
                .border(0.8.dp, indicatorColor.copy(alpha = 0.45f), RoundedCornerShape(50))
                .clickable(onClick = onOpenConnection)
                .padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(modeIcon, contentDescription = "Connection Mode", tint = indicatorColor, modifier = Modifier.size(13.dp))
            Text(
                modeShort,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = tokens.fontFamily,
                color = indicatorColor,
                maxLines = 1
            )
        }
        IconButton(onClick = onVoiceType, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Mic, contentDescription = "Voice Type", tint = tokens.accent, modifier = Modifier.size(20.dp))
        }
        IconButton(onClick = onOpenKeyboard, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.Keyboard, contentDescription = "Open Keyboard", modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SubPageTopBarContent(
    title: String,
    showInputActions: Boolean,
    mode: TransportMode,
    onBack: () -> Unit,
    onOpenConnection: () -> Unit,
    onVoiceType: () -> Unit,
    onOpenKeyboard: () -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(38.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Spacer(Modifier.width(4.dp))
        Text(
            title,
            fontWeight = FontWeight.Bold,
            fontFamily = tokens.fontFamily,
            fontSize = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (showInputActions) {
            TextButton(
                onClick = onOpenConnection,
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Text(
                    when (mode) {
                        TransportMode.WIFI_ADB -> "Wi-Fi"
                        TransportMode.BLUETOOTH_HID -> "BT"
                        TransportMode.IR_BLASTER -> "IR"
                    },
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.accent,
                    fontFamily = tokens.fontFamily
                )
            }
            IconButton(onClick = onVoiceType, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Mic, contentDescription = "Voice Type", tint = tokens.accent, modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = onOpenKeyboard, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Keyboard, contentDescription = "Open Keyboard", modifier = Modifier.size(19.dp))
            }
        }
    }
}

/**
 * Clean, uncluttered primary remote deck:
 * Utility Strip + D-Pad/OK + Nav Capsule + VOL/CH Rockers + 2 Quick-Open Cards (Media, Numpad).
 */
@Composable
private fun MainRemoteTab(
    state: RemoteUiState,
    viewModel: RemoteViewModel,
    contentPadding: PaddingValues,
    onOpenMedia: () -> Unit,
    onOpenNumpad: () -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current
    val haptics = state.settings.hapticsEnabled

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (tokens.isCompact) 12.dp else 16.dp)
    ) {
        Spacer(Modifier.height(2.dp))

        // 1. Power & core utility strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            RemoteIconButton(UiStbButtons.POWER, Icons.Default.PowerSettingsNew, Color(0x88EF4444), haptics, viewModel)
            RemoteIconButton(UiStbButtons.TV_INPUT, Icons.Default.Tv, null, haptics, viewModel)
            RemoteIconButton(UiStbButtons.MUTE, Icons.AutoMirrored.Filled.VolumeOff, null, haptics, viewModel)
            RemoteIconButton(UiStbButtons.SETTINGS, Icons.Default.Settings, null, haptics, viewModel)
        }

        // 2. Hero D-Pad + OK centerpiece
        ThemedPanel(
            shape = tokens.dpadShape,
            elevated = true,
            modifier = Modifier.size(if (tokens.isCompact) 216.dp else 242.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                DPadButton(UiStbButtons.UP, Icons.Default.KeyboardArrowUp, haptics, viewModel, Modifier.align(Alignment.TopCenter))
                DPadButton(UiStbButtons.DOWN, Icons.Default.KeyboardArrowDown, haptics, viewModel, Modifier.align(Alignment.BottomCenter))
                DPadButton(UiStbButtons.LEFT, Icons.AutoMirrored.Filled.KeyboardArrowLeft, haptics, viewModel, Modifier.align(Alignment.CenterStart))
                DPadButton(UiStbButtons.RIGHT, Icons.AutoMirrored.Filled.KeyboardArrowRight, haptics, viewModel, Modifier.align(Alignment.CenterEnd))

                SpringHoldButton(
                    shape = tokens.buttonShape,
                    containerColor = tokens.accent,
                    hapticsEnabled = haptics,
                    onPressStart = { viewModel.startHold(UiStbButtons.OK) },
                    onPressEnd = { viewModel.stopHold() },
                    modifier = Modifier
                        .size(if (tokens.isCompact) 62.dp else 76.dp)
                        .align(Alignment.Center)
                ) {
                    Text(
                        "OK",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        fontFamily = tokens.fontFamily,
                        color = tokens.onAccent
                    )
                }
            }
        }

        // 3. Navigation Capsule
        ThemedPanel(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RemoteIconButton(UiStbButtons.BACK, Icons.AutoMirrored.Filled.ArrowBack, null, haptics, viewModel)
                RemoteIconButton(UiStbButtons.HOME, Icons.Default.Home, tokens.accent.copy(alpha = 0.28f), haptics, viewModel)
                RemoteIconButton(UiStbButtons.MENU, Icons.Default.Menu, null, haptics, viewModel)
                RemoteIconButton(UiStbButtons.MOUSE_TOGGLE, Icons.Default.Mouse, null, haptics, viewModel)
            }
        }

        // 4. Volume & Channel Rockers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RockerCard("VOL", UiStbButtons.VOL_UP, UiStbButtons.VOL_DOWN, haptics, viewModel, Modifier.weight(1f))
            RockerCard("CH", UiStbButtons.CH_UP, UiStbButtons.CH_DOWN, haptics, viewModel, Modifier.weight(1f))
        }

        // 5. Clean Quick-Open Section Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickSectionTile(
                icon = Icons.Default.PlayArrow,
                title = "Media",
                subtitle = "Playback & Colors",
                onClick = onOpenMedia,
                modifier = Modifier.weight(1f)
            )
            QuickSectionTile(
                icon = Icons.Default.Dialpad,
                title = "Numpad",
                subtitle = "0–9 & Channels",
                onClick = onOpenNumpad,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuickSectionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalRemoteVisualTokens.current
    ThemedPanel(
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tokens.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    fontFamily = tokens.fontFamily,
                    maxLines = 1
                )
                Text(
                    subtitle,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Dedicated spacious Touchpad & Air Mouse page.
 */
@Composable
private fun PointerTab(
    state: RemoteUiState,
    viewModel: RemoteViewModel,
    pointerMode: PointerMode,
    airStatus: com.uistb.remote.sensor.AirMouseStatus,
    contentPadding: PaddingValues,
    onPointerModeChange: (PointerMode) -> Unit,
    onExpandFullScreen: () -> Unit,
    onVoiceType: () -> Unit,
    onOpenKeyboard: () -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 2-Segment Touchpad / Air Mouse Pill
        ThemedPanel(
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 280.dp)
        ) {
            val activeIdx = if (pointerMode == PointerMode.TOUCHPAD) 0 else 1
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                val segWidth = maxWidth / 2f
                val pillOffset by animateDpAsState(
                    targetValue = segWidth * activeIdx,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 420f),
                    label = "pointer_pill_offset"
                )
                Box(
                    modifier = Modifier
                        .offset(x = pillOffset)
                        .width(segWidth)
                        .height(32.dp)
                        .clip(RoundedCornerShape(50))
                        .background(tokens.accent)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TransportSegmentItem(
                        label = "Touchpad",
                        selected = pointerMode == PointerMode.TOUCHPAD,
                        enabled = true,
                        onClick = { onPointerModeChange(PointerMode.TOUCHPAD) },
                        modifier = Modifier.weight(1f)
                    )
                    TransportSegmentItem(
                        label = "Air Mouse",
                        selected = pointerMode == PointerMode.AIR_MOUSE,
                        enabled = true,
                        onClick = { onPointerModeChange(PointerMode.AIR_MOUSE) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        val padSize = if (tokens.isCompact) 280.dp else 330.dp
        AnimatedContent(
            targetState = pointerMode,
            transitionSpec = {
                fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                    fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
            },
            label = "pointer_card_switch"
        ) { active ->
            when (active) {
                PointerMode.AIR_MOUSE -> AirMouseCard(
                    mode = state.mode,
                    bridgeEnabled = state.settings.shibmaBridgeEnabled,
                    bridgePort = state.settings.shibmaBridgePort,
                    airStatus = airStatus,
                    size = padSize,
                    sensitivity = state.settings.airMouseSensitivity,
                    scrollSpeed = state.settings.scrollSpeed,
                    hapticsEnabled = state.settings.touchpadHapticsEnabled,
                    isDragHeld = state.isDragHeld,
                    onTogglePause = { viewModel.toggleAirMousePause() },
                    onRecenter = { viewModel.recenterAirMouse() },
                    onToggleDragHeld = { viewModel.toggleDragHeld() },
                    onDoubleTapDragChange = { held -> viewModel.setDragHeld(held) },
                    onExpandFullScreen = onExpandFullScreen,
                    onFineMove = { dx, dy -> viewModel.sendMouseMove(dx, dy) },
                    onDragEnd = { viewModel.resetMouseQueue() },
                    onClick = { viewModel.sendAirMouseClick() },
                    onRightClick = { viewModel.sendAirMouseBackClick() },
                    onHomeGesture = { viewModel.sendGestureAction("home") },
                    onScroll = { delta -> viewModel.sendMouseScroll(delta) },
                    onHorizontalScroll = { dx -> viewModel.sendHorizontalScroll(dx) },
                    onScrollHoldStart = { dir -> viewModel.startScrollHold(dir) },
                    onScrollHoldEnd = { viewModel.stopScrollHold() },
                    onIrMouseToggle = { viewModel.press(UiStbButtons.MOUSE_TOGGLE) }
                )
                PointerMode.TOUCHPAD -> TouchpadCard(
                    mode = state.mode,
                    size = padSize,
                    sensitivity = state.settings.touchpadSensitivity,
                    scrollSpeed = state.settings.scrollSpeed,
                    hapticsEnabled = state.settings.touchpadHapticsEnabled,
                    isDragHeld = state.isDragHeld,
                    onToggleDragHeld = { viewModel.toggleDragHeld() },
                    onDoubleTapDragChange = { held -> viewModel.setDragHeld(held) },
                    onExpandFullScreen = onExpandFullScreen,
                    onMove = { dx, dy -> viewModel.sendMouseMove(dx, dy) },
                    onDragEnd = { viewModel.resetMouseQueue() },
                    onClick = { viewModel.sendMouseClick() },
                    onRightClick = { viewModel.sendAirMouseBackClick() },
                    onHomeGesture = { viewModel.sendGestureAction("home") },
                    onScroll = { delta -> viewModel.sendMouseScroll(delta) },
                    onHorizontalScroll = { dx -> viewModel.sendHorizontalScroll(dx) },
                    onScrollHoldStart = { dir -> viewModel.startScrollHold(dir) },
                    onScrollHoldEnd = { viewModel.stopScrollHold() },
                    onIrMouseToggle = { viewModel.press(UiStbButtons.MOUSE_TOGGLE) }
                )
            }
        }

        // Quick actions row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onExpandFullScreen,
                shape = tokens.buttonShape,
                modifier = Modifier.weight(1.3f).height(44.dp)
            ) {
                Icon(Icons.Default.Fullscreen, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Full Screen", fontSize = 12.5.sp, fontFamily = tokens.fontFamily)
            }
            OutlinedButton(
                onClick = onVoiceType,
                shape = tokens.buttonShape,
                modifier = Modifier.weight(0.9f).height(44.dp)
            ) {
                Icon(Icons.Default.Mic, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Voice", fontSize = 12.sp, fontFamily = tokens.fontFamily)
            }
            OutlinedButton(
                onClick = onOpenKeyboard,
                shape = tokens.buttonShape,
                modifier = Modifier.weight(0.9f).height(44.dp)
            ) {
                Icon(Icons.Default.Keyboard, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Type", fontSize = 12.sp, fontFamily = tokens.fontFamily)
            }
        }
    }
}

/**
 * Clean Tools hub launching every specialized remote section as its own page.
 */
@Composable
private fun ToolsHomeTab(
    state: RemoteUiState,
    contentPadding: PaddingValues,
    onOpenMedia: () -> Unit,
    onOpenNumpad: () -> Unit,
    onOpenShortcuts: () -> Unit,
    onOpenHexCodes: () -> Unit,
    onOpenConnection: () -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Tools & Sections",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = tokens.fontFamily,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )

        ToolMenuCard(
            icon = Icons.Default.PlayArrow,
            title = "Media & Color Keys",
            subtitle = "Play, pause, seek, info, search & Red/Green/Yellow/Blue keys",
            onClick = onOpenMedia
        )
        ToolMenuCard(
            icon = Icons.Default.Dialpad,
            title = "Number Pad",
            subtitle = "Full 0–9 channel keypad, period, delete & Enter",
            onClick = onOpenNumpad
        )
        ToolMenuCard(
            icon = Icons.Default.Apps,
            title = "TV App Shortcuts",
            subtitle = "All Apps, Kodi, Explorer, Music, Video, Record & extra keys",
            onClick = onOpenShortcuts
        )
        ToolMenuCard(
            icon = Icons.Default.Tag,
            title = "IR Hex & Keycodes",
            subtitle = "Search and test every NEC 0x4040 scancode & Android key",
            onClick = onOpenHexCodes
        )
        ToolMenuCard(
            icon = Icons.Default.Wifi,
            title = "Connection & Transport Mode",
            subtitle = "Currently ${state.mode.label} • Switch Wi-Fi ADB / Bluetooth / IR",
            onClick = onOpenConnection
        )
    }
}

@Composable
private fun ToolMenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current
    ThemedPanel(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tokens.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    fontFamily = tokens.fontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Dedicated Media Playback, Utility & Color Keys page.
 */
@Composable
private fun MediaPage(
    state: RemoteUiState,
    viewModel: RemoteViewModel,
    contentPadding: PaddingValues
) {
    val tokens = LocalRemoteVisualTokens.current
    val haptics = state.settings.hapticsEnabled

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ThemedPanel(modifier = Modifier.fillMaxWidth(), elevated = true) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Playback", fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily, fontSize = 15.sp, modifier = Modifier.fillMaxWidth())

                // Main transport cluster
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RemoteIconButton(UiStbButtons.PREVIOUS, Icons.Default.SkipPrevious, null, haptics, viewModel)
                    RemoteIconButton(UiStbButtons.REWIND, Icons.Default.FastRewind, null, haptics, viewModel)
                    SpringHoldButton(
                        shape = CircleShape,
                        containerColor = tokens.accent,
                        hapticsEnabled = haptics,
                        onPressStart = { viewModel.press(UiStbButtons.PLAY_PAUSE) },
                        onPressEnd = {},
                        modifier = Modifier.size(66.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play/Pause", tint = tokens.onAccent, modifier = Modifier.size(32.dp))
                    }
                    RemoteIconButton(UiStbButtons.FAST_FORWARD, Icons.Default.FastForward, null, haptics, viewModel)
                    RemoteIconButton(UiStbButtons.NEXT, Icons.Default.SkipNext, null, haptics, viewModel)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.press(UiStbButtons.PAUSE) },
                        shape = tokens.buttonShape,
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pause", fontFamily = tokens.fontFamily)
                    }
                    OutlinedButton(
                        onClick = { viewModel.press(UiStbButtons.STOP) },
                        shape = tokens.buttonShape,
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Stop", fontFamily = tokens.fontFamily)
                    }
                }
            }
        }

        // Volume quick rocker + Mute
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RockerCard("VOL", UiStbButtons.VOL_UP, UiStbButtons.VOL_DOWN, haptics, viewModel, Modifier.weight(1f))
            SpringHoldButton(
                shape = tokens.buttonShape,
                hapticsEnabled = haptics,
                onPressStart = { viewModel.press(UiStbButtons.MUTE) },
                onPressEnd = {},
                modifier = Modifier.size(56.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeOff, contentDescription = "Mute")
            }
        }

        // Info / Search / All Apps
        ThemedPanel(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RemoteIconButton(UiStbButtons.INFO, Icons.Default.Info, null, haptics, viewModel)
                RemoteIconButton(UiStbButtons.SEARCH, Icons.Default.Search, null, haptics, viewModel)
                RemoteIconButton(UiStbButtons.ALL_APPS, Icons.Default.Apps, null, haptics, viewModel)
            }
        }

        // Color Keys
        ThemedPanel(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Color Keys", fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily, fontSize = 15.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ColorKey(UiStbButtons.PROG_RED, "Red", Color(0xFFDC2626), viewModel, Modifier.weight(1f))
                    ColorKey(UiStbButtons.PROG_GREEN, "Green", Color(0xFF16A34A), viewModel, Modifier.weight(1f))
                    ColorKey(UiStbButtons.PROG_YELLOW, "Yellow", Color(0xFFCA8A04), viewModel, Modifier.weight(1f))
                    ColorKey(UiStbButtons.PROG_BLUE, "Blue", Color(0xFF2563EB), viewModel, Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Dedicated Number Pad page.
 */
@Composable
private fun NumpadPage(
    state: RemoteUiState,
    viewModel: RemoteViewModel,
    contentPadding: PaddingValues
) {
    val tokens = LocalRemoteVisualTokens.current
    val haptics = state.settings.hapticsEnabled
    val rows = listOf(
        listOf(UiStbButtons.NUM_1, UiStbButtons.NUM_2, UiStbButtons.NUM_3),
        listOf(UiStbButtons.NUM_4, UiStbButtons.NUM_5, UiStbButtons.NUM_6),
        listOf(UiStbButtons.NUM_7, UiStbButtons.NUM_8, UiStbButtons.NUM_9),
        listOf(UiStbButtons.PERIOD, UiStbButtons.NUM_0, UiStbButtons.DEL)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { btn ->
                    SpringHoldButton(
                        hapticsEnabled = haptics,
                        onPressStart = { viewModel.press(btn) },
                        onPressEnd = {},
                        modifier = Modifier.weight(1f).height(64.dp)
                    ) {
                        if (btn == UiStbButtons.DEL) {
                            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Delete")
                        } else {
                            Text(btn.label, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, fontFamily = tokens.fontFamily)
                        }
                    }
                }
            }
        }

        SpringHoldButton(
            containerColor = tokens.accent,
            hapticsEnabled = haptics,
            onPressStart = { viewModel.press(UiStbButtons.OK) },
            onPressEnd = {},
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Text("Enter / OK", fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily, color = tokens.onAccent)
        }

        RockerCard("CHANNEL", UiStbButtons.CH_UP, UiStbButtons.CH_DOWN, haptics, viewModel, Modifier.fillMaxWidth())
    }
}

/**
 * Dedicated TV App Shortcuts & Special Keys page.
 */
@Composable
private fun ShortcutsPage(
    state: RemoteUiState,
    viewModel: RemoteViewModel,
    contentPadding: PaddingValues
) {
    val tokens = LocalRemoteVisualTokens.current
    val shortcuts = listOf(
        UiStbButtons.ALL_APPS,
        UiStbButtons.KODI,
        UiStbButtons.EXPLORER,
        UiStbButtons.MUSIC,
        UiStbButtons.VIDEO_PLAY,
        UiStbButtons.TV_POWER,
        UiStbButtons.RECORD,
        UiStbButtons.TAB,
        UiStbButtons.AT,
        UiStbButtons.SETTINGS,
        UiStbButtons.INFO,
        UiStbButtons.SEARCH
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            "Tap any shortcut to launch or send the dedicated CARO TV keycode.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        shortcuts.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { btn ->
                    SpringHoldButton(
                        hapticsEnabled = state.settings.hapticsEnabled,
                        onPressStart = { viewModel.press(btn) },
                        onPressEnd = {},
                        modifier = Modifier.weight(1f).height(58.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                btn.label,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = tokens.fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "0x" + btn.irHex.toString(16).padStart(2, '0'),
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = tokens.accent
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/**
 * Dedicated IR Hex & Android Keycode Browser page.
 */
@Composable
private fun HexCodesPage(
    viewModel: RemoteViewModel,
    contentPadding: PaddingValues
) {
    val tokens = LocalRemoteVisualTokens.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) UiStbButtons.ALL
        else UiStbButtons.ALL.filter {
            it.label.contains(query, ignoreCase = true) ||
                it.irHex.toString(16).contains(query, ignoreCase = true) ||
                (it.androidKeyEvent?.contains(query, ignoreCase = true) == true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = contentPadding.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                end = contentPadding.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                top = contentPadding.calculateTopPadding()
            )
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Filter by button, hex, or keycode (tap row to test)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding())
        ) {
            items(filtered, key = { it.id }) { btn ->
                val hexByte = "0x" + btn.irHex.toString(16).padStart(2, '0')
                val nec32 = NecIrEncoder.formatAmlogicCodeHex(btn.irHex)
                ThemedPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.press(btn) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(btn.label, fontWeight = FontWeight.SemiBold, fontFamily = tokens.fontFamily)
                            Text(
                                btn.androidKeyEvent ?: "scancode ${btn.linuxScancode ?: "kernel-only"}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(hexByte, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = tokens.accent)
                            Text(nec32, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectionModeDialog(
    state: RemoteUiState,
    btStatus: BtConnectionStatus,
    onDismiss: () -> Unit,
    onSelectMode: (TransportMode) -> Unit,
    onToggleAdbConnection: () -> Unit,
    onOpenWifiScanner: () -> Unit,
    onOpenBluetoothDevices: () -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            tonalElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, tokens.rimLight),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Connection Mode",
                        fontWeight = FontWeight.Bold,
                        fontFamily = tokens.fontFamily,
                        fontSize = 17.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                TransportOptionCard(
                    icon = Icons.Default.Wifi,
                    title = "Wi-Fi ADB",
                    subtitle = if (state.isConnected) "Connected to ${state.settings.host}:${state.settings.port}"
                    else "${state.settings.host}:${state.settings.port} • Supports Text, Voice & Mouse",
                    selected = state.mode == TransportMode.WIFI_ADB,
                    enabled = true,
                    onClick = { onSelectMode(TransportMode.WIFI_ADB) }
                )
                TransportOptionCard(
                    icon = if (btStatus.connectedDeviceName != null) Icons.Default.BluetoothConnected else Icons.Default.Bluetooth,
                    title = if (btStatus.supportedOnPhone) "Bluetooth HID" else "Bluetooth (Android 9+)",
                    subtitle = btStatus.connectedDeviceName?.let { "Connected to $it" }
                        ?: "Fast local HID keys & keyboard typing",
                    selected = state.mode == TransportMode.BLUETOOTH_HID,
                    enabled = btStatus.supportedOnPhone,
                    onClick = { onSelectMode(TransportMode.BLUETOOTH_HID) }
                )
                TransportOptionCard(
                    icon = Icons.Default.SettingsInputAntenna,
                    title = if (state.irAvailable) "IR Blaster" else "IR Blaster (No Hardware)",
                    subtitle = if (state.irAvailable) "NEC 0x4040 @ 38 kHz • Works offline with zero pairing"
                    else "This phone does not include an infrared emitter",
                    selected = state.mode == TransportMode.IR_BLASTER,
                    enabled = state.irAvailable,
                    onClick = { onSelectMode(TransportMode.IR_BLASTER) }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.mode == TransportMode.WIFI_ADB) {
                        Button(
                            onClick = onToggleAdbConnection,
                            enabled = !state.isConnecting,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(
                                when {
                                    state.isConnecting -> "Connecting..."
                                    state.isConnected -> "Disconnect"
                                    else -> "Connect"
                                },
                                fontSize = 12.sp
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenWifiScanner,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("IP / Scan", fontSize = 12.sp)
                        }
                    } else if (state.mode == TransportMode.BLUETOOTH_HID) {
                        Button(
                            onClick = onOpenBluetoothDevices,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Manage Paired Devices", fontSize = 12.sp)
                        }
                    } else {
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Done", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransportOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) tokens.accent.copy(alpha = 0.16f) else tokens.glassFill)
            .border(
                BorderStroke(1.dp, if (selected) tokens.accent else tokens.rimDark.copy(alpha = 0.45f)),
                RoundedCornerShape(16.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (!enabled) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            else if (selected) tokens.accent
            else MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                fontFamily = tokens.fontFamily,
                color = if (enabled) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            Text(
                subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (selected) {
            Icon(Icons.Default.Check, contentDescription = "Active", tint = tokens.accent, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun RemoteIconButton(
    button: RemoteButton,
    icon: ImageVector,
    containerColor: Color?,
    hapticsEnabled: Boolean,
    viewModel: RemoteViewModel
) {
    val tokens = LocalRemoteVisualTokens.current
    val size = if (tokens.isCompact) 48.dp else 54.dp
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        SpringHoldButton(
            shape = tokens.buttonShape,
            containerColor = containerColor,
            hapticsEnabled = hapticsEnabled,
            onPressStart = { viewModel.startHold(button) },
            onPressEnd = { viewModel.stopHold() },
            modifier = Modifier.size(size)
        ) {
            Icon(icon, contentDescription = button.label)
        }
        if (!tokens.isCompact) {
            Spacer(Modifier.height(3.dp))
            Text(button.label, fontSize = 10.sp, fontFamily = tokens.fontFamily, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DPadButton(
    button: RemoteButton,
    icon: ImageVector,
    hapticsEnabled: Boolean,
    viewModel: RemoteViewModel,
    modifier: Modifier = Modifier
) {
    val tokens = LocalRemoteVisualTokens.current
    SpringHoldButton(
        shape = tokens.buttonShape,
        containerColor = Color.Transparent,
        hapticsEnabled = hapticsEnabled,
        onPressStart = { viewModel.startHold(button) },
        onPressEnd = { viewModel.stopHold() },
        modifier = modifier.size(if (tokens.isCompact) 50.dp else 62.dp)
    ) {
        Icon(icon, contentDescription = button.label, modifier = Modifier.size(if (tokens.isCompact) 28.dp else 36.dp))
    }
}

@Composable
private fun RockerCard(
    title: String,
    upButton: RemoteButton,
    downButton: RemoteButton,
    hapticsEnabled: Boolean,
    viewModel: RemoteViewModel,
    modifier: Modifier = Modifier
) {
    val tokens = LocalRemoteVisualTokens.current
    ThemedPanel(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SpringHoldButton(
                shape = tokens.buttonShape,
                hapticsEnabled = hapticsEnabled,
                onPressStart = { viewModel.startHold(downButton) },
                onPressEnd = { viewModel.stopHold() },
                modifier = Modifier.size(if (tokens.isCompact) 40.dp else 44.dp)
            ) {
                Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily)
            }
            Text(title, fontWeight = FontWeight.SemiBold, fontFamily = tokens.fontFamily, fontSize = 13.sp)
            SpringHoldButton(
                shape = tokens.buttonShape,
                hapticsEnabled = hapticsEnabled,
                onPressStart = { viewModel.startHold(upButton) },
                onPressEnd = { viewModel.stopHold() },
                modifier = Modifier.size(if (tokens.isCompact) 40.dp else 44.dp)
            ) {
                Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily)
            }
        }
    }
}

@Composable
private fun ColorKey(
    button: RemoteButton,
    label: String,
    color: Color,
    viewModel: RemoteViewModel,
    modifier: Modifier = Modifier
) {
    val tokens = LocalRemoteVisualTokens.current
    Button(
        onClick = { viewModel.press(button) },
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
        shape = tokens.buttonShape,
        modifier = modifier.height(44.dp),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, fontFamily = tokens.fontFamily, maxLines = 1)
    }
}

@Composable
private fun NetworkSettingsDialog(
    initialHost: String,
    initialPort: Int,
    isScanning: Boolean,
    scanMessage: String?,
    discoveredBoxes: List<DiscoveredBox>,
    onScanLan: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit
) {
    var host by remember { mutableStateOf(initialHost) }
    var portText by remember { mutableStateOf(initialPort.toString()) }
    val tokens = LocalRemoteVisualTokens.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, tokens.rimLight),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Wifi, contentDescription = null, tint = tokens.accent)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Wi-Fi ADB Connection",
                        fontWeight = FontWeight.Bold,
                        fontFamily = tokens.fontFamily,
                        fontSize = 17.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Button(
                    onClick = onScanLan,
                    enabled = !isScanning,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = tokens.onAccent
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Scanning Wi-Fi for CARO TV...")
                    } else {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Auto-Scan Wi-Fi for CARO TV")
                    }
                }

                scanMessage?.let { msg ->
                    Text(msg, fontSize = 11.sp, color = tokens.accent)
                }

                if (discoveredBoxes.isNotEmpty()) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 150.dp)
                    ) {
                        items(discoveredBoxes, key = { it.ip }) { box ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(tokens.glassFill)
                                    .border(1.dp, tokens.accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .clickable {
                                        host = box.ip
                                        portText = box.port.toString()
                                        onSave(box.ip, box.port)
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Tv, contentDescription = null, tint = tokens.accent)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        box.modelName ?: if (box.busy) "TV Box (busy / another ADB open)" else "ADB TV Box",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                    Text("${box.ip}:${box.port}", fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                                }
                                Text("Connect", color = tokens.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = host,
                    onValueChange = { host = it },
                    label = { Text("Box IP Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = portText,
                    onValueChange = { portText = it.filter(Char::isDigit) },
                    label = { Text("ADB TCP Port") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Note: Android adbd allows one TCP client at a time. Disconnect other adb hosts if connection fails.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = { onSave(host, portText.toIntOrNull() ?: 5555) }) {
                        Text("Save & Connect")
                    }
                }
            }
        }
    }
}

@Composable
private fun BluetoothDevicesDialog(
    btStatus: BtConnectionStatus,
    onDismiss: () -> Unit,
    onRefresh: () -> Unit,
    onDisconnect: () -> Unit,
    onConnectDevice: (String) -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalRemoteVisualTokens.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, tokens.rimLight),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (btStatus.connectedDeviceName != null) Icons.Default.BluetoothConnected else Icons.Default.Bluetooth,
                        contentDescription = null,
                        tint = if (btStatus.connectedDeviceName != null) Color(0xFF4ADE80) else tokens.accent
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Bluetooth Remote",
                            fontWeight = FontWeight.Bold,
                            fontFamily = tokens.fontFamily,
                            fontSize = 17.sp
                        )
                        Text(
                            if (btStatus.connectedDeviceName != null) "Connected: ${btStatus.connectedDeviceName}"
                            else "Select your paired CARO TV box (UiSTB-20F)",
                            fontSize = 11.sp,
                            color = if (btStatus.connectedDeviceName != null) Color(0xFF4ADE80)
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                if (!btStatus.bluetoothEnabled) {
                    Text(
                        "Bluetooth is OFF on your phone. Turn it on to connect.",
                        color = Color(0xFFEF4444),
                        fontSize = 12.sp
                    )
                }

                if (btStatus.connectedDeviceName != null) {
                    OutlinedButton(
                        onClick = onDisconnect,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Disconnect ${btStatus.connectedDeviceName}")
                    }
                }

                Text(
                    "Paired Devices (${btStatus.bondedDevices.size})",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (btStatus.bondedDevices.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No paired Bluetooth devices found.", fontSize = 13.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp, max = 310.dp)
                    ) {
                        items(btStatus.bondedDevices, key = { it.second }) { (name, mac) ->
                            val isTvBox = name.contains("UiSTB", ignoreCase = true) ||
                                name.contains("CARO", ignoreCase = true) ||
                                name.contains("Amlogic", ignoreCase = true)
                            val isThisConnected = btStatus.connectedDeviceName == name
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isThisConnected) Color(0x224ADE80)
                                        else if (isTvBox) tokens.accent.copy(alpha = 0.14f)
                                        else tokens.glassFill
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isThisConnected) Color(0xFF4ADE80)
                                        else if (isTvBox) tokens.accent
                                        else tokens.rimDark.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onConnectDevice(mac) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (isTvBox) Icons.Default.Tv else Icons.Default.Bluetooth,
                                    contentDescription = null,
                                    tint = if (isTvBox) tokens.accent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        name,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        mac,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    if (isThisConnected) "Active" else "Connect",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isThisConnected) Color(0xFF4ADE80) else tokens.accent
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Pair New Device", fontSize = 12.sp)
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(0.7f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Done", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppNoticeDialog(
    notice: AppNotice,
    onDismiss: () -> Unit,
    onPrimaryAction: (NoticeAction) -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                1.dp,
                if (notice.isError) Color(0x88EF4444) else tokens.accent.copy(alpha = 0.7f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (notice.isError) Icons.Default.ErrorOutline else Icons.Default.Info,
                        contentDescription = null,
                        tint = if (notice.isError) Color(0xFFEF4444) else tokens.accent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        notice.title,
                        fontWeight = FontWeight.Bold,
                        fontFamily = tokens.fontFamily,
                        fontSize = 16.sp
                    )
                }

                Text(
                    notice.message,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("OK")
                    }
                    if (notice.actionLabel != null && notice.action != null) {
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onPrimaryAction(notice.action) },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(notice.actionLabel, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransportSegmentItem(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalRemoteVisualTokens.current
    val fg = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.40f)
        selected -> tokens.onAccent
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(50))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontFamily = tokens.fontFamily,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FloatingBottomDock(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onTickHaptic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalRemoteVisualTokens.current
    val items = listOf(
        Triple(0, "Remote", Icons.Default.SettingsRemote),
        Triple(1, "Pointer", Icons.Default.TouchApp),
        Triple(2, "Tools", Icons.Default.GridView),
        Triple(3, "Settings", Icons.Default.Tune)
    )

    val useOpticalDroplet = tokens.isGlass &&
        !tokens.reduceDynamicBlur &&
        tokens.realTimeLiquidGlass &&
        !tokens.glassBetterPerformance &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    val dockUnderlayLayer = rememberGraphicsLayer()
    var dockRootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    var isInteracting by remember { mutableStateOf(false) }
    var dragFloatIndex by remember { mutableFloatStateOf(selectedTab.toFloat()) }

    val targetProgress = if (isInteracting) dragFloatIndex else selectedTab.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(
            dampingRatio = if (isInteracting) 0.86f else 0.78f,
            stiffness = if (isInteracting) 950f else 380f
        ),
        label = "dock_pill_progress"
    )
    val lensExpand by animateFloatAsState(
        targetValue = if (isInteracting) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.70f,
            stiffness = 440f
        ),
        label = "dock_lens_expand"
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterStart
    ) {
        val rowInnerWidth = (maxWidth - 12.dp).coerceAtLeast(1.dp)
        val slotWidth = rowInnerWidth / items.size

        val captureModifier = if (useOpticalDroplet) {
            Modifier.captureGlassBackdrop(dockUnderlayLayer) { dockRootCoords = it }
        } else {
            Modifier
        }

        ThemedPanel(
            shape = RoundedCornerShape(50),
            elevated = true,
            usePageBackdrop = true,
            cornerRadiusHint = 30.dp,
            modifier = captureModifier
                .fillMaxWidth()
                .pointerInput(items.size) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val widthPx = size.width.toFloat().coerceAtLeast(1f)
                        val slotPx = widthPx / items.size

                        fun xToFloatIndex(x: Float): Float =
                            ((x - slotPx * 0.5f) / slotPx).coerceIn(0f, (items.size - 1).toFloat())

                        var currentTab = (down.position.x / slotPx).toInt().coerceIn(0, items.size - 1)
                        var lastTickTab = currentTab
                        isInteracting = true
                        dragFloatIndex = currentTab.toFloat()

                        var activePointer = down.id
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == activePointer }
                                ?: event.changes.firstOrNull()
                            if (change == null || !change.pressed) {
                                if (change != null) {
                                    currentTab = xToFloatIndex(change.position.x)
                                        .roundToInt()
                                        .coerceIn(0, items.size - 1)
                                }
                                break
                            }
                            activePointer = change.id
                            if (change.positionChange() != Offset.Zero) {
                                val nextFloat = xToFloatIndex(change.position.x)
                                dragFloatIndex = nextFloat
                                val hovered = nextFloat.roundToInt().coerceIn(0, items.size - 1)
                                if (hovered != currentTab) {
                                    currentTab = hovered
                                    if (hovered != lastTickTab) {
                                        lastTickTab = hovered
                                        onTickHaptic()
                                    }
                                }
                                change.consume()
                            }
                        }
                        isInteracting = false
                        onSelectTab(currentTab)
                    }
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val restingPillAlpha = if (useOpticalDroplet) (1f - lensExpand * 0.85f).coerceIn(0f, 1f) else 1f
                if (restingPillAlpha > 0.02f) {
                    Box(
                        modifier = Modifier
                            .offset(x = slotWidth * animatedProgress)
                            .width(slotWidth)
                            .height(46.dp)
                            .padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.verticalGradient(
                                    if (tokens.isGlass) {
                                        listOf(
                                            Color.White.copy(alpha = (if (tokens.isDark) 0.16f else 0.55f) * restingPillAlpha),
                                            tokens.accent.copy(alpha = 0.14f * restingPillAlpha)
                                        )
                                    } else {
                                        listOf(
                                            tokens.accent.copy(alpha = 0.24f),
                                            tokens.accent.copy(alpha = 0.18f)
                                        )
                                    }
                                )
                            )
                            .border(
                                width = 0.85.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        tokens.glassSheenTop.copy(alpha = (if (tokens.isGlass) 0.75f else 0.35f) * restingPillAlpha),
                                        tokens.accent.copy(alpha = 0.38f * restingPillAlpha)
                                    )
                                ),
                                shape = RoundedCornerShape(50)
                            )
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEach { (idx, title, icon) ->
                        val selected = animatedProgress.roundToInt() == idx
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                icon,
                                contentDescription = title,
                                tint = when {
                                    selected && tokens.isGlass && tokens.isDark -> Color.White
                                    selected -> tokens.accent
                                    tokens.isDark -> Color(0xC8FFFFFF)
                                    else -> Color(0xFF334155)
                                },
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                title,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontFamily = tokens.fontFamily,
                                color = when {
                                    selected && tokens.isGlass && tokens.isDark -> Color.White
                                    selected -> tokens.accent
                                    tokens.isDark -> Color(0xC8FFFFFF)
                                    else -> Color(0xFF334155)
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (useOpticalDroplet && lensExpand > 0.03f) {
            val lensWidth = slotWidth * (1f + 0.24f * lensExpand)
            val lensHeight = 48.dp + 16.dp * lensExpand
            val lensOffsetX = 6.dp + slotWidth * (animatedProgress + 0.5f) - lensWidth * 0.5f
            val glintRim = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.92f * lensExpand),
                    Color.White.copy(alpha = 0.14f * lensExpand),
                    Color.White.copy(alpha = 0.58f * lensExpand)
                )
            )
            Box(
                modifier = Modifier
                    .offset(x = lensOffsetX)
                    .width(lensWidth)
                    .height(lensHeight)
                    .shadow(
                        elevation = (14f * lensExpand).dp,
                        shape = RoundedCornerShape(50),
                        clip = false,
                        ambientColor = Color.Black.copy(alpha = 0.65f),
                        spotColor = Color.Black.copy(alpha = 0.65f)
                    )
                    .liveLiquidGlass(
                        shape = RoundedCornerShape(50),
                        cornerRadius = lensHeight * 0.5f,
                        tintColor = Color.White.copy(alpha = if (tokens.isDark) 0.05f else 0.12f),
                        explicitBackdropLayer = dockUnderlayLayer,
                        explicitRootCoords = dockRootCoords,
                        blurRadius = (1.4f * (1f + 0.35f * lensExpand)).dp,
                        refractDp = (26f * tokens.glassRefractionStrength * lensExpand).dp,
                        dispersionDp = (5.2f * tokens.glassRefractionStrength * lensExpand).dp,
                        zoomScale = 1f + 0.18f * lensExpand,
                        saturation = 1.65f,
                        enableOpticalLens = true,
                        enabled = true
                    )
                    .border(
                        width = (1.1f * lensExpand).dp,
                        brush = glintRim,
                        shape = RoundedCornerShape(50)
                    )
            )
        }
    }
}
