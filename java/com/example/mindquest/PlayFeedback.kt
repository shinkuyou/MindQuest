package com.example.mindquest

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View

internal class PlayFeedback {
    private var tone: ToneGenerator? = null

    fun answer(view: View, correct: Boolean) {
        val prefs = DisplaySettings.prefs(view.context)
        if (prefs.getBoolean(VIBRATION, false)) {
            val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                if (correct) HapticFeedbackConstants.CONFIRM else HapticFeedbackConstants.REJECT
            } else {
                if (correct) HapticFeedbackConstants.VIRTUAL_KEY else HapticFeedbackConstants.LONG_PRESS
            }
            view.performHapticFeedback(effect)
        }
        if (prefs.getBoolean(SOUND, false)) {
            if (tone == null) tone = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 46) }.getOrNull()
            tone?.startTone(if (correct) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_NACK, 130)
        }
    }

    fun close() {
        tone?.release()
        tone = null
    }

    companion object {
        const val SOUND = "answerSound"
        const val VIBRATION = "answerVibration"

        fun isEnabled(context: Context, key: String) = DisplaySettings.prefs(context).getBoolean(key, false)

        fun setEnabled(context: Context, key: String, enabled: Boolean) {
            DisplaySettings.prefs(context).edit().putBoolean(key, enabled).apply()
        }
    }
}
