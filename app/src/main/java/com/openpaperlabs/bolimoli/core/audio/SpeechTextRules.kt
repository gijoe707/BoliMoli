package com.openpaperlabs.bolimoli.core.audio

import java.text.Normalizer

object SpeechTextRules {
    fun forSpeech(
        text: String,
        loneConsonantCarrier: String? = null,
        virama: String? = null
    ): String {
        val normalized = Normalizer.normalize(text.trim(), Normalizer.Form.NFC)
        if (loneConsonantCarrier != null && virama != null &&
            normalized.length > 1 && normalized.endsWith(virama)
        ) {
            return loneConsonantCarrier + normalized
        }
        if (loneConsonantCarrier != null && virama == null &&
            normalized.length == 2 && normalized.endsWith("\u0BCD")
        ) {
            return loneConsonantCarrier + normalized
        }
        return text
    }
}
