package com.uistb.remote.adb

import com.uistb.remote.model.RemoteButton
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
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
import java.util.concurrent.ConcurrentHashMap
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
 * Pure-Kotlin ADB over TCP/IP client with a persistent interactive shell stream.
 *
 * Keeping one `shell:` stream open and writing `sendevent /dev/input/event0` avoids
 * spawning a new `input keyevent` Java VM on every keypress (~0.07s vs ~1.58s per tap).
 */
class AdbTcpClient {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val connectMutex = Mutex()
    private val writeMutex = Mutex()
    private val nextStreamId = AtomicInteger(1)

    private var socket: Socket? = null
    private var output: OutputStream? = null
    private var readerJob: Job? = null

    private var shellLocalId: Int = 0
    private var shellRemoteId: Int = 0
    private var shellReady: CompletableDeferred<Unit>? = null
    private val pendingShellOkays = ConcurrentHashMap<Int, CompletableDeferred<Unit>>()

    @Volatile
    private var disconnectedUnexpectedly = false

    val isConnected: Boolean
        get() = !disconnectedUnexpectedly && socket?.isConnected == true && socket?.isClosed == false && shellRemoteId != 0

    suspend fun connect(host: String, port: Int = 5555, timeoutMs: Int = 4000): Result<String> =
        withContext(Dispatchers.IO) {
            connectMutex.withLock {
                disconnectInternal()
                runCatching {
                    val sock = Socket()
                    sock.tcpNoDelay = true
                    sock.soTimeout = 0 // Reader waits indefinitely once connected
                    sock.connect(InetSocketAddress(host, port), timeoutMs)
                    val inp = sock.getInputStream()
                    val out = sock.getOutputStream()

                    val cnxn = AdbPacket(
                        command = AdbPacket.CMD_CNXN,
                        arg0 = 0x01000000,
                        arg1 = 4096,
                        payload = "host::caro-tv-remote\u0000".toByteArray(Charsets.UTF_8)
                    )
                    out.write(cnxn.encode())
                    out.flush()

                    sock.soTimeout = timeoutMs
                    val resp = AdbPacket.readFrom(inp)
                    sock.soTimeout = 0

                    when (resp.command) {
                        AdbPacket.CMD_CNXN -> {
                            socket = sock
                            output = out
                            disconnectedUnexpectedly = false
                            val banner = resp.payload.toString(Charsets.UTF_8).trimEnd('\u0000')
                            startReader(inp)
                            openPersistentShell()
                            banner
                        }
                        AdbPacket.CMD_AUTH -> {
                            sock.close()
                            throw IllegalStateException(
                                "Box requested ADB RSA auth (ro.adb.secure=1). Use Bluetooth or IR mode."
                            )
                        }
                        else -> {
                            sock.close()
                            throw IllegalStateException("Unexpected ADB handshake: 0x${resp.command.toUInt().toString(16)}")
                        }
                    }
                }
            }
        }

    private suspend fun openPersistentShell() {
        val localId = nextStreamId.getAndIncrement()
        val ready = CompletableDeferred<Unit>()
        shellLocalId = localId
        shellRemoteId = 0
        shellReady = ready

        sendPacket(
            AdbPacket(
                command = AdbPacket.CMD_OPEN,
                arg0 = localId,
                arg1 = 0,
                payload = "shell:\u0000".toByteArray(Charsets.UTF_8)
            )
        )
        ready.await()
    }

    private fun startReader(inp: InputStream) {
        readerJob = scope.launch {
            try {
                while (true) {
                    val pkt = AdbPacket.readFrom(inp)
                    when (pkt.command) {
                        AdbPacket.CMD_OKAY -> {
                            if (pkt.arg1 == shellLocalId) {
                                if (shellRemoteId == 0) {
                                    shellRemoteId = pkt.arg0
                                    shellReady?.complete(Unit)
                                }
                                pendingShellOkays.remove(pkt.arg1)?.complete(Unit)
                            }
                        }
                        AdbPacket.CMD_WRTE -> {
                            if (pkt.arg1 == shellLocalId) {
                                val remote = if (shellRemoteId != 0) shellRemoteId else pkt.arg0
                                sendPacket(AdbPacket(AdbPacket.CMD_OKAY, shellLocalId, remote))
                            }
                        }
                        AdbPacket.CMD_CLSE -> {
                            if (pkt.arg1 == shellLocalId) {
                                val peer = if (shellRemoteId != 0) shellRemoteId else pkt.arg0
                                sendPacket(AdbPacket(AdbPacket.CMD_CLSE, shellLocalId, peer))
                                break
                            }
                        }
                    }
                }
            } catch (_: Throwable) {
                // Socket closed or disconnected
            } finally {
                disconnectedUnexpectedly = true
                shellReady?.completeExceptionally(EOFException("ADB stream closed"))
                pendingShellOkays.values.forEach {
                    it.completeExceptionally(EOFException("ADB stream closed"))
                }
                pendingShellOkays.clear()
            }
        }
    }

    private suspend fun sendPacket(packet: AdbPacket) {
        writeMutex.withLock {
            val out = output ?: throw IllegalStateException("Not connected")
            out.write(packet.encode())
            out.flush()
        }
    }

    private suspend fun writeShellLine(cmd: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            if (!isConnected) throw IllegalStateException("Not connected")
            val line = if (cmd.endsWith("\n")) cmd else "$cmd\n"
            sendPacket(
                AdbPacket(
                    command = AdbPacket.CMD_WRTE,
                    arg0 = shellLocalId,
                    arg1 = shellRemoteId,
                    payload = line.toByteArray(Charsets.UTF_8)
                )
            )
        }.onFailure {
            disconnectInternal()
        }
    }

    suspend fun disconnect() = withContext(Dispatchers.IO) {
        connectMutex.withLock {
            disconnectInternal()
        }
    }

    suspend fun sendButton(button: RemoteButton): Result<Unit> {
        val cmd = when {
            button.linuxScancode != null -> {
                val c = button.linuxScancode
                "sendevent /dev/input/event0 1 $c 1;sendevent /dev/input/event0 0 0 0;" +
                    "sendevent /dev/input/event0 1 $c 0;sendevent /dev/input/event0 0 0 0"
            }
            button.androidKeyEvent != null -> "input keyevent ${button.androidKeyEvent}"
            else -> return Result.failure(
                UnsupportedOperationException("${button.label} (0x${button.irHex.toString(16)}) is IR-only")
            )
        }
        return writeShellLine(cmd)
    }

    suspend fun sendMouseMove(dx: Int, dy: Int): Result<Unit> {
        if (dx == 0 && dy == 0) return Result.success(Unit)
        val sb = StringBuilder()
        if (dx != 0) sb.append("sendevent /dev/input/event0 2 0 $dx;")
        if (dy != 0) sb.append("sendevent /dev/input/event0 2 1 $dy;")
        sb.append("sendevent /dev/input/event0 0 0 0")
        return writeShellLine(sb.toString())
    }

    suspend fun sendMouseClick(): Result<Unit> {
        return writeShellLine(
            "sendevent /dev/input/event0 1 272 1;sendevent /dev/input/event0 0 0 0;" +
                "sendevent /dev/input/event0 1 272 0;sendevent /dev/input/event0 0 0 0"
        )
    }

    suspend fun sendMouseScroll(wheelDelta: Int): Result<Unit> {
        if (wheelDelta == 0) return Result.success(Unit)
        return writeShellLine("sendevent /dev/input/event0 2 8 $wheelDelta;sendevent /dev/input/event0 0 0 0")
    }

    suspend fun sendText(rawText: String, pressEnter: Boolean = false): Result<Unit> {
        if (rawText.isEmpty() && !pressEnter) return Result.success(Unit)
        val parts = mutableListOf<String>()
        if (rawText.isNotEmpty()) {
            val escaped = rawText
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("$", "\\$")
                .replace("`", "\\`")
                .replace(" ", "%s")
            parts += "input text \"$escaped\""
        }
        if (pressEnter) {
            parts += "input keyevent 66"
        }
        return writeShellLine(parts.joinToString(";"))
    }

    suspend fun sendBackspace(): Result<Unit> =
        writeShellLine("sendevent /dev/input/event0 1 14 1;sendevent /dev/input/event0 0 0 0;sendevent /dev/input/event0 1 14 0;sendevent /dev/input/event0 0 0 0")

    private fun disconnectInternal() {
        disconnectedUnexpectedly = true
        shellLocalId = 0
        shellRemoteId = 0
        readerJob?.cancel()
        readerJob = null
        runCatching { socket?.close() }
        socket = null
        output = null
    }
}
