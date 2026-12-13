package com.uistb.remote.ir

import android.content.Context
import android.hardware.ConsumerIrManager

class IrBlasterController(context: Context) {
    private val irManager: ConsumerIrManager? =
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    val isAvailable: Boolean
        get() = irManager?.hasIrEmitter() == true

    fun supports38kHz(): Boolean {
        val manager = irManager ?: return false
        if (!manager.hasIrEmitter()) return false
        val ranges = manager.carrierFrequencies ?: return true
        return ranges.any { NecIrEncoder.CARRIER_FREQUENCY_HZ in it.minFrequency..it.maxFrequency }
    }

    fun sendCommand(commandByte: Int): Result<Unit> {
        val manager = irManager
            ?: return Result.failure(IllegalStateException("ConsumerIrManager unavailable on this device"))
        if (!manager.hasIrEmitter()) {
            return Result.failure(IllegalStateException("No IR blaster hardware detected"))
        }
        return runCatching {
            val pattern = NecIrEncoder.buildFrame(commandByte)
            manager.transmit(NecIrEncoder.CARRIER_FREQUENCY_HZ, pattern)
        }
    }

    fun sendRepeat(): Result<Unit> {
        val manager = irManager
            ?: return Result.failure(IllegalStateException("ConsumerIrManager unavailable"))
        if (!manager.hasIrEmitter()) {
            return Result.failure(IllegalStateException("No IR blaster hardware detected"))
        }
        return runCatching {
            manager.transmit(NecIrEncoder.CARRIER_FREQUENCY_HZ, NecIrEncoder.buildRepeatFrame())
        }
    }
}
