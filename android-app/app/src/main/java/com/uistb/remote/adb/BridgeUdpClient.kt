package com.uistb.remote.adb

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

/**
 * Ultra-low-latency local UDP client compatible with companion TV Air Mouse bridges
 * (default port 5566). Sends compact JSON packets matching CaroInputPacket.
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
        key: String? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = buildPacketJson(dx, dy, scrollV, scrollH, click, rightClick, key)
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
            key: String? = null
        ): String {
            val obj = JSONObject()
            if (dx != 0f) obj.put("dx", dx.toDouble())
            if (dy != 0f) obj.put("dy", dy.toDouble())
            if (scrollV != 0f) obj.put("scrollV", scrollV.toDouble())
            if (scrollH != 0f) obj.put("scrollH", scrollH.toDouble())
            if (click) obj.put("click", true)
            if (rightClick) obj.put("rightClick", true)
            if (!key.isNullOrBlank()) obj.put("key", key)
            return obj.toString()
        }
    }
}
