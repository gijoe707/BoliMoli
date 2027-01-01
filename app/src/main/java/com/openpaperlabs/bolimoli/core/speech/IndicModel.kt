package com.openpaperlabs.bolimoli.core.speech

import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineNemoEncDecCtcModelConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import android.content.Context
import java.io.File

/**
 * AI4Bharat IndicConformer through sherpa-onnx. The files of a language come with its download ([SpeechPacks]).
 */
object IndicModel {
    /** One model in memory at a time: each takes about 660 MB while it runs. */
    private var loaded: Pair<String, OfflineRecognizer>? = null

    fun find(context: Context, language: String): WordTranscriber? {
        val dir = SpeechPacks.modelDir(context, language) ?: return null
        val model = File(dir, "model.int8.onnx")
        val tokens = File(dir, "tokens.txt")
        return object : WordTranscriber {
            override fun load() {
                recognizer(model.path, tokens.path)
            }

            override fun transcribe(samples: FloatArray): String = synchronized(this@IndicModel) {
                val recognizer = recognizer(model.path, tokens.path)
                val stream = recognizer.createStream()
                try {
                    // A little silence on both sides, as in the measurements on the PC
                    val padded = FloatArray(samples.size + 2 * PAD)
                    samples.copyInto(padded, PAD)
                    stream.acceptWaveform(padded, SoundFingerprint.SAMPLE_RATE)
                    recognizer.decode(stream)
                    recognizer.getResult(stream).text.trim()
                } finally {
                    stream.release()
                }
            }
        }
    }

    /** Frees the model of [language] before its files are deleted. */
    @Synchronized
    fun unload(language: String) {
        val current = loaded ?: return
        if (File(current.first).parentFile?.name == language) {
            current.second.release()
            loaded = null
        }
    }

    /** Frees the model, whichever language it is; it is loaded again when next needed. */
    @Synchronized
    fun release() {
        loaded?.second?.release()
        loaded = null
    }

    @Synchronized
    private fun recognizer(model: String, tokens: String): OfflineRecognizer {
        loaded?.let { (path, recognizer) ->
            if (path == model) return recognizer
            recognizer.release()
            loaded = null
        }
        // The native library crashes on a missing file, for example one deleted a moment ago
        check(File(model).isFile && File(tokens).isFile) { "speech model files are missing" }
        val config = OfflineRecognizerConfig(
            modelConfig = OfflineModelConfig(
                nemo = OfflineNemoEncDecCtcModelConfig(model = model),
                tokens = tokens,
                numThreads = Runtime.getRuntime().availableProcessors().coerceIn(2, 4)
            )
        )
        return OfflineRecognizer(config = config).also { loaded = model to it }
    }

    private const val PAD = SoundFingerprint.SAMPLE_RATE * 3 / 10
}
