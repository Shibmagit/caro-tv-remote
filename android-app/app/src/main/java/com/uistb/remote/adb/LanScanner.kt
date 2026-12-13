package com.uistb.remote.adb

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket

data class DiscoveredBox(
    val ip: String,
    val port: Int = 5555,
    val modelName: String? = null,
    val busy: Boolean = false
)

object LanScanner {
    /**
     * Scans local /24 IPv4 subnets for Android TV boxes listening on ADB TCP port 5555.
     */
    suspend fun scanPort5555(port: Int = 5555): List<DiscoveredBox> = withContext(Dispatchers.IO) {
        val prefixes = localSubnetPrefixes()
        if (prefixes.isEmpty()) return@withContext emptyList()

        val semaphore = Semaphore(48)
        val found = coroutineScope {
            prefixes.flatMap { prefix ->
                (1..254).map { host ->
                    async {
                        semaphore.withPermit {
                            probeHost("$prefix.$host", port)
                        }
                    }
                }
            }.awaitAll().filterNotNull()
        }

        found.sortedWith(
            compareByDescending<DiscoveredBox> {
                val m = it.modelName.orEmpty()
                m.contains("UiSTB", ignoreCase = true) || m.contains("CARO", ignoreCase = true)
            }.thenBy { it.busy }.thenBy { it.ip }
        )
    }

    private fun probeHost(ip: String, port: Int): DiscoveredBox? {
        val sock = Socket()
        return try {
            sock.connect(InetSocketAddress(ip, port), 320)
            sock.soTimeout = 350
            val cnxn = AdbPacket(
                command = AdbPacket.CMD_CNXN,
                arg0 = 0x01000000,
                arg1 = 4096,
                payload = "host::caro-scan\u0000".toByteArray(Charsets.UTF_8)
            )
            sock.getOutputStream().write(cnxn.encode())
            sock.getOutputStream().flush()
            val resp = AdbPacket.readFrom(sock.getInputStream())
            if (resp.command == AdbPacket.CMD_CNXN) {
                val banner = resp.payload.toString(Charsets.UTF_8)
                val model = banner.substringAfter("model=", "").substringBefore(";").ifBlank { null }
                DiscoveredBox(ip = ip, port = port, modelName = model, busy = false)
            } else {
                DiscoveredBox(ip = ip, port = port, modelName = "ADB Device", busy = false)
            }
        } catch (_: Throwable) {
            // If TCP connect succeeded earlier, sock.isConnected is true even if CNXN timed out (single-client busy)
            if (sock.isConnected) {
                DiscoveredBox(ip = ip, port = port, modelName = null, busy = true)
            } else {
                null
            }
        } finally {
            runCatching { sock.close() }
        }
    }

    private fun localSubnetPrefixes(): List<String> {
        val prefixes = LinkedHashSet<String>()
        runCatching {
            val ifaces = NetworkInterface.getNetworkInterfaces() ?: return@runCatching
            while (ifaces.hasMoreElements()) {
                val iface = ifaces.nextElement()
                if (!iface.isUp || iface.isLoopback) continue
                val addrs = iface.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (addr is Inet4Address && addr.isSiteLocalAddress) {
                        val parts = addr.hostAddress?.split(".") ?: continue
                        if (parts.size == 4) {
                            prefixes.add("${parts[0]}.${parts[1]}.${parts[2]}")
                        }
                    }
                }
            }
        }
        return prefixes.toList()
    }
}
