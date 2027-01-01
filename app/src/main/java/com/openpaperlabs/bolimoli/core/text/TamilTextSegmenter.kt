package com.openpaperlabs.bolimoli.core.text

import java.text.BreakIterator
import java.text.Normalizer
import java.util.Locale

/**
 * Utility for grapheme-aware Tamil text segmentation, character classification,
 * and component extraction.
 */
object TamilTextSegmenter {

    // Vowels (Uyir)
    val UYIR_SET = setOf(
        "அ", "ஆ", "இ", "ஈ", "உ", "ஊ", "எ", "ஏ", "ஐ", "ஒ", "ஓ", "ஔ"
    )

    // Special Aytham letter
    const val AYTHAM = "ஃ"

    // Consonant stems (without Pulli)
    val NATIVE_CONSONANT_STEMS = setOf(
        "க", "ங", "ச", "ஞ", "ட", "ண", "த", "ந", "ப", "ம", "ய", "ர", "ல", "வ", "ழ", "ள", "ற", "ன"
    )

    val GRANTHA_CONSONANT_STEMS = setOf(
        "ஜ", "ஷ", "ஸ", "ஹ", "க்ஷ"
    )

    val ALL_CONSONANT_STEMS = NATIVE_CONSONANT_STEMS + GRANTHA_CONSONANT_STEMS

    // Pulli (Virama) symbol
    const val PULLI = "்"

    private const val KSHA_FIRST = "க்"
    private const val KSHA_SECOND = "ஷ"

    // Map of combining vowel signs to their full Uyir equivalent
    val VOWEL_SIGN_MAP = mapOf(
        "ா" to "ஆ",
        "ி" to "இ",
        "ீ" to "ஈ",
        "ு" to "உ",
        "ூ" to "ஊ",
        "ெ" to "எ",
        "ே" to "ஏ",
        "ை" to "ஐ",
        "ொ" to "ஒ",
        "ோ" to "ஓ",
        "ௌ" to "ஔ"
    )

    private val TAMIL = '\u0B80'..'\u0BFF'

    fun hasTamil(text: String): Boolean = text.any { it in TAMIL }

    /**
     * Splits text into the letters a child sees. Tamil letters are also classified; text of another script is
     * split by [LetterSplitter].
     */
    fun segmentGraphemes(text: String): List<TamilGrapheme> {
        if (text.isBlank()) return emptyList()
        if (!hasTamil(text)) return LetterSplitter.split(text).map(::classifyGrapheme)

        val normalized = Normalizer.normalize(text, Normalizer.Form.NFC)
        val iterator = BreakIterator.getCharacterInstance(Locale.forLanguageTag("ta-IN"))
        iterator.setText(normalized)

        val graphemes = mutableListOf<TamilGrapheme>()
        var start = iterator.first()
        var end = iterator.next()

        while (end != BreakIterator.DONE) {
            val clusterText = normalized.substring(start, end)
            if (clusterText.isNotBlank()) {
                // The phone splits the Grantha ligature க்ஷ after the pulli; it is one letter
                if (clusterText.startsWith(KSHA_SECOND) && graphemes.lastOrNull()?.text == KSHA_FIRST) {
                    graphemes[graphemes.lastIndex] = classifyGrapheme(KSHA_FIRST + clusterText)
                } else {
                    graphemes.add(classifyGrapheme(clusterText))
                }
            }
            start = end
            end = iterator.next()
        }

        return graphemes
    }

    /**
     * Classifies a single Tamil grapheme cluster string into a [TamilGrapheme].
     */
    fun classifyGrapheme(cluster: String): TamilGrapheme {
        if (cluster == AYTHAM) {
            return TamilGrapheme(
                text = cluster,
                type = TamilLetterType.AYTHAM,
                transliteration = TamilTransliteration.transliterateGrapheme(cluster)
            )
        }

        if (UYIR_SET.contains(cluster)) {
            return TamilGrapheme(
                text = cluster,
                type = TamilLetterType.UYIR,
                vowelSign = cluster,
                transliteration = TamilTransliteration.transliterateGrapheme(cluster)
            )
        }

        // Check if ends with Pulli (Pure Consonant / Mei)
        if (cluster.endsWith(PULLI)) {
            val stem = cluster.removeSuffix(PULLI)
            val isGrantha = GRANTHA_CONSONANT_STEMS.contains(stem)
            return TamilGrapheme(
                text = cluster,
                type = if (isGrantha) TamilLetterType.GRANTHA else TamilLetterType.MEI,
                baseConsonant = cluster,
                vowelSign = null,
                transliteration = TamilTransliteration.transliterateGrapheme(cluster)
            )
        }

        // Check if Uyirmei or Grantha combined form. The longest stem counts: க்ஷ is not க with something after it.
        val stem = ALL_CONSONANT_STEMS.filter { cluster.startsWith(it) }.maxByOrNull { it.length }
        if (stem != null) {
            val isGrantha = stem in GRANTHA_CONSONANT_STEMS
            val baseMei = stem + PULLI

            // Extract vowel sign if present, else implicit 'அ'
            val signPart = cluster.substring(stem.length)
            val vowelFull = VOWEL_SIGN_MAP[signPart] ?: "அ"

            return TamilGrapheme(
                text = cluster,
                type = if (isGrantha) TamilLetterType.GRANTHA else TamilLetterType.UYIRMEI,
                baseConsonant = baseMei,
                vowelSign = vowelFull,
                transliteration = TamilTransliteration.transliterateGrapheme(cluster)
            )
        }

        return TamilGrapheme(
            text = cluster,
            type = TamilLetterType.OTHER,
            transliteration = cluster
        )
    }
}
