package com.uistb.remote.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uistb.remote.BuildConfig
import com.uistb.remote.adb.AdbTcpClient
import com.uistb.remote.adb.BridgeUdpClient
import com.uistb.remote.adb.DiscoveredBox
import com.uistb.remote.adb.LanScanner
import com.uistb.remote.bt.BluetoothHidController
import com.uistb.remote.bt.BtConnectionStatus
import com.uistb.remote.haptic.HapticManager
import com.uistb.remote.ir.IrBlasterController
import com.uistb.remote.ir.NecIrEncoder
import com.uistb.remote.model.AppearanceMode
import com.uistb.remote.model.AppSettings
import com.uistb.remote.model.ButtonShapeStyle
import com.uistb.remote.model.HapticStrength
import com.uistb.remote.model.RemoteButton
import com.uistb.remote.model.ScrollMode
import com.uistb.remote.model.ThemeStyle
import com.uistb.remote.model.UiStbButtons
import com.uistb.remote.sensor.AirMouseController
import com.uistb.remote.sensor.AirMouseStatus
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

enum class NoticeAction {
    SWITCH_TO_WIFI_ADB,
    OPEN_WIFI_DIALOG,
    OPEN_BT_DIALOG,
    TRIGGER_IR_MOUSE_TOGGLE
}

data class AppNotice(
    val title: String,
    val message: String,
    val isError: Boolean = true,
    val actionLabel: String? = null,
    val action: NoticeAction? = null
)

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
    val lanScanMessage: String? = null,
    val activeNotice: AppNotice? = null,
    val isVoiceListening: Boolean = false,
    val voicePartialText: String = "",
    val voiceTextDraft: String = "",
    val isDragHeld: Boolean = false
)

class RemoteViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("caro_remote_prefs", Context.MODE_PRIVATE)
    private val irController = IrBlasterController(application)
    private val adbClient = AdbTcpClient()
    private val bridgeUdpClient = BridgeUdpClient()
    private val hapticManager = HapticManager(application)
    val bluetoothController = BluetoothHidController(application)
    private val airMouseController = AirMouseController(application)

    val btStatus: StateFlow<BtConnectionStatus> = bluetoothController.status
    val airMouseStatus: StateFlow<AirMouseStatus> = airMouseController.status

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
    private var bridgeFlushJob: Job? = null
    private var scrollFlushJob: Job? = null
    private var horizontalScrollFlushJob: Job? = null
    private var scrollHoldJob: Job? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private val pendingMouseDx = AtomicInteger(0)
    private val pendingMouseDy = AtomicInteger(0)
    private val pendingBridgeLock = Any()
    private var pendingBridgeDx = 0f
    private var pendingBridgeDy = 0f
    private val pendingScroll = AtomicInteger(0)
    private val pendingHorizontalScroll = AtomicInteger(0)

    init {
        airMouseController.updateTuning(
            sensitivity = initialSettings.airMouseSensitivity,
            smoothing = initialSettings.airMouseSmoothing,
            deadzone = initialSettings.airMouseDeadzone,
            invertY = initialSettings.airMouseInvertY
        )
    }

    private fun loadSettings(): AppSettings {
        val styleName = prefs.getString("theme_style", ThemeStyle.LIQUID_GLASS.name)
        val appearanceName = prefs.getString("appearance_mode", AppearanceMode.DARK.name)
        val hapticName = prefs.getString("haptic_strength", HapticStrength.CRISP_CLICK.name)
        val shapeName = prefs.getString("button_shape", ButtonShapeStyle.ROUNDED.name)
        val scrollModeName = prefs.getString("scroll_mode", ScrollMode.MOUSE_WHEEL.name)
        return AppSettings(
            themeStyle = runCatching { ThemeStyle.valueOf(styleName!!) }.getOrDefault(ThemeStyle.LIQUID_GLASS),
            appearanceMode = runCatching { AppearanceMode.valueOf(appearanceName!!) }.getOrDefault(AppearanceMode.DARK),
            accentColorArgb = prefs.getLong("accent_argb", 0xFF38BDF8),
            amoledBlack = prefs.getBoolean("amoled_black", false),
            glassIntensity = prefs.getFloat("glass_intensity", 1.0f),
            reduceAnimation = prefs.getBoolean("reduce_animation", false),
            reduceDynamicBlur = prefs.getBoolean("reduce_dynamic_blur", false),
            realTimeLiquidGlass = prefs.getBoolean("real_time_liquid_glass", true),
            glassBetterPerformance = prefs.getBoolean("glass_better_perf", false),
            progressiveBlur = prefs.getBoolean("progressive_blur", true),
            glassBlurRadiusDp = prefs.getFloat("glass_blur_dp", 8.0f),
            glassRefractionStrength = prefs.getFloat("glass_refract_strength", 1.15f),
            buttonShapeStyle = runCatching { ButtonShapeStyle.valueOf(shapeName!!) }.getOrDefault(ButtonShapeStyle.ROUNDED),
            highRefreshRate120Fps = prefs.getBoolean("high_refresh_120fps", true),
            hapticsEnabled = prefs.getBoolean("haptics_enabled", true),
            touchpadHapticsEnabled = prefs.getBoolean("touchpad_haptics_enabled", false),
            hapticStrength = runCatching { HapticStrength.valueOf(hapticName!!) }.getOrDefault(HapticStrength.CRISP_CLICK),
            usePredefinedLraHaptics = prefs.getBoolean("use_predefined_lra", false),
            keepScreenOn = prefs.getBoolean("keep_screen_on", true),
            hideSystemNavBar = prefs.getBoolean("hide_system_nav_bar", true),
            repeatDelayMs = prefs.getLong("repeat_delay_ms", 130L),
            repeatPeriodMs = prefs.getLong("repeat_period_ms", 120L),
            touchpadSensitivity = prefs.getFloat("touchpad_sensitivity", 2.0f),
            scrollSpeed = prefs.getFloat("scroll_speed", 1.4f),
            scrollMode = runCatching { ScrollMode.valueOf(scrollModeName!!) }.getOrDefault(ScrollMode.MOUSE_WHEEL),
            naturalScrolling = prefs.getBoolean("natural_scrolling", true),
            airMouseSensitivity = prefs.getFloat("air_mouse_sensitivity", 1.6f),
            airMouseSmoothing = prefs.getFloat("air_mouse_smoothing", 0.28f),
            airMouseDeadzone = prefs.getFloat("air_mouse_deadzone", 0.03f),
            airMouseInvertY = prefs.getBoolean("air_mouse_invert_y", false),
            shibmaBridgeEnabled = prefs.getBoolean("shibma_bridge_enabled", false),
            shibmaBridgePort = prefs.getInt("shibma_bridge_port", 5566),
            autoSendVoiceText = prefs.getBoolean("auto_send_voice", true),
            voiceAutoSubmitEnter = prefs.getBoolean("voice_auto_enter", true),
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
            .putFloat("glass_intensity", updated.glassIntensity)
            .putBoolean("reduce_animation", updated.reduceAnimation)
            .putBoolean("reduce_dynamic_blur", updated.reduceDynamicBlur)
            .putBoolean("real_time_liquid_glass", updated.realTimeLiquidGlass)
            .putBoolean("glass_better_perf", updated.glassBetterPerformance)
            .putBoolean("progressive_blur", updated.progressiveBlur)
            .putFloat("glass_blur_dp", updated.glassBlurRadiusDp)
            .putFloat("glass_refract_strength", updated.glassRefractionStrength)
            .putString("button_shape", updated.buttonShapeStyle.name)
            .putBoolean("high_refresh_120fps", updated.highRefreshRate120Fps)
            .putBoolean("haptics_enabled", updated.hapticsEnabled)
            .putBoolean("touchpad_haptics_enabled", updated.touchpadHapticsEnabled)
            .putString("haptic_strength", updated.hapticStrength.name)
            .putBoolean("use_predefined_lra", updated.usePredefinedLraHaptics)
            .putBoolean("keep_screen_on", updated.keepScreenOn)
            .putBoolean("hide_system_nav_bar", updated.hideSystemNavBar)
            .putLong("repeat_delay_ms", updated.repeatDelayMs)
            .putLong("repeat_period_ms", updated.repeatPeriodMs)
            .putFloat("touchpad_sensitivity", updated.touchpadSensitivity)
            .putFloat("scroll_speed", updated.scrollSpeed)
            .putString("scroll_mode", updated.scrollMode.name)
            .putBoolean("natural_scrolling", updated.naturalScrolling)
            .putFloat("air_mouse_sensitivity", updated.airMouseSensitivity)
            .putFloat("air_mouse_smoothing", updated.airMouseSmoothing)
            .putFloat("air_mouse_deadzone", updated.airMouseDeadzone)
            .putBoolean("air_mouse_invert_y", updated.airMouseInvertY)
            .putBoolean("shibma_bridge_enabled", updated.shibmaBridgeEnabled)
            .putInt("shibma_bridge_port", updated.shibmaBridgePort)
            .putBoolean("auto_send_voice", updated.autoSendVoiceText)
            .putBoolean("voice_auto_enter", updated.voiceAutoSubmitEnter)
            .putString("host", updated.host)
            .putInt("port", updated.port)
            .apply()
        airMouseController.updateTuning(
            sensitivity = updated.airMouseSensitivity,
            smoothing = updated.airMouseSmoothing,
            deadzone = updated.airMouseDeadzone,
            invertY = updated.airMouseInvertY
        )
        _uiState.update { it.copy(settings = updated) }
    }

    fun hasHardwareVibrator(): Boolean = hapticManager.hasHardwareVibrator()

    fun resetSettings() {
        val currentHost = _uiState.value.settings.host
        val currentPort = _uiState.value.settings.port
        updateSettings { AppSettings(host = currentHost, port = currentPort) }
        showNotice(
            title = "Settings Reset",
            message = "All themes, touchpad, and haptic preferences were restored to defaults (your box IP was kept).",
            isError = false
        )
    }

    fun testHapticNow() {
        val s = _uiState.value.settings
        hapticManager.performTap(s.hapticStrength, s.usePredefinedLraHaptics)
    }

    fun performButtonHaptic() {
        val s = _uiState.value.settings
        if (s.hapticsEnabled) {
            hapticManager.performTap(s.hapticStrength, s.usePredefinedLraHaptics)
        }
    }

    fun performTouchpadTapHaptic() {
        val s = _uiState.value.settings
        if (s.touchpadHapticsEnabled) {
            hapticManager.performTap(s.hapticStrength, s.usePredefinedLraHaptics)
        }
    }

    fun setMode(mode: TransportMode) {
        if (_uiState.value.isDragHeld) setDragHeld(false)
        when (mode) {
            TransportMode.IR_BLASTER -> {
                if (!irController.isAvailable) {
                    showNotice(
                        title = "No IR Blaster Detected",
                        message = "This phone does not have built-in IR hardware. Use Wi-Fi ADB or Bluetooth mode instead.",
                        actionLabel = "Use Wi-Fi ADB",
                        action = NoticeAction.SWITCH_TO_WIFI_ADB
                    )
                    return
                }
                _uiState.update {
                    it.copy(mode = mode, statusText = "IR Blaster ready (NEC 0x4040 @ 38 kHz)")
                }
            }
            TransportMode.BLUETOOTH_HID -> {
                val initRes = bluetoothController.initialize()
                _uiState.update {
                    val btName = btStatus.value.connectedDeviceName
                    it.copy(
                        mode = mode,
                        statusText = if (btName != null) "Bluetooth connected: $btName" else btStatus.value.message
                    )
                }
                initRes.onFailure { err ->
                    showNotice(
                        title = "Bluetooth Setup Needed",
                        message = err.message ?: "Unable to initialize Bluetooth HID.",
                        actionLabel = "Open Bluetooth Picker",
                        action = NoticeAction.OPEN_BT_DIALOG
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

    fun dismissNotice() {
        _uiState.update { it.copy(activeNotice = null) }
    }

    fun showNotice(
        title: String,
        message: String,
        isError: Boolean = true,
        actionLabel: String? = null,
        action: NoticeAction? = null
    ) {
        _uiState.update {
            it.copy(
                activeNotice = AppNotice(
                    title = title,
                    message = message,
                    isError = isError,
                    actionLabel = actionLabel,
                    action = action
                )
            )
        }
    }

    fun onTouchpadSelected() {
        if (_uiState.value.mode == TransportMode.IR_BLASTER) {
            showNotice(
                title = "Touchpad in IR Mode",
                message = "IR blasters cannot send continuous finger-drag mouse coordinates. You can toggle the TV box's built-in IR Mouse Mode (0x47) and steer with the D-Pad, or switch to Wi-Fi ADB for full touchpad control.",
                isError = false,
                actionLabel = "Switch to Wi-Fi ADB",
                action = NoticeAction.SWITCH_TO_WIFI_ADB
            )
        }
    }

    fun startAirMouse(): Boolean {
        if (!airMouseController.isSupported) {
            showNotice(
                title = "Air Mouse Sensor Unavailable",
                message = "This device does not expose a hardware gyroscope or rotation sensor. Switch to the 2D Touchpad tab instead.",
                isError = false
            )
            return false
        }
        val state = _uiState.value
        if (state.mode == TransportMode.IR_BLASTER && !state.settings.shibmaBridgeEnabled) {
            showNotice(
                title = "Air Mouse in IR Mode",
                message = "Continuous gyroscope Air Mouse movement requires Wi-Fi ADB, Shibma UDP Bridge, or Bluetooth HID. Switch to Wi-Fi ADB or toggle IR Mouse Mode (0x47).",
                isError = false,
                actionLabel = "Switch to Wi-Fi ADB",
                action = NoticeAction.SWITCH_TO_WIFI_ADB
            )
            airMouseController.stop()
            return false
        }
        return airMouseController.start { dx, dy, rawDx, rawDy ->
            dispatchAirMouseDelta(dx, dy, rawDx, rawDy)
        }
    }

    fun stopAirMouse() {
        if (_uiState.value.isDragHeld) setDragHeld(false)
        airMouseController.stop()
        synchronized(pendingBridgeLock) {
            pendingBridgeDx = 0f
            pendingBridgeDy = 0f
        }
        resetMouseQueue()
    }

    fun setDragHeld(held: Boolean) {
        val state = _uiState.value
        if (state.mode == TransportMode.IR_BLASTER && !state.settings.shibmaBridgeEnabled) {
            _uiState.update { it.copy(isDragHeld = false) }
            return
        }
        if (state.isDragHeld == held) return
        performTouchpadTapHaptic()
        _uiState.update {
            it.copy(
                isDragHeld = held,
                lastCodeText = if (held) "Hold & Drag Active" else "Drag Released"
            )
        }
        viewModelScope.launch(Dispatchers.IO) {
            when (state.mode) {
                TransportMode.WIFI_ADB -> {
                    if (state.settings.shibmaBridgeEnabled) {
                        bridgeUdpClient.sendPacket(
                            host = state.settings.host,
                            port = state.settings.shibmaBridgePort,
                            drag = held
                        )
                    } else if (ensureAdbConnected()) {
                        adbClient.sendMouseButtonState(held)
                    }
                }
                TransportMode.BLUETOOTH_HID -> {
                    bluetoothController.setMouseLeftButtonHeld(held)
                }
                TransportMode.IR_BLASTER -> {
                    if (state.settings.shibmaBridgeEnabled) {
                        bridgeUdpClient.sendPacket(
                            host = state.settings.host,
                            port = state.settings.shibmaBridgePort,
                            drag = held
                        )
                    }
                }
            }
        }
    }

    fun toggleDragHeld() {
        setDragHeld(!_uiState.value.isDragHeld)
    }

    fun sendGestureAction(gestureName: String) {
        performButtonHaptic()
        val state = _uiState.value
        if (state.mode == TransportMode.WIFI_ADB && state.settings.shibmaBridgeEnabled) {
            viewModelScope.launch(Dispatchers.IO) {
                bridgeUdpClient.sendPacket(
                    host = state.settings.host,
                    port = state.settings.shibmaBridgePort,
                    gesture = gestureName
                )
            }
            _uiState.update { it.copy(lastCodeText = "Bridge Gesture: ${gestureName.uppercase()}") }
            return
        }
        when (gestureName.lowercase()) {
            "back" -> press(UiStbButtons.BACK)
            "home" -> press(UiStbButtons.HOME)
            "menu" -> press(UiStbButtons.MENU)
        }
    }

    fun toggleAirMousePause() {
        performTouchpadTapHaptic()
        val nowPaused = airMouseController.togglePaused()
        _uiState.update {
            it.copy(lastCodeText = if (nowPaused) "Air Mouse Paused (Clutch)" else "Air Mouse Aiming Active")
        }
    }

    fun recenterAirMouse() {
        performTouchpadTapHaptic()
        airMouseController.recenter()
        _uiState.update { it.copy(lastCodeText = "Air Mouse Re-Centered") }
    }

    fun sendAirMouseClick() {
        if (_uiState.value.isDragHeld) {
            setDragHeld(false)
            return
        }
        airMouseController.stabilizeForClick()
        sendMouseClick()
    }

    fun sendAirMouseBackClick() {
        val state = _uiState.value
        if (state.mode == TransportMode.WIFI_ADB && state.settings.shibmaBridgeEnabled) {
            performButtonHaptic()
            viewModelScope.launch {
                bridgeUdpClient.sendPacket(
                    host = state.settings.host,
                    port = state.settings.shibmaBridgePort,
                    rightClick = true
                )
            }
            _uiState.update { it.copy(lastCodeText = "Bridge Right-Click / Back") }
        } else {
            press(UiStbButtons.BACK)
        }
    }

    private fun dispatchAirMouseDelta(dx: Int, dy: Int, rawDx: Float, rawDy: Float) {
        val state = _uiState.value
        if (state.mode == TransportMode.WIFI_ADB && state.settings.shibmaBridgeEnabled) {
            sendBridgeMove(rawDx, rawDy)
        } else if (dx != 0 || dy != 0) {
            sendMouseMove(dx, dy)
        }
    }

    private fun sendBridgeMove(dx: Float, dy: Float) {
        if (dx == 0f && dy == 0f) return
        synchronized(pendingBridgeLock) {
            pendingBridgeDx += dx
            pendingBridgeDy += dy
        }
        if (bridgeFlushJob?.isActive == true) return
        bridgeFlushJob = viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                val bx: Float
                val by: Float
                synchronized(pendingBridgeLock) {
                    bx = pendingBridgeDx
                    by = pendingBridgeDy
                    pendingBridgeDx = 0f
                    pendingBridgeDy = 0f
                }
                if (bx == 0f && by == 0f) break
                val s = _uiState.value.settings
                bridgeUdpClient.sendPacket(
                    host = s.host,
                    port = s.shibmaBridgePort,
                    dx = bx,
                    dy = by
                )
                delay(16L)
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
                val msg = err.message ?: "Unable to connect to ${s.host}:${s.port}"
                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        isConnected = false,
                        statusText = "Connect failed: $msg"
                    )
                }
                showNotice(
                    title = "Wi-Fi ADB Connection Failed",
                    message = "$msg\n\nMake sure your TV box and phone are on the same Wi-Fi, USB/Network Debugging is ON, and no other PC/device holds an ADB session.",
                    actionLabel = "Scan / Edit IP",
                    action = NoticeAction.OPEN_WIFI_DIALOG
                )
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
            val msg = err.message ?: "Bluetooth connect failed"
            _uiState.update { it.copy(statusText = msg) }
            showNotice(
                title = "Bluetooth Connection Error",
                message = msg,
                actionLabel = "Open Bluetooth Picker",
                action = NoticeAction.OPEN_BT_DIALOG
            )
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
        performButtonHaptic()
        viewModelScope.launch { sendOnce(button) }
    }

    fun startHold(button: RemoteButton) {
        stopHold()
        performButtonHaptic()
        holdJob = viewModelScope.launch {
            sendOnce(button)
            if (!button.repeatable || _uiState.value.activeNotice != null) return@launch
            val settings = _uiState.value.settings
            delay(settings.repeatDelayMs)
            while (isActive && _uiState.value.activeNotice == null) {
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
        pendingScroll.set(0)
        pendingHorizontalScroll.set(0)
    }

    fun sendMouseMove(dx: Int, dy: Int) {
        if (dx == 0 && dy == 0) return
        val cur = _uiState.value
        if (cur.mode == TransportMode.WIFI_ADB && cur.settings.shibmaBridgeEnabled) {
            sendBridgeMove(dx.toFloat(), dy.toFloat())
            return
        }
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
                        bluetoothController.sendMouseReport(bluetoothController.mouseButtonsMask, mx, my, 0)
                    }
                    TransportMode.IR_BLASTER -> break
                }
                delay(16L)
            }
        }
    }

    fun sendMouseClick() {
        if (_uiState.value.isDragHeld) {
            setDragHeld(false)
            return
        }
        performTouchpadTapHaptic()
        viewModelScope.launch(Dispatchers.IO) {
            val state = _uiState.value
            when (state.mode) {
                TransportMode.WIFI_ADB -> {
                    if (state.settings.shibmaBridgeEnabled) {
                        bridgeUdpClient.sendPacket(
                            host = state.settings.host,
                            port = state.settings.shibmaBridgePort,
                            click = true
                        )
                        _uiState.update { it.copy(lastCodeText = "Bridge Air Mouse Click") }
                    } else if (ensureAdbConnected()) {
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
        if (delta == 0) return
        val signed = if (_uiState.value.settings.naturalScrolling) delta else -delta
        pendingScroll.addAndGet(signed)
        if (scrollFlushJob?.isActive == true) return

        scrollFlushJob = viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                val cur = pendingScroll.get()
                if (cur == 0) break
                val step = if (cur > 0) 1 else -1
                pendingScroll.addAndGet(-step)
                val scrollMode = _uiState.value.settings.scrollMode

                when (_uiState.value.mode) {
                    TransportMode.WIFI_ADB -> {
                        val curSettings = _uiState.value.settings
                        if (curSettings.shibmaBridgeEnabled) {
                            bridgeUdpClient.sendPacket(
                                host = curSettings.host,
                                port = curSettings.shibmaBridgePort,
                                scrollV = step.toFloat()
                            )
                        } else {
                            if (!ensureAdbConnected()) {
                                pendingScroll.set(0)
                                break
                            }
                            if (scrollMode == ScrollMode.DPAD_STEP) {
                                adbClient.sendButton(if (step > 0) UiStbButtons.UP else UiStbButtons.DOWN)
                            } else {
                                adbClient.sendMouseScroll(step)
                            }
                        }
                    }
                    TransportMode.BLUETOOTH_HID -> {
                        if (scrollMode == ScrollMode.DPAD_STEP) {
                            bluetoothController.sendButton(if (step > 0) UiStbButtons.UP else UiStbButtons.DOWN)
                        } else {
                            bluetoothController.sendMouseReport(0, 0, 0, step)
                        }
                    }
                    TransportMode.IR_BLASTER -> {
                        sendOnce(if (step > 0) UiStbButtons.UP else UiStbButtons.DOWN)
                    }
                }
                delay(48L)
            }
        }
    }

    fun startScrollHold(direction: Int) {
        stopScrollHold()
        performTouchpadTapHaptic()
        scrollHoldJob = viewModelScope.launch {
            sendMouseScroll(direction)
            delay(180L)
            while (isActive) {
                sendMouseScroll(direction)
                delay(90L)
            }
        }
    }

    fun stopScrollHold() {
        scrollHoldJob?.cancel()
        scrollHoldJob = null
    }

    fun sendHorizontalScroll(delta: Int) {
        if (delta == 0) return
        val signed = if (_uiState.value.settings.naturalScrolling) -delta else delta
        pendingHorizontalScroll.addAndGet(signed)
        if (horizontalScrollFlushJob?.isActive == true) return

        horizontalScrollFlushJob = viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                val cur = pendingHorizontalScroll.get()
                if (cur == 0) break
                val step = if (cur > 0) 1 else -1
                pendingHorizontalScroll.addAndGet(-step)
                val scrollMode = _uiState.value.settings.scrollMode
                val dirButton = if (step > 0) UiStbButtons.RIGHT else UiStbButtons.LEFT

                when (_uiState.value.mode) {
                    TransportMode.WIFI_ADB -> {
                        val curSettings = _uiState.value.settings
                        if (curSettings.shibmaBridgeEnabled) {
                            bridgeUdpClient.sendPacket(
                                host = curSettings.host,
                                port = curSettings.shibmaBridgePort,
                                scrollH = step.toFloat()
                            )
                        } else {
                            if (!ensureAdbConnected()) {
                                pendingHorizontalScroll.set(0)
                                break
                            }
                            adbClient.sendButton(dirButton)
                        }
                    }
                    TransportMode.BLUETOOTH_HID -> {
                        if (scrollMode == ScrollMode.DPAD_STEP) {
                            bluetoothController.sendButton(dirButton)
                        } else {
                            bluetoothController.sendMouseReport(0, 0, 0, 0, step)
                        }
                    }
                    TransportMode.IR_BLASTER -> sendOnce(dirButton)
                }
                delay(55L)
            }
        }
    }

    fun canUseInlineSpeech(): Boolean = SpeechRecognizer.isRecognitionAvailable(getApplication())

    fun startLiveVoiceInput(onUnavailable: () -> Unit) {
        if (!canUseInlineSpeech()) {
            onUnavailable()
            return
        }
        cancelLiveVoiceInput()
        runCatching {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(getApplication())
            speechRecognizer = recognizer
            _uiState.update { it.copy(isVoiceListening = true, voicePartialText = "") }

            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (partial.isNotBlank()) {
                        _uiState.update { it.copy(voicePartialText = partial) }
                    }
                }

                override fun onResults(results: Bundle?) {
                    val spoken = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    cleanupSpeechRecognizer()
                    if (spoken.isNotBlank()) {
                        handleRecognizedSpeech(spoken)
                    }
                }

                override fun onError(error: Int) {
                    val fallbackText = _uiState.value.voicePartialText
                    cleanupSpeechRecognizer()
                    if (fallbackText.isNotBlank()) {
                        handleRecognizedSpeech(fallbackText)
                    } else if (error != SpeechRecognizer.ERROR_CLIENT) {
                        showNotice(
                            title = "Voice Input Notice",
                            message = "Could not capture speech (code $error). Try speaking closer or type directly.",
                            isError = false
                        )
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            recognizer.startListening(intent)
        }.onFailure {
            cleanupSpeechRecognizer()
            onUnavailable()
        }
    }

    fun stopLiveVoiceInput() {
        runCatching { speechRecognizer?.stopListening() }
    }

    fun cancelLiveVoiceInput() {
        runCatching { speechRecognizer?.cancel() }
        cleanupSpeechRecognizer()
    }

    fun handleRecognizedSpeech(spoken: String) {
        val clean = spoken.trim()
        if (clean.isEmpty()) return
        val s = _uiState.value.settings
        if (s.autoSendVoiceText) {
            sendText(clean, s.voiceAutoSubmitEnter)
        } else {
            _uiState.update { it.copy(voiceTextDraft = clean) }
        }
    }

    fun consumeVoiceDraft() {
        _uiState.update { it.copy(voiceTextDraft = "") }
    }

    private fun cleanupSpeechRecognizer() {
        runCatching { speechRecognizer?.destroy() }
        speechRecognizer = null
        _uiState.update { it.copy(isVoiceListening = false, voicePartialText = "") }
    }

    fun sendText(text: String, pressEnter: Boolean) {
        viewModelScope.launch {
            when (_uiState.value.mode) {
                TransportMode.WIFI_ADB -> {
                    if (!ensureAdbConnected()) {
                        showNotice(
                            title = "Wi-Fi ADB Not Connected",
                            message = _uiState.value.statusText,
                            actionLabel = "Scan / Edit IP",
                            action = NoticeAction.OPEN_WIFI_DIALOG
                        )
                        return@launch
                    }
                    adbClient.sendText(text, pressEnter).onSuccess {
                        _uiState.update { it.copy(lastCodeText = "ADB Text (${text.length} chars)") }
                    }.onFailure { err ->
                        val msg = err.message ?: "Text failed"
                        _uiState.update { it.copy(isConnected = false, statusText = "Text failed: $msg") }
                        showNotice("Wi-Fi Text Failed", msg, actionLabel = "Reconnect", action = NoticeAction.OPEN_WIFI_DIALOG)
                    }
                }
                TransportMode.BLUETOOTH_HID -> {
                    bluetoothController.sendText(text, pressEnter).onSuccess {
                        _uiState.update { it.copy(lastCodeText = "BT Text (${text.length} chars)") }
                    }.onFailure { err ->
                        val msg = err.message ?: "Bluetooth text failed"
                        _uiState.update { it.copy(statusText = msg) }
                        showNotice("Bluetooth Text Error", msg, actionLabel = "Open Bluetooth Picker", action = NoticeAction.OPEN_BT_DIALOG)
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
                    val msg = err.message ?: "IR transmission failed"
                    _uiState.update { it.copy(statusText = "IR failed: $msg") }
                    showNotice(
                        title = "IR Transmission Error",
                        message = msg,
                        actionLabel = "Switch to Wi-Fi ADB",
                        action = NoticeAction.SWITCH_TO_WIFI_ADB
                    )
                }
            }
            TransportMode.BLUETOOTH_HID -> {
                bluetoothController.sendButton(button).onSuccess {
                    _uiState.update { it.copy(lastCodeText = "BT ${button.label}") }
                }.onFailure { err ->
                    val msg = err.message ?: "Bluetooth send failed"
                    _uiState.update { it.copy(statusText = msg) }
                    val notConnected = msg.contains("Pair", ignoreCase = true) || msg.contains("ready", ignoreCase = true)
                    showNotice(
                        title = if (notConnected) "Bluetooth Not Connected" else "Button Not Supported in Bluetooth",
                        message = msg,
                        actionLabel = if (notConnected) "Open Bluetooth Picker" else "Switch to Wi-Fi ADB",
                        action = if (notConnected) NoticeAction.OPEN_BT_DIALOG else NoticeAction.SWITCH_TO_WIFI_ADB
                    )
                }
            }
            TransportMode.WIFI_ADB -> {
                if (!ensureAdbConnected()) {
                    showNotice(
                        title = "Wi-Fi ADB Not Connected",
                        message = _uiState.value.statusText,
                        actionLabel = "Scan / Edit IP",
                        action = NoticeAction.OPEN_WIFI_DIALOG
                    )
                    return
                }
                adbClient.sendButton(button).onSuccess {
                    val target = button.linuxScancode?.let { "scancode $it" } ?: button.androidKeyEvent.orEmpty()
                    _uiState.update { it.copy(lastCodeText = "ADB ${button.label}: $target") }
                }.onFailure { err ->
                    val msg = err.message ?: "ADB send failed"
                    _uiState.update {
                        it.copy(
                            isConnected = adbClient.isConnected,
                            statusText = msg
                        )
                    }
                    showNotice(
                        title = "Wi-Fi ADB Error",
                        message = msg,
                        actionLabel = "Reconnect / Edit IP",
                        action = NoticeAction.OPEN_WIFI_DIALOG
                    )
                }
            }
        }
    }

    override fun onCleared() {
        stopHold()
        stopScrollHold()
        airMouseController.stop()
        mouseFlushJob?.cancel()
        bridgeFlushJob?.cancel()
        scrollFlushJob?.cancel()
        horizontalScrollFlushJob?.cancel()
        cleanupSpeechRecognizer()
        bridgeUdpClient.close()
        bluetoothController.release()
        super.onCleared()
    }
}
