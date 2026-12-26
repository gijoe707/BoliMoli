package com.openpaperlabs.bolimoli.core.speech

import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineNemoEncDecCtcModelConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import java.io.File

/**
 * AI4Bharat IndicConformer through sherpa-onnx (test build only). The files are copied in by hand:
 * files/indic/tokens.txt and files/indic/<language>/model.int8.onnx. See docs/offline-speech/indic-test.md.
 */
object IndicModel {
    /** One model in memory at a time: each takes about 660 MB while it runs. */
    private var loaded: Pair<String, OfflineRecognizer>? = null

    fun find(filesDir: File, language: String): WordTranscriber? {
        val model = File(filesDir, "indic/$language/model.int8.onnx")
        val tokens = File(filesDir, "indic/tokens.txt")
        if (!model.isFile || !tokens.isFile) return null
        return object : WordTranscriber {
            override fun load() {
                recognizer(model.path, tokens.path)
            }

            override fun transcribe(samples: FloatArray): String {
                val recognizer = recognizer(model.path, tokens.path)
                val stream = recognizer.createStream()
                try {
                    // A little silence on both sides, as in the measurements on the PC
                    val padded = FloatArray(samples.size + 2 * PAD)
                    samples.copyInto(padded, PAD)
                    stream.acceptWaveform(padded, SoundFingerprint.SAMPLE_RATE)
                    recognizer.decode(stream)
                    return recognizer.getResult(stream).text.trim()
                } finally {
                    stream.release()
                }
            }
        }
    }

    @Synchronized
    private fun recognizer(model: String, tokens: String): OfflineRecognizer {
        loaded?.let { (path, recognizer) ->
            if (path == model) return recognizer
            recognizer.release()
            loaded = null
        }
        val config = OfflineRecognizerConfig(
            modelConfig = OfflineModelConfig(
                nemo = OfflineNemoEncDecCtcModelConfig(model = model),
                tokens = tokens,
                numThreads = 4
            )
        )
        return OfflineRecognizer(config = config).also { loaded = model to it }
    }

    private const val PAD = SoundFingerprint.SAMPLE_RATE * 3 / 10
}
