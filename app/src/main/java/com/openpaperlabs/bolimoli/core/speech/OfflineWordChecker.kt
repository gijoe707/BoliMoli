package com.openpaperlabs.bolimoli.core.speech

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import com.openpaperlabs.bolimoli.BuildConfig
import com.openpaperlabs.bolimoli.core.audio.AppAudioEngine
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

/**
 * Checks one spoken word without the phone's recognizer, for languages that have no offline speech.
 *
 * If a speech model for the language is on the phone ([IndicModel], test build), the model writes out what it heard
 * and that is compared with the word. Otherwise the recording is compared with what the phone's text-to-speech says
 * for the word and for [others] (see [WordAcousticMatcher]), which only says whether it is more like this word than
 * like the others.
 *
 * Call on the main thread. The RECORD_AUDIO permission must already be granted.
 */
class OfflineWordChecker(
    private val context: Context,
    private val audio: AppAudioEngine,
    private val localeTag: String,
    private val word: String,
    others: List<String>,
    private val onPreparing: () -> Unit = {},
    private val onState: (SpeechState) -> Unit
) {
    /** Nearly the same set for every word, so that most references are built once and then reused. */
    private val peers = others.distinct().sortedBy { it.hashCode() }.filter { it != word }.take(PEERS)
    private var preparing = false
    private var whenReady: (() -> Unit)? = null
    private val recorder = IsolatedSoundRecorder()
    private val model = IndicModel.find(context.filesDir, localeTag.substringBefore('-'))
    private var modelLoaded = false
    private val main = Handler(Looper.getMainLooper())
    private var busy = false
    private var closed = false

    /** Builds the references before the child asks for them. */
    fun warmUp() {
        if (preparing || closed) return
        preparing = true
        val done = {
            preparing = false
            whenReady?.also { whenReady = null }?.invoke()
            Unit
        }
        if (model == null) {
            prepare(listOf(word) + peers, 0, done)
            return
        }
        worker.execute {
            val ok = try {
                model.load()
                true
            } catch (e: Throwable) {
                Log.e(TAG, "could not load the speech model", e)
                false
            }
            main.post {
                modelLoaded = ok
                done()
            }
        }
    }

    fun startListening() {
        if (busy || closed) return
        busy = true
        // The model or references first: once the child is asked to speak, the answer should come quickly
        val ready = if (model != null) modelLoaded else (listOf(word) + peers).all { reference(it) != null }
        if (!ready) onPreparing()
        whenReady = ready@{
            if (closed || !busy) return@ready
            if (model != null && !modelLoaded) {
                fail("The speech model on this phone could not be loaded.")
                return@ready
            }
            if (model == null &&
                (reference(word) == null || peers.count { reference(it) != null } < AcousticSoundMatcher.MIN_PEERS)
            ) {
                fail("The phone voice for this language is not ready. Install it in the text-to-speech settings.")
                return@ready
            }
            audio.stop()
            onState(SpeechState.Listening)
            recorder.start { outcome ->
                when (outcome) {
                    is IsolatedSoundRecorder.Outcome.Captured -> judge(outcome.samples)
                    IsolatedSoundRecorder.Outcome.NoSpeech -> {
                        if (BuildConfig.SAVE_SPEECH) note("${System.currentTimeMillis()}\t$word\tno speech heard")
                        answer(accepted = false)
                    }
                    is IsolatedSoundRecorder.Outcome.Failed -> fail(outcome.message)
                }
            }
        }
        warmUp()
    }

    fun stopListening() {
        whenReady = null
        busy = false
        recorder.cancel()
    }

    fun destroy() {
        closed = true
        stopListening()
    }

    private fun judge(samples: FloatArray) {
        onState(SpeechState.Processing)
        worker.execute {
            if (model != null) {
                transcribe(model, samples)
                return@execute
            }
            val recording = WordAcousticMatcher.recordingFeatures(samples, SoundFingerprint.SAMPLE_RATE)
            val target = reference(word)
            var accepted = false
            if (recording != null && target != null) {
                val distance = WordAcousticMatcher.distance(recording, target)
                val others = peers.mapNotNull { reference(it) }.map { WordAcousticMatcher.distance(recording, it) }
                accepted = WordAcousticMatcher.accepts(distance, others)
                val sorted = others.sorted()
                if (BuildConfig.SAVE_SPEECH) {
                    keep(samples, "accepted=$accepted target=$distance nearest=${sorted.firstOrNull()} " +
                        "median=${sorted.getOrNull(sorted.size / 2)} rank=${1 + sorted.count { it < distance }} peers=${sorted.size}")
                }
            }
            main.post { answer(accepted) }
        }
    }

    /** On the worker thread. */
    private fun transcribe(model: WordTranscriber, samples: FloatArray) {
        val heard = try {
            val start = SystemClock.elapsedRealtime()
            val text = model.transcribe(samples)
            val accepted = WordMatching.isSameSpoken(text, word)
            if (BuildConfig.SAVE_SPEECH) {
                keep(samples, "accepted=$accepted heard=$text ms=${SystemClock.elapsedRealtime() - start}")
            }
            accepted
        } catch (e: Throwable) {
            Log.e(TAG, "transcription failed", e)
            main.post { if (!closed && busy) fail("The speech model could not check the word.") }
            return
        }
        main.post { answer(heard) }
    }

    private fun answer(accepted: Boolean) {
        if (closed || !busy) return
        busy = false
        val heard = if (accepted) listOf(word) else emptyList()
        onState(SpeechState.Recognized(heard, heard.firstOrNull().orEmpty(), if (accepted) 1f else 0f))
    }

    private fun fail(message: String) {
        busy = false
        onState(SpeechState.Error(message))
    }

    /** Test builds only: the recording and its score, to judge the method on real voices. */
    private fun keep(samples: FloatArray, score: String) {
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
            File(dir, "scores.tsv").appendText("$name\t$word\t$score\n")
        } catch (e: Exception) {
            Log.w(TAG, "could not keep the recording", e)
        }
    }

    private fun note(line: String) {
        try {
            val dir = File(context.filesDir, "speech_test/$localeTag").apply { mkdirs() }
            File(dir, "scores.tsv").appendText("$line\n")
        } catch (e: Exception) {
            Log.w(TAG, "could not note the attempt", e)
        }
    }

    private fun reference(text: String) = references["$localeTag/$text"]

    /** Synthesizes the missing references one at a time, then calls [done]. A failed one is left out. */
    private fun prepare(words: List<String>, index: Int, done: () -> Unit) {
        if (closed) return
        if (index >= words.size) return done()
        val text = words[index]
        if (reference(text) != null) return prepare(words, index + 1, done)
        val file = File(context.cacheDir, "ref_word_${System.nanoTime()}.wav")
        audio.synthesizeToFile(text, file) { ok ->
            worker.execute {
                try {
                    if (ok) {
                        WavDecoder.decode(file.readBytes())
                            ?.let { WordAcousticMatcher.fingerprintOf(it.samples, it.sampleRate) }
                            ?.let { references["$localeTag/$text"] = it }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "reference failed", e)
                } finally {
                    file.delete()
                }
                main.post { prepare(words, index + 1, done) }
            }
        }
    }

    private companion object {
        const val TAG = "OfflineWordChecker"
        const val PEERS = 29
        val references = ConcurrentHashMap<String, Array<FloatArray>>()
        val worker = Executors.newSingleThreadExecutor { r -> Thread(r, "OfflineWordChecker") }
    }
}
