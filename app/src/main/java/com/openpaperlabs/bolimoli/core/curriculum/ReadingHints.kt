package com.openpaperlabs.bolimoli.core.curriculum

/** The sounds of a word in Latin letters, which fade letter by letter as the child learns them. */
class ReadingHints(units: List<PhonicsUnit>, learnedUnitIds: Set<String>) {
    private val sounds = units.filter { it.transliteration.isNotBlank() }.associateBy { it.text }
    private val learned = units.filter { it.id in learnedUnitIds }.map { it.text }.toSet()

    /**
     * Null when there is nothing to show: every letter is learned, or one of them has no known sound,
     * and a hint with a hole in it would teach the wrong word.
     */
    fun of(word: String): String? {
        val letters = LessonBuilder.graphemes(word).filter { part -> part.any(Char::isLetter) }
        if (letters.isEmpty() || letters.all { it in learned }) return null
        val hints = letters.map { if (it in learned) "·" else sounds[it]?.transliteration }
        return if (null in hints) null else hints.joinToString(" ")
    }

    companion object {
        val NONE = ReadingHints(emptyList(), emptySet())
    }
}
