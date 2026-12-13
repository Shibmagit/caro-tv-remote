package com.uistb.remote.adb

import com.uistb.remote.model.RemoteButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.EOFException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicInteger

internal data class AdbPacket(
    val command: Int,
    val arg0: Int,
    val arg1: Int,
    val payload: ByteArray = ByteArray(0)
) {
    fun encode(): ByteArray {
        val sum = payload.fold(0) { acc, b -> acc + (b.toInt() and 0xFF) }
        val buffer = ByteBuffer.allocate(24 + payload.size).order(ByteOrder.LITTLE_ENDIAN)
        buffer.putInt(command)
        buffer.putInt(arg0)
        buffer.putInt(arg1)
        buffer.putInt(payload.size)
        buffer.putInt(sum)
        buffer.putInt(command xor -1)
        buffer.put(payload)
        return buffer.array()
    }

    companion object {
        const val CMD_CNXN = 0x4e584e43 // "CNXN"
        const val CMD_AUTH = 0x48545541 // "AUTH"
        const val CMD_OPEN = 0x4e45504f // "OPEN"
        const val CMD_OKAY = 0x59414b4f // "OKAY"
        const val CMD_CLSE = 0x45534c43 // "CLSE"
        const val CMD_WRTE = 0x45545257 // "WRTE"

        fun readFrom(input: InputStream): AdbPacket {
            val header = readExact(input, 24)
            val bb = ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN)
            val cmd = bb.int
            val arg0 = bb.int
            val arg1 = bb.int
            val length = bb.int
            bb.int // payload checksum
            val magic = bb.int
            if (magic != (cmd xor -1)) {
                throw IllegalStateException("Invalid ADB packet magic: 0x${magic.toUInt().toString(16)}")
            }
            if (length < 0 || length > 1024 * 1024) {
                throw IllegalStateException("Invalid ADB payload size: $length")
            }
            val payload = if (length > 0) readExact(input, length) else ByteArray(0)
            return AdbPacket(cmd, arg0, arg1, payload)
        }

        private fun readExact(input: InputStream, count: Int): ByteArray {
            val buf = ByteArray(count)
            var offset = 0
            while (offset < count) {
                val read = input.read(buf, offset, count - offset)
                if (read <= 0) throw EOFException("ADB socket closed")
                offset += read
            }
            return buf
        }
    }
}

/**
 * Pure-Kotlin ADB over TCP/IP client tailored for LAN TV boxes with ro.adb.secure=0
 * (such as UiSTB-20F on 192.168.254.10:5555).
 *
 * Note: Android's adbd accepts one TCP client at a time.
 */
class AdbTcpClient {
    private val mutex = Mutex()
    private val nextStreamId = AtomicInteger(1)

    private var socket: Socket? = null
    private var input: InputStream? = null
    private var output: OutputStream? = null

    val isConnected: Boolean
        get() = socket?.isConnected == true && socket?.isClosed == false

    suspend fun connect(host: String, port: Int = 5555, timeoutMs: Int = 4000): Result<String> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                disconnectInternal()
                runCatching {
                    val sock = Socket()
                    sock.soTimeout = timeoutMs
                    sock.connect(InetSocketAddress(host, port), timeoutMs)
                    val inp = sock.getInputStream()
                    val out = sock.getOutputStream()

                    val cnxn = AdbPacket(
                        command = AdbPacket.CMD_CNXN,
                        arg0 = 0x01000000,
                        arg1 = 4096,
                        payload = "host::uistb-remote\u0000".toByteArray(Charsets.UTF_8)
                    )
                    out.write(cnxn.encode())
                    out.flush()

                    val resp = AdbPacket.readFrom(inp)
                    when (resp.command) {
                        AdbPacket.CMD_CNXN -> {
                            socket = sock
                            input = inp
                            output = out
                            resp.payload.toString(Charsets.UTF_8).trimEnd('\u0000')
                        }
                        AdbPacket.CMD_AUTH -> {
                            sock.close()
                            throw IllegalStateException(
                                "Box requested ADB RSA auth (ro.adb.secure=1). Use IR mode or disable secure ADB."
                            )
                        }
                        else -> {
                            sock.close()
                            throw IllegalStateException("Unexpected ADB handshake response: 0x${resp.command.toUInt().toString(16)}")
                        }
                    }
                }
            }
        }

    suspend fun disconnect() = withContext(Dispatchers.IO) {
        mutex.withLock {
            disconnectInternal()
        }
    }

    suspend fun sendButton(button: RemoteButton): Result<Unit> {
        val shellCmd = when {
            button.androidKeyEvent != null -> "input keyevent ${button.androidKeyEvent}"
            button.linuxScancode != null -> {
                val code = button.linuxScancode
                "sendevent /dev/input/event0 1 $code 1; sendevent /dev/input/event0 0 0 0; " +
                    "sendevent /dev/input/event0 1 $code 0; sendevent /dev/input/event0 0 0 0"
            }
            else -> return Result.failure(
                UnsupportedOperationException("${button.label} (0x${button.irHex.toString(16)}) is IR-only")
            )
        }
        return runShell(shellCmd).map { }
    }

    suspend fun sendText(rawText: String): Result<Unit> {
        if (rawText.isEmpty()) return Result.success(Unit)
        val escaped = rawText
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("'", "\\'")
            .replace(" ", "%s")
            .replace("&", "\\&")
            .replace(";", "\\;")
        return runShell("input text \"$escaped\"").map { }
    }

    suspend fun runShell(command: String): Result<String> = withContext(Dispatchers.IO) {
        mutex.withLock {
            val inp = input ?: return@withLock Result.failure(IllegalStateException("Not connected"))
            val out = output ?: return@withLock Result.failure(IllegalStateException("Not connected"))

            runCatching {
                val localId = nextStreamId.getAndIncrement()
                val open = AdbPacket(
                    command = AdbPacket.CMD_OPEN,
                    arg0 = localId,
                    arg1 = 0,
                    payload = "shell:$command\u0000".toByteArray(Charsets.UTF_8)
                )
                out.write(open.encode())
                out.flush()

                val outputText = StringBuilder()
                var remoteId = 0

                while (true) {
                    val pkt = AdbPacket.readFrom(inp)
                    when (pkt.command) {
                        AdbPacket.CMD_OKAY -> {
                            if (pkt.arg1 == localId) {
                                remoteId = pkt.arg0
                            }
                        }
                        AdbPacket.CMD_WRTE -> {
                            if (pkt.arg1 == localId) {
                                remoteId = pkt.arg0
                                outputText.append(pkt.payload.toString(Charsets.UTF_8))
                                out.write(AdbPacket(AdbPacket.CMD_OKAY, localId, remoteId).encode())
                                out.flush()
                            }
                        }
                        AdbPacket.CMD_CLSE -> {
                            if (pkt.arg1 == localId || pkt.arg0 == remoteId) {
                                val peer = if (remoteId != 0) remoteId else pkt.arg0
                                out.write(AdbPacket(AdbPacket.CMD_CLSE, localId, peer).encode())
                                out.flush()
                                break
                            }
                        }
                    }
                }
                outputText.toString().trim()
            }.onFailure {
                disconnectInternal()
            }
        }
    }

    private fun disconnectInternal() {
        runCatching { socket?.close() }
        socket = null
        input = null
        output = null
    }
}
