package com.openpaperlabs.bolimoli.core.speech

import com.openpaperlabs.bolimoli.R
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log

/**
 * An "always on" microphone for reading aloud.
 *
 * Android's [SpeechRecognizer] ends a session whenever the speaker pauses. This class hides that: it asks for
 * partial results (so words are reported while they are being spoken), and whenever a session ends it quietly starts
 * the next one, so the child never has to tap the microphone again. On Android 13+ it also asks the recognizer for a
 * "segmented session", which keeps listening across pauses without any restart at all (recognizers that do not
 * support it ignore the request and the quiet restart takes over).
 *
 * [pause] / [resume] close and re-open the microphone around the moments the app itself is speaking, so the
 * recognizer never hears the app's own voice.
 *
 * Every callback is delivered on the main thread; call every method from the main thread.
 */
class StreamingSpeechListener(
    private val context: Context,
    private val callbacks: Callbacks,
    private val localeTag: String = "ta-IN"
) {
    interface Callbacks {
        /** A new transcript begins (new session, or new segment): words of earlier transcripts are not repeated. */
        fun onTranscriptStarted()

        /** What is currently heard in this transcript. [isFinal] is false for partial results. Best guess first. */
        fun onHeard(candidates: List<String>, isFinal: Boolean)

        /** Listening cannot go on (no permission, no recognizer, repeated failures). The listener has stopped. */
        fun onUnavailable(message: String)
    }

    private val main = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var onDevice = false

    /** Changes whenever the recognizer is created or thrown away; callbacks of an old recognizer are ignored. */
    private var generation = 0
    private var wanted = false
    private var paused = false
    private var destroyed = false
    private var failures = 0
    private var quickEnds = 0
    private var sessionStartedAt = 0L
    private var restartTask: Runnable? = null

    // A speech model on the phone, if there is one, is used instead of the recognizer. It gives no partial results:
    // every stretch of speech up to a pause is one transcript.
    private val model = ModelSpeech.find(context, localeTag).also { if (it != null) ModelSpeech.warmUp(it) }
    private var recorder: IsolatedSoundRecorder? = null

    /**
     * Phrases the recognizer should prefer in the NEXT session (Android 13+). The reading drill sets this to the words
     * still to be read, so that a made-up word such as "டபடப" is not "corrected" into a real one.
     */
    @Volatile var biasingStrings: List<String> = emptyList()

    /** Silence after which the recognizer treats an utterance as finished. Short for single letters. */
    @Volatile var silenceMs: Long = 2500L

    // Other sound is held back while listening. The phone's stream volumes are never changed: muting them can
    // leave alarms and notifications silent if the app is closed, and undoes what a parent has silenced.
    private val focus = ListeningFocus(context)

    /** Recordings in a row that ended at once with nothing: a busy or faulty microphone. */
    private var emptyRecordings = 0

    /** Start listening and keep listening until [stop]. */
    fun start() {
        if (destroyed) return
        wanted = true
        paused = false
        failures = 0
        quickEnds = 0
        emptyRecordings = 0
        focus.take()
        scheduleRestart(0L)
    }

    /** Close the microphone for good. */
    fun stop() {
        wanted = false
        paused = false
        cancelRestart()
        releaseRecognizer()
        focus.drop()
    }

    /** Close the microphone for a moment (the app is about to speak). No-op unless [start]ed. */
    fun pause() {
        if (!wanted || paused) return
        paused = true
        cancelRestart()
        releaseRecognizer()
        focus.drop() // the app is about to speak
    }

    /** Open the microphone again after [pause], with a fresh transcript. */
    fun resume() {
        if (!wanted || !paused) return
        paused = false
        failures = 0
        quickEnds = 0
        emptyRecordings = 0
        focus.take()
        scheduleRestart(RESUME_DELAY_MS)
    }

    fun destroy() {
        destroyed = true
        stop()
    }

    // ---------------------------------------------------------------------------------------------

    private fun scheduleRestart(delayMs: Long) {
        cancelRestart()
        if (destroyed || !wanted || paused) return
        val task = Runnable {
            restartTask = null
            openSession()
        }
        restartTask = task
        main.postDelayed(task, delayMs)
    }

    private fun cancelRestart() {
        restartTask?.let { main.removeCallbacks(it) }
        restartTask = null
    }

    private fun openSession() {
        if (destroyed || !wanted || paused) return
        if (model != null) {
            recordSegment(model, generation)
            return
        }
        val rec = recognizer ?: createRecognizer() ?: return
        sessionStartedAt = SystemClock.elapsedRealtime()
        callbacks.onTranscriptStarted()
        try {
            rec.startListening(buildIntent())
        } catch (e: Exception) {
            Log.w(TAG, "startListening failed", e)
            retryOrGiveUp(context.getString(R.string.ui_mic_unavailable))
        }
    }

    /** [session] is the [generation] the recording belongs to: [pause] and [stop] end it. */
    private fun recordSegment(model: WordTranscriber, session: Int) {
        val rec = IsolatedSoundRecorder(
            trailingSilenceMs = silenceMs.coerceAtMost(MODEL_SILENCE_MS).toInt(),
            maxSpeechMs = MODEL_MAX_SPEECH_MS
        )
        recorder = rec
        val startedAt = SystemClock.elapsedRealtime()
        rec.start { outcome ->
            if (session != generation || destroyed || !wanted || paused) return@start
            when (outcome) {
                is IsolatedSoundRecorder.Outcome.Captured -> {
                    failures = 0
                    emptyRecordings = 0
                    // Listen on while the model works, so that what is read meanwhile is not lost
                    recordSegment(model, session)
                    val expected = biasingStrings.singleOrNull() ?: "-"
                    ModelSpeech.transcribe(context, localeTag, model, outcome.samples, expected) { text ->
                        if (session != generation || destroyed || !wanted || paused) return@transcribe
                        if (text == null) {
                            giveUp(context.getString(R.string.ui_speech_unavailable))
                        } else if (text.isNotBlank()) {
                            callbacks.onTranscriptStarted()
                            callbacks.onHeard(WordMatching.spokenForms(text), true)
                        }
                    }
                }
                IsolatedSoundRecorder.Outcome.NoSpeech -> {
                    val lasted = SystemClock.elapsedRealtime() - startedAt
                    emptyRecordings = if (lasted < QUICK_END_MS) emptyRecordings + 1 else 0
                    when {
                        emptyRecordings == 0 -> recordSegment(model, session)
                        emptyRecordings >= MAX_QUICK_ENDS -> giveUp(context.getString(R.string.ui_mic_unavailable))
                        else -> scheduleRestart(ListeningBackoff.delayMs(emptyRecordings))
                    }
                }
                is IsolatedSoundRecorder.Outcome.Failed -> retryOrGiveUp(context.getString(R.string.ui_mic_unavailable))
            }
        }
    }

    private fun createRecognizer(): SpeechRecognizer? {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            giveUp(context.getString(R.string.ui_speech_unavailable))
            return null
        }
        val (rec, isOnDevice) = try {
            OnDeviceSpeech.create(context, localeTag)
        } catch (e: Exception) {
            Log.w(TAG, "createSpeechRecognizer failed", e)
            giveUp(context.getString(R.string.ui_speech_unavailable))
            return null
        }
        generation++
        rec.setRecognitionListener(Listener(generation))
        recognizer = rec
        onDevice = isOnDevice
        return rec
    }

    private fun releaseRecognizer() {
        generation++
        recorder?.cancel()
        recorder = null
        val rec = recognizer ?: return
        recognizer = null
        try {
            rec.cancel()
        } catch (e: Exception) {
            Log.w(TAG, "could not cancel the recognizer", e)
        }
        try {
            rec.destroy()
        } catch (e: Exception) {
            Log.w(TAG, "could not destroy the recognizer", e)
        }
    }

    private fun giveUp(message: String) {
        wanted = false
        paused = false
        cancelRestart()
        releaseRecognizer()
        focus.drop()
        callbacks.onUnavailable(message)
    }

    private fun retryOrGiveUp(message: String) {
        failures++
        if (failures > MAX_FAILURES) {
            giveUp(message)
            return
        }
        // A recognizer that failed twice in a row is replaced by a fresh one.
        if (failures >= 2) releaseRecognizer()
        scheduleRestart(RETRY_DELAY_MS * failures)
    }

    private fun buildIntent(): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
        // Only a hint, for when the default recognizer is in use (see OnDeviceSpeech)
        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, OnDeviceSpeech.prefersOffline(localeTag))
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, silenceMs)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, (silenceMs - 500L).coerceAtLeast(500L))
        if (USE_SEGMENTED_SESSION) putExtra(RecognizerIntent.EXTRA_SEGMENTED_SESSION, true)
        val bias = biasingStrings
        if (bias.isNotEmpty()) putStringArrayListExtra(RecognizerIntent.EXTRA_BIASING_STRINGS, ArrayList(bias))
    }

    private fun candidatesOf(bundle: Bundle?): List<String> =
        bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.filter { it.isNotBlank() } ?: emptyList()

    // ---------------------------------------------------------------------------------------------

    private inner class Listener(private val id: Int) : RecognitionListener {

        private fun live() = id == generation && !destroyed

        override fun onReadyForSpeech(params: Bundle?) {}

        override fun onBeginningOfSpeech() {
            if (!live()) return
            failures = 0
            quickEnds = 0
        }

        override fun onRmsChanged(rmsdB: Float) {}

        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {}

        override fun onEvent(eventType: Int, params: Bundle?) {}

        override fun onPartialResults(partialResults: Bundle?) {
            if (!live()) return
            val heard = candidatesOf(partialResults)
            if (heard.isEmpty()) return
            failures = 0
            quickEnds = 0
            callbacks.onHeard(heard, false)
        }

        override fun onResults(results: Bundle?) {
            if (!live()) return
            val heard = candidatesOf(results)
            if (heard.isNotEmpty()) {
                failures = 0
                quickEnds = 0
                speechLog(TAG) { "final: $heard" }
                callbacks.onHeard(heard, true)
            }
            // The app may have paused or stopped us while handling the words (a wrong word, the end of the text).
            if (live() && wanted && !paused) scheduleRestart(RESTART_DELAY_MS)
        }

        // Segmented sessions (Android 13+): the recognizer keeps listening; each pause ends a segment.
        override fun onSegmentResults(segmentResults: Bundle) {
            if (!live()) return
            val heard = candidatesOf(segmentResults)
            if (heard.isNotEmpty()) {
                failures = 0
                quickEnds = 0
                speechLog(TAG) { "segment: $heard" }
                callbacks.onHeard(heard, true)
            }
            if (live() && wanted && !paused) callbacks.onTranscriptStarted()
        }

        override fun onEndOfSegmentedSession() {
            if (!live()) return
            if (wanted && !paused) scheduleRestart(RESTART_DELAY_MS)
        }

        override fun onError(error: Int) {
            if (!live()) return
            speechLog(TAG) { "error $error" }
            // The on-device recognizer has no model for this language: carry on with the default one
            if (onDevice && OnDeviceSpeech.isLanguageError(error)) {
                OnDeviceSpeech.refuse(localeTag)
                releaseRecognizer()
                scheduleRestart(RESTART_DELAY_MS)
                return
            }
            when (error) {
                SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                    // Nobody spoke, or nothing usable was heard: normal while reading. Quietly listen again,
                    // unless the sessions end so fast that something is clearly wrong.
                    val lasted = SystemClock.elapsedRealtime() - sessionStartedAt
                    quickEnds = if (lasted < QUICK_END_MS) quickEnds + 1 else 0
                    if (quickEnds >= MAX_QUICK_ENDS) {
                        giveUp(context.getString(R.string.ui_mic_unavailable))
                    } else {
                        scheduleRestart(RESTART_DELAY_MS)
                    }
                }
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                    giveUp(context.getString(R.string.ui_mic_permission))
                SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED, SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
                    giveUp(context.getString(R.string.ui_speech_unavailable))
                else ->
                    retryOrGiveUp(context.getString(R.string.ui_speech_error, error))
            }
        }
    }

    companion object {
        private const val TAG = "StreamingSpeech"

        /**
         * Ask the recognizer to keep listening across pauses (Android 13+). If a device's recognizer misbehaves with
         * it, set this to false: the listener then relies on quick restarts only.
         */
        const val USE_SEGMENTED_SESSION = true

        /** Pause before listening again after a session ended. */
        const val RESTART_DELAY_MS = 150L

        /** Pause after the app finished speaking, so the end of its own voice is not picked up. */
        const val RESUME_DELAY_MS = 350L

        /** With a speech model: the pause that ends a stretch of reading, and the longest stretch. */
        private const val MODEL_SILENCE_MS = 900L
        private const val MODEL_MAX_SPEECH_MS = 15_000

        private const val RETRY_DELAY_MS = 400L
        private const val MAX_FAILURES = 4

        /** A session that ends without a result within this time was not a real "nobody spoke". */
        private const val QUICK_END_MS = 700L
        private const val MAX_QUICK_ENDS = 8
    }
}
