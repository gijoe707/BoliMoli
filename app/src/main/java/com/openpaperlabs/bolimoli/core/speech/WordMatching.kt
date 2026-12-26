package com.openpaperlabs.bolimoli.core.speech

import com.openpaperlabs.bolimoli.core.text.LetterSplitter
import com.openpaperlabs.bolimoli.core.text.TamilTextSegmenter
import java.text.Normalizer

/**
 * Word-level comparison of what the recognizer heard with the word the child was supposed to read.
 *
 * Pure Kotlin (no Android classes) so it can be unit-tested on the JVM. The leniency mirrors
 * [SpeechRecognizerEngine.isMatch]: grapheme-level edit distance, 70 % similarity.
 */
object WordMatching {

    const val DEFAULT_TOLERANCE = 0.70f

    private val NOT_LETTER = Regex("[^\\p{L}\\p{M}]+")
    private val WHITESPACE = Regex("\\s+")

    /**
     * The letters (and combining marks) of [word] only: NFC, lower case, no punctuation, digits or spaces.
     * Empty for something that cannot be read aloud as a word ("-", "10", "...").
     */
    fun key(word: String): String =
        NOT_LETTER.replace(Normalizer.normalize(word, Normalizer.Form.NFC), "").lowercase()

    /** Zero-width characters only shape the letters. They must not cut a word in two. */
    private val INVISIBLE = Regex("[\\u200B-\\u200D\\u2060\\uFEFF]")

    /** Urdu vowel marks and the like: a child's book writes them, a speech recognizer leaves them out. */
    private val ARABIC_MARKS = Regex("[\\u0610-\\u061A\\u064B-\\u0652\\u0656-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

    /** [s] without the differences a recognizer cannot know about. Only touches Perso-Arabic text. */
    fun fold(s: String): String =
        ARABIC_MARKS.replace(s, "").replace('\u064A', '\u06CC').replace('\u0643', '\u06A9').replace('\u0647', '\u06C1')

    /**
     * [s] without the pulli (்). Used by the reading drill: a speech recognizer cannot hear the difference between
     * "டட்" and "டட" (and writes either), so a drill word is judged on its consonants and vowels only.
     * The same sign of the other scripts of India is left out too.
     */
    fun withoutPulli(s: String): String = s.filterNot { it in LetterSplitter.VIRAMAS }

    /** Splits recognizer output into words; punctuation separates words. */
    fun tokenize(text: String): List<String> {
        val joined = INVISIBLE.replace(Normalizer.normalize(text, Normalizer.Form.NFC), "")
        val spaced = NOT_LETTER.replace(joined, " ").lowercase().trim()
        if (spaced.isEmpty()) return emptyList()
        return spaced.split(WHITESPACE).filter { it.isNotEmpty() }
    }

    /** 1.0 = same graphemes, 0.0 = nothing in common (edit distance over Tamil letters, not UTF-16 chars). */
    fun similarity(a: String, b: String): Float {
        val ga = graphemes(a)
        val gb = graphemes(b)
        if (ga.isEmpty() || gb.isEmpty()) return 0f
        if (ga == gb) return 1f
        val distance = editDistance(ga, gb)
        return 1f - distance.toFloat() / maxOf(ga.size, gb.size).toFloat()
    }

    /** Close enough to count as the same word (used once the recognizer has finished the word). */
    fun isMatch(spoken: String, target: String, tolerance: Float = DEFAULT_TOLERANCE): Boolean {
        val s = key(spoken)
        val t = key(target)
        if (s.isEmpty() || t.isEmpty()) return false
        return similarity(s, t) >= tolerance
    }

    /**
     * [isMatch] for a transcript of one spoken word. ன and ண sound the same in everyday Tamil, so a model that
     * hears the sound cannot know which letter was meant.
     */
    fun isSameSpoken(heard: String, target: String): Boolean =
        isMatch(heard.replace('ண', 'ன'), target.replace('ண', 'ன'))

    /** A transcript, and the other ways of writing the same sounds (see [isSameSpoken]). */
    fun spokenForms(heard: String): List<String> =
        listOf(heard, heard.replace('ண', 'ன'), heard.replace('ன', 'ண')).filter { it.isNotBlank() }.distinct()

    /** Identical letters (used while the recognizer may still be in the middle of the word). */
    fun isExact(spoken: String, target: String): Boolean {
        val s = key(spoken)
        return s.isNotEmpty() && fold(s) == fold(key(target))
    }

    private fun graphemes(s: String): List<String> = TamilTextSegmenter.segmentGraphemes(fold(s)).map { it.text }

    private fun editDistance(a: List<String>, b: List<String>): Int {
        val dp = Array(a.size + 1) { IntArray(b.size + 1) }
        for (i in 0..a.size) dp[i][0] = i
        for (j in 0..b.size) dp[0][j] = j
        for (i in 1..a.size) {
            for (j in 1..b.size) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = minOf(dp[i - 1][j] + 1, dp[i][j - 1] + 1, dp[i - 1][j - 1] + cost)
            }
        }
        return dp[a.size][b.size]
    }
}
