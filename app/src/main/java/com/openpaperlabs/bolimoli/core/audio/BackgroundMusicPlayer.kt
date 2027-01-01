package com.openpaperlabs.bolimoli.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.openpaperlabs.bolimoli.R

/**
 * Looping background music for the onboarding, the profile picker and the main (learning path) page. Each time it
 * starts it rises gradually from silence.
 *
 * It plays only while ALL of these are true:
 *  - the main page asks for it ([setWantedOnScreen]), and
 *  - the app is visible to the user ([setAppVisible]), so it never plays from the background, and
 *  - music is allowed ([setAllowed]): the parent setting is on and the child has not muted it.
 */
class BackgroundMusicPlayer(context: Context) {
    private val appContext = context.applicationContext
    private var player: MediaPlayer? = null
    private var wantedOnScreen = false
    private var appVisible = false
    private var allowed = true
    private var released = false
    private val handler = Handler(Looper.getMainLooper())
    private var fadeStep = 0
    private var fadingOut = false

    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private var hasFocus = false
    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        .setOnAudioFocusChangeListener({ change ->
            // A call or another app took over: fall silent, and come back if it was only for a while
            when (change) {
                AudioManager.AUDIOFOCUS_GAIN -> { interrupted = false; update() }
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                    interrupted = true; update()
                }
                AudioManager.AUDIOFOCUS_LOSS -> { hasFocus = false; interrupted = true; update() }
            }
        }, handler)
        .build()
    private var interrupted = false

    private val fadeOutTask = object : Runnable {
        override fun run() {
            val mp = player ?: return
            fadeStep--
            if (fadeStep <= 0) {
                runCatching { mp.pause() }.onFailure { Log.w(TAG, "pause failed", it) }
                dropFocus()
                return
            }
            val level = VOLUME * fadeStep / FADE_STEPS
            mp.setVolume(level, level)
            handler.postDelayed(this, FADE_OUT_STEP_MS)
        }
    }

    private val fadeTask = object : Runnable {
        override fun run() {
            val mp = player ?: return
            fadeStep++
            val level = VOLUME * fadeStep / FADE_STEPS
            mp.setVolume(level, level)
            if (fadeStep < FADE_STEPS) handler.postDelayed(this, FADE_STEP_MS)
        }
    }

    fun setWantedOnScreen(wanted: Boolean) {
        wantedOnScreen = wanted
        if (wanted) interrupted = false
        update()
    }

    fun setAppVisible(visible: Boolean) {
        appVisible = visible
        update()
    }

    fun setAllowed(isAllowed: Boolean) {
        allowed = isAllowed
        update()
    }

    fun release() {
        released = true
        handler.removeCallbacks(fadeTask)
        handler.removeCallbacks(fadeOutTask)
        player?.release()
        player = null
        dropFocus()
    }

    private fun update() {
        if (released) return
        if (wantedOnScreen && appVisible && allowed && !interrupted) {
            val mp = player ?: create() ?: return
            runCatching {
                if (!mp.isPlaying || fadingOut) {
                    if (!takeFocus()) return
                    handler.removeCallbacks(fadeOutTask)
                    handler.removeCallbacks(fadeTask)
                    fadingOut = false
                    fadeStep = 0
                    mp.setVolume(0f, 0f)
                    mp.start()
                    handler.postDelayed(fadeTask, FADE_STEP_MS)
                }
            }.onFailure { discard(it) }
        } else {
            handler.removeCallbacks(fadeTask)
            val mp = player ?: return
            runCatching {
                if (!mp.isPlaying) return
                // Out of sight or interrupted: stop at once. Otherwise leave the page with a short fade.
                if (!appVisible || interrupted) {
                    handler.removeCallbacks(fadeOutTask)
                    mp.pause()
                    if (!interrupted) dropFocus()
                } else if (!fadingOut) {
                    fadingOut = true
                    fadeStep = fadeStep.coerceIn(1, FADE_STEPS)
                    handler.post(fadeOutTask)
                }
            }.onFailure { discard(it) }
        }
    }

    private fun takeFocus(): Boolean {
        if (!hasFocus) hasFocus = audioManager?.requestAudioFocus(focusRequest) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        return hasFocus
    }

    private fun dropFocus() {
        if (hasFocus) audioManager?.abandonAudioFocusRequest(focusRequest)
        hasFocus = false
    }

    /** A failed player is of no more use; the next update makes a new one. */
    private fun discard(error: Throwable) {
        Log.w(TAG, "background music failed", error)
        player?.release()
        player = null
    }

    private fun create(): MediaPlayer? {
        val mp = try {
            MediaPlayer.create(appContext, R.raw.happy_commercial_piano)
        } catch (e: Exception) {
            Log.w(TAG, "Could not create background music player", e)
            null
        } ?: return null
        mp.isLooping = true
        mp.setOnErrorListener { _, what, extra ->
            discard(IllegalStateException("MediaPlayer error $what $extra"))
            true
        }
        player = mp
        return mp
    }

    private companion object {
        const val TAG = "BackgroundMusic"
        const val VOLUME = 0.26f // soft, so it never covers the spoken letters
        const val FADE_STEPS = 50
        const val FADE_STEP_MS = 100L // 50 steps: full level after 5 seconds
        const val FADE_OUT_STEP_MS = 8L // 50 steps: gone after 400 ms
    }
}
