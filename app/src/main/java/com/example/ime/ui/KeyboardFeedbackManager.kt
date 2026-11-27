package com.example.ime.ui

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.ime.layout.KeyAction
import com.example.ime.prefs.KeyboardSettings

class KeyboardFeedbackManager(context: Context) {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    @Suppress("DEPRECATION")
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vm?.defaultVibrator
    } else {
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun performFeedback(action: KeyAction, settings: KeyboardSettings) {
        if (settings.vibrationEnabled) {
            vibrate(settings.vibrationDurationMs.toLong())
        }
        if (settings.soundEnabled) {
            playSound(action, settings.soundVolume)
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrate(durationMs: Long) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs.coerceIn(5L, 60L), VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                v.vibrate(durationMs.coerceIn(5L, 60L))
            }
        } catch (_: Exception) {
        }
    }

    private fun playSound(action: KeyAction, volume: Float) {
        val am = audioManager ?: return
        val effect = when (action) {
            KeyAction.BACKSPACE -> AudioManager.FX_KEYPRESS_DELETE
            KeyAction.ENTER -> AudioManager.FX_KEYPRESS_RETURN
            KeyAction.SPACE -> AudioManager.FX_KEYPRESS_SPACEBAR
            else -> AudioManager.FX_KEYPRESS_STANDARD
        }
        try {
            am.playSoundEffect(effect, volume.coerceIn(0.05f, 1.0f))
        } catch (_: Exception) {
        }
    }
}
