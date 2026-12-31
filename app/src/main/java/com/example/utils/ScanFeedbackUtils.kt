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

    private const val IDLE_RELEASE_MS = 10_000L

    private val lock = Any()
    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }
    private var toneGenerator: ToneGenerator? = null
    private val releaseRunnable = Runnable { releaseToneGenerator() }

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
            synchronized(lock) {
                val gen = toneGenerator ?: ToneGenerator(AudioManager.STREAM_MUSIC, 65).also {
                    toneGenerator = it
                }
                val started = gen.startTone(ToneGenerator.TONE_PROP_BEEP, 95)
                if (!started) {
                    releaseLocked()
                    toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 65).also {
                        it.startTone(ToneGenerator.TONE_PROP_BEEP, 95)
                    }
                }
            }
            mainHandler.removeCallbacks(releaseRunnable)
            mainHandler.postDelayed(releaseRunnable, IDLE_RELEASE_MS)
        }.onFailure {
            releaseToneGenerator()
        }
    }

    private fun releaseToneGenerator() {
        synchronized(lock) { releaseLocked() }
    }

    private fun releaseLocked() {
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }
}
