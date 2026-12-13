package com.uistb.remote.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mouse
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uistb.remote.bt.BtConnectionStatus
import com.uistb.remote.ir.NecIrEncoder
import com.uistb.remote.model.RemoteButton
import com.uistb.remote.model.UiStbButtons
import com.uistb.remote.ui.components.AmbientBackdrop
import com.uistb.remote.ui.components.KeyboardInputDialog
import com.uistb.remote.ui.components.SpringHoldButton
import com.uistb.remote.ui.components.ThemedPanel
import com.uistb.remote.ui.components.TouchpadCard
import com.uistb.remote.ui.theme.LocalRemoteVisualTokens

@Composable
fun RemoteScreen(viewModel: RemoteViewModel) {
    val state by viewModel.uiState.collectAsState()
    val btStatus by viewModel.btStatus.collectAsState()
    val tokens = LocalRemoteVisualTokens.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var showNetworkDialog by remember { mutableStateOf(false) }
    var showBluetoothDialog by remember { mutableStateOf(false) }
    var showKeyboardDialog by remember { mutableStateOf(false) }

    val btPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.initAndRefreshBluetooth()
        showBluetoothDialog = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Header bar
            ThemedPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                elevated = true
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (tokens.isNothing) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(tokens.accent)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "CARO TV REMOTE",
                            fontWeight = FontWeight.Bold,
                            fontFamily = tokens.fontFamily,
                            fontSize = if (tokens.isCompact) 15.sp else 17.sp
                        )
                        Text(
                            state.statusText,
                            fontSize = 11.sp,
                            fontFamily = tokens.fontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Prominent Keyboard Modal button (fixed visibility above IME!)
                    IconButton(onClick = { showKeyboardDialog = true }) {
                        Icon(Icons.Default.Keyboard, contentDescription = "Open Keyboard")
                    }

                    when (state.mode) {
                        TransportMode.WIFI_ADB -> {
                            TextButton(
                                onClick = {
                                    if (state.isConnected) viewModel.disconnectAdb() else viewModel.connectAdb()
                                },
                                enabled = !state.isConnecting
                            ) {
                                Text(
                                    when {
                                        state.isConnecting -> "..."
                                        state.isConnected -> "Live"
                                        else -> "Connect"
                                    },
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

            // Transport selector row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = state.mode == TransportMode.WIFI_ADB,
                    onClick = { viewModel.setMode(TransportMode.WIFI_ADB) },
                    label = { Text("Wi-Fi ADB", fontSize = 11.sp, fontFamily = tokens.fontFamily) }
                )
                FilterChip(
                    selected = state.mode == TransportMode.BLUETOOTH_HID,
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
                    enabled = btStatus.supportedOnPhone,
                    label = {
                        Text(
                            if (btStatus.supportedOnPhone) "Bluetooth" else "BT (9+)",
                            fontSize = 11.sp,
                            fontFamily = tokens.fontFamily
                        )
                    }
                )
                FilterChip(
                    selected = state.mode == TransportMode.IR_BLASTER,
                    onClick = { viewModel.setMode(TransportMode.IR_BLASTER) },
                    enabled = state.irAvailable,
                    label = {
                        Text(
                            if (state.irAvailable) "IR" else "No IR",
                            fontSize = 11.sp,
                            fontFamily = tokens.fontFamily
                        )
                    }
                )
                Spacer(Modifier.weight(1f))
                if (state.lastCodeText.isNotEmpty()) {
                    Text(
                        state.lastCodeText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = tokens.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = tokens.accent
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Remote", fontSize = 12.sp) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Numpad", fontSize = 12.sp) })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Codes", fontSize = 12.sp) })
                Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Settings", fontSize = 12.sp) })
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(spring(stiffness = Spring.StiffnessMedium)) togetherWith
                        fadeOut(spring(stiffness = Spring.StiffnessMedium))
                },
                label = "tab_content",
                modifier = Modifier.weight(1f)
            ) { tab ->
                when (tab) {
                    0 -> MainRemoteTab(state = state, viewModel = viewModel)
                    1 -> NumpadAndAppsTab(state = state, viewModel = viewModel)
                    2 -> HexCodesTab(viewModel = viewModel)
                    3 -> SettingsTab(state = state, viewModel = viewModel)
                }
            }
        }
    }

    if (showKeyboardDialog) {
        KeyboardInputDialog(
            mode = state.mode,
            onDismiss = { showKeyboardDialog = false },
            onSendText = { txt, enter -> viewModel.sendText(txt, enter) },
            onBackspace = { viewModel.sendBackspace() }
        )
    }

    if (showNetworkDialog) {
        NetworkSettingsDialog(
            initialHost = state.settings.host,
            initialPort = state.settings.port,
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
            onConnectDevice = { mac ->
                viewModel.connectBluetoothDevice(mac)
                showBluetoothDialog = false
            }
        )
    }
}

@Composable
private fun MainRemoteTab(state: RemoteUiState, viewModel: RemoteViewModel) {
    val tokens = LocalRemoteVisualTokens.current
    val haptics = state.settings.hapticsEnabled
    var touchpadMode by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = if (tokens.isCompact) 8.dp else 12.dp),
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

        // D-Pad / Touchpad mode switch
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = !touchpadMode,
                onClick = { touchpadMode = false },
                label = { Text("D-Pad", fontSize = 11.sp, fontFamily = tokens.fontFamily) }
            )
            FilterChip(
                selected = touchpadMode,
                onClick = { touchpadMode = true },
                leadingIcon = { Icon(Icons.Default.Mouse, contentDescription = null, modifier = Modifier.size(14.dp)) },
                label = { Text("Touchpad", fontSize = 11.sp, fontFamily = tokens.fontFamily) }
            )
        }

        AnimatedContent(
            targetState = touchpadMode,
            transitionSpec = {
                fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                    fadeOut(spring(stiffness = Spring.StiffnessMediumLow))
            },
            label = "pad_switch"
        ) { isTouchpad ->
            if (isTouchpad) {
                TouchpadCard(
                    mode = state.mode,
                    size = tokens.dpadSize,
                    hapticsEnabled = haptics,
                    onMove = { dx, dy -> viewModel.sendMouseMove(dx, dy) },
                    onClick = { viewModel.sendMouseClick() },
                    onScroll = { delta -> viewModel.sendMouseScroll(delta) },
                    onIrMouseToggle = { viewModel.press(UiStbButtons.MOUSE_TOGGLE) }
                )
            } else {
                ThemedPanel(
                    shape = CircleShape,
                    elevated = true,
                    modifier = Modifier.size(tokens.dpadSize)
                ) {
                    Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                        DPadButton(UiStbButtons.UP, Icons.Default.KeyboardArrowUp, haptics, viewModel, Modifier.align(Alignment.TopCenter))
                        DPadButton(UiStbButtons.DOWN, Icons.Default.KeyboardArrowDown, haptics, viewModel, Modifier.align(Alignment.BottomCenter))
                        DPadButton(UiStbButtons.LEFT, Icons.AutoMirrored.Filled.KeyboardArrowLeft, haptics, viewModel, Modifier.align(Alignment.CenterStart))
                        DPadButton(UiStbButtons.RIGHT, Icons.AutoMirrored.Filled.KeyboardArrowRight, haptics, viewModel, Modifier.align(Alignment.CenterEnd))

                        SpringHoldButton(
                            shape = CircleShape,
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

        // Navigation row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            RemoteIconButton(UiStbButtons.BACK, Icons.AutoMirrored.Filled.ArrowBack, null, haptics, viewModel)
            RemoteIconButton(UiStbButtons.HOME, Icons.Default.Home, tokens.accent.copy(alpha = 0.28f), haptics, viewModel)
            RemoteIconButton(UiStbButtons.MENU, Icons.Default.Menu, null, haptics, viewModel)
            RemoteIconButton(UiStbButtons.MOUSE_TOGGLE, Icons.Default.Mouse, null, haptics, viewModel)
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
            .padding(14.dp),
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

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Filter by button, hex, or keycode (tap row to test)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        )
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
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
            shape = CircleShape,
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
        shape = CircleShape,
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
                shape = CircleShape,
                hapticsEnabled = hapticsEnabled,
                onPressStart = { viewModel.startHold(downButton) },
                onPressEnd = { viewModel.stopHold() },
                modifier = Modifier.size(if (tokens.isCompact) 38.dp else 44.dp)
            ) {
                Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = tokens.fontFamily)
            }
            Text(title, fontWeight = FontWeight.SemiBold, fontFamily = tokens.fontFamily)
            SpringHoldButton(
                shape = CircleShape,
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
        shape = RoundedCornerShape(12.dp),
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
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit
) {
    var host by remember { mutableStateOf(initialHost) }
    var portText by remember { mutableStateOf(initialPort.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("CARO TV Box IP (Wi-Fi ADB)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = host,
                    onValueChange = { host = it },
                    label = { Text("IP Address") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = portText,
                    onValueChange = { portText = it.filter(Char::isDigit) },
                    label = { Text("ADB TCP Port") },
                    singleLine = true
                )
                Text(
                    "Note: Android adbd accepts one TCP client at a time. Disconnect other adb hosts before connecting.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(host, portText.toIntOrNull() ?: 5555) }) {
                Text("Save & Connect")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun BluetoothDevicesDialog(
    btStatus: BtConnectionStatus,
    onDismiss: () -> Unit,
    onRefresh: () -> Unit,
    onConnectDevice: (String) -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bluetooth HID Devices") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Pair your phone with your CARO TV box (UiSTB-20F) in Bluetooth Settings first, then tap it below:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!btStatus.bluetoothEnabled) {
                    Text("Bluetooth is OFF on your phone.", color = Color(0xFFEF4444), fontSize = 12.sp)
                }
                if (btStatus.bondedDevices.isEmpty()) {
                    Text("No paired Bluetooth devices found.", fontSize = 12.sp)
                } else {
                    btStatus.bondedDevices.forEach { (name, mac) ->
                        OutlinedButton(
                            onClick = { onConnectDevice(mac) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("$name ($mac)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                TextButton(
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                    }
                ) {
                    Text("Open Android Bluetooth Settings")
                }
            }
        },
        confirmButton = {
            Button(onClick = onRefresh) { Text("Refresh") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
