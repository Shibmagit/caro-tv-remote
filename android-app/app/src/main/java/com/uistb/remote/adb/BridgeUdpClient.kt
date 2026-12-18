package com.uistb.remote.adb

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

/**
 * Ultra-low-latency local UDP client compatible with companion TV Air Mouse bridges
 * (default port 5566). Sends compact JSON packets matching CaroInputPacket without
 * allocating org.json objects on hot 60 Hz sensor loops.
 */
class BridgeUdpClient {
    @Volatile
    private var socket: DatagramSocket? = null

    suspend fun sendPacket(
        host: String,
        port: Int,
        dx: Float = 0f,
        dy: Float = 0f,
        scrollV: Float = 0f,
        scrollH: Float = 0f,
        click: Boolean = false,
        rightClick: Boolean = false,
        drag: Boolean? = null,
        gesture: String? = null,
        key: String? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildPacketJson(dx, dy, scrollV, scrollH, click, rightClick, drag, gesture, key)
            val bytes = payload.toByteArray(Charsets.UTF_8)
            val sock = socket ?: DatagramSocket().also { socket = it }
            val addr = InetAddress.getByName(host)
            sock.send(DatagramPacket(bytes, bytes.size, addr, port.coerceIn(1024, 65535)))
        }
    }

    fun close() {
        runCatching { socket?.close() }
        socket = null
    }

    companion object {
        fun buildPacketJson(
            dx: Float = 0f,
            dy: Float = 0f,
            scrollV: Float = 0f,
            scrollH: Float = 0f,
            click: Boolean = false,
            rightClick: Boolean = false,
            drag: Boolean? = null,
            gesture: String? = null,
            key: String? = null
        ): String {
            val sb = StringBuilder(72).append('{')
            var first = true

            fun appendSep() {
                if (first) first = false else sb.append(',')
            }

            if (dx != 0f) {
                appendSep(); sb.append("\"dx\":").append(dx)
            }
            if (dy != 0f) {
                appendSep(); sb.append("\"dy\":").append(dy)
            }
            if (scrollV != 0f) {
                appendSep(); sb.append("\"scrollV\":").append(scrollV)
            }
            if (scrollH != 0f) {
                appendSep(); sb.append("\"scrollH\":").append(scrollH)
            }
            if (click) {
                appendSep(); sb.append("\"click\":true")
            }
            if (rightClick) {
                appendSep(); sb.append("\"rightClick\":true")
            }
            if (drag != null) {
                appendSep(); sb.append("\"drag\":").append(drag)
            }
            if (!gesture.isNullOrBlank()) {
                appendSep(); sb.append("\"gesture\":\"").append(escapeJson(gesture)).append('"')
            }
            if (!key.isNullOrBlank()) {
                appendSep(); sb.append("\"key\":\"").append(escapeJson(key)).append('"')
            }
            return sb.append('}').toString()
        }

        private fun escapeJson(raw: String): String = buildString(raw.length) {
            for (ch in raw) {
                when (ch) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> append(ch)
                }
            }
        }
    }
}
