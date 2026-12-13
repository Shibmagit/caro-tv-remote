package com.uistb.remote.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uistb.remote.ir.NecIrEncoder
import com.uistb.remote.model.RemoteButton
import com.uistb.remote.model.UiStbButtons

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteScreen(viewModel: RemoteViewModel) {
    val state by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showNetworkDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("CARO TV Remote", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                        Text(
                            state.statusText,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                actions = {
                    if (state.mode == TransportMode.WIFI_ADB) {
                        TextButton(
                            onClick = {
                                if (state.isConnected) viewModel.disconnectAdb() else viewModel.connectAdb()
                            },
                            enabled = !state.isConnecting
                        ) {
                            Text(
                                when {
                                    state.isConnecting -> "..."
                                    state.isConnected -> "Connected"
                                    else -> "Connect"
                                },
                                color = if (state.isConnected) Color(0xFF4ADE80) else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(onClick = { showNetworkDialog = true }) {
                        Icon(Icons.Default.Wifi, contentDescription = "Box IP Settings")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Transport selector + last sent hex banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = state.mode == TransportMode.WIFI_ADB,
                    onClick = { viewModel.setMode(TransportMode.WIFI_ADB) },
                    label = { Text("Wi-Fi ADB") }
                )
                FilterChip(
                    selected = state.mode == TransportMode.IR_BLASTER,
                    onClick = { viewModel.setMode(TransportMode.IR_BLASTER) },
                    enabled = state.irAvailable,
                    label = { Text(if (state.irAvailable) "IR Blaster" else "No IR Hardware") }
                )
                Spacer(Modifier.weight(1f))
                if (state.lastCodeText.isNotEmpty()) {
                    Text(
                        state.lastCodeText,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Remote") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Numpad & Apps") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Hex Codes") })
            }

            when (selectedTab) {
                0 -> MainRemoteTab(viewModel = viewModel, isWifiMode = state.mode == TransportMode.WIFI_ADB)
                1 -> NumpadAndAppsTab(viewModel = viewModel)
                2 -> HexCodesTab(viewModel = viewModel)
            }
        }
    }

    if (showNetworkDialog) {
        NetworkSettingsDialog(
            initialHost = state.host,
            initialPort = state.port,
            onDismiss = { showNetworkDialog = false },
            onSave = { host, port ->
                showNetworkDialog = false
                viewModel.updateTarget(host, port)
            }
        )
    }
}

@Composable
private fun MainRemoteTab(viewModel: RemoteViewModel, isWifiMode: Boolean) {
    var textToSend by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Power & top utility row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            RemoteIconButton(UiStbButtons.POWER, Icons.Default.PowerSettingsNew, Color(0xFFEF4444), viewModel)
            RemoteIconButton(UiStbButtons.TV_INPUT, Icons.Default.Tv, MaterialTheme.colorScheme.secondaryContainer, viewModel)
            RemoteIconButton(UiStbButtons.MUTE, Icons.AutoMirrored.Filled.VolumeOff, MaterialTheme.colorScheme.secondaryContainer, viewModel)
            RemoteIconButton(UiStbButtons.SETTINGS, Icons.Default.Settings, MaterialTheme.colorScheme.secondaryContainer, viewModel)
        }

        // D-Pad cluster
        Card(
            shape = CircleShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.size(230.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                DPadButton(
                    button = UiStbButtons.UP,
                    icon = Icons.Default.KeyboardArrowUp,
                    viewModel = viewModel,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
                DPadButton(
                    button = UiStbButtons.DOWN,
                    icon = Icons.Default.KeyboardArrowDown,
                    viewModel = viewModel,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
                DPadButton(
                    button = UiStbButtons.LEFT,
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    viewModel = viewModel,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                DPadButton(
                    button = UiStbButtons.RIGHT,
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    viewModel = viewModel,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(74.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .holdablePress(UiStbButtons.OK, viewModel)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            "OK",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        // Navigation row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            RemoteIconButton(UiStbButtons.BACK, Icons.AutoMirrored.Filled.ArrowBack, MaterialTheme.colorScheme.secondaryContainer, viewModel)
            RemoteIconButton(UiStbButtons.HOME, Icons.Default.Home, MaterialTheme.colorScheme.primaryContainer, viewModel)
            RemoteIconButton(UiStbButtons.MENU, Icons.Default.Menu, MaterialTheme.colorScheme.secondaryContainer, viewModel)
            RemoteIconButton(UiStbButtons.MOUSE_TOGGLE, Icons.Default.Mouse, MaterialTheme.colorScheme.secondaryContainer, viewModel)
        }

        // Volume & Channel rockers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RockerCard(
                title = "VOL",
                upButton = UiStbButtons.VOL_UP,
                downButton = UiStbButtons.VOL_DOWN,
                viewModel = viewModel,
                modifier = Modifier.weight(1f)
            )
            RockerCard(
                title = "CH",
                upButton = UiStbButtons.CH_UP,
                downButton = UiStbButtons.CH_DOWN,
                viewModel = viewModel,
                modifier = Modifier.weight(1f)
            )
        }

        // Media controls
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SmallMediaIcon(UiStbButtons.PREVIOUS, Icons.Default.SkipPrevious, viewModel)
                    SmallMediaIcon(UiStbButtons.REWIND, Icons.Default.FastRewind, viewModel)
                    SmallMediaIcon(UiStbButtons.PLAY_PAUSE, Icons.Default.PlayArrow, viewModel)
                    SmallMediaIcon(UiStbButtons.FAST_FORWARD, Icons.Default.FastForward, viewModel)
                    SmallMediaIcon(UiStbButtons.NEXT, Icons.Default.SkipNext, viewModel)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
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

        // Quick text input for Wi-Fi ADB mode
        if (isWifiMode) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = textToSend,
                    onValueChange = { textToSend = it },
                    label = { Text("Type text to TV box (ADB)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        viewModel.sendText(textToSend)
                        textToSend = ""
                    }
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send text")
                }
            }
        }
    }
}

@Composable
private fun NumpadAndAppsTab(viewModel: RemoteViewModel) {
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
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { btn ->
                    Button(
                        onClick = { viewModel.press(btn) },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (btn == UiStbButtons.DEL) {
                            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Delete")
                        } else {
                            Text(btn.label, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        Text("Box Shortcuts & Extra Keys", style = MaterialTheme.typography.titleSmall)

        shortcuts.chunked(3).forEach { chunk ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chunk.forEach { btn ->
                    OutlinedButton(
                        onClick = { viewModel.press(btn) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(btn.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                repeat(3 - chunk.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HexCodesTab(viewModel: RemoteViewModel) {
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
                Card(
                    onClick = { viewModel.press(btn) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(btn.label, fontWeight = FontWeight.SemiBold)
                            Text(
                                btn.androidKeyEvent ?: "scancode ${btn.linuxScancode ?: "kernel-only"}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(hexByte, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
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
    containerColor: Color,
    viewModel: RemoteViewModel
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = CircleShape,
            color = containerColor,
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .holdablePress(button, viewModel)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = button.label)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(button.label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DPadButton(
    button: RemoteButton,
    icon: ImageVector,
    viewModel: RemoteViewModel,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = Color.Transparent,
        modifier = modifier
            .size(62.dp)
            .clip(CircleShape)
            .holdablePress(button, viewModel)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = button.label, modifier = Modifier.size(34.dp))
        }
    }
}

@Composable
private fun RockerCard(
    title: String,
    upButton: RemoteButton,
    downButton: RemoteButton,
    viewModel: RemoteViewModel,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(44.dp).clip(CircleShape).holdablePress(downButton, viewModel)
            ) {
                Box(contentAlignment = Alignment.Center) { Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
            }
            Text(title, fontWeight = FontWeight.SemiBold)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(44.dp).clip(CircleShape).holdablePress(upButton, viewModel)
            ) {
                Box(contentAlignment = Alignment.Center) { Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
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
    Button(
        onClick = { viewModel.press(button) },
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.height(34.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Spacer(Modifier.width(1.dp))
    }
}

@Composable
private fun Modifier.holdablePress(button: RemoteButton, viewModel: RemoteViewModel): Modifier {
    val haptics = LocalHapticFeedback.current
    return this.pointerInput(button.id) {
        detectTapGestures(
            onPress = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                viewModel.startHold(button)
                tryAwaitRelease()
                viewModel.stopHold()
            }
        )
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
        title = { Text("Android TV Box Address") },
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
                    "Note: Android adbd allows one TCP client at a time. Disconnect other adb hosts before connecting.",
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
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
