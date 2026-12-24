package com.openpaperlabs.bolimoli.feature.readaloud

import com.openpaperlabs.bolimoli.core.speech.WordMatching
import com.openpaperlabs.bolimoli.core.text.TamilTextSegmenter

/** How strictly a word of a song is judged while the child reads it. */
enum class WordGrading {
    GRADED,

    /** A lone letter ("அ, ஆ, இ"): never wrong, and passed over when the word after it was heard. */
    LENIENT,

    /** Only for the tune ("ஆ ஆ ஆ ஆ", "ஹா ஹா ஹா"): shown and sung, never judged. */
    SUNG
}

/** Finds out from the words alone how each one is judged. Works for every script. Pure Kotlin. */
object LyricGrading {
    /** The same letter or syllable this often in a row is a tune. Twice may be real words ("வா வா"). */
    private const val TUNE_REPEATS = 3

    /** One entry for every word of every line, in reading order. */
    fun of(lines: List<List<String>>): List<WordGrading> {
        val out = ArrayList<WordGrading>()
        lines.forEach { out += ofLine(it) }
        // With no word after them to show that they were read, letters at the very end cannot be judged
        var i = out.lastIndex
        val words = lines.flatten()
        while (i >= 0 && (out[i] != WordGrading.GRADED || WordMatching.key(words[i]).isEmpty())) {
            if (out[i] == WordGrading.LENIENT) out[i] = WordGrading.SUNG
            i--
        }
        return out
    }

    private fun ofLine(words: List<String>): List<WordGrading> {
        val keys = words.map { WordMatching.key(it) }
        val out = keys.mapTo(ArrayList()) { if (isLetter(it)) WordGrading.LENIENT else WordGrading.GRADED }
        // Dashes between the repeats do not end the tune
        val readable = keys.indices.filter { keys[it].isNotEmpty() }
        var start = 0
        while (start < readable.size) {
            var end = start
            while (end + 1 < readable.size && keys[readable[end + 1]] == keys[readable[start]]) end++
            if (end - start + 1 >= TUNE_REPEATS && TamilTextSegmenter.segmentGraphemes(keys[readable[start]]).size == 1) {
                for (k in start..end) out[readable[k]] = WordGrading.SUNG
            }
            start = end + 1
        }
        return out
    }

    /** A letter without any sign. "நீ" has one, so it is a word. */
    private fun isLetter(key: String) = key.isNotEmpty() && key.codePointCount(0, key.length) == 1
}
