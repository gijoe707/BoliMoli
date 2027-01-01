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
import com.openpaperlabs.bolimoli.core.mascot.KiliCoach
import com.openpaperlabs.bolimoli.core.speech.StreamingSpeechListener
import com.openpaperlabs.bolimoli.core.speech.WordMatching
import com.openpaperlabs.bolimoli.core.speech.speechLog
import com.openpaperlabs.bolimoli.feature.mascot.KiliHelperState

/** What the speaker button is doing. */
enum class ReadingState { IDLE, READING, PAUSED }

enum class MicState {
    /** Not listening. */
    OFF,

    /** Listening, the child just reads. */
    LISTENING,

    /** The microphone is closed for a moment because the helper is speaking. It re-opens by itself. */
    HELPING
}

/**
 * Runs one reading session (the built-in story or a pasted text) over all [sentences] as one stream of words:
 *
 *  - the microphone is opened once and stays open while the child reads (see [StreamingSpeechListener]);
 *  - every word the child gets right turns green, with no spoken feedback;
 *  - when a word is said wrongly it turns yellow, the microphone closes, the helper says that word (the only time
 *    the app speaks on its own), and the microphone opens again by itself for another try.
 *
 * All state the screen shows is Compose state; call everything on the main thread.
 */
class ReadAlongController(
    context: Context,
    private val audio: AppAudioEngine,
    private val sentences: List<ReadAloudSentence>,
    initialPosition: Int = 0,
    private val onPositionChanged: ((Int) -> Unit)? = null,
    /** Reading drill (made-up letter combinations): words are judged without their pulli and the recognizer is biased. */
    private val drillMode: Boolean = false,
    localeTag: String,
    initialStats: ReadingStats = ReadingStats(),
    private val onStatsChanged: ((ReadingStats) -> Unit)? = null,
    /** Songs: see [ReadAlongTracker]. */
    grading: List<WordGrading> = emptyList(),
    writtenForms: Map<String, List<String>> = emptyMap()
) : StreamingSpeechListener.Callbacks {

    private var mistakes = initialStats.mistakes
    private var helps = initialStats.helps
    private var selfChecks = initialStats.selfChecks
    private var activeMillis = initialStats.activeMillis

    /** When the reading clock was started, or null while it is stopped. */
    private var clockStartedAt: Long? = null

    /** Mistakes, helps and reading time so far. */
    fun stats(): ReadingStats = ReadingStats(
        mistakes,
        helps,
        activeMillis + (clockStartedAt?.let { SystemClock.elapsedRealtime() - it } ?: 0L),
        selfChecks
    )

    private fun publishStats() {
        onStatsChanged?.invoke(stats())
    }

    /** The clock runs from the child's first action until the last word. */
    private fun startClock() {
        if (released || finished || clockStartedAt != null) return
        clockStartedAt = SystemClock.elapsedRealtime()
    }

    fun pauseClock() {
        val startedAt = clockStartedAt ?: return
        activeMillis += SystemClock.elapsedRealtime() - startedAt
        clockStartedAt = null
        publishStats()
    }

    fun noteHelp() {
        if (released || finished) return
        startClock()
        helps++
        publishStats()
    }

    /** Every word of every sentence, in reading order. */
    val words: List<String> = sentences.flatMap { it.words }

    private val starts: IntArray = IntArray(sentences.size).also { out ->
        var next = 0
        sentences.forEachIndexed { i, s -> out[i] = next; next += s.words.size }
    }

    private val tracker = ReadAlongTracker(
        words, initialPosition, ignorePulli = drillMode, grading = grading, writtenForms = writtenForms
    )
    private val handler = Handler(Looper.getMainLooper())
    private val listener = StreamingSpeechListener(context, this, localeTag)

    var statuses: List<WordStatus> by mutableStateOf(tracker.statuses)
        private set

    /** Index of the next word to read. */
    var position: Int by mutableIntStateOf(tracker.position)
        private set

    var currentSentence: Int by mutableIntStateOf(sentenceOf(minOf(tracker.position, words.lastIndex)))
        private set

    var micState: MicState by mutableStateOf(MicState.OFF)
        private set

    // Texts of the status line, in the interface language
    private val idleMessage = context.getString(R.string.ui_read_idle)
    private val listeningMessage = context.getString(R.string.ui_read_listening)
    private val listenMessage = context.getString(R.string.ui_listen)
    private val praise = context.getString(R.string.ui_well_done)

    var message: String by mutableStateOf(idleMessage)
        private set

    var finished: Boolean by mutableStateOf(tracker.isFinished)
        private set

    /** Breakdown pop-up state for a word tapped by the user. */
    var activeBreakdownWord: BreakdownWordState? by mutableStateOf(null)
        private set

    /** Word being read out by the helper during [readSentenceAloud], or -1. */
    var demoWord: Int by mutableIntStateOf(-1)
        private set

    var readingState: ReadingState by mutableStateOf(ReadingState.IDLE)
        private set

    /** Last word of the range being read by the speaker button. */
    private var readingLast = -1

    /** Counts the readings, so that a callback from a paused or stopped one is ignored. */
    private var readingRun = 0

    val sentenceCount: Int get() = sentences.size

    /** Kili the parrot: quiet until she is touched (see [onKiliTapped]); the screen shows her. */
    val kili = KiliHelperState(audio)

    fun startIndexOf(sentence: Int): Int = starts[sentence]

    private var micWanted = false
    private var released = false
    private var pendingSpeech = 0
    private var lastHeard: List<String> = emptyList()
    private val missCounts = HashMap<Int, Int>()

    /** The transcript stood still for a while: whatever the last word is, the child has finished saying it. */
    private val settleTask = Runnable {
        if (!released && micState == MicState.LISTENING && lastHeard.isNotEmpty()) {
            applyHeard(lastHeard, complete = true)
        }
    }

    init {
        // While Kili speaks the microphone is closed (it would hear her); it re-opens by itself afterwards.
        kili.onSpeakingStart = {
            if (micWanted) {
                handler.removeCallbacks(settleTask)
                listener.pause()
                micState = MicState.HELPING
                message = listenMessage
            }
            pendingSpeech++
        }
        kili.onSpeakingEnd = { onSpeechEnded() }
        updateBias()
    }

    /** Drill only: tell the recognizer which made-up words are coming, so it does not turn them into real words. */
    private fun updateBias() {
        if (!drillMode) return
        val from = tracker.position.coerceAtMost(words.size)
        listener.biasingStrings = words.subList(from, minOf(words.size, from + BIAS_WORDS)).distinct()
    }

    // ---- microphone ---------------------------------------------------------------------------

    fun startMic() {
        if (released || finished) return
        pauseReading() // the microphone would hear the reading
        startClock()
        micWanted = true
        micState = MicState.LISTENING
        message = listeningMessage
        listener.start()
    }

    fun stopMic() {
        if (!micWanted && micState == MicState.OFF) return
        micWanted = false
        handler.removeCallbacks(settleTask)
        listener.stop()
        micState = MicState.OFF
        message = idleMessage
    }

    fun showMessage(text: String) {
        message = text
    }

    override fun onTranscriptStarted() {
        if (released) return
        handler.removeCallbacks(settleTask)
        lastHeard = emptyList()
        tracker.startTranscript()
    }

    override fun onHeard(candidates: List<String>, isFinal: Boolean) {
        if (released || micState != MicState.LISTENING) return
        handler.removeCallbacks(settleTask)
        lastHeard = candidates
        speechLog(TAG) { "heard final=$isFinal $candidates (next: '${words.getOrNull(tracker.position)}')" }
        applyHeard(candidates, complete = isFinal)
        if (!isFinal && micState == MicState.LISTENING && !tracker.isBlocked) {
            handler.postDelayed(settleTask, SETTLE_MS)
        }
    }

    override fun onUnavailable(message: String) {
        if (released) return
        micWanted = false
        micState = MicState.OFF
        this.message = message
    }

    // ---- words --------------------------------------------------------------------------------

    private fun applyHeard(candidates: List<String>, complete: Boolean) {
        handleEvents(tracker.accept(candidates, complete))
    }

    /** "I said it!": accept the current word without listening (also the way on when speech recognition is missing). */
    fun markCurrentWordRead() {
        if (released || finished) return
        selfChecks++
        noteHelp()
        if (activeBreakdownWord?.wordIndex == position) {
            activeBreakdownWord = null
        }
        handleEvents(tracker.markCurrentRead())
    }

    private fun handleEvents(events: List<ReadAlongEvent>) {
        if (events.isEmpty()) return
        publish()
        for (event in events) {
            when (event) {
                is ReadAlongEvent.WordWrong -> helpWith(event.index, event.heard)
                is ReadAlongEvent.Finished -> finishReading()
                is ReadAlongEvent.WordCorrect -> {}
            }
        }
    }

    private fun publish() {
        statuses = tracker.statuses
        position = tracker.position
        currentSentence = sentenceOf(minOf(tracker.position, words.lastIndex))
        finished = tracker.isFinished
        onPositionChanged?.invoke(tracker.position)
        publishStats()
        updateBias()
    }

    private fun sentenceOf(word: Int): Int {
        if (words.isEmpty()) return 0
        var s = starts.lastIndex
        while (s > 0 && starts[s] > word) s--
        return s
    }

    private fun finishReading() {
        pauseClock()
        micWanted = false
        handler.removeCallbacks(settleTask)
        listener.stop()
        micState = MicState.OFF
        message = ""
    }

    /** Start again from the first word. */
    fun reset() {
        if (released) return
        micWanted = false
        handler.removeCallbacks(settleTask)
        listener.stop()
        tracker.reset()
        missCounts.clear()
        mistakes = 0
        helps = 0
        selfChecks = 0
        activeMillis = 0L
        clockStartedAt = null
        stopReading()
        kili.reset()
        activeBreakdownWord = null
        micState = MicState.OFF
        message = idleMessage
        publish()
    }

    // ---- breakdown dialog & tapping ----------------------------------------------------------

    /** The child tapped a word: open breakdown dialog based on attempt count (letters -> syllables -> full word). */
    fun onWordTapped(index: Int) {
        if (released || index !in words.indices) return
        // The story goes on by itself when the child closes the word
        resumeAfterWord = readingState == ReadingState.READING
        pauseReading()
        noteHelp()
        val word = words[index]
        val misses = missCounts[index] ?: 0
        val mode = when {
            misses == 1 -> BreakdownMode.LETTERS
            misses == 2 -> BreakdownMode.SYLLABLES
            misses >= 3 -> BreakdownMode.FULL_WORD
            else -> BreakdownMode.LETTERS
        }
        activeBreakdownWord = BreakdownWordState(index, word, mode, misses)
    }

    fun closeBreakdownDialog() {
        activeBreakdownWord = null
        if (resumeAfterWord) {
            resumeAfterWord = false
            resumeReading()
        }
    }

    private var resumeAfterWord = false

    fun setBreakdownMode(mode: BreakdownMode) {
        val current = activeBreakdownWord ?: return
        activeBreakdownWord = current.copy(mode = mode)
    }

    /** Speak a letter sound, syllable sound, or full word sound when tapped by the user. */
    fun playSoundPart(text: String) {
        if (released || text.isBlank()) return
        pauseReading()
        val spoken = WordMatching.key(text).ifEmpty { text }
        if (micWanted) {
            handler.removeCallbacks(settleTask)
            listener.pause()
            micState = MicState.HELPING
            message = listenMessage
        }
        pendingSpeech++
        audio.speakSequenceThen(listOf(spoken), 0L) { onSpeechEnded() }
    }

    /** Speak syllables sequence when requested by user tap. */
    fun playSyllablesSequence(syllables: List<String>) {
        if (released || syllables.isEmpty()) return
        pauseReading()
        val parts = syllables.map { WordMatching.key(it).ifEmpty { it } }
        if (micWanted) {
            handler.removeCallbacks(settleTask)
            listener.pause()
            micState = MicState.HELPING
            message = listenMessage
        }
        pendingSpeech++
        audio.speakSequenceThen(parts, SYLLABLE_PAUSE_MS) { onSpeechEnded() }
    }

    /** The word at [index] was said wrongly: record miss count; keep mic listening continuously without prompting. */
    private fun helpWith(index: Int, heard: String) {
        speechLog(TAG) { "wrong: expected '${words[index]}', heard '$heard'" }
        val misses = (missCounts[index] ?: 0) + 1
        missCounts[index] = misses
        mistakes++
        publishStats()
        message = listeningMessage
        if (misses >= MOVE_ON_AFTER_MISSES) moveOnFrom(index)
    }

    /** Say the word for the child and go on, so that nobody is stuck on one word. */
    private fun moveOnFrom(index: Int) {
        if (index != tracker.position) return
        val events = tracker.giveUp(index)
        speakWithMicClosed(listOf(WordMatching.key(words[index]).ifEmpty { words[index] }), 0L, listenMessage)
        publish()
        handleEvents(events)
    }

    /**
     * The child touched Kili. She helps with the word that was read wrongly (the yellow one): the first touch spells
     * it letter by letter, the second says it syllable by syllable, the third (and later ones) says the whole word.
     * With no yellow word she helps with the next word to read. When everything has been read she just cheers.
     */
    fun onKiliTapped() {
        if (released) return
        pauseReading()
        val wrong = statuses.indexOfFirst { it == WordStatus.WRONG }
        val target = when {
            wrong >= 0 -> wrong
            !finished && position in words.indices -> position
            else -> -1
        }
        if (target < 0) {
            kili.cheer(praise)
            return
        }
        noteHelp()
        val word = words[target]
        kili.help("$target:$word", KiliCoach.planForWord(word))
    }

    /** The child tapped a word: say it. */
    fun speakWord(index: Int) {
        if (released || index !in words.indices) return
        pauseReading()
        val spoken = WordMatching.key(words[index]).ifEmpty { words[index] }
        speakWithMicClosed(listOf(spoken), 0L, listenMessage)
    }

    /**
     * The speaker button: read sentences [from]..[to] to the child, word by word, highlighting each word. One chain
     * for the whole range: every new utterance cuts off the one being spoken.
     */
    fun readSentencesAloud(from: Int, to: Int) {
        if (released || from !in sentences.indices || to !in from..sentences.lastIndex) return
        stopReading()
        readWords(starts[from], starts[to] + sentences[to].words.size - 1)
    }

    /** Stop the reading and remember the word it was on. */
    fun pauseReading() {
        if (readingState != ReadingState.READING) return
        readingRun++
        readingState = ReadingState.PAUSED
        audio.stop()
        onSpeechEnded()
    }

    /** Carry on from the word that was being read when it was paused. */
    fun resumeReading() {
        if (released || readingState != ReadingState.PAUSED) return
        readWords(demoWord, readingLast)
    }

    /** Stop the reading and forget where it was. */
    fun stopReading() {
        pauseReading()
        readingState = ReadingState.IDLE
        demoWord = -1
    }

    private fun readWords(first: Int, last: Int) {
        if (micWanted) {
            handler.removeCallbacks(settleTask)
            listener.pause()
            micState = MicState.HELPING
            message = listenMessage
        }
        pendingSpeech++
        readingState = ReadingState.READING
        readingLast = last
        val run = ++readingRun

        fun end() {
            readingState = ReadingState.IDLE
            demoWord = -1
            onSpeechEnded()
        }

        fun next(i: Int) {
            if (released || run != readingRun) return
            if (i > last) {
                end()
                return
            }
            val spoken = WordMatching.key(words[i])
            if (spoken.isEmpty()) {
                next(i + 1)
                return
            }
            demoWord = i
            audio.speakSequenceThen(listOf(spoken), 0L) { completed ->
                if (run == readingRun) {
                    if (completed) next(i + 1) else end()
                }
            }
        }
        next(first)
    }

    private fun speakWithMicClosed(parts: List<String>, pauseMs: Long, status: String) {
        if (released) return
        if (micWanted) {
            handler.removeCallbacks(settleTask)
            listener.pause()
            micState = MicState.HELPING
            message = status
        }
        pendingSpeech++
        audio.speakSequenceThen(parts, pauseMs) { onSpeechEnded() }
    }

    private fun onSpeechEnded() {
        if (pendingSpeech > 0) pendingSpeech--
        if (pendingSpeech == 0) resumeMicIfWanted()
    }

    private fun resumeMicIfWanted() {
        if (released || finished || !micWanted) return
        micState = MicState.LISTENING
        message = listeningMessage
        listener.resume()
    }

    fun release() {
        pauseClock()
        released = true
        micWanted = false
        kili.release()
        handler.removeCallbacksAndMessages(null)
        listener.destroy()
    }

    companion object {
        private const val TAG = "ReadAlong"

        /** No change in the transcript for this long = the child has finished the last word. */
        const val SETTLE_MS = 1300L

        /** Drill: how many upcoming words are given to the recognizer as hints. */
        private const val BIAS_WORDS = 8

        /** From this many misses of the same word on, the helper says it syllable by syllable first. */
        const val SYLLABLES_AFTER_MISSES = 2

        /** After this many misses the word is said and reading goes on. */
        const val MOVE_ON_AFTER_MISSES = 2
        const val SYLLABLE_PAUSE_MS = 450L

    }
}
