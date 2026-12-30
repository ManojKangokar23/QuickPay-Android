package com.example.utils

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

/**
 * Plays a short checkout-scanner beep and triggers haptic feedback when enabled.
 * Safely no-ops on devices or headless JVM environments without audio hardware.
 */
object ScanFeedbackUtils {

    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }

    fun triggerScanFeedback(
        enabled: Boolean,
        hapticFeedback: HapticFeedback? = null
    ) {
        if (!enabled) return
        runCatching {
            hapticFeedback?.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        playBeepTone()
    }

    private fun playBeepTone() {
        runCatching {
            val toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 95)
            mainHandler.postDelayed({
                runCatching { toneGen.release() }
            }, 160L)
        }
    }
}
