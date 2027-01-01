package com.openpaperlabs.bolimoli.core.speech

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import android.util.Log
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Records ONE short sound (a child saying a single vowel/consonant) from the microphone as 16 kHz mono PCM.
 *
 * Recording starts immediately, the background noise level is measured for the first ~200 ms, then it waits for the
 * child to speak and stops once there has been about 0.7 s of silence after the sound (or a hard time limit).
 *
 * Must NOT run at the same time as [android.speech.SpeechRecognizer] (both want the microphone). The microphone is
 * always released BEFORE the [Outcome] is delivered, so the caller can start the recognizer fallback straight from
 * the callback. The RECORD_AUDIO permission must already be granted.
 *
 * Callbacks are delivered on the main thread.
 */
class IsolatedSoundRecorder(
    /** Silence that ends the recording. */
    trailingSilenceMs: Int = 700,
    /** A single sound never needs more than the default. */
    maxSpeechMs: Int = 3_000
) {
    private val trailingSilence = RATE / 1000 * trailingSilenceMs
    private val maxSpeech = RATE / 1000 * maxSpeechMs
    private val maxSamples = NO_SPEECH_TIMEOUT + maxSpeech + RATE

    sealed interface Outcome {
        /** 16 kHz mono samples in -1..1, starting ~200 ms before the sound began. */
        class Captured(val samples: FloatArray) : Outcome
        object NoSpeech : Outcome
        class Failed(val message: String) : Outcome
    }

    private val mainHandler = Handler(Looper.getMainLooper())

    /** Changes with every start and cancel; a recording thread of an earlier generation delivers nothing. */
    @Volatile private var generation = 0
    @Volatile private var thread: Thread? = null
    @Volatile private var threadGeneration = -1
    @Volatile private var activeRecord: AudioRecord? = null

    val isRecording: Boolean get() = thread?.isAlive == true && threadGeneration == generation

    /** Starts recording. [onSpeechStarted] fires (main thread) when the child's voice is first detected. */
    fun start(onSpeechStarted: () -> Unit = {}, onOutcome: (Outcome) -> Unit) {
        if (isRecording) return
        val mine = ++generation
        val previous = thread
        val t = Thread({
            // A cancelled recording may still hold the microphone for a moment
            previous?.join(RELEASE_WAIT_MS)
            val outcome = record(mine, onSpeechStarted)   // microphone is released when this returns
            if (outcome != null) {
                mainHandler.post { if (mine == generation) onOutcome(outcome) }
            }
        }, "IsolatedSoundRecorder")
        thread = t
        threadGeneration = mine
        t.start()
    }

    /** Stops recording without delivering an outcome. */
    fun cancel() {
        generation++
        try {
            activeRecord?.stop() // unblocks a read in progress
        } catch (e: IllegalStateException) {
            Log.d(TAG, "microphone was already closed", e)
        }
    }

    /** Returns null when cancelled. */
    @SuppressLint("MissingPermission")
    private fun record(mine: Int, onSpeechStarted: () -> Unit): Outcome? {
        if (mine != generation) return null
        val minBuffer = AudioRecord.getMinBufferSize(
            SoundFingerprint.SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuffer <= 0) return Outcome.Failed("Microphone is not available on this device.")

        var audioRecord: AudioRecord? = null
        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                SoundFingerprint.SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                max(minBuffer, CHUNK * 2 * 8)
            )
            if (audioRecord.state != AudioRecord.STATE_INITIALIZED) {
                return Outcome.Failed("Could not open the microphone (is another app using it?).")
            }
            audioRecord.startRecording()
            activeRecord = audioRecord

            val chunk = ShortArray(CHUNK)
            val all = FloatArray(maxSamples)
            var total = 0
            var noiseSum = 0f
            var noiseChunks = 0
            var threshold = MIN_THRESHOLD
            var speechStart = -1
            var lastLoud = -1

            while (mine == generation && total + CHUNK <= maxSamples) {
                val read = audioRecord.read(chunk, 0, CHUNK)
                if (read <= 0) return if (mine != generation) null else Outcome.Failed("Microphone stopped unexpectedly.")

                var sumSq = 0f
                for (i in 0 until read) {
                    val v = chunk[i] / 32768f
                    all[total + i] = v
                    sumSq += v * v
                }
                val rms = sqrt(sumSq / read)
                total += read

                if (noiseChunks < NOISE_CHUNKS) {
                    // Measure the room's background level before listening for the child.
                    noiseSum += rms
                    noiseChunks++
                    if (noiseChunks == NOISE_CHUNKS) {
                        threshold = (noiseSum / noiseChunks * 3f).coerceIn(MIN_THRESHOLD, MAX_THRESHOLD)
                    }
                    continue
                }

                if (rms >= threshold) {
                    if (speechStart < 0) {
                        speechStart = total - read
                        mainHandler.post { if (mine == generation) onSpeechStarted() }
                    }
                    lastLoud = total
                }

                if (speechStart >= 0 && total - lastLoud >= trailingSilence) break
                if (speechStart >= 0 && total - speechStart >= maxSpeech) break
                if (speechStart < 0 && total >= NO_SPEECH_TIMEOUT) break
            }

            if (mine != generation) return null
            if (speechStart < 0) return Outcome.NoSpeech

            val from = max(0, speechStart - PRE_ROLL)
            Log.d(TAG, "captured ${(total - from) * 1000 / SoundFingerprint.SAMPLE_RATE} ms, threshold=$threshold")
            return Outcome.Captured(all.copyOfRange(from, total))
        } catch (e: SecurityException) {
            return Outcome.Failed("Microphone permission required.")
        } catch (e: Exception) {
            Log.e(TAG, "recording failed", e)
            return Outcome.Failed(e.message ?: "Recording failed.")
        } finally {
            if (activeRecord === audioRecord) activeRecord = null
            try {
                audioRecord?.stop()
            } catch (e: Exception) {
                Log.d(TAG, "stopping the microphone failed", e)
            }
            audioRecord?.release()
        }
    }

    private companion object {
        const val TAG = "SoundRecorder"
        const val RELEASE_WAIT_MS = 500L
        const val RATE = SoundFingerprint.SAMPLE_RATE
        const val CHUNK = RATE / 50                   // 20 ms
        const val NOISE_CHUNKS = 10                   // first 200 ms = background-noise estimate
        const val MIN_THRESHOLD = 0.02f
        const val MAX_THRESHOLD = 0.05f
        const val PRE_ROLL = RATE / 5                 // keep 200 ms before the sound
        const val NO_SPEECH_TIMEOUT = RATE * 4        // give up after 4 s of nothing
    }
}
