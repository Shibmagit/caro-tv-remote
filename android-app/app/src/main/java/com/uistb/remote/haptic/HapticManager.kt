package com.uistb.remote.haptic

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.uistb.remote.model.HapticStrength

/**
 * Direct hardware vibrator wrapper so button haptics feel crisp and work even when
 * Android's global "Touch vibration" setting is disabled.
 */
class HapticManager(context: Context) {
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        mgr?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun performTap(strength: HapticStrength) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effectId = when (strength) {
                    HapticStrength.LIGHT_TICK -> VibrationEffect.EFFECT_TICK
                    HapticStrength.CRISP_CLICK -> VibrationEffect.EFFECT_CLICK
                    HapticStrength.STRONG -> VibrationEffect.EFFECT_HEAVY_CLICK
                }
                vib.vibrate(VibrationEffect.createPredefined(effectId))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val (ms, amp) = when (strength) {
                    HapticStrength.LIGHT_TICK -> 8L to 90
                    HapticStrength.CRISP_CLICK -> 14L to 160
                    HapticStrength.STRONG -> 24L to 230
                }
                vib.vibrate(VibrationEffect.createOneShot(ms, amp))
            } else {
                val ms = when (strength) {
                    HapticStrength.LIGHT_TICK -> 8L
                    HapticStrength.CRISP_CLICK -> 14L
                    HapticStrength.STRONG -> 24L
                }
                @Suppress("DEPRECATION")
                vib.vibrate(ms)
            }
        }
    }
}
