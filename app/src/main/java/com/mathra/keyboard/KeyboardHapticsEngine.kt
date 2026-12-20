package com.mathra.keyboard

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View

/**
 * Supported zero-permission Android haptic feedback helper.
 * Uses View.performHapticFeedback with API-appropriate feedback tiers
 * so vibration works cleanly with Light, Medium, Custom intensity, or Off
 * without requesting VIBRATE permission.
 */
object KeyboardHapticsEngine {

    fun feedbackConstantFor(mode: VibrationMode, customIntensity: Float): Int? {
        return when (mode) {
            VibrationMode.OFF -> null
            VibrationMode.LIGHT -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    HapticFeedbackConstants.CLOCK_TICK
                } else {
                    HapticFeedbackConstants.KEYBOARD_TAP
                }
            }
            VibrationMode.MEDIUM -> HapticFeedbackConstants.KEYBOARD_TAP
            VibrationMode.CUSTOM -> {
                val intensity = customIntensity.coerceIn(0.1f, 1f)
                when {
                    intensity < 0.35f -> HapticFeedbackConstants.CLOCK_TICK
                    intensity < 0.72f -> HapticFeedbackConstants.KEYBOARD_TAP
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> HapticFeedbackConstants.CONFIRM
                    else -> HapticFeedbackConstants.LONG_PRESS
                }
            }
        }
    }

    fun performKeyHaptic(
        view: View,
        hapticsEnabled: Boolean,
        mode: VibrationMode,
        customIntensity: Float
    ) {
        if (!hapticsEnabled) return
        val constant = feedbackConstantFor(mode, customIntensity) ?: return
        view.performHapticFeedback(constant, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
    }
}
