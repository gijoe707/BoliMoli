package com.openpaperlabs.bolimoli.core.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.openpaperlabs.bolimoli.core.settings.AppSettings
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/** The short sounds for a right answer, another try and a finished lesson. They are computed, not recorded. */
object BoliSoundFx {
    private const val RATE = 22_050
    private const val VOLUME = 0.25

    /** The child's mute button on the home page. */
    var muted = false

    private class Note(val hz: Double, val startMs: Int, val lengthMs: Int)

    enum class Sound(internal val notes: List<Pair<Double, Int>>, internal val noteMs: Int) {
        // pitch in hertz to start in milliseconds
        CORRECT(listOf(659.25 to 0, 880.0 to 90), 220),
        TRY_AGAIN(listOf(330.0 to 0, 262.0 to 110), 160),
        FINISHED(listOf(523.25 to 0, 659.25 to 100, 783.99 to 200, 1046.5 to 300), 420)
    }

    private val samples = HashMap<Sound, ShortArray>()
    private val main by lazy { Handler(Looper.getMainLooper()) }

    /** Soft bell-like notes: each starts quickly and dies away. */
    internal fun render(sound: Sound): ShortArray {
        val notes = sound.notes.map { (hz, start) -> Note(hz, start, sound.noteMs) }
        val total = notes.maxOf { it.startMs + it.lengthMs } * RATE / 1000
        val mix = DoubleArray(total)
        for (note in notes) {
            val from = note.startMs * RATE / 1000
            val length = note.lengthMs * RATE / 1000
            for (i in 0 until length) {
                val t = i.toDouble() / RATE
                val attack = minOf(1.0, i / (RATE * 0.008))
                val release = minOf(1.0, (length - i) / (RATE * 0.02))
                mix[from + i] += sin(2 * PI * note.hz * t) * exp(-t * 9) * attack * release
            }
        }
        val peak = mix.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1.0)
        return ShortArray(total) { (mix[it] / peak * VOLUME * Short.MAX_VALUE).toInt().toShort() }
    }

    fun play(sound: Sound) {
        if (muted || !AppSettings.soundEffects) return
        try {
            val data = samples.getOrPut(sound) { render(sound) }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(RATE)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(data.size * 2)
                .build()
            track.write(data, 0, data.size)
            track.play()
            main.postDelayed({ track.release() }, data.size * 1000L / RATE + 200)
        } catch (e: Exception) {
            // A sound is decoration: a phone that cannot play it carries on without
            Log.w("BoliSoundFx", "no sound", e)
        }
    }
}
