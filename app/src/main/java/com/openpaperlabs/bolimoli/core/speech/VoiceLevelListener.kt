package com.openpaperlabs.bolimoli.core.speech

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import kotlin.math.sqrt

/**
 * Reports how loud the microphone is, ten times a second, on the main thread. Nothing is kept or sent anywhere.
 * The RECORD_AUDIO permission must already be granted.
 */
class VoiceLevelListener {
    private val main = Handler(Looper.getMainLooper())

    @Volatile
    private var generation = 0

    fun start(onLevel: (Float) -> Unit, onFailed: () -> Unit) {
        val mine = ++generation
        Thread {
            val record = open()
            if (record == null) {
                main.post { if (mine == generation) onFailed() }
                return@Thread
            }
            try {
                record.startRecording()
                val frame = ShortArray(FRAME)
                while (mine == generation) {
                    val read = record.read(frame, 0, frame.size)
                    if (read <= 0) {
                        main.post { if (mine == generation) onFailed() }
                        break
                    }
                    var sum = 0.0
                    for (i in 0 until read) {
                        val sample = frame[i] / 32768.0
                        sum += sample * sample
                    }
                    val level = sqrt(sum / read).toFloat()
                    main.post { if (mine == generation) onLevel(level) }
                }
            } catch (e: IllegalStateException) {
                speechLog("VoiceLevel") { e.toString() }
                main.post { if (mine == generation) onFailed() }
            } finally {
                record.release()
            }
        }.start()
    }

    fun stop() {
        generation++
    }

    @SuppressLint("MissingPermission")
    private fun open(): AudioRecord? = try {
        AudioRecord(
            MediaRecorder.AudioSource.VOICE_RECOGNITION, RATE, AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT, FRAME * 4
        ).takeIf { it.state == AudioRecord.STATE_INITIALIZED }
    } catch (e: Exception) {
        speechLog("VoiceLevel") { e.toString() }
        null
    }

    private companion object {
        const val RATE = 16_000
        const val FRAME = RATE / 10
    }
}
