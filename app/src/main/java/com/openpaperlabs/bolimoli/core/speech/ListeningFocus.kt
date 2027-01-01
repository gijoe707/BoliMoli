package com.openpaperlabs.bolimoli.core.speech

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager

/** Audio focus for the time the microphone is open: other apps' sound stops, and comes back afterwards. */
class ListeningFocus(context: Context) {
    private val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        .build()
    private var held = false

    fun take() {
        if (held) return
        held = audio?.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    }

    fun drop() {
        if (!held) return
        held = false
        audio?.abandonAudioFocusRequest(request)
    }
}

/** How long to wait before recording again after recordings that ended at once with nothing. */
object ListeningBackoff {
    private const val FIRST_MS = 250L
    private const val LONGEST_MS = 4_000L

    fun delayMs(emptyInARow: Int): Long =
        if (emptyInARow <= 0) 0L else (FIRST_MS shl (emptyInARow - 1).coerceAtMost(4)).coerceAtMost(LONGEST_MS)
}
