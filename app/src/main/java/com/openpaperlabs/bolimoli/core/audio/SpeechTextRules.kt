package com.openpaperlabs.bolimoli.core.audio

import java.text.Normalizer

object SpeechTextRules {
    private const val TAMIL_PULLI = "\u0BCD"

    /**
     * What text-to-speech is given for [text]. Only a consonant letter on its own ("ல்") gets the carrier vowel in
     * front ("இல்"), because the voice is silent without it. Syllables and words that merely end in such a letter
     * ("கல்", "மரம்") are spoken exactly as written.
     */
    fun forSpeech(
        text: String,
        loneConsonantCarrier: String? = null,
        virama: String? = null
    ): String {
        if (loneConsonantCarrier == null) return text
        val normalized = Normalizer.normalize(text.trim(), Normalizer.Form.NFC)
        val isLoneConsonant = normalized.length == 2 && normalized.endsWith(virama ?: TAMIL_PULLI)
        return if (isLoneConsonant) loneConsonantCarrier + normalized else text
    }
}
