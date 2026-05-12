package com.cropguard.ai.util

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.util.Log
import android.widget.Toast
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TtsManager @Inject constructor(
    @ApplicationContext private val context: Context
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var pendingText: String? = null

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            // Default to English, will be updated when speaking
            tts?.language = Locale.ENGLISH
            
            pendingText?.let {
                speak(it)
                pendingText = null
            }
        } else {
            Log.e("TtsManager", "Initialization failed")
        }
    }

    fun speak(text: String, languageCode: String = "en") {
        if (!isInitialized) {
            pendingText = text
            return
        }

        val locale = when (languageCode) {
            "tw" -> Locale("tw") // Fallback logic as per user request
            "fr" -> Locale.FRENCH
            else -> Locale.ENGLISH
        }

        tts?.let {
            val result = it.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w("TtsManager", "Language $languageCode is not supported, falling back to English")
                it.language = Locale.ENGLISH
                if (languageCode == "tw") {
                    Handler(Looper.getMainLooper()).post {
                        Toast.makeText(context, "Voice is in English — Twi voice not yet available on this device", Toast.LENGTH_LONG).show()
                    }
                }
            }
            it.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}
