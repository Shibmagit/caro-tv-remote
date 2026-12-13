package com.uistb.remote.ir

/**
 * Generates NEC IR microsecond pulse/space patterns for the UiSTB-20F box.
 *
 * Verified against /system/etc/remote.conf (factory_code = 0x40400001) and kernel dmesg:
 *   DPAD_UP (0x0b) -> 0xf40b4040
 */
object NecIrEncoder {
    const val CARRIER_FREQUENCY_HZ = 38000
    const val CUSTOM_CODE = 0x4040
    const val REPEAT_DELAY_MS = 130L
    const val REPEAT_PERIOD_MS = 120L

    private const val LEADER_PULSE_US = 9000
    private const val LEADER_SPACE_US = 4500
    private const val BIT_PULSE_US = 560
    private const val ZERO_SPACE_US = 560
    private const val ONE_SPACE_US = 1690
    private const val STOP_PULSE_US = 560
    private const val REPEAT_SPACE_US = 2250

    /**
     * Builds a full 32-bit NEC frame (67 pulse/space entries in microseconds).
     */
    fun buildFrame(commandByte: Int, customCode: Int = CUSTOM_CODE): IntArray {
        val cmd = commandByte and 0xFF
        val invCmd = cmd.inv() and 0xFF
        val bytes = intArrayOf(
            customCode and 0xFF,
            (customCode ushr 8) and 0xFF,
            cmd,
            invCmd
        )

        val pattern = IntArray(2 + 32 * 2 + 1)
        var idx = 0
        pattern[idx++] = LEADER_PULSE_US
        pattern[idx++] = LEADER_SPACE_US

        for (b in bytes) {
            for (bit in 0 until 8) {
                pattern[idx++] = BIT_PULSE_US
                pattern[idx++] = if (((b ushr bit) and 1) == 1) ONE_SPACE_US else ZERO_SPACE_US
            }
        }

        pattern[idx] = STOP_PULSE_US
        return pattern
    }

    /**
     * Builds the standard NEC repeat pulse/space frame (9 ms pulse, 2.25 ms space, 560 us pulse).
     */
    fun buildRepeatFrame(): IntArray = intArrayOf(LEADER_PULSE_US, REPEAT_SPACE_US, STOP_PULSE_US)

    /**
     * Formats the 32-bit NEC code in Amlogic dmesg order (0x<~cmd><cmd><customHi><customLo>).
     */
    fun formatAmlogicCodeHex(commandByte: Int, customCode: Int = CUSTOM_CODE): String {
        val cmd = commandByte and 0xFF
        val invCmd = cmd.inv() and 0xFF
        val word = (invCmd shl 24) or (cmd shl 16) or (customCode and 0xFFFF)
        return "0x" + word.toUInt().toString(16).padStart(8, '0')
    }
}
