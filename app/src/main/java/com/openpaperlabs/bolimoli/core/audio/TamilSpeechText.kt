package com.openpaperlabs.bolimoli.core.audio

import com.openpaperlabs.bolimoli.core.text.TamilTextSegmenter
import java.text.Normalizer

/**
 * What Android text-to-speech is actually given for a letter.
 *
 * A lone mei letter ("ல்", "ன்", "ட்" ...) is a consonant with no vowel, and the Tamil TTS voice says nothing at all
 * for it. So it is spoken with a vowel in front of it, the way a mei is heard inside a word: "ல்" -> "இல்",
 * "ன்" -> "இன்". Everything else is spoken exactly as written.
 *
 * Because the consonant stays Tamil (இல் / இள் / இழ் ...), letters that only a Tamil ear tells apart (ல் ள் ழ்,
 * ன் ண் ந், ர் ற்) stay different. Used for playing a letter, for Kili's help and for the TTS reference sounds the
 * child's recording is compared with.
 */
object TamilSpeechText {

    /** The vowel put in front of a lone mei letter. */
    const val CARRIER_VOWEL = "\u0B87" // இ

    private const val PULLI = "\u0BCD"

    /** "இல்" for "ல்"; null when [text] is not a single mei letter. */
    fun carrierSyllableFor(text: String): String? {
        val letter = Normalizer.normalize(text.trim(), Normalizer.Form.NFC)
        if (letter.length != 2 || !letter.endsWith(PULLI)) return null
        if (letter.substring(0, 1) !in TamilTextSegmenter.ALL_CONSONANT_STEMS) return null
        return CARRIER_VOWEL + letter
    }

    /** [text] as it is handed to the TTS engine. */
    fun forSpeech(text: String): String = carrierSyllableFor(text) ?: text
}
