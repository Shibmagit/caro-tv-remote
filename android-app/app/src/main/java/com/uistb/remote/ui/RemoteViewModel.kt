package com.uistb.remote.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uistb.remote.BuildConfig
import com.uistb.remote.adb.AdbTcpClient
import com.uistb.remote.adb.DiscoveredBox
import com.uistb.remote.adb.LanScanner
import com.uistb.remote.bt.BluetoothHidController
import com.uistb.remote.bt.BtConnectionStatus
import com.uistb.remote.ir.IrBlasterController
import com.uistb.remote.ir.NecIrEncoder
import com.uistb.remote.model.AppearanceMode
import com.uistb.remote.model.AppSettings
import com.uistb.remote.model.RemoteButton
import com.uistb.remote.model.ThemeStyle
import com.uistb.remote.model.UiStbButtons
import com.uistb.remote.update.ReleaseInfo
import com.uistb.remote.update.UpdateChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

enum class TransportMode(val label: String) {
    WIFI_ADB("Wi-Fi ADB"),
    BLUETOOTH_HID("Bluetooth"),
    IR_BLASTER("IR Blaster")
}

data class RemoteUiState(
    val mode: TransportMode = TransportMode.WIFI_ADB,
    val irAvailable: Boolean = false,
    val isConnected: Boolean = false,
    val isConnecting: Boolean = false,
    val statusText: String = "Ready",
    val lastCodeText: String = "",
    val settings: AppSettings = AppSettings(),
    val checkingUpdate: Boolean = false,
    val updateMessage: String? = null,
    val availableRelease: ReleaseInfo? = null,
    val isScanningLan: Boolean = false,
    val discoveredBoxes: List<DiscoveredBox> = emptyList(),
    val lanScanMessage: String? = null
)

class RemoteViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("caro_remote_prefs", Context.MODE_PRIVATE)
    private val irController = IrBlasterController(application)
    private val adbClient = AdbTcpClient()
    val bluetoothController = BluetoothHidController(application)

    val btStatus: StateFlow<BtConnectionStatus> = bluetoothController.status

    private val initialSettings = loadSettings()
    private val initialMode = when {
        irController.isAvailable -> TransportMode.IR_BLASTER
        else -> TransportMode.WIFI_ADB
    }

    private val _uiState = MutableStateFlow(
        RemoteUiState(
            mode = initialMode,
            irAvailable = irController.isAvailable,
            settings = initialSettings,
            statusText = if (initialMode == TransportMode.IR_BLASTER) {
                "IR Blaster ready (NEC 0x4040 @ 38 kHz)"
            } else {
                "Wi-Fi ADB • Tap Connect for ${initialSettings.host}:${initialSettings.port}"
            }
        )
    )
    val uiState: StateFlow<RemoteUiState> = _uiState.asStateFlow()

    private var holdJob: Job? = null
    private var mouseFlushJob: Job? = null
    private val pendingMouseDx = AtomicInteger(0)
    private val pendingMouseDy = AtomicInteger(0)

    private fun loadSettings(): AppSettings {
        val styleName = prefs.getString("theme_style", ThemeStyle.LIQUID_GLASS.name)
        val appearanceName = prefs.getString("appearance_mode", AppearanceMode.DARK.name)
        return AppSettings(
            themeStyle = runCatching { ThemeStyle.valueOf(styleName!!) }.getOrDefault(ThemeStyle.LIQUID_GLASS),
            appearanceMode = runCatching { AppearanceMode.valueOf(appearanceName!!) }.getOrDefault(AppearanceMode.DARK),
            accentColorArgb = prefs.getLong("accent_argb", 0xFF38BDF8),
            amoledBlack = prefs.getBoolean("amoled_black", false),
            highRefreshRate120Fps = prefs.getBoolean("high_refresh_120fps", true),
            hapticsEnabled = prefs.getBoolean("haptics_enabled", true),
            keepScreenOn = prefs.getBoolean("keep_screen_on", true),
            repeatDelayMs = prefs.getLong("repeat_delay_ms", 130L),
            repeatPeriodMs = prefs.getLong("repeat_period_ms", 120L),
            touchpadSensitivity = prefs.getFloat("touchpad_sensitivity", 2.0f),
            host = prefs.getString("host", "192.168.254.10") ?: "192.168.254.10",
            port = prefs.getInt("port", 5555)
        )
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_uiState.value.settings)
        prefs.edit()
            .putString("theme_style", updated.themeStyle.name)
            .putString("appearance_mode", updated.appearanceMode.name)
            .putLong("accent_argb", updated.accentColorArgb)
            .putBoolean("amoled_black", updated.amoledBlack)
            .putBoolean("high_refresh_120fps", updated.highRefreshRate120Fps)
            .putBoolean("haptics_enabled", updated.hapticsEnabled)
            .putBoolean("keep_screen_on", updated.keepScreenOn)
            .putLong("repeat_delay_ms", updated.repeatDelayMs)
            .putLong("repeat_period_ms", updated.repeatPeriodMs)
            .putFloat("touchpad_sensitivity", updated.touchpadSensitivity)
            .putString("host", updated.host)
            .putInt("port", updated.port)
            .apply()
        _uiState.update { it.copy(settings = updated) }
    }

    fun setMode(mode: TransportMode) {
        when (mode) {
            TransportMode.IR_BLASTER -> {
                if (!irController.isAvailable) {
                    _uiState.update { it.copy(statusText = "No IR blaster hardware on this phone") }
                    return
                }
                _uiState.update {
                    it.copy(mode = mode, statusText = "IR Blaster ready (NEC 0x4040 @ 38 kHz)")
                }
            }
            TransportMode.BLUETOOTH_HID -> {
                bluetoothController.initialize().onFailure { err ->
                    _uiState.update { it.copy(statusText = err.message ?: "Bluetooth unavailable") }
                }
                _uiState.update {
                    val btName = btStatus.value.connectedDeviceName
                    it.copy(
                        mode = mode,
                        statusText = if (btName != null) "Bluetooth connected: $btName" else btStatus.value.message
                    )
                }
            }
            TransportMode.WIFI_ADB -> {
                val s = _uiState.value.settings
                _uiState.update {
                    it.copy(
                        mode = mode,
                        statusText = if (it.isConnected) "Fast Wi-Fi ADB connected (${s.host})"
                        else "Wi-Fi ADB (${s.host}:${s.port})"
                    )
                }
            }
        }
    }

    fun updateTarget(host: String, port: Int) {
        val cleanHost = host.trim().ifEmpty { "192.168.254.10" }
        val cleanPort = port.coerceIn(1, 65535)
        updateSettings { it.copy(host = cleanHost, port = cleanPort) }
        if (_uiState.value.mode == TransportMode.WIFI_ADB) {
            connectAdb()
        }
    }

    fun connectAdb() {
        val s = _uiState.value.settings
        viewModelScope.launch {
            _uiState.update { it.copy(isConnecting = true, statusText = "Connecting to ${s.host}:${s.port}...") }
            adbClient.connect(s.host, s.port).onSuccess { banner ->
                val model = banner.substringAfter("model=", s.host).substringBefore(";")
                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        isConnected = true,
                        statusText = "Fast ADB connected: $model"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        isConnected = false,
                        statusText = "Connect failed: ${err.message ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun disconnectAdb() {
        viewModelScope.launch {
            adbClient.disconnect()
            _uiState.update { it.copy(isConnected = false, statusText = "Wi-Fi ADB disconnected") }
        }
    }

    fun initAndRefreshBluetooth() {
        bluetoothController.initialize().onFailure { err ->
            _uiState.update { it.copy(statusText = err.message ?: "Bluetooth init failed") }
        }
        bluetoothController.refreshStatus()
    }

    fun connectBluetoothDevice(address: String) {
        bluetoothController.connectToAddress(address).onSuccess {
            _uiState.update { it.copy(statusText = "Connecting Bluetooth to $address...") }
        }.onFailure { err ->
            _uiState.update { it.copy(statusText = err.message ?: "Bluetooth connect failed") }
        }
    }

    fun disconnectBluetooth() {
        bluetoothController.disconnect()
        _uiState.update { it.copy(statusText = "Bluetooth disconnected") }
    }

    fun scanLanForBoxes() {
        if (_uiState.value.isScanningLan) return
        val port = _uiState.value.settings.port
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isScanningLan = true,
                    lanScanMessage = "Scanning Wi-Fi network on port $port..."
                )
            }
            val found = LanScanner.scanPort5555(port)
            _uiState.update {
                it.copy(
                    isScanningLan = false,
                    discoveredBoxes = found,
                    lanScanMessage = if (found.isEmpty()) {
                        "No ADB boxes found on port $port. Make sure Wi-Fi and Debugging are ON."
                    } else {
                        "Found ${found.size} device(s) — tap one to connect"
                    }
                )
            }
        }
    }

    fun press(button: RemoteButton) {
        viewModelScope.launch { sendOnce(button) }
    }

    fun startHold(button: RemoteButton) {
        stopHold()
        holdJob = viewModelScope.launch {
            sendOnce(button)
            if (!button.repeatable) return@launch
            val settings = _uiState.value.settings
            delay(settings.repeatDelayMs)
            while (isActive) {
                if (_uiState.value.mode == TransportMode.IR_BLASTER) {
                    irController.sendRepeat()
                } else {
                    sendOnce(button)
                }
                delay(settings.repeatPeriodMs)
            }
        }
    }

    fun stopHold() {
        holdJob?.cancel()
        holdJob = null
    }

    fun resetMouseQueue() {
        pendingMouseDx.set(0)
        pendingMouseDy.set(0)
    }

    fun sendMouseMove(dx: Int, dy: Int) {
        if (dx == 0 && dy == 0) return
        pendingMouseDx.addAndGet(dx)
        pendingMouseDy.addAndGet(dy)
        if (mouseFlushJob?.isActive == true) return

        mouseFlushJob = viewModelScope.launch(Dispatchers.IO) {
            // Strictly sequential inflight loop on IO thread: awaits OKAY/sendReport so zero queue builds up
            while (isActive) {
                val mx = pendingMouseDx.getAndSet(0)
                val my = pendingMouseDy.getAndSet(0)
                if (mx == 0 && my == 0) break

                when (_uiState.value.mode) {
                    TransportMode.WIFI_ADB -> {
                        if (ensureAdbConnected()) {
                            adbClient.sendMouseMove(mx, my)
                        } else {
                            resetMouseQueue()
                            break
                        }
                    }
                    TransportMode.BLUETOOTH_HID -> {
                        bluetoothController.sendMouseReport(0, mx, my, 0)
                    }
                    TransportMode.IR_BLASTER -> break
                }
                delay(16L)
            }
        }
    }

    fun sendMouseClick() {
        viewModelScope.launch {
            when (_uiState.value.mode) {
                TransportMode.WIFI_ADB -> {
                    if (ensureAdbConnected()) {
                        adbClient.sendMouseClick()
                        _uiState.update { it.copy(lastCodeText = "ADB Mouse Click") }
                    }
                }
                TransportMode.BLUETOOTH_HID -> {
                    bluetoothController.sendMouseReport(1, 0, 0, 0)
                    delay(20)
                    bluetoothController.sendMouseReport(0, 0, 0, 0)
                    _uiState.update { it.copy(lastCodeText = "BT Mouse Click") }
                }
                TransportMode.IR_BLASTER -> sendOnce(UiStbButtons.OK)
            }
        }
    }

    fun sendMouseScroll(delta: Int) {
        viewModelScope.launch {
            when (_uiState.value.mode) {
                TransportMode.WIFI_ADB -> {
                    if (ensureAdbConnected()) adbClient.sendMouseScroll(delta)
                }
                TransportMode.BLUETOOTH_HID -> bluetoothController.sendMouseReport(0, 0, 0, delta)
                TransportMode.IR_BLASTER -> {
                    sendOnce(if (delta > 0) UiStbButtons.UP else UiStbButtons.DOWN)
                }
            }
        }
    }

    fun sendText(text: String, pressEnter: Boolean) {
        viewModelScope.launch {
            when (_uiState.value.mode) {
                TransportMode.WIFI_ADB -> {
                    if (!ensureAdbConnected()) return@launch
                    adbClient.sendText(text, pressEnter).onSuccess {
                        _uiState.update { it.copy(lastCodeText = "ADB Text (${text.length} chars)") }
                    }.onFailure { err ->
                        _uiState.update { it.copy(isConnected = false, statusText = "Text failed: ${err.message}") }
                    }
                }
                TransportMode.BLUETOOTH_HID -> {
                    bluetoothController.sendText(text, pressEnter).onSuccess {
                        _uiState.update { it.copy(lastCodeText = "BT Text (${text.length} chars)") }
                    }.onFailure { err ->
                        _uiState.update { it.copy(statusText = err.message ?: "Bluetooth text failed") }
                    }
                }
                TransportMode.IR_BLASTER -> {
                    var sent = 0
                    var skipped = 0
                    for (ch in text) {
                        val btn = UiStbButtons.irButtonForChar(ch)
                        if (btn != null) {
                            irController.sendCommand(btn.irHex)
                            sent++
                            delay(90)
                        } else {
                            skipped++
                        }
                    }
                    if (pressEnter) {
                        irController.sendCommand(UiStbButtons.OK.irHex)
                    }
                    _uiState.update {
                        it.copy(
                            lastCodeText = if (skipped > 0) {
                                "IR sent $sent chars ($skipped A-Z unsupported by IR)"
                            } else {
                                "IR sent $sent chars"
                            }
                        )
                    }
                }
            }
        }
    }

    fun sendBackspace() {
        viewModelScope.launch {
            when (_uiState.value.mode) {
                TransportMode.WIFI_ADB -> if (ensureAdbConnected()) adbClient.sendBackspace()
                TransportMode.BLUETOOTH_HID -> bluetoothController.sendBackspace()
                TransportMode.IR_BLASTER -> sendOnce(UiStbButtons.DEL)
            }
        }
    }

    fun checkForUpdates() {
        viewModelScope.launch {
            _uiState.update { it.copy(checkingUpdate = true, updateMessage = "Checking GitHub Releases...") }
            UpdateChecker.checkLatest(BuildConfig.VERSION_NAME).onSuccess { info ->
                _uiState.update {
                    it.copy(
                        checkingUpdate = false,
                        availableRelease = info,
                        updateMessage = if (info.isNewer) {
                            "Update available: ${info.latestTag} (you have v${BuildConfig.VERSION_NAME})"
                        } else {
                            "Up to date (v${BuildConfig.VERSION_NAME}, latest ${info.latestTag})"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        checkingUpdate = false,
                        updateMessage = "Update check failed: ${err.message}"
                    )
                }
            }
        }
    }

    private suspend fun ensureAdbConnected(): Boolean {
        if (adbClient.isConnected) return true
        val s = _uiState.value.settings
        val conn = adbClient.connect(s.host, s.port)
        return if (conn.isSuccess) {
            _uiState.update { it.copy(isConnected = true, statusText = "Fast ADB connected (${s.host})") }
            true
        } else {
            _uiState.update {
                it.copy(
                    isConnected = false,
                    statusText = "ADB connect failed: ${conn.exceptionOrNull()?.message}"
                )
            }
            false
        }
    }

    private suspend fun sendOnce(button: RemoteButton) {
        val irByteHex = "0x" + button.irHex.toString(16).padStart(2, '0')
        when (_uiState.value.mode) {
            TransportMode.IR_BLASTER -> {
                val necHex = NecIrEncoder.formatAmlogicCodeHex(button.irHex)
                irController.sendCommand(button.irHex).onSuccess {
                    _uiState.update { it.copy(lastCodeText = "IR ${button.label}: $irByteHex ($necHex)") }
                }.onFailure { err ->
                    _uiState.update { it.copy(statusText = "IR failed: ${err.message}") }
                }
            }
            TransportMode.BLUETOOTH_HID -> {
                bluetoothController.sendButton(button).onSuccess {
                    _uiState.update { it.copy(lastCodeText = "BT ${button.label}") }
                }.onFailure { err ->
                    _uiState.update { it.copy(statusText = err.message ?: "Bluetooth send failed") }
                }
            }
            TransportMode.WIFI_ADB -> {
                if (!ensureAdbConnected()) return
                adbClient.sendButton(button).onSuccess {
                    val target = button.linuxScancode?.let { "scancode $it" } ?: button.androidKeyEvent.orEmpty()
                    _uiState.update { it.copy(lastCodeText = "ADB ${button.label}: $target") }
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isConnected = adbClient.isConnected,
                            statusText = err.message ?: "ADB send failed"
                        )
                    }
                }
            }
        }
    }

    override fun onCleared() {
        stopHold()
        mouseFlushJob?.cancel()
        bluetoothController.release()
        super.onCleared()
    }
}
