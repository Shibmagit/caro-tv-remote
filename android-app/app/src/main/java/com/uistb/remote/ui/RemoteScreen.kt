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
import androidx.core.content.ContextCompat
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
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
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Dialpad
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
import androidx.compose.runtime.mutableIntStateOf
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

@Composable
fun RemoteScreen(viewModel: RemoteViewModel) {
    val state by viewModel.uiState.collectAsState()
    val btStatus by viewModel.btStatus.collectAsState()
    val tokens = LocalRemoteVisualTokens.current

    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var padMode by remember { mutableStateOf(RemotePadMode.DPAD) }
    var showFullScreenPointer by remember { mutableStateOf(false) }
    var showNetworkDialog by remember { mutableStateOf(false) }
    var showBluetoothDialog by remember { mutableStateOf(false) }
    var showKeyboardDialog by remember { mutableStateOf(false) }

    val airStatus by viewModel.airMouseStatus.collectAsState()

    BackHandler(enabled = showFullScreenPointer) {
        showFullScreenPointer = false
    }

    DisposableEffect(selectedTab, padMode, state.mode, state.settings.shibmaBridgeEnabled, context) {
        val wantAirMouse = selectedTab == 0 && padMode == RemotePadMode.AIR_MOUSE
        if (wantAirMouse) {
            val started = viewModel.startAirMouse()
            if (!started) {
                viewModel.stopAirMouse()
            }
        } else {
            viewModel.stopAirMouse()
            if (selectedTab != 0 && state.isDragHeld) {
                viewModel.setDragHeld(false)
            }
        }

        val owner = context as? LifecycleOwner
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> viewModel.stopAirMouse()
                Lifecycle.Event.ON_RESUME -> {
                    if (selectedTab == 0 && padMode == RemotePadMode.AIR_MOUSE) {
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

    val ambientLayer = rememberGraphicsLayer()
    val pageLayer = rememberGraphicsLayer()
    var ambientCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var pageCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val captureGlassLayers = tokens.isGlass && !tokens.reduceDynamicBlur

    Box(modifier = Modifier.fillMaxSize()) {
        // Layer 0: Animated ambient backdrop captured into ambientLayer when dynamic Liquid Glass is active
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

        // Layer 1: Scrollable page content (samples ambientLayer, captured into pageLayer for floating chrome)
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
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(spring(stiffness = Spring.StiffnessMedium)) togetherWith
                            fadeOut(spring(stiffness = Spring.StiffnessMedium))
                    },
                    label = "tab_content",
                    modifier = Modifier.fillMaxSize()
                ) { tab ->
                    when (tab) {
                        0 -> MainRemoteTab(
                            state = state,
                            viewModel = viewModel,
                            padMode = padMode,
                            onPadModeChange = { padMode = it },
                            onExpandFullScreen = { showFullScreenPointer = true }
                        )
                        1 -> NumpadAndAppsTab(state = state, viewModel = viewModel)
                        2 -> HexCodesTab(viewModel = viewModel)
                        3 -> SettingsTab(state = state, viewModel = viewModel)
                    }
                }
            }
        }

        // Layer 2: Progressive blur strips + overlaid floating chrome & interactive bottom dock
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
                        .height(174.dp)
                        .align(Alignment.TopCenter)
                        .progressiveBlurStrip(
                            isTop = true,
                            blurRadius = (tokens.glassBlurRadiusDp * 1.4f + 4f).dp,
                            enabled = true
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .align(Alignment.BottomCenter)
                        .progressiveBlurStrip(
                            isTop = false,
                            blurRadius = (tokens.glassBlurRadiusDp * 1.4f + 4f).dp,
                            enabled = true
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .align(Alignment.TopCenter)
            ) {
                // Sleek Floating Glass Top Bar
                ThemedPanel(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    elevated = true,
                    usePageBackdrop = true,
                    cornerRadiusHint = 24.dp
                ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val indicatorColor = when {
                        state.mode == TransportMode.WIFI_ADB && state.isConnected -> Color(0xFF4ADE80)
                        state.mode == TransportMode.BLUETOOTH_HID && btStatus.connectedDeviceName != null -> Color(0xFF4ADE80)
                        state.mode == TransportMode.IR_BLASTER -> tokens.accent
                        else -> Color(0xFFF59E0B)
                    }
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(indicatorColor)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "CARO TV",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = if (tokens.isNothing) 1.2.sp else 0.4.sp,
                            fontFamily = tokens.fontFamily,
                            fontSize = if (tokens.isCompact) 14.sp else 16.sp
                        )
                        Text(
                            state.lastCodeText.ifBlank { state.statusText },
                            fontSize = 11.sp,
                            fontFamily = tokens.fontFamily,
                            color = if (state.lastCodeText.isNotBlank()) tokens.accent
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(onClick = { triggerVoiceTyping() }) {
                        Icon(
                            Icons.Default.Mic,
                            contentDescription = "Voice Type",
                            tint = tokens.accent
                        )
                    }
                    IconButton(onClick = { showKeyboardDialog = true }) {
                        Icon(Icons.Default.Keyboard, contentDescription = "Open Keyboard")
                    }

                    when (state.mode) {
                        TransportMode.WIFI_ADB -> {
                            TextButton(
                                onClick = {
                                    if (state.isConnected) viewModel.disconnectAdb() else viewModel.connectAdb()
                                },
                                enabled = !state.isConnecting,
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text(
                                    when {
                                        state.isConnecting -> "..."
                                        state.isConnected -> "Live"
                                        else -> "Connect"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (state.isConnected) Color(0xFF4ADE80) else tokens.accent,
                                    fontFamily = tokens.fontFamily
                                )
                            }
                            IconButton(onClick = { showNetworkDialog = true }) {
                                Icon(Icons.Default.Wifi, contentDescription = "Wi-Fi ADB Settings")
                            }
                        }
                        TransportMode.BLUETOOTH_HID -> {
                            IconButton(
                                onClick = {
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
                            ) {
                                Icon(
                                    Icons.Default.Bluetooth,
                                    contentDescription = "Bluetooth Devices",
                                    tint = if (btStatus.connectedDeviceName != null) Color(0xFF4ADE80) else tokens.accent
                                )
                            }
                        }
                        TransportMode.IR_BLASTER -> Unit
                    }
                }
            }

            // Segmented Apple-style Transport Switcher Pill
            ThemedPanel(
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                usePageBackdrop = true,
                cornerRadiusHint = 24.dp
            ) {
                val activeModeIdx = when (state.mode) {
                    TransportMode.WIFI_ADB -> 0
                    TransportMode.BLUETOOTH_HID -> 1
                    TransportMode.IR_BLASTER -> 2
                }
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    val segWidth = maxWidth / 3f
                    val pillOffset by animateDpAsState(
                        targetValue = segWidth * activeModeIdx,
                        animationSpec = spring(dampingRatio = 0.80f, stiffness = 420f),
                        label = "transport_pill_offset"
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = pillOffset)
                            .width(segWidth)
                            .height(30.dp)
                            .clip(RoundedCornerShape(50))
                            .background(tokens.accent)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(30.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TransportSegmentItem(
                            label = "Wi-Fi ADB",
                            selected = state.mode == TransportMode.WIFI_ADB,
                            enabled = true,
                            onClick = { viewModel.setMode(TransportMode.WIFI_ADB) },
                            modifier = Modifier.weight(1f)
                        )
                        TransportSegmentItem(
                            label = if (btStatus.supportedOnPhone) "Bluetooth" else "BT (9+)",
                            selected = state.mode == TransportMode.BLUETOOTH_HID,
                            enabled = btStatus.supportedOnPhone,
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !btStatus.hasPermission) {
                                    btPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.BLUETOOTH_CONNECT,
                                            Manifest.permission.BLUETOOTH_ADVERTISE
                                        )
                                    )
                                } else {
                                    viewModel.setMode(TransportMode.BLUETOOTH_HID)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        TransportSegmentItem(
                            label = if (state.irAvailable) "IR Blaster" else "No IR",
                            selected = state.mode == TransportMode.IR_BLASTER,
                            enabled = state.irAvailable,
                            onClick = { viewModel.setMode(TransportMode.IR_BLASTER) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            }

            // Floating Liquid Glass Bottom Navigation Dock
            FloatingBottomDock(
                selectedTab = selectedTab,
                onSelectTab = { idx ->
                    if (selectedTab != idx) {
                        viewModel.performButtonHaptic()
                        selectedTab = idx
                    } else {
                        viewModel.performButtonHaptic()
                    }
                },
                onTickHaptic = { viewModel.performButtonHaptic() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            )
        }
    }

    if (showFullScreenPointer && selectedTab == 0) {
        FullScreenPointerOverlay(
            isAirMouse = padMode == RemotePadMode.AIR_MOUSE,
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
                padMode = if (toAir) RemotePadMode.AIR_MOUSE else RemotePadMode.TOUCHPAD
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
                if (padMode == RemotePadMode.AIR_MOUSE) viewModel.sendAirMouseClick() else viewModel.sendMouseClick()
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
                    NoticeAction.OPEN_BT_DIALOG -> {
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
                    NoticeAction.TRIGGER_IR_MOUSE_TOGGLE -> viewModel.press(UiStbButtons.MOUSE_TOGGLE)
                }
            }
        )
    }
}

private enum class RemotePadMode {
    DPAD,
    TOUCHPAD,
    AIR_MOUSE
}

@Composable
private fun MainRemoteTab(
    state: RemoteUiState,
    viewModel: RemoteViewModel,
    padMode: RemotePadMode,
    onPadModeChange: (RemotePadMode) -> Unit,
    onExpandFullScreen: () -> Unit
) {
    val tokens = LocalRemoteVisualTokens.current
    val haptics = state.settings.hapticsEnabled
    val airStatus by viewModel.airMouseStatus.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(
                start = 14.dp,
                end = 14.dp,
                top = if (tokens.isCompact) 122.dp else 128.dp,
                bottom = 88.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(tokens.sectionSpacing)
    ) {
        // Power & top utility row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            RemoteIconButton(UiStbButtons.POWER, Icons.Default.PowerSettingsNew, Color(0x88EF4444), haptics, viewModel)
            RemoteIconButton(UiStbButtons.TV_INPUT, Icons.Default.Tv, null, haptics, viewModel)
            RemoteIconButton(UiStbButtons.MUTE, Icons.AutoMirrored.Filled.VolumeOff, null, haptics, viewModel)
            RemoteIconButton(UiStbButtons.SETTINGS, Icons.Default.Settings, null, haptics, viewModel)
        }

        // Sleek D-Pad / Touchpad / Air Mouse Segmented Pill
        ThemedPanel(
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 316.dp)
        ) {
            val activePadIdx = when (padMode) {
                RemotePadMode.DPAD -> 0
                RemotePadMode.TOUCHPAD -> 1
                RemotePadMode.AIR_MOUSE -> 2
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                val segWidth = maxWidth / 3f
                val padPillOffset by animateDpAsState(
                    targetValue = segWidth * activePadIdx,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 420f),
                    label = "pad_pill_offset"
                )
                Box(
                    modifier = Modifier
                        .offset(x = padPillOffset)
                        .width(segWidth)
                        .height(30.dp)
                        .clip(RoundedCornerShape(50))
                        .background(tokens.accent)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TransportSegmentItem(
                        label = "D-Pad",
                        selected = padMode == RemotePadMode.DPAD,
                        enabled = true,
                        onClick = {
                            viewModel.performButtonHaptic()
                            onPadModeChange(RemotePadMode.DPAD)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    TransportSegmentItem(
                        label = "Touchpad",
                        selected = padMode == RemotePadMode.TOUCHPAD,
                        enabled = true,
                        onClick = {
                            viewModel.performButtonHaptic()
                            onPadModeChange(RemotePadMode.TOUCHPAD)
                            viewModel.onTouchpadSelected()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    TransportSegmentItem(
                        label = "Air Mouse",
                        selected = padMode == RemotePadMode.AIR_MOUSE,
                        enabled = true,
                        onClick = {
                            viewModel.performButtonHaptic()
                            onPadModeChange(RemotePadMode.AIR_MOUSE)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        AnimatedContent(
            targetState = padMode,
            transitionSpec = {
                fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                    fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
            },
            label = "pad_switch"
        ) { mode ->
            when (mode) {
                RemotePadMode.AIR_MOUSE -> AirMouseCard(
                    mode = state.mode,
                    bridgeEnabled = state.settings.shibmaBridgeEnabled,
                    bridgePort = state.settings.shibmaBridgePort,
                    airStatus = airStatus,
                    size = tokens.dpadSize,
                    sensitivity = state.settings.airMouseSensitivity,
                    scrollSpeed = state.settings.scrollSpeed,
                    hapticsEnabled = state.settings.touchpadHapticsEnabled,
                    isDragHeld = state.isDragHeld,
                    onTogglePause = { viewModel.toggleAirMousePause() },
                    onRecenter = { viewModel.recenterAirMouse() },
                    onToggleDragHeld = { viewModel.toggleDragHeld() },
                    onDoubleTapDragChange = { held -> viewModel.setDragHeld(held) },
                    onExpandFullScreen = {
                        viewModel.performButtonHaptic()
                        onExpandFullScreen()
                    },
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
                RemotePadMode.TOUCHPAD -> TouchpadCard(
                    mode = state.mode,
                    size = tokens.dpadSize,
                    sensitivity = state.settings.touchpadSensitivity,
                    scrollSpeed = state.settings.scrollSpeed,
                    hapticsEnabled = state.settings.touchpadHapticsEnabled,
                    isDragHeld = state.isDragHeld,
                    onToggleDragHeld = { viewModel.toggleDragHeld() },
                    onDoubleTapDragChange = { held -> viewModel.setDragHeld(held) },
                    onExpandFullScreen = {
                        viewModel.performButtonHaptic()
                        onExpandFullScreen()
                    },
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
                RemotePadMode.DPAD -> ThemedPanel(
                    shape = tokens.dpadShape,
                    elevated = true,
                    modifier = Modifier.size(tokens.dpadSize)
                ) {
                    Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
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
                                .size(if (tokens.isCompact) 60.dp else 72.dp)
                                .align(Alignment.Center)
                        ) {
                            Text(
                                "OK",
                                fontWeight = FontWeight.Bold,
                                fontFamily = tokens.fontFamily,
                                color = tokens.onAccent
                            )
                        }
                    }
                }
            }
        }

        // Unified Navigation Glass Capsule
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

        // Volume & Channel rockers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RockerCard("VOL", UiStbButtons.VOL_UP, UiStbButtons.VOL_DOWN, haptics, viewModel, Modifier.weight(1f))
            RockerCard("CH", UiStbButtons.CH_UP, UiStbButtons.CH_DOWN, haptics, viewModel, Modifier.weight(1f))
        }

        // Media controls
        ThemedPanel(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    SmallMediaIcon(UiStbButtons.PREVIOUS, Icons.Default.SkipPrevious, viewModel)
                    SmallMediaIcon(UiStbButtons.REWIND, Icons.Default.FastRewind, viewModel)
                    SmallMediaIcon(UiStbButtons.PLAY_PAUSE, Icons.Default.PlayArrow, viewModel)
                    SmallMediaIcon(UiStbButtons.FAST_FORWARD, Icons.Default.FastForward, viewModel)
                    SmallMediaIcon(UiStbButtons.NEXT, Icons.Default.SkipNext, viewModel)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    SmallMediaIcon(UiStbButtons.PAUSE, Icons.Default.Pause, viewModel)
                    SmallMediaIcon(UiStbButtons.STOP, Icons.Default.Stop, viewModel)
                    SmallMediaIcon(UiStbButtons.INFO, Icons.Default.Info, viewModel)
                    SmallMediaIcon(UiStbButtons.SEARCH, Icons.Default.Search, viewModel)
                    SmallMediaIcon(UiStbButtons.ALL_APPS, Icons.Default.Apps, viewModel)
                }
            }
        }

        // Color keys
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ColorKey(UiStbButtons.PROG_RED, Color(0xFFDC2626), viewModel, Modifier.weight(1f))
            ColorKey(UiStbButtons.PROG_GREEN, Color(0xFF16A34A), viewModel, Modifier.weight(1f))
            ColorKey(UiStbButtons.PROG_YELLOW, Color(0xFFCA8A04), viewModel, Modifier.weight(1f))
            ColorKey(UiStbButtons.PROG_BLUE, Color(0xFF2563EB), viewModel, Modifier.weight(1f))
        }
    }
}

@Composable
private fun NumpadAndAppsTab(state: RemoteUiState, viewModel: RemoteViewModel) {
    val tokens = LocalRemoteVisualTokens.current
    val rows = listOf(
        listOf(UiStbButtons.NUM_1, UiStbButtons.NUM_2, UiStbButtons.NUM_3),
        listOf(UiStbButtons.NUM_4, UiStbButtons.NUM_5, UiStbButtons.NUM_6),
        listOf(UiStbButtons.NUM_7, UiStbButtons.NUM_8, UiStbButtons.NUM_9),
        listOf(UiStbButtons.PERIOD, UiStbButtons.NUM_0, UiStbButtons.DEL)
    )
    val shortcuts = listOf(
        UiStbButtons.ALL_APPS,
        UiStbButtons.KODI,
        UiStbButtons.EXPLORER,
        UiStbButtons.MUSIC,
        UiStbButtons.VIDEO_PLAY,
        UiStbButtons.TV_POWER,
        UiStbButtons.RECORD,
        UiStbButtons.TAB,
        UiStbButtons.AT
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 14.dp, end = 14.dp, top = 126.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { btn ->
                    SpringHoldButton(
                        hapticsEnabled = state.settings.hapticsEnabled,
                        onPressStart = { viewModel.press(btn) },
                        onPressEnd = {},
                        modifier = Modifier.weight(1f).height(56.dp)
                    ) {
                        if (btn == UiStbButtons.DEL) {
                            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Delete")
                        } else {
                            Text(btn.label, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, fontFamily = tokens.fontFamily)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Text("CARO TV Shortcuts & Extra Keys", style = MaterialTheme.typography.titleSmall, fontFamily = tokens.fontFamily)

        shortcuts.chunked(3).forEach { chunk ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chunk.forEach { btn ->
                    OutlinedButton(
                        onClick = { viewModel.press(btn) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(tokens.buttonCornerRadius)
                    ) {
                        Text(btn.label, maxLines = 1, overflow = TextOverflow.Ellipsis, fontFamily = tokens.fontFamily)
                    }
                }
                repeat(3 - chunk.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun HexCodesTab(viewModel: RemoteViewModel) {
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
            .statusBarsPadding()
            .padding(start = 12.dp, end = 12.dp, top = 124.dp)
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
            modifier = Modifier.navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 96.dp)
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
private fun RemoteIconButton(
    button: RemoteButton,
    icon: ImageVector,
    containerColor: Color?,
    hapticsEnabled: Boolean,
    viewModel: RemoteViewModel
) {
    val tokens = LocalRemoteVisualTokens.current
    val size = if (tokens.isCompact) 46.dp else 54.dp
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
        modifier = modifier.size(if (tokens.isCompact) 50.dp else 60.dp)
    ) {
        Icon(icon, contentDescription = button.label, modifier = Modifier.size(if (tokens.isCompact) 28.dp else 34.dp))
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
                modifier = Modifier.size(if (tokens.isCompact) 38.dp else 44.dp)
            ) {
                Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily)
            }
            Text(title, fontWeight = FontWeight.SemiBold, fontFamily = tokens.fontFamily)
            SpringHoldButton(
                shape = tokens.buttonShape,
                hapticsEnabled = hapticsEnabled,
                onPressStart = { viewModel.startHold(upButton) },
                onPressEnd = { viewModel.stopHold() },
                modifier = Modifier.size(if (tokens.isCompact) 38.dp else 44.dp)
            ) {
                Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily)
            }
        }
    }
}

@Composable
private fun SmallMediaIcon(button: RemoteButton, icon: ImageVector, viewModel: RemoteViewModel) {
    IconButton(onClick = { viewModel.press(button) }) {
        Icon(icon, contentDescription = button.label)
    }
}

@Composable
private fun ColorKey(
    button: RemoteButton,
    color: Color,
    viewModel: RemoteViewModel,
    modifier: Modifier = Modifier
) {
    val tokens = LocalRemoteVisualTokens.current
    Button(
        onClick = { viewModel.press(button) },
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = tokens.buttonShape,
        modifier = modifier.height(if (tokens.isCompact) 28.dp else 34.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Spacer(Modifier.width(1.dp))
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

                // Auto-discover CARO TV boxes on LAN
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
        Triple(1, "Numpad", Icons.Default.Dialpad),
        Triple(2, "Codes", Icons.Default.Tag),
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
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val rowInnerWidth = (maxWidth - 12.dp).coerceAtLeast(1.dp)
        val slotWidth = rowInnerWidth / items.size

        // Base Liquid Glass Dock Capsule (captured into dockUnderlayLayer while optical droplet is lifted)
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
                // Resting active selection pill (fades softly as the magnified optical droplet lifts)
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

        // Lifted Optical Liquid Glass Droplet Lens (samples dockUnderlayLayer with magnification & rainbow dispersion)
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
