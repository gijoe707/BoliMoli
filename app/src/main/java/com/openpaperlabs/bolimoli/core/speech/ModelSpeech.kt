package com.openpaperlabs.bolimoli.core.speech

import android.content.ComponentCallbacks2
import android.content.Context
import android.content.res.Configuration
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import com.openpaperlabs.bolimoli.BuildConfig
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * Listening with a speech model on the phone ([IndicModel], test build) in place of the phone's recognizer. Where
 * there is a model for the language, [SpeechRecognizerEngine] and [StreamingSpeechListener] record with
 * [IsolatedSoundRecorder] and get the words from here.
 */
object ModelSpeech {
    private const val TAG = "ModelSpeech"
    private const val IDLE_MINUTES = 3L
    private const val MAX_WAITING = 4
    private const val MAX_KEPT = 100
    private val worker = Executors.newSingleThreadScheduledExecutor { r -> Thread(r, TAG) }
    private var idleRelease: ScheduledFuture<*>? = null
    private var watchingMemory = false

    /** Numbers the recordings, so that a slow phone can skip ones that have fallen too far behind. */
    private val newest = AtomicInteger()
    private val main by lazy { Handler(Looper.getMainLooper()) }

    fun find(context: Context, localeTag: String): WordTranscriber? {
        watchMemory(context.applicationContext)
        return IndicModel.find(context, localeTag.substringBefore('-'))
    }

    /** The model takes about 660 MB, so it is given back when the app is hidden or memory runs short. */
    @Synchronized
    private fun watchMemory(app: Context) {
        if (watchingMemory) return
        watchingMemory = true
        app.registerComponentCallbacks(object : ComponentCallbacks2 {
            override fun onTrimMemory(level: Int) {
                @Suppress("DEPRECATION")
                if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) worker.execute { IndicModel.release() }
            }

            override fun onConfigurationChanged(newConfig: Configuration) = Unit

            @Deprecated("Deprecated in Java")
            override fun onLowMemory() {
                worker.execute { IndicModel.release() }
            }
        })
    }

    /** Also gives the model back after a while without use, for example away from the reading screens. */
    @Synchronized
    private fun restartIdleClock() {
        idleRelease?.cancel(false)
        idleRelease = worker.schedule({ IndicModel.release() }, IDLE_MINUTES, TimeUnit.MINUTES)
    }

    /** Loads the model ahead of the first word. */
    fun warmUp(model: WordTranscriber) {
        worker.execute {
            try {
                model.load()
                restartIdleClock()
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
        val number = newest.incrementAndGet()
        worker.execute {
            if (newest.get() - number >= MAX_WAITING) {
                main.post { onText("") }
                return@execute
            }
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
            restartIdleClock()
            main.post { onText(text) }
        }
    }

    /** Test builds only: the recording and its result, to judge the method on real voices. */
    fun keep(context: Context, localeTag: String, samples: FloatArray, word: String, result: String) {
        try {
            val dir = File(context.filesDir, "speech_test/$localeTag").apply { mkdirs() }
            dir.listFiles { file -> file.extension == "wav" }.orEmpty().sortedBy { it.name }
                .dropLast(MAX_KEPT - 1).forEach { it.delete() }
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
