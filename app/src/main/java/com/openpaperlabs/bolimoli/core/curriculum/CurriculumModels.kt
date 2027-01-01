package com.openpaperlabs.bolimoli.core.curriculum

import com.openpaperlabs.bolimoli.core.text.TamilTextSegmenter

/** A vowel, a consonant, a consonant with its vowel, or a letter such as ஃ or अं that is none of them. */
enum class UnitKind { VOWEL, CONSONANT, SYLLABLE, SPECIAL }

/**
 * Single-letter word with explicit traditional Tamil meaning (ஓரெழுத்து ஒருமொழி)
 * e.g. ஆ = Cow, கை = Hand, தீ = Fire, கோ = King/Cow
 */
data class SingleLetterWord(
    val letter: String,
    val meaning: String,
    val meaningEnglish: String,
    val transliteration: String,
    val concept: String? = conceptKey(meaningEnglish)
)

/**
 * Vocabulary word starting with specific vowel or consonant
 * e.g. அ -> அம்மா (Mother), ஆ -> ஆடு (Goat), க -> கப்பல் (Ship)
 */
data class StartingSoundWord(
    val text: String,
    val wordEnglish: String,
    val startingLetter: String,
    val transliteration: String,
    val syllables: List<String> = emptyList(),
    /** Key of the programmatically drawn picture (see WordIllustration), e.g. "crow", "mother_baby" */
    val illustration: String = "",
    /** Shared English key, e.g. "ship". Finds the meaning in the interface language. */
    val concept: String? = null
)

data class PhonicsUnit(
    val id: String,
    val text: String,
    val kind: UnitKind,
    val transliteration: String,
    val phonicsSound: String, // e.g. "/a/" or "/aa/" or "/ka/"
    val keyword: String,
    val keywordEnglish: String,
    val audioKey: String,
    val singleLetterWord: SingleLetterWord? = null,
    val startingWords: List<StartingSoundWord> = emptyList(),
    val description: String = ""
) {
    /** How a task line names the sound: "/ka/", or the letter itself while its transliteration is not known. */
    val soundLabel: String get() = phonicsSound.ifBlank { text }
}

enum class ExerciseType {
    PRECURSOR_HEAR_SOUND,       // Listen to precursor isolated sound
    LISTENING_SKILL_TEST,       // Skill 1: Listening test (hear sound -> pick letter)
    READING_SKILL_TEST,         // Skill 2: Word Association test (see letter -> pick word starting with it)
    WRITING_SKILL_TEST,         // Skill 3: Guided Tracing (with template outline)
    FREEHAND_WRITING_TEST,      // Skill 4: Freehand Writing (write without template)
    SPEECH_PRECURSOR_TEST,      // Skill 5: Speech test (isolated letter sound)
    SINGLE_LETTER_MEANING_TEST, // Single-letter word meaning (ஓரெழுத்து ஒருமொழி e.g. கை=Hand, ஆ=Cow)
    CUSTOM_CHOICE,              // A choose-the-answer step written by a language pack
    MISSING_LETTER,             // A word with this letter blanked -> pick the letter
    FIND_SOUND,                 // Hear a word -> pick the letter it starts with
    MATCH_PICTURE,              // See a picture -> pick its word
    BLEND,                      // A word's parts side by side -> pick the word they make
    BUILD_WORD,                 // Tap shuffled letters in order to make a word
    RECALL,                     // Hear an earlier letter again -> pick it
    SAY_AND_ACT,                // Say a word and clap once for each part
    WORD_VOCABULARY_SPEECH_TEST  // Vocabulary word speech test (e.g. அம்மா, ஆடு, கப்பல்)
}

data class ExerciseOption(
    val id: String,
    val text: String,
    val subtext: String = "",
    val isCorrect: Boolean = false,
    /** For a word: finds its meaning in the interface language. [subtext] is the English one. */
    val concept: String? = null
)

/**
 * Normalized 0.0 to 1.0 point for letter stroke path tracing templates
 */
data class NormalizedPoint(val x: Float, val y: Float)

data class LessonExercise(
    val id: String,
    val type: ExerciseType,
    val targetUnit: PhonicsUnit,
    /** Filled in by the lesson screen, see lessonPrompt. */
    val promptText: String = "",
    val options: List<ExerciseOption> = emptyList(),
    val templateStrokes: List<List<NormalizedPoint>> = emptyList(),
    val targetWord: StartingSoundWord? = null,
    val singleLetterWord: SingleLetterWord? = null,
    /** The word step asks which word contains the letter, because no word starts with it. */
    val asksContains: Boolean = false,
    /** What the play button of a pack's own step reads aloud; null reads the letter. */
    val say: String? = null,
    /** The pieces of [targetWord], in the order the step shows them. */
    val parts: List<String> = emptyList()
)

data class LetterGroup(
    val id: String,
    val groupNumber: Int,
    val title: String,
    val titleEnglish: String,
    val units: List<PhonicsUnit>,
    val isUnlocked: Boolean = true
)

/**
 * One consonant and everything built from it: the mei (e.g. க்) plus its 12 uyirmei forms
 * (க, கா, கி, கீ, கு, கூ, கெ, கே, கை, கொ, கோ, கௌ) = 13 letters, each with its own exercise set.
 * In another language [mei] is the plain consonant and [uyirmei] its vowel-sign forms; a pack may have none.
 *
 * @param index 1-based position of the consonant in the Tamil alphabet order (க் = 1 ... ன் = 18)
 */
data class ConsonantFamily(
    val index: Int,
    val mei: PhonicsUnit,
    val uyirmei: List<PhonicsUnit>
) {
    /** The mei first, then the 12 uyirmei forms in vowel order. */
    val units: List<PhonicsUnit> get() = listOf(mei) + uyirmei
}

/**
 * A word of "test your knowledge". [text] and [meaning] are in the learning language.
 */
data class DictionaryWord(
    val text: String,
    val meaning: String,
    val meaningEnglish: String,
    val transliteration: String,
    val illustration: String = "",
    val audioKey: String = "",
    private val difficultyLevelOverride: Int? = null,
    /** Shared English key, e.g. "water". Finds the meaning in the interface language. */
    val concept: String? = conceptKey(meaningEnglish)
) {
    /**
     * Number of visible letters (e.g., "அம்மா" -> [அ, ம், மா] -> 3 graphemes)
     */
    val graphemeCount: Int
        get() = TamilTextSegmenter.segmentGraphemes(text).size

    /**
     * Maps grapheme count directly to difficulty level (1, 2, 3, 4, 5, 6, 7+)
     */
    val difficultyLevel: Int
        get() = difficultyLevelOverride ?: when (graphemeCount) {
            1 -> 1
            2 -> 2
            3 -> 3
            4 -> 4
            5 -> 5
            6 -> 6
            else -> 7
        }
}
