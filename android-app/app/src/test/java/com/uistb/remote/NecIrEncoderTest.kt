package com.uistb.remote

import com.uistb.remote.adb.AdbPacket
import com.uistb.remote.ir.NecIrEncoder
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayInputStream

class NecIrEncoderTest {
    @Test
    fun buildsExpectedFrameLengthAndDmesgCodeForUpKey() {
        val frame = NecIrEncoder.buildFrame(0x0b)
        assertEquals(67, frame.size)
        assertEquals(9000, frame[0])
        assertEquals(4500, frame[1])
        assertEquals(560, frame[66])
        assertEquals("0xf40b4040", NecIrEncoder.formatAmlogicCodeHex(0x0b))
    }

    @Test
    fun buildsExpectedDmesgCodesForVerifiedButtons() {
        assertEquals("0xee114040", NecIrEncoder.formatAmlogicCodeHex(0x11))
        assertEquals("0xa8574040", NecIrEncoder.formatAmlogicCodeHex(0x57))
        assertEquals("0xab544040", NecIrEncoder.formatAmlogicCodeHex(0x54))
        assertEquals("0xac534040", NecIrEncoder.formatAmlogicCodeHex(0x53))
    }

    @Test
    fun buildsExpectedRepeatFrame() {
        assertArrayEquals(intArrayOf(9000, 2250, 560), NecIrEncoder.buildRepeatFrame())
    }

    @Test
    fun roundTripsAdbPacket() {
        val original = AdbPacket(
            command = AdbPacket.CMD_CNXN,
            arg0 = 0x01000000,
            arg1 = 4096,
            payload = "host::uistb-remote\u0000".toByteArray()
        )
        val encoded = original.encode()
        val decoded = AdbPacket.readFrom(ByteArrayInputStream(encoded))
        assertEquals(original.command, decoded.command)
        assertEquals(original.arg0, decoded.arg0)
        assertEquals(original.arg1, decoded.arg1)
        assertArrayEquals(original.payload, decoded.payload)
    }
}
