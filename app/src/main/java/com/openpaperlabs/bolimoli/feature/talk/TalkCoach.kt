package com.openpaperlabs.bolimoli.feature.talk

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.audio.AppAudioEngine
import com.openpaperlabs.bolimoli.core.language.PackPhrase
import com.openpaperlabs.bolimoli.core.language.PackTalk
import com.openpaperlabs.bolimoli.core.language.SpeechMetadata
import com.openpaperlabs.bolimoli.core.speech.PhraseMatching
import com.openpaperlabs.bolimoli.core.speech.SpeechRecognizerEngine
import com.openpaperlabs.bolimoli.core.speech.SpeechState
import com.openpaperlabs.bolimoli.feature.mascot.KiliHelperState
import com.openpaperlabs.bolimoli.feature.mascot.KiliMood

/** Says the phrases and listens to the child, one phrase at a time. Call everything on the main thread. */
class TalkCoach(
    private val context: Context,
    private val talk: PackTalk,
    private val speech: SpeechMetadata,
    private val onSaid: (phraseId: String) -> Unit
) {
    private val audio = AppAudioEngine(context, speech.ttsLocale, speech.loneConsonantCarrier, speech.virama)
    private val handler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizerEngine? = null

    /** Goes up with every action, so late answers for the action before are ignored. */
    private var session = 0

    /** The phrase the child touched last. */
    var active: PackPhrase? by mutableStateOf(null)
        private set
    var isListening: Boolean by mutableStateOf(false)
        private set
    var status: String by mutableStateOf("")
        private set

    /** The microphone was used for [active]: "I said it!" is offered from then on. */
    var hasTried: Boolean by mutableStateOf(false)
        private set
    var mood: KiliMood by mutableStateOf(KiliMood.IDLE)
        private set

    fun say(phrase: PackPhrase) {
        val mine = begin(phrase)
        mood = KiliMood.TALKING
        audio.speakTextThen(phrase.say ?: phrase.spoken) { if (mine == session) mood = KiliMood.IDLE }
    }

    fun listen(phrase: PackPhrase) {
        val mine = begin(phrase)
        hasTried = true
        recognizer = SpeechRecognizerEngine(context, localeTag = speech.sttLocale) { state ->
            if (mine == session) onState(phrase, state)
        }.also { it.startListening() }
    }

    fun micRefused(phrase: PackPhrase) {
        begin(phrase)
        hasTried = true
        status = context.getString(R.string.ui_mic_needed)
    }

    fun markSaid(phrase: PackPhrase) {
        begin(phrase)
        accepted(phrase, context.getString(R.string.ui_marked_correct))
    }

    /** Silence, and the microphone closed. */
    fun stop() {
        session++
        handler.removeCallbacksAndMessages(null)
        recognizer?.destroy()
        recognizer = null
        audio.stop()
        isListening = false
        mood = KiliMood.IDLE
        status = ""
    }

    fun release() {
        stop()
        audio.release()
    }

    private fun begin(phrase: PackPhrase): Int {
        stop()
        if (active?.id != phrase.id) hasTried = false
        active = phrase
        return session
    }

    private fun onState(phrase: PackPhrase, state: SpeechState) {
        isListening = state is SpeechState.Listening
        when (state) {
            is SpeechState.Listening -> status = context.getString(R.string.ui_listening)
            is SpeechState.Processing -> status = context.getString(R.string.ui_checking)
            is SpeechState.Recognized -> {
                val others = talk.groups.flatMap { it.phrases }.filter { it.id != phrase.id }.flatMap(::forms)
                if (PhraseMatching.isMatch(state.candidates, forms(phrase), others)) {
                    accepted(phrase, context.getString(R.string.ui_well_done))
                } else {
                    status = context.getString(R.string.ui_heard_retry, state.topMatch)
                }
            }
            is SpeechState.Error -> status = state.message
            else -> status = ""
        }
    }

    private fun accepted(phrase: PackPhrase, message: String) {
        status = message
        mood = KiliMood.CHEER
        handler.postDelayed({ mood = KiliMood.IDLE }, KiliHelperState.CHEER_MS)
        onSaid(phrase.id)
    }

    private fun forms(phrase: PackPhrase) = listOfNotNull(phrase.spoken, phrase.written)
}
