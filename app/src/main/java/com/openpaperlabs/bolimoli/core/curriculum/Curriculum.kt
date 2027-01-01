package com.openpaperlabs.bolimoli.core.curriculum

/** The letters of one learning language and their lessons. All of it comes from the language's pack. */
interface Curriculum {
    /** The vowels page: every vowel, then the special letters. */
    val vowelsPage: List<PhonicsUnit>

    /** Every consonant with its vowel-sign forms. A family without such forms holds only the consonant. */
    val families: List<ConsonantFamily>

    /** Every letter in teaching order. */
    val units: List<PhonicsUnit>

    /** Sibling letters: the wrong answers of the listening step and the comparison set of the sound check. */
    fun poolFor(unit: PhonicsUnit): List<PhonicsUnit>

    /** The steps of a letter's lesson. Without a voice on the phone there is nothing to listen to, so that step goes. */
    fun exercisesFor(unitId: String, hasVoice: Boolean = true): List<LessonExercise>

    fun unit(unitId: String): PhonicsUnit? = units.firstOrNull { it.id == unitId }

    /** A letter's sound in Latin letters, or "" where the pack does not say. */
    fun transliterationOf(letter: String): String

    /** The sound of a word given as its letters, or "" when any of them is unknown. */
    fun transliterationOf(letters: List<String>): String =
        letters.map { transliterationOf(it) }.takeIf { all -> all.none { it.isBlank() } }?.joinToString("").orEmpty()

    /** The lesson that teaches a letter as it stands in a text, or null. */
    fun unitIdForLetter(letter: String): String?

    /** The consonant stop is made of these pages. */
    val consonantUnitIds: List<String> get() = families.flatMap { it.units }.map { it.id }

    /** @param index 1-based, as in [ConsonantFamily.index] */
    fun family(index: Int): ConsonantFamily? = families.getOrNull(index - 1)
}
