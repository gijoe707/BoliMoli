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
        // A practice item opening with a doubled Tamil consonant ("ட்ட") is said without the dotted first letter:
        // no Tamil word starts like that, and the voice puts a vowel of its own in front of it.
        val opensDoubled = text.length > 2 && text[1].toString() == TAMIL_PULLI && text[0] == text[2]
        if (opensDoubled) return forSpeech(text.substring(2), loneConsonantCarrier, virama)
        if (loneConsonantCarrier == null) return text
        val normalized = Normalizer.normalize(text.trim(), Normalizer.Form.NFC)
        val isLoneConsonant = normalized.length == 2 && normalized.endsWith(virama ?: TAMIL_PULLI)
        return if (isLoneConsonant) loneConsonantCarrier + normalized else text
    }
}
