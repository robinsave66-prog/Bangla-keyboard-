package com.example.ime.voice

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Lightweight translucent activity invoked only when the user taps Voice Typing
 * in the IME without having granted RECORD_AUDIO yet, or when falling back to system speech UI.
 */
class VoicePermissionActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mode = intent?.getStringExtra(EXTRA_MODE) ?: MODE_PERMISSION
        if (mode == MODE_SPEECH_INTENT) {
            val locale = intent?.getStringExtra(EXTRA_LOCALE) ?: "bn-BD"
            launchSpeechIntent(locale)
            return
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            finish()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.RECORD_AUDIO),
                REQ_RECORD_AUDIO
            )
        }
    }

    private fun launchSpeechIntent(locale: String) {
        val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
            putExtra(RecognizerIntent.EXTRA_PROMPT, if (locale.startsWith("bn")) "বাংলায় বলুন..." else "Speak now...")
        }
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(speechIntent, REQ_SPEECH_INTENT)
        } catch (_: Exception) {
            finish()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_SPEECH_INTENT && resultCode == RESULT_OK) {
            val matches = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val text = matches?.firstOrNull()
            if (!text.isNullOrBlank()) {
                val broadcast = Intent(ACTION_VOICE_RESULT).apply {
                    setPackage(packageName)
                    putExtra(EXTRA_RESULT_TEXT, text)
                }
                sendBroadcast(broadcast)
            }
        }
        finish()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        finish()
    }

    companion object {
        const val EXTRA_MODE = "mode"
        const val EXTRA_LOCALE = "locale"
        const val MODE_PERMISSION = "permission"
        const val MODE_SPEECH_INTENT = "speech_intent"
        const val ACTION_VOICE_RESULT = "com.example.ime.VOICE_RESULT"
        const val EXTRA_RESULT_TEXT = "result_text"
        private const val REQ_RECORD_AUDIO = 401
        private const val REQ_SPEECH_INTENT = 402
    }
}
