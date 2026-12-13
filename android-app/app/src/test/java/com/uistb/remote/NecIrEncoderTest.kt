package com.uistb.remote

import com.uistb.remote.adb.AdbPacket
import com.uistb.remote.bt.HidKeyMapper
import com.uistb.remote.ir.NecIrEncoder
import com.uistb.remote.model.UiStbButtons
import com.uistb.remote.update.UpdateChecker
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
            payload = "host::caro-tv-remote\u0000".toByteArray()
        )
        val encoded = original.encode()
        val decoded = AdbPacket.readFrom(ByteArrayInputStream(encoded))
        assertEquals(original.command, decoded.command)
        assertEquals(original.arg0, decoded.arg0)
        assertEquals(original.arg1, decoded.arg1)
        assertArrayEquals(original.payload, decoded.payload)
    }

    @Test
    fun mapsBluetoothHidCharactersCorrectly() {
        assertEquals(0 to 0x04, HidKeyMapper.mapChar('a'))
        assertEquals(0x02 to 0x04, HidKeyMapper.mapChar('A'))
        assertEquals(0 to 0x2C, HidKeyMapper.mapChar(' '))
        assertEquals(0x02 to 0x1F, HidKeyMapper.mapChar('@'))
        assertEquals(0x02 to 0x1F, UiStbButtons.AT.hidModifier to UiStbButtons.AT.hidKeyboardUsage)
        assertEquals(0x0196, UiStbButtons.EXPLORER.hidConsumerUsage)
        assertEquals(0x0183, UiStbButtons.MUSIC.hidConsumerUsage)
    }

    @Test
    fun mapsSupportedIrTypingCharacters() {
        assertEquals(UiStbButtons.NUM_5, UiStbButtons.irButtonForChar('5'))
        assertEquals(UiStbButtons.AT, UiStbButtons.irButtonForChar('@'))
        assertNull(UiStbButtons.irButtonForChar('a'))
    }

    @Test
    fun comparesReleaseVersionsCorrectly() {
        assertTrue(UpdateChecker.isVersionNewer("v1.2.0", "1.1.0"))
        assertTrue(UpdateChecker.isVersionNewer("1.1.1", "1.1.0"))
        assertFalse(UpdateChecker.isVersionNewer("v1.1.0", "1.1.0"))
        assertFalse(UpdateChecker.isVersionNewer("v1.0.0", "1.1.0"))
    }
}
