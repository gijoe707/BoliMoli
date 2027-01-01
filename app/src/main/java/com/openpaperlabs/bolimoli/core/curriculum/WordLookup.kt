package com.openpaperlabs.bolimoli.core.curriculum

import com.openpaperlabs.bolimoli.core.language.LoadedPack
import java.text.Normalizer

/** A word the pack knows: [MeaningLookup.of] takes both. */
data class KnownWord(val concept: String?, val english: String)

/**
 * Finds the words of a text among the words a pack knows. Only the word as listed is found; a word with an ending
 * added to it is not, rather than guessed at.
 */
class WordLookup(entries: List<Pair<String, KnownWord>>) {
    private val words = HashMap<String, KnownWord>().also { map ->
        entries.forEach { (text, word) -> map.putIfAbsent(key(text), word) }
    }

    fun find(word: String): KnownWord? = words[key(word)]

    /** Without the punctuation around it, and with Latin letters in one case. */
    private fun key(word: String): String =
        Normalizer.normalize(word, Normalizer.Form.NFC).trim { !it.isLetterOrDigit() && !isMark(it) }.lowercase()

    private fun isMark(char: Char): Boolean {
        val type = Character.getType(char).toByte()
        return type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK ||
            type == Character.ENCLOSING_MARK
    }

    companion object {
        val EMPTY = WordLookup(emptyList())

        fun of(pack: LoadedPack) = WordLookup(
            pack.words.map { it.text to KnownWord(it.concept, it.englishMeaning) } +
                pack.lessonWords.map { it.text to KnownWord(it.concept, it.englishMeaning) } +
                pack.quizWords.map { it.text to KnownWord(it.concept, it.englishMeaning) }
        )
    }
}
