package com.openpaperlabs.bolimoli.core.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/** Whether this phone can speak a language. Asked at run time, because parents can install and remove voices. */
object PhoneVoice {
    private val answers = ConcurrentHashMap<String, Boolean>()

    /** The last answer for [localeTag], or null when the phone was not asked yet. */
    fun known(localeTag: String): Boolean? = answers[localeTag]

    /**
     * Gives [engine] the voice of [localeTag]. False when the phone has none: the engine must then stay silent,
     * because it would read the text with the voice of another language.
     */
    fun select(engine: TextToSpeech, localeTag: String): Boolean {
        val wanted = Locale.forLanguageTag(localeTag)
        val result = engine.setLanguage(wanted)
        val found = result >= TextToSpeech.LANG_AVAILABLE && speaks(engine, wanted)
        if (!found) Log.w("PhoneVoice", "No voice for $localeTag (answer $result)")
        answers[localeTag] = found
        return found
    }

    /** Some engines accept a language and then speak another one. */
    private fun speaks(engine: TextToSpeech, wanted: Locale): Boolean {
        val voice = runCatching { engine.voice?.locale }.getOrNull()
            // No current voice to compare with: ask whether any installed voice is of the language
            ?: return runCatching { engine.voices?.any { code(it.locale) == code(wanted) } }.getOrNull() != false
        return code(voice) == code(wanted)
    }

    private fun code(locale: Locale): String = runCatching { locale.isO3Language }.getOrDefault(locale.language)

    /** Asks the phone. [onAnswer] runs on the main thread. Call the returned function to give up waiting. */
    fun ask(context: Context, localeTag: String, onAnswer: (Boolean) -> Unit): () -> Unit {
        var engine: TextToSpeech? = null
        var waiting = true
        val main = android.os.Handler(android.os.Looper.getMainLooper())
        // A speech service that never answers must not keep its connection for ever
        val timeout = Runnable {
            if (waiting) {
                waiting = false
                engine?.shutdown()
                engine = null
                answers[localeTag] = false
                onAnswer(false)
            }
        }
        fun close() {
            waiting = false
            main.removeCallbacks(timeout)
            engine?.shutdown()
            engine = null
        }
        engine = TextToSpeech(context.applicationContext) { status ->
            // The engine reports from its own thread, and may do so before the constructor has returned
            main.post {
                val ready = engine
                if (waiting) {
                    val found = status == TextToSpeech.SUCCESS && ready != null && select(ready, localeTag)
                    if (!found) answers[localeTag] = false
                    close()
                    onAnswer(found)
                }
            }
        }
        main.postDelayed(timeout, INIT_TIMEOUT_MS)
        return ::close
    }

    private const val INIT_TIMEOUT_MS = 5_000L
}
