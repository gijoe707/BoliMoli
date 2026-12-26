package com.openpaperlabs.bolimoli.feature.readaloud

import com.openpaperlabs.bolimoli.R
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.openpaperlabs.bolimoli.core.audio.AppAudioEngine
import com.openpaperlabs.bolimoli.core.audio.TamilSpeechText
import com.openpaperlabs.bolimoli.core.curriculum.Curriculum
import com.openpaperlabs.bolimoli.core.curriculum.PhonicsUnit
import com.openpaperlabs.bolimoli.core.curriculum.UnitKind
import com.openpaperlabs.bolimoli.core.mascot.KiliCoach
import com.openpaperlabs.bolimoli.core.speech.ModelSpeech
import com.openpaperlabs.bolimoli.core.speech.SpeechModel
import com.openpaperlabs.bolimoli.core.speech.OnDeviceSpeech
import com.openpaperlabs.bolimoli.core.speech.AcousticSoundMatcher
import com.openpaperlabs.bolimoli.core.speech.IsolatedSoundRecorder
import com.openpaperlabs.bolimoli.core.speech.ReferenceSoundBank
import com.openpaperlabs.bolimoli.core.speech.SoundMatch
import com.openpaperlabs.bolimoli.core.speech.SoundSiblings
import com.openpaperlabs.bolimoli.core.speech.SpeechRecognizerEngine
import com.openpaperlabs.bolimoli.core.speech.StreamingSpeechListener
import com.openpaperlabs.bolimoli.core.speech.WordMatching
import com.openpaperlabs.bolimoli.core.speech.speechLog
import com.openpaperlabs.bolimoli.feature.mascot.KiliHelperState
import java.text.Normalizer

/**
 * Letter drill: the child reads single letters (ட் ப் ம் ... / கா சா டா ...) one after the other, the way the story
 * reader works for words:
 *
 *  - one tap on the microphone and it keeps listening; nothing is announced aloud when a letter is right or wrong;
 *  - a letter read right turns green and the drill moves on to the next one by itself;
 *  - a letter read wrongly turns yellow, the microphone stays on and the child tries again (Kili helps when touched).
 *
 * How a letter is judged is the same as in the lessons ([com.openpaperlabs.bolimoli.feature.curriculum.SayLetterView]):
 *  1. the child's voice is recorded ([IsolatedSoundRecorder]) and compared with how Android TTS says this letter and
 *     its sibling letters ([AcousticSoundMatcher], references from [ReferenceSoundBank]) - this is what makes a lone
 *     consonant such as "ட்" checkable at all, because the speech recognizer cannot write one down;
 *  2. when there is no usable reference for the letter (TTS says nothing for it, or the references are still being
 *     built), or the recording keeps coming out too quiet/short, the speech recognizer is used instead and judged with
 *     [SpeechRecognizerEngine.evaluateIsolatedSound] (which also accepts the bare stem for a pulli letter);
 *  3. "I said it!" accepts the letter without listening.
 *
 * The recorder and the recognizer never run at the same time. All state is Compose state; call everything on the
 * main thread.
 */
class LetterDrillController(
    private val context: Context,
    private val audio: AppAudioEngine,
    val letters: List<String>,
    curriculum: Curriculum,
    private val localeTag: String = "ta-IN"
) : StreamingSpeechListener.Callbacks {

    /** The curriculum unit of every letter. A letter without a lesson, such as a rare joined one, is heard as it stands. */
    private val units: List<PhonicsUnit> = letters.map { letter ->
        val wanted = Normalizer.normalize(letter, Normalizer.Form.NFC)
        curriculum.units.firstOrNull { Normalizer.normalize(it.text, Normalizer.Form.NFC) == wanted }
            ?: PhonicsUnit("letter:$wanted", wanted, UnitKind.UYIRMEI, "", "", "", "", "")
    }

    /** The letters each letter's sound is compared with (its siblings, without its short/long twin). */
    private val peers: List<List<PhonicsUnit>> = units.map { unit ->
        SoundSiblings.comparisonPeers(unit, curriculum.poolFor(unit))
    }

    private val handler = Handler(Looper.getMainLooper())
    private val hasModel = ModelSpeech.find(context, localeTag) != null
    private val listener = StreamingSpeechListener(context, this, localeTag).also {
        // One letter is short: judge it after a short silence (a sentence reader waits 2.5 s).
        it.silenceMs = 1200L
    }

    var statuses: List<WordStatus> by mutableStateOf(List(letters.size) { WordStatus.PENDING })
        private set

    /** Index of the letter to read next (== letters.size when all are read). */
    var position: Int by mutableIntStateOf(0)
        private set

    var micState: MicState by mutableStateOf(MicState.OFF)
        private set

    // Texts of the status line, in the interface language
    private val idleMessage = context.getString(R.string.ui_drill_idle)
    private val listeningMessage = context.getString(R.string.ui_drill_listening)
    private val hearingMessage = context.getString(R.string.ui_hearing)
    private val checkingMessage = context.getString(R.string.ui_checking)
    private val louderMessage = context.getString(R.string.ui_louder)
    private val tryAgainMessage = context.getString(R.string.ui_retry)
    private val helpMessage = context.getString(R.string.ui_drill_help)
    private val listenMessage = context.getString(R.string.ui_listen)
    private val praise = context.getString(R.string.ui_well_done)

    var message: String by mutableStateOf(idleMessage)
        private set

    var finished: Boolean by mutableStateOf(false)
        private set

    /** Kili the parrot: quiet until touched (see [onKiliTapped]). */
    val kili = KiliHelperState(audio)

    private var micWanted = false
    private var released = false
    private var pendingSpeech = 0

    /** Changes whenever the running attempt is cancelled; results of an older attempt are ignored. */
    private var attempt = 0
    private var recorder: IsolatedSoundRecorder? = null

    // The speech recognizer (fallback). It is started once and paused between letters, so its start-up beep stays muted.
    private var recognizerRunning = false
    private var recognizerPaused = false
    private var recognizerIndex = -1

    private var shortStreak = 0
    private val missCounts = HashMap<Int, Int>()
    private val score = StatsRecorder { SystemClock.elapsedRealtime() }

    /** Mistakes, helps and reading time so far. */
    fun stats(): ReadingStats = score.stats()

    fun pauseClock() = score.pause()

    private val listenTask = Runnable { listenOnce() }

    init {
        // While Kili (or a tapped letter) speaks the microphone is closed; it re-opens by itself afterwards.
        kili.onSpeakingStart = { beginSpeech() }
        kili.onSpeakingEnd = { onSpeechEnded() }
        OnDeviceSpeech.check(context, localeTag)
        ensureReferences()
    }

    // ---- microphone ---------------------------------------------------------------------------

    fun startMic() {
        if (released || finished) return
        score.start()
        micWanted = true
        micState = MicState.LISTENING
        message = listeningMessage
        ensureReferences()
        listenOnce()
    }

    fun stopMic() {
        if (!micWanted && micState == MicState.OFF) return
        micWanted = false
        stopAll()
        micState = MicState.OFF
        message = idleMessage
    }

    fun showMessage(text: String) {
        message = text
    }

    /**
     * How to say letter [index] when it cannot be said alone: a lone mei ("ல்") is said with a vowel in front
     * ("இல்"), exactly as the app says it. Null for every other letter.
     */
    fun hintFor(index: Int): String? =
        letters.getOrNull(index)?.let { TamilSpeechText.carrierSyllableFor(it) }

    // ---- one attempt --------------------------------------------------------------------------

    private fun scheduleListen(delayMs: Long) {
        handler.removeCallbacks(listenTask)
        if (released || !micWanted || finished) return
        handler.postDelayed(listenTask, delayMs)
    }

    private fun listenOnce() {
        if (released || !micWanted || finished || pendingSpeech > 0) return
        if (recorder != null) return // already recording this letter
        val index = position
        if (index !in letters.indices) return
        val unit = units[index]
        val targetRef = ReferenceSoundBank.get(unit)
        val peerRefs = ReferenceSoundBank.available(peers[index]).values.toList()
        micState = MicState.LISTENING
        // Without offline speech there is no recognizer to hand over to: keep to the sound check
        val noRecognizer = !hasModel && OnDeviceSpeech.model(localeTag) == SpeechModel.Unsupported
        if (targetRef != null && peerRefs.size >= AcousticSoundMatcher.MIN_PEERS &&
            (shortStreak < MAX_SHORT_STREAK || noRecognizer)
        ) {
            pauseRecognizer()
            listenAcoustic(++attempt, index, unit, targetRef, peerRefs)
        } else {
            if (targetRef == null || peerRefs.size < AcousticSoundMatcher.MIN_PEERS) ensureReferences()
            listenWithRecognizer(index, unit)
        }
    }

    /** Record the child, compare with the TTS sounds. */
    private fun listenAcoustic(
        token: Int,
        index: Int,
        unit: PhonicsUnit,
        targetRef: Array<FloatArray>,
        peerRefs: List<Array<FloatArray>>
    ) {
        message = listeningMessage
        val rec = IsolatedSoundRecorder()
        recorder = rec
        rec.start(onSpeechStarted = { if (token == attempt) message = hearingMessage }) { outcome ->
            if (released || token != attempt) return@start
            recorder = null
            when (outcome) {
                is IsolatedSoundRecorder.Outcome.Captured -> {
                    message = checkingMessage
                    val samples = outcome.samples
                    Thread {
                        val result = AcousticSoundMatcher.evaluate(
                            recording = samples,
                            target = targetRef,
                            peers = peerRefs,
                            requireVoicing = unit.kind == UnitKind.UYIR // as in the lessons
                        )
                        speechLog(TAG) { "'${unit.text}' -> ${result.verdict}: ${result.detail}" }
                        handler.post {
                            if (!released && token == attempt) onAcousticVerdict(index, result.verdict)
                        }
                    }.start()
                }
                IsolatedSoundRecorder.Outcome.NoSpeech -> scheduleListen(0L) // nobody spoke: just keep listening
                is IsolatedSoundRecorder.Outcome.Failed -> giveUp(context.getString(R.string.ui_mic_unavailable))
            }
        }
    }

    private fun onAcousticVerdict(index: Int, verdict: AcousticSoundMatcher.Verdict) {
        when (verdict) {
            AcousticSoundMatcher.Verdict.MATCH -> markCorrect(index)
            AcousticSoundMatcher.Verdict.NO_MATCH,
            AcousticSoundMatcher.Verdict.NOT_VOICED -> {
                shortStreak = 0
                markWrong(index)
            }
            AcousticSoundMatcher.Verdict.TOO_QUIET,
            AcousticSoundMatcher.Verdict.TOO_SHORT -> {
                // Not judged: say it again. After a few of these in a row the recognizer takes over for this letter.
                shortStreak++
                message = louderMessage
                scheduleListen(RETRY_DELAY_MS)
            }
            AcousticSoundMatcher.Verdict.NOT_ENOUGH_REFERENCES -> {
                shortStreak = MAX_SHORT_STREAK
                scheduleListen(0L)
            }
        }
    }

    /** Fallback: the speech recognizer, judged like the lessons judge a spoken letter. */
    private fun listenWithRecognizer(index: Int, unit: PhonicsUnit) {
        message = listeningMessage
        listener.biasingStrings = listOf(unit.text)
        when {
            !recognizerRunning -> {
                recognizerRunning = true
                recognizerPaused = false
                recognizerIndex = index
                listener.start()
            }
            recognizerPaused -> {
                recognizerPaused = false
                recognizerIndex = index
                listener.resume()
            }
            recognizerIndex != index -> {
                recognizerIndex = index
                listener.pause()
                listener.resume()
            }
            // else: already listening for this letter
        }
    }

    override fun onTranscriptStarted() {}

    override fun onHeard(candidates: List<String>, isFinal: Boolean) {
        if (released || !isFinal || !recognizerRunning || recognizerPaused || pendingSpeech > 0) return
        val index = recognizerIndex
        if (index != position || index !in letters.indices) return
        val unit = units[index]
        val match = SpeechRecognizerEngine.evaluateIsolatedSound(candidates, unit)
        speechLog(TAG) { "'${unit.text}' heard $candidates -> $match" }
        if (match != SoundMatch.NONE) markCorrect(index) else markWrong(index)
    }

    override fun onUnavailable(message: String) {
        if (released) return
        giveUp(message)
    }

    // ---- results ------------------------------------------------------------------------------

    private fun markCorrect(index: Int) {
        cancelAttempt()
        statuses = statuses.withStatus(index, WordStatus.CORRECT)
        advance(index, NEXT_DELAY_MS)
    }

    private fun markWrong(index: Int) {
        cancelAttempt()
        score.mistake()
        statuses = statuses.withStatus(index, WordStatus.WRONG)
        val misses = (missCounts[index] ?: 0) + 1
        missCounts[index] = misses
        message = if (misses >= HELP_AFTER_MISSES) helpMessage else tryAgainMessage
        scheduleListen(RETRY_DELAY_MS)
    }

    private fun advance(index: Int, delayMs: Long) {
        position = index + 1
        shortStreak = 0
        if (position >= letters.size) {
            finishDrill()
        } else {
            message = listeningMessage
            scheduleListen(delayMs)
        }
    }

    private fun finishDrill() {
        score.pause()
        micWanted = false
        stopAll()
        micState = MicState.OFF
        message = ""
        finished = true
    }

    private fun giveUp(text: String) {
        micWanted = false
        stopAll()
        micState = MicState.OFF
        message = text
    }

    /** "I said it!": accept the current letter without listening. */
    fun markCurrentLetterRead() {
        if (released || finished || position !in letters.indices) return
        score.selfCheck()
        markCorrect(position)
    }

    /** Start again from the first letter. */
    fun reset() {
        if (released) return
        micWanted = false
        stopAll()
        statuses = List(letters.size) { WordStatus.PENDING }
        position = 0
        finished = false
        missCounts.clear()
        score.reset()
        shortStreak = 0
        kili.reset()
        micState = MicState.OFF
        message = idleMessage
    }

    // ---- stopping things ----------------------------------------------------------------------

    /** Cancel what is being recorded/listened to right now (the drill itself goes on). */
    private fun cancelAttempt() {
        attempt++
        handler.removeCallbacks(listenTask)
        recorder?.cancel()
        recorder = null
        pauseRecognizer()
    }

    private fun pauseRecognizer() {
        if (recognizerRunning && !recognizerPaused) {
            listener.pause()
            recognizerPaused = true
        }
    }

    private fun stopAll() {
        cancelAttempt()
        if (recognizerRunning) {
            listener.stop()
            recognizerRunning = false
            recognizerPaused = false
            recognizerIndex = -1
        }
    }

    // ---- speaking (Kili, tapped letters) ------------------------------------------------------

    private fun beginSpeech() {
        if (micWanted) {
            cancelAttempt()
            micState = MicState.HELPING
            message = listenMessage
        }
        pendingSpeech++
    }

    private fun onSpeechEnded() {
        if (pendingSpeech > 0) pendingSpeech--
        if (pendingSpeech == 0 && !released && !finished && micWanted) {
            micState = MicState.LISTENING
            message = listeningMessage
            scheduleListen(RESUME_DELAY_MS)
        }
    }

    /** The child tapped a letter: say it (the microphone is closed meanwhile). */
    fun speakLetter(index: Int) {
        if (released || index !in letters.indices) return
        if (!finished) score.help()
        val spoken = WordMatching.key(letters[index]).ifEmpty { letters[index] }
        beginSpeech()
        audio.speakSequenceThen(listOf(spoken), 0L) { onSpeechEnded() }
    }

    /**
     * The child touched Kili. She helps with the letter that was read wrongly (the yellow one), or with the next one:
     * first its sound, then an example word. When everything has been read she just cheers.
     */
    fun onKiliTapped() {
        if (released) return
        val wrong = statuses.indexOfFirst { it == WordStatus.WRONG }
        val target = when {
            wrong >= 0 -> wrong
            !finished && position in letters.indices -> position
            else -> -1
        }
        val unit = if (target >= 0) units[target] else null
        if (unit == null) {
            kili.cheer(praise)
            return
        }
        if (!finished) score.help()
        kili.help("letter:${unit.id}", KiliCoach.planForLetter(unit.text, unit.keywordTamil))
    }

    // ---- references ---------------------------------------------------------------------------

    /** Builds the TTS reference sounds of every letter of the drill and of its siblings (in the background). */
    private fun ensureReferences() {
        val all = (units + peers.flatten()).distinctBy { it.id }
        if (all.isNotEmpty()) ReferenceSoundBank.ensure(context, audio, all)
    }

    fun release() {
        released = true
        micWanted = false
        stopAll()
        kili.release()
        handler.removeCallbacksAndMessages(null)
        listener.destroy()
    }

    private fun List<WordStatus>.withStatus(index: Int, status: WordStatus): List<WordStatus> =
        toMutableList().also { it[index] = status }

    companion object {
        private const val TAG = "LetterDrill"

        /** Pause before listening for the next letter (the green flash is seen), and before trying a letter again. */
        private const val NEXT_DELAY_MS = 600L
        private const val RETRY_DELAY_MS = 500L
        private const val RESUME_DELAY_MS = 350L

        /** This many recordings in a row that were too quiet / too short, and the recognizer is used for the letter. */
        private const val MAX_SHORT_STREAK = 3

        /** From this many misses of the same letter on, the message points to Kili and "I said it!". */
        private const val HELP_AFTER_MISSES = 3

    }
}
