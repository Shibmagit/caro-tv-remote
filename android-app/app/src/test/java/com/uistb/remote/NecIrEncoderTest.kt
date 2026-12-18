package com.uistb.remote

import com.uistb.remote.adb.AdbPacket
import com.uistb.remote.adb.BridgeUdpClient
import com.uistb.remote.bt.HidKeyMapper
import com.uistb.remote.ir.NecIrEncoder
import com.uistb.remote.model.UiStbButtons
import com.uistb.remote.sensor.AirMouseMath
import com.uistb.remote.update.UpdateChecker
import kotlin.math.PI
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
        assertTrue(UpdateChecker.isVersionNewer("v1.3.0", "1.2.0"))
        assertTrue(UpdateChecker.isVersionNewer("v1.2.0", "1.1.0"))
        assertTrue(UpdateChecker.isVersionNewer("1.1.1", "1.1.0"))
        assertFalse(UpdateChecker.isVersionNewer("v1.1.0", "1.1.0"))
        assertFalse(UpdateChecker.isVersionNewer("v1.0.0", "1.1.0"))
    }

    @Test
    fun airMouseProjectsTiltInvariantMotionAndRejectsDeadzone() {
        // Stationary hand tremor below deadzone yields zero delta
        val still = AirMouseMath.projectGyroToDelta(
            gx = 0.01f, gy = -0.01f, gz = 0.01f,
            gravityX = 0f, gravityY = 0f, gravityZ = 9.81f,
            hasGravity = true, dtSeconds = 0.016f,
            sensitivity = 1.6f, deadzoneRadPerSec = 0.03f, invertY = false
        )
        assertEquals(0f, still.deltaX, 0.0001f)
        assertEquals(0f, still.deltaY, 0.0001f)

        // Flat table posture: clockwise yaw (-gz) points cursor right (+deltaX)
        val flatRight = AirMouseMath.projectGyroToDelta(
            gx = 0f, gy = 0f, gz = -0.8f,
            gravityX = 0f, gravityY = 0f, gravityZ = 9.81f,
            hasGravity = true, dtSeconds = 0.016f,
            sensitivity = 1.6f, deadzoneRadPerSec = 0.03f, invertY = false
        )
        assertTrue(flatRight.deltaX > 2f)

        // 45-degree wrist tilt posture: yaw around gravity still points right (+deltaX)
        val tiltedRight = AirMouseMath.projectGyroToDelta(
            gx = 0f, gy = -0.56f, gz = -0.56f,
            gravityX = 0f, gravityY = 6.93f, gravityZ = 6.93f,
            hasGravity = true, dtSeconds = 0.016f,
            sensitivity = 1.6f, deadzoneRadPerSec = 0.03f, invertY = false
        )
        assertTrue(tiltedRight.deltaX > 2f)

        // Pitch up (+gx) moves cursor up (-deltaY), reversed when invertY=true
        val pitchUp = AirMouseMath.projectGyroToDelta(
            gx = 0.7f, gy = 0f, gz = 0f,
            gravityX = 0f, gravityY = 0f, gravityZ = 9.81f,
            hasGravity = true, dtSeconds = 0.016f,
            sensitivity = 1.6f, deadzoneRadPerSec = 0.03f, invertY = false
        )
        val pitchInverted = AirMouseMath.projectGyroToDelta(
            gx = 0.7f, gy = 0f, gz = 0f,
            gravityX = 0f, gravityY = 0f, gravityZ = 9.81f,
            hasGravity = true, dtSeconds = 0.016f,
            sensitivity = 1.6f, deadzoneRadPerSec = 0.03f, invertY = true
        )
        assertTrue(pitchUp.deltaY < -2f)
        assertEquals(-pitchUp.deltaY, pitchInverted.deltaY, 0.01f)
    }

    @Test
    fun bridgeUdpJsonBuildsCompactCompatiblePayload() {
        val json = BridgeUdpClient.buildPacketJson(
            dx = 4.5f,
            dy = -2.0f,
            click = true,
            drag = true,
            gesture = "home"
        )
        assertTrue(json.contains("\"dx\":4.5"))
        assertTrue(json.contains("\"dy\":-2.0"))
        assertTrue(json.contains("\"click\":true"))
        assertTrue(json.contains("\"drag\":true"))
        assertTrue(json.contains("\"gesture\":\"home\""))
        assertFalse(json.contains("rightClick"))
        assertEquals(-PI.toFloat() / 2f, AirMouseMath.wrapAngleDelta((1.5 * PI).toFloat()), 0.01f)
    }
}
