package com.uistb.remote.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uistb.remote.adb.AdbTcpClient
import com.uistb.remote.ir.IrBlasterController
import com.uistb.remote.ir.NecIrEncoder
import com.uistb.remote.model.RemoteButton
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class TransportMode {
    WIFI_ADB,
    IR_BLASTER
}

data class RemoteUiState(
    val mode: TransportMode = TransportMode.WIFI_ADB,
    val irAvailable: Boolean = false,
    val host: String = "192.168.254.10",
    val port: Int = 5555,
    val isConnected: Boolean = false,
    val isConnecting: Boolean = false,
    val statusText: String = "Ready (Wi-Fi ADB -> 192.168.254.10:5555)",
    val lastCodeText: String = ""
)

class RemoteViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("uistb_remote_prefs", Context.MODE_PRIVATE)
    private val irController = IrBlasterController(application)
    private val adbClient = AdbTcpClient()

    private val initialHost = prefs.getString("host", "192.168.254.10") ?: "192.168.254.10"
    private val initialPort = prefs.getInt("port", 5555)
    private val initialMode = if (irController.isAvailable) {
        TransportMode.IR_BLASTER
    } else {
        TransportMode.WIFI_ADB
    }

    private val _uiState = MutableStateFlow(
        RemoteUiState(
            mode = initialMode,
            irAvailable = irController.isAvailable,
            host = initialHost,
            port = initialPort,
            statusText = if (initialMode == TransportMode.IR_BLASTER) {
                "IR Blaster ready (NEC 0x4040 @ 38 kHz)"
            } else {
                "Disconnected • Tap Connect for $initialHost:$initialPort"
            }
        )
    )
    val uiState: StateFlow<RemoteUiState> = _uiState.asStateFlow()

    private var holdJob: Job? = null

    fun setMode(mode: TransportMode) {
        if (mode == TransportMode.IR_BLASTER && !irController.isAvailable) {
            _uiState.update {
                it.copy(statusText = "No IR blaster on this phone — using Wi-Fi ADB")
            }
            return
        }
        _uiState.update {
            it.copy(
                mode = mode,
                statusText = when (mode) {
                    TransportMode.IR_BLASTER -> "IR Blaster mode (NEC 0x4040 @ 38 kHz)"
                    TransportMode.WIFI_ADB ->
                        if (it.isConnected) "Connected to ${it.host}:${it.port}"
                        else "Wi-Fi ADB mode (${it.host}:${it.port})"
                }
            )
        }
    }

    fun updateTarget(host: String, port: Int) {
        val cleanHost = host.trim().ifEmpty { "192.168.254.10" }
        val cleanPort = port.coerceIn(1, 65535)
        prefs.edit().putString("host", cleanHost).putInt("port", cleanPort).apply()
        _uiState.update { it.copy(host = cleanHost, port = cleanPort) }
        if (_uiState.value.mode == TransportMode.WIFI_ADB) {
            connectAdb()
        }
    }

    fun connectAdb() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isConnecting = true, statusText = "Connecting to ${state.host}:${state.port}...") }
            val result = adbClient.connect(state.host, state.port)
            result.onSuccess { banner ->
                _uiState.update {
                    it.copy(
                        isConnecting = false,
                        isConnected = true,
                        statusText = "Connected: ${banner.substringAfter("model=", state.host).substringBefore(";")}"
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
            _uiState.update {
                it.copy(isConnected = false, statusText = "Disconnected")
            }
        }
    }

    fun press(button: RemoteButton) {
        viewModelScope.launch {
            sendOnce(button)
        }
    }

    fun startHold(button: RemoteButton) {
        stopHold()
        holdJob = viewModelScope.launch {
            sendOnce(button)
            if (!button.repeatable) return@launch
            delay(NecIrEncoder.REPEAT_DELAY_MS)
            while (isActive) {
                if (_uiState.value.mode == TransportMode.IR_BLASTER) {
                    irController.sendRepeat()
                } else {
                    sendOnce(button)
                }
                delay(NecIrEncoder.REPEAT_PERIOD_MS)
            }
        }
    }

    fun stopHold() {
        holdJob?.cancel()
        holdJob = null
    }

    fun sendText(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            if (_uiState.value.mode != TransportMode.WIFI_ADB) {
                _uiState.update { it.copy(statusText = "Switch to Wi-Fi ADB mode to send text") }
                return@launch
            }
            if (!adbClient.isConnected) {
                adbClient.connect(_uiState.value.host, _uiState.value.port).onFailure { err ->
                    _uiState.update { it.copy(isConnected = false, statusText = "ADB error: ${err.message}") }
                    return@launch
                }
                _uiState.update { it.copy(isConnected = true) }
            }
            adbClient.sendText(text).onSuccess {
                _uiState.update { it.copy(lastCodeText = "TEXT: \"$text\"") }
            }.onFailure { err ->
                _uiState.update { it.copy(isConnected = false, statusText = "Send failed: ${err.message}") }
            }
        }
    }

    private suspend fun sendOnce(button: RemoteButton) {
        val necHex = NecIrEncoder.formatAmlogicCodeHex(button.irHex)
        val irByteHex = "0x" + button.irHex.toString(16).padStart(2, '0')
        when (_uiState.value.mode) {
            TransportMode.IR_BLASTER -> {
                irController.sendCommand(button.irHex).onSuccess {
                    _uiState.update { it.copy(lastCodeText = "IR ${button.label}: $irByteHex ($necHex)") }
                }.onFailure { err ->
                    _uiState.update { it.copy(statusText = "IR failed: ${err.message}") }
                }
            }
            TransportMode.WIFI_ADB -> {
                if (!adbClient.isConnected) {
                    val conn = adbClient.connect(_uiState.value.host, _uiState.value.port)
                    if (conn.isFailure) {
                        _uiState.update {
                            it.copy(
                                isConnected = false,
                                statusText = "ADB connect failed: ${conn.exceptionOrNull()?.message}"
                            )
                        }
                        return
                    }
                    _uiState.update { it.copy(isConnected = true, statusText = "Connected to ${it.host}:${it.port}") }
                }
                adbClient.sendButton(button).onSuccess {
                    val target = button.androidKeyEvent ?: "scancode ${button.linuxScancode}"
                    _uiState.update { it.copy(lastCodeText = "ADB ${button.label}: $target ($irByteHex)") }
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
        super.onCleared()
    }
}
