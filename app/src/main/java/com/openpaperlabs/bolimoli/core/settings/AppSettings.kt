package com.openpaperlabs.bolimoli.core.settings

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** How fast letters and words are said, as a part of the usual speed. */
enum class SpeechSpeed(val factor: Float) { SLOW(0.75f), NORMAL(1f), FAST(1.25f) }

/** The choices on the settings page. They are the same for every child. */
object AppSettings {
    private const val PREFS = "app_settings"
    private const val SPEED = "speech_speed"
    private const val SOUNDS = "sound_effects"
    private const val ANIMATIONS = "animations"
    private const val HAPTICS = "haptics"
    private const val LISTEN_FIRST = "listen_first"
    private const val SOUND_HINTS = "sound_hints"
    private const val SKY = "sky"
    private const val BRIDGE = "bridge_language"

    var speed by mutableStateOf(SpeechSpeed.NORMAL)
        private set
    var soundEffects by mutableStateOf(true)
        private set
    var animations by mutableStateOf(true)
        private set
    var haptics by mutableStateOf(true)
        private set
    /** A story page is read to the child before they read it. */
    var listenFirst by mutableStateOf(true)
        private set
    /** Latin letters under story words, for the letters not yet learned. */
    var soundHints by mutableStateOf(false)
        private set
    /** The id of the chosen sky, empty for the usual one. */
    var sky by mutableStateOf("")
        private set

    private var appContext: Context? = null

    fun load(context: Context) {
        val app = context.applicationContext
        appContext = app
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        speed = SpeechSpeed.entries.firstOrNull { it.name == prefs.getString(SPEED, null) } ?: SpeechSpeed.NORMAL
        soundEffects = prefs.getBoolean(SOUNDS, true)
        animations = prefs.getBoolean(ANIMATIONS, true)
        haptics = prefs.getBoolean(HAPTICS, true)
        listenFirst = prefs.getBoolean(LISTEN_FIRST, true)
        soundHints = prefs.getBoolean(SOUND_HINTS, false)
        sky = prefs.getString(SKY, "").orEmpty()
        bridgeLanguage = prefs.getString(BRIDGE, "").orEmpty()
    }

    private fun edit() = appContext?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)?.edit()

    fun chooseSpeed(value: SpeechSpeed) {
        speed = value
        edit()?.putString(SPEED, value.name)?.apply()
    }

    fun chooseSoundEffects(on: Boolean) {
        soundEffects = on
        edit()?.putBoolean(SOUNDS, on)?.apply()
    }

    fun chooseAnimations(on: Boolean) {
        animations = on
        edit()?.putBoolean(ANIMATIONS, on)?.apply()
    }

    fun chooseHaptics(on: Boolean) {
        haptics = on
        edit()?.putBoolean(HAPTICS, on)?.apply()
    }

    /** The language a tapped word is also shown in, empty until one is chosen. */
    var bridgeLanguage by mutableStateOf("")
        private set

    fun chooseBridgeLanguage(id: String) {
        bridgeLanguage = id
        edit()?.putString(BRIDGE, id)?.apply()
    }

    fun chooseSky(id: String) {
        sky = id
        edit()?.putString(SKY, id)?.apply()
    }

    fun chooseSoundHints(on: Boolean) {
        soundHints = on
        edit()?.putBoolean(SOUND_HINTS, on)?.apply()
    }

    fun chooseListenFirst(on: Boolean) {
        listenFirst = on
        edit()?.putBoolean(LISTEN_FIRST, on)?.apply()
    }
}
