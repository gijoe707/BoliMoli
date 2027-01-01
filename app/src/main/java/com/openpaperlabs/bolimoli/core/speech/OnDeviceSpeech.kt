package com.openpaperlabs.bolimoli.core.speech

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.ModelDownloadListener
import android.speech.RecognitionSupport
import android.speech.RecognitionSupportCallback
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.mutableStateMapOf

/** The offline speech model of one language. */
sealed interface SpeechModel {
    /** The phone has not been asked, or has not answered yet. */
    data object Unknown : SpeechModel

    /** Not downloaded, or the phone cannot say. */
    data object Missing : SpeechModel

    /** [percent] is null when the phone does not report progress. */
    data class Downloading(val percent: Int?) : SpeechModel
    data object Installed : SpeechModel

    /** The phone took the request and will finish it in its own time. */
    data object Scheduled : SpeechModel
    data object Unsupported : SpeechModel
    data object Failed : SpeechModel
}

/**
 * What a check of the phone changes. A model that is there stays there: one answer that does not list it, which
 * phones give now and then, must not bring the download button back.
 */
fun afterCheck(known: SpeechModel, installed: Boolean, offered: Boolean): SpeechModel = when {
    installed -> SpeechModel.Installed
    known == SpeechModel.Installed || known is SpeechModel.Downloading -> known
    !offered -> SpeechModel.Unsupported
    else -> SpeechModel.Missing
}

/**
 * Picks the recognizer that works without a network, and gets its language model onto the phone.
 *
 * The on-device recognizer is used whenever the phone has one. If it cannot take a language (none offered, or the
 * model is not downloaded yet) the phone's default recognizer is used for that language instead, which may need
 * a network. Everything here must be called on the main thread, like [SpeechRecognizer] itself.
 */
object OnDeviceSpeech {
    private const val TAG = "OnDeviceSpeech"
    private const val POLL_MS = 3_000L
    private const val CONNECT_MS = 5_000L
    private const val CHECK_LIFETIME_MS = 10_000L
    private const val DOWNLOAD_LIFETIME_MS = 10 * 60_000L

    /** Languages the on-device recognizer refused. */
    private val refused = mutableSetOf<String>()

    private val models = mutableStateMapOf<String, SpeechModel>()

    /** The download under way for each language. */
    private val downloads = mutableMapOf<String, Download>()
    private val main = Handler(Looper.getMainLooper())

    /** Compose state: a screen that reads it is redrawn when it changes. */
    fun model(localeTag: String): SpeechModel = models[localeTag] ?: SpeechModel.Unknown

    /** A new recognizer for [localeTag], and whether it is the on-device one. */
    fun create(context: Context, localeTag: String): Pair<SpeechRecognizer, Boolean> {
        val onDevice = prefersOffline(localeTag) && SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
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

    /** False when the phone has no offline speech for [localeTag]: the recognizer must then be free to go online. */
    fun prefersOffline(localeTag: String): Boolean = localeTag !in refused && model(localeTag) != SpeechModel.Unsupported

    /** Use the default recognizer for [localeTag] from now on. */
    fun refuse(localeTag: String) {
        refused += localeTag
    }

    /** Find out whether the model of [localeTag] is on the phone. Downloads nothing. */
    fun check(context: Context, localeTag: String) {
        if (model(localeTag) is SpeechModel.Downloading) return
        val probe = open(context, localeTag) ?: return
        var open = true
        val close = Runnable {
            if (!open) return@Runnable
            open = false
            // No answer: offer the download all the same
            if (model(localeTag) == SpeechModel.Unknown) models[localeTag] = SpeechModel.Missing
            destroy(probe)
        }
        ask(context, probe, localeTag) { support ->
            if (!open) return@ask
            when {
                // No answer says nothing: keep what is known
                support == null -> if (model(localeTag) == SpeechModel.Unknown) models[localeTag] = SpeechModel.Missing
                support.installedOnDeviceLanguages.has(localeTag) -> installed(localeTag)
                else -> models[localeTag] = afterCheck(model(localeTag), installed = false, offered = support.offers(localeTag))
            }
            // Answered: let go of the recognizer at once
            open = false
            main.removeCallbacks(close)
            destroy(probe)
        }
        if (open) main.postDelayed(close, CHECK_LIFETIME_MS)
    }

    /**
     * Download the model of [localeTag]; [model] tells how it goes. The phone is always asked, whatever it said
     * before: its answer can be wrong, and a download can stall. A download under way is started over.
     */
    fun download(context: Context, localeTag: String) {
        downloads.remove(localeTag)?.stop()
        val recognizer = open(context, localeTag) ?: return
        models[localeTag] = SpeechModel.Downloading(null)
        Download(context.applicationContext, recognizer, localeTag).also { downloads[localeTag] = it }.start()
    }

    /** One download. It keeps its recognizer until the model is there, it fails, or it takes too long. */
    private class Download(val context: Context, val recognizer: SpeechRecognizer, val localeTag: String) {
        private var over = false
        private val timeout = Runnable { finish(SpeechModel.Scheduled) }
        private var requested = false
        private val requestAnyway = Runnable { requestOnce() }

        private fun requestOnce() {
            if (over || requested) return
            requested = true
            main.removeCallbacks(requestAnyway)
            request()
        }

        /** Not every phone reports the end of a download, so ask as well. */
        private val poll: Runnable = Runnable {
            ask(context, recognizer, localeTag) { support ->
                if (over) return@ask
                if (support?.installedOnDeviceLanguages?.has(localeTag) == true) finish(SpeechModel.Installed)
                else main.postDelayed(poll, POLL_MS)
            }
        }

        fun start() {
            main.postDelayed(timeout, DOWNLOAD_LIFETIME_MS)
            // The answer is not used: asking first only makes sure the recognizer is connected
            ask(context, recognizer, localeTag) { requestOnce() }
            // A phone that never answers the question must still get the request
            main.postDelayed(requestAnyway, CONNECT_MS)
        }

        private fun request() {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) requestWithProgress()
                else recognizer.triggerModelDownload(intentFor(localeTag))
                main.postDelayed(poll, POLL_MS)
            } catch (e: Exception) {
                Log.w(TAG, "model download request failed for $localeTag", e)
                finish(SpeechModel.Failed)
            }
        }

        @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
        private fun requestWithProgress() {
            recognizer.triggerModelDownload(intentFor(localeTag), context.mainExecutor, object : ModelDownloadListener {
                override fun onProgress(completedPercent: Int) {
                    if (!over) models[localeTag] = SpeechModel.Downloading(completedPercent.coerceIn(0, 100))
                }

                override fun onSuccess() = finish(SpeechModel.Installed)

                override fun onScheduled() = finish(SpeechModel.Scheduled)

                override fun onError(error: Int) {
                    Log.w(TAG, "model download failed for $localeTag: $error")
                    // The phone offers no model for this language: the internet has nothing to do with it
                    finish(
                        if (error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED) SpeechModel.Unsupported
                        else SpeechModel.Failed
                    )
                }
            })
        }

        private fun finish(result: SpeechModel) {
            if (over) return
            stop()
            downloads.remove(localeTag)
            if (result == SpeechModel.Installed) installed(localeTag) else models[localeTag] = result
        }

        /** Stop listening for the end of this download. */
        fun stop() {
            over = true
            main.removeCallbacks(timeout)
            main.removeCallbacks(poll)
            main.removeCallbacks(requestAnyway)
            destroy(recognizer)
        }
    }

    private fun installed(localeTag: String) {
        refused -= localeTag
        models[localeTag] = SpeechModel.Installed
    }

    /** An on-device recognizer to ask about the model, or null (the language is then marked unsupported). */
    private fun open(context: Context, localeTag: String): SpeechRecognizer? = try {
        if (SpeechRecognizer.isOnDeviceRecognitionAvailable(context)) {
            SpeechRecognizer.createOnDeviceSpeechRecognizer(context.applicationContext)
        } else {
            models[localeTag] = SpeechModel.Unsupported
            null
        }
    } catch (e: Exception) {
        Log.w(TAG, "no on-device recognizer for $localeTag", e)
        models[localeTag] = SpeechModel.Failed
        null
    }

    /** [answer] gets null when the phone cannot say. */
    private fun ask(context: Context, recognizer: SpeechRecognizer, localeTag: String, answer: (RecognitionSupport?) -> Unit) {
        try {
            recognizer.checkRecognitionSupport(intentFor(localeTag), context.mainExecutor, object : RecognitionSupportCallback {
                override fun onSupportResult(support: RecognitionSupport) = answer(support)

                override fun onError(error: Int) {
                    Log.w(TAG, "support check failed for $localeTag: $error")
                    answer(null)
                }
            })
        } catch (e: Exception) {
            Log.w(TAG, "could not check offline support for $localeTag", e)
            answer(null)
        }
    }

    private fun intentFor(localeTag: String) = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
    }

    private fun List<String>.has(localeTag: String) = any { it.equals(localeTag, ignoreCase = true) }

    private fun RecognitionSupport.offers(localeTag: String) =
        supportedOnDeviceLanguages.has(localeTag) || pendingOnDeviceLanguages.has(localeTag)

    private fun destroy(recognizer: SpeechRecognizer) {
        try {
            recognizer.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "could not destroy a recognizer", e)
        }
    }
}
