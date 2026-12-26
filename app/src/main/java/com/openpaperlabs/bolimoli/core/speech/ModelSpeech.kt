package com.openpaperlabs.bolimoli.core.speech

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import com.openpaperlabs.bolimoli.BuildConfig
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.Executors

/**
 * Listening with a speech model on the phone ([IndicModel], test build) in place of the phone's recognizer. Where
 * there is a model for the language, [SpeechRecognizerEngine] and [StreamingSpeechListener] record with
 * [IsolatedSoundRecorder] and get the words from here.
 */
object ModelSpeech {
    private const val TAG = "ModelSpeech"
    private val worker = Executors.newSingleThreadExecutor { r -> Thread(r, TAG) }
    private val main by lazy { Handler(Looper.getMainLooper()) }

    fun find(context: Context, localeTag: String): WordTranscriber? =
        IndicModel.find(context.filesDir, localeTag.substringBefore('-'))

    /** Loads the model ahead of the first word. */
    fun warmUp(model: WordTranscriber) {
        worker.execute {
            try {
                model.load()
            } catch (e: Throwable) {
                Log.e(TAG, "could not load the speech model", e)
            }
        }
    }

    /** [onText] is called on the main thread, with null if the model failed. [expected] is only noted in test builds. */
    fun transcribe(
        context: Context,
        localeTag: String,
        model: WordTranscriber,
        samples: FloatArray,
        expected: String,
        onText: (String?) -> Unit
    ) {
        val app = context.applicationContext
        worker.execute {
            val text = try {
                val start = SystemClock.elapsedRealtime()
                model.transcribe(samples).also {
                    if (BuildConfig.SAVE_SPEECH) {
                        keep(app, localeTag, samples, expected, "heard=$it ms=${SystemClock.elapsedRealtime() - start}")
                    }
                }
            } catch (e: Throwable) {
                Log.e(TAG, "transcription failed", e)
                null
            }
            main.post { onText(text) }
        }
    }

    /** Test builds only: the recording and its result, to judge the method on real voices. */
    fun keep(context: Context, localeTag: String, samples: FloatArray, word: String, result: String) {
        try {
            val dir = File(context.filesDir, "speech_test/$localeTag").apply { mkdirs() }
            val name = "${System.currentTimeMillis()}"
            val data = ByteBuffer.allocate(44 + samples.size * 2).order(ByteOrder.LITTLE_ENDIAN)
            val rate = SoundFingerprint.SAMPLE_RATE
            data.put("RIFF".toByteArray()).putInt(36 + samples.size * 2).put("WAVEfmt ".toByteArray())
            data.putInt(16).putShort(1).putShort(1).putInt(rate).putInt(rate * 2).putShort(2).putShort(16)
            data.put("data".toByteArray()).putInt(samples.size * 2)
            samples.forEach { data.putShort((it * 32767f).toInt().coerceIn(-32768, 32767).toShort()) }
            File(dir, "$name.wav").writeBytes(data.array())
            File(dir, "scores.tsv").appendText("$name\t$word\t$result\n")
        } catch (e: Exception) {
            Log.w(TAG, "could not keep the recording", e)
        }
    }
}
