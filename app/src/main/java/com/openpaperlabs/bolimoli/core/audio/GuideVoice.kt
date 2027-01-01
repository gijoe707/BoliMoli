package com.openpaperlabs.bolimoli.core.audio

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

/**
 * Kili's own voice, for praise and encouragement: it speaks the interface language. What the child reads is spoken
 * by the screen's [learning] engine. A phone without a voice for the interface language stays silent here.
 */
class GuideVoice(private val context: Context, private val learning: AppAudioEngine, localeTag: String) {
    private val engine = AppAudioEngine(context, localeTag, loneConsonantCarrier = null, virama = null)

    init {
        learning.onSpeak = { engine.stop() }
    }

    fun say(@StringRes line: Int) = say(context.getString(line))

    fun say(line: String) {
        learning.stop()
        engine.speakText(line)
    }

    fun release() {
        learning.onSpeak = null
        engine.release()
    }
}

/** [context][LocalContext] here is the one in the interface language, see InterfaceLanguageProvider. */
@Composable
fun rememberGuideVoice(learning: AppAudioEngine): GuideVoice {
    val context = LocalContext.current
    val language = LocalConfiguration.current.locales[0].language
    val voice = remember(learning, language) {
        GuideVoice(context, learning, if (language == "en") "en-IN" else language)
    }
    DisposableEffect(voice) { onDispose { voice.release() } }
    return voice
}
