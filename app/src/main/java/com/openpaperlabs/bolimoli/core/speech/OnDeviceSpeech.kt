package com.openpaperlabs.bolimoli.core.speech

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionSupport
import android.speech.RecognitionSupportCallback
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log

/**
 * Picks the recognizer that works without a network, and gets its language model onto the phone.
 *
 * The on-device recognizer is used whenever the phone has one. If it cannot take a language (none offered, or the
 * model is not downloaded yet) the phone's default recognizer is used for that language instead, which may need
 * a network. Everything here must be called on the main thread, like [SpeechRecognizer] itself.
 */
object OnDeviceSpeech {
    private const val TAG = "OnDeviceSpeech"

    /** The support check has no "finished" signal after a download request, so its recognizer is closed by time. */
    private const val PROBE_LIFETIME_MS = 10_000L

    /** Languages the on-device recognizer refused. */
    private val refused = mutableSetOf<String>()

    /** A download is asked for once per app run, as the system may show a prompt each time. */
    private val downloadRequested = mutableSetOf<String>()

    /** A new recognizer for [localeTag], and whether it is the on-device one. */
    fun create(context: Context, localeTag: String): Pair<SpeechRecognizer, Boolean> {
        prepare(context, localeTag)
        val onDevice = localeTag !in refused && SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
        val recognizer = if (onDevice) {
            SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
        } else {
            SpeechRecognizer.createSpeechRecognizer(context)
        }
        return recognizer to onDevice
    }

    /** True if [error] means the on-device recognizer cannot take the language. */
    fun isLanguageError(error: Int): Boolean =
        error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED || error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE

    /** Use the default recognizer for [localeTag] from now on. */
    fun refuse(localeTag: String) {
        refused += localeTag
    }

    /** Ask for the offline model of [localeTag] if the phone offers it and does not have it yet. */
    fun prepare(context: Context, localeTag: String) {
        try {
            if (!SpeechRecognizer.isOnDeviceRecognitionAvailable(context)) return
            val probe = SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            }
            probe.checkRecognitionSupport(intent, context.mainExecutor, object : RecognitionSupportCallback {
                override fun onSupportResult(support: RecognitionSupport) {
                    fun List<String>.has() = any { it.equals(localeTag, ignoreCase = true) }
                    when {
                        support.installedOnDeviceLanguages.has() -> refused -= localeTag
                        support.pendingOnDeviceLanguages.has() -> Unit
                        support.supportedOnDeviceLanguages.has() && downloadRequested.add(localeTag) ->
                            try {
                                probe.triggerModelDownload(intent)
                            } catch (e: Exception) {
                                Log.w(TAG, "model download request failed for $localeTag", e)
                            }
                    }
                }

                override fun onError(error: Int) {
                    Log.w(TAG, "support check failed for $localeTag: $error")
                }
            })
            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    probe.destroy()
                } catch (_: Exception) {
                }
            }, PROBE_LIFETIME_MS)
        } catch (e: Exception) {
            Log.w(TAG, "could not check offline support for $localeTag", e)
        }
    }
}
