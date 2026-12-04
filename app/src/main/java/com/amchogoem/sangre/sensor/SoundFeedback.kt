package com.amchogoem.sangre.sensor

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class SoundFeedback(context: Context) {

    private val toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 80)
    } catch (_: Exception) {
        null
    }

    @Suppress("DEPRECATION")
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun playCountdownTick(soundEnabled: Boolean) {
        if (soundEnabled) {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 90)
        }
        vibrate(30L)
    }

    fun playGo(soundEnabled: Boolean) {
        if (soundEnabled) {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 180)
        }
        vibrate(70L)
    }

    fun playCorrect(soundEnabled: Boolean) {
        if (soundEnabled) {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 160)
        }
        vibrate(55L)
    }

    fun playPass(soundEnabled: Boolean) {
        if (soundEnabled) {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 140)
        }
        vibrate(40L)
    }

    fun playTimeUp(soundEnabled: Boolean) {
        if (soundEnabled) {
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 450)
        }
        vibrate(180L)
    }

    fun release() {
        toneGenerator?.release()
    }

    @Suppress("DEPRECATION")
    private fun vibrate(durationMs: Long) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vib.vibrate(durationMs)
        }
    }
}
