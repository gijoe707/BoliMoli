package com.openpaperlabs.bolimoli.core.audio

import android.content.Context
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
        player?.release()
        player = null
    }

    private fun update() {
        if (released) return
        if (wantedOnScreen && appVisible && allowed) {
            val mp = player ?: create() ?: return
            if (!mp.isPlaying) {
                fadeStep = 0
                mp.setVolume(0f, 0f)
                mp.start()
                handler.removeCallbacks(fadeTask)
                handler.postDelayed(fadeTask, FADE_STEP_MS)
            }
        } else {
            handler.removeCallbacks(fadeTask)
            player?.let { if (it.isPlaying) it.pause() }
        }
    }

    private fun create(): MediaPlayer? {
        val mp = try {
            MediaPlayer.create(appContext, R.raw.happy_commercial_piano)
        } catch (e: Exception) {
            Log.w(TAG, "Could not create background music player", e)
            null
        } ?: return null
        mp.isLooping = true
        player = mp
        return mp
    }

    private companion object {
        const val TAG = "BackgroundMusic"
        const val VOLUME = 0.26f // soft, so it never covers the spoken letters
        const val FADE_STEPS = 50
        const val FADE_STEP_MS = 100L // 50 steps: full level after 5 seconds
    }
}
