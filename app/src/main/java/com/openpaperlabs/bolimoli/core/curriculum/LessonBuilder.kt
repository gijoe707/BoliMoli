package com.openpaperlabs.bolimoli.core.curriculum

import kotlin.math.abs

/** Decides whether a word starts with, or contains, a letter. The scripts differ in what counts as "the letter". */
interface LetterMatcher {
    fun startsWith(word: String, unit: PhonicsUnit): Boolean
    fun contains(word: String, unit: PhonicsUnit): Boolean

    /** A wrong answer must not even look right, so this may say yes more often than the two above. */
    fun couldBeAnswer(word: String, unit: PhonicsUnit, containsLetter: Boolean): Boolean =
        if (containsLetter) contains(word, unit) else startsWith(word, unit)
}

/** Builds the lesson of one letter. The same rules for every language. */
object LessonBuilder {
    private const val LETTER_CHOICES = 3
    private const val WORD_CHOICES = 4

    /**
     * precursor sound -> listening -> word -> guided tracing -> freehand -> speech
     * -> (single-letter-word meaning, where the letter is itself a word).
     *
     * @param pool similar letters, for the wrong answers
     * @param words real words for the word step; the ones in front are used first
     */
    fun build(
        unit: PhonicsUnit,
        pool: List<PhonicsUnit>,
        words: List<StartingSoundWord>,
        matcher: LetterMatcher,
        strokes: List<List<NormalizedPoint>> = emptyList(),
        hasVoice: Boolean = true
    ): List<LessonExercise> {
        val list = mutableListOf<LessonExercise>()
        val sound = unit.soundLabel
        fun add(
            step: String,
            type: ExerciseType,
            prompt: String,
            options: List<ExerciseOption> = emptyList(),
            containsLetter: Boolean = false
        ) {
            list += LessonExercise(
                id = "ex_${unit.id}_$step",
                type = type,
                targetUnit = unit,
                promptText = prompt,
                options = options,
                asksContains = containsLetter
            )
        }

        add("precursor", ExerciseType.PRECURSOR_HEAR_SOUND, "Precursor Sound: Listen to the isolated letter sound $sound")

        val letters = letterOptions(unit, pool)
        if (hasVoice && letters.size > 1) {
            add(
                "listening", ExerciseType.LISTENING_SKILL_TEST,
                "Skill 1 (Listening): Listen to the sound and pick the letter you hear", letters
            )
        }

        val target = unit.startingWords.firstOrNull()
        if (target != null) {
            val containsLetter = !matcher.startsWith(target.wordTamil, unit)
            val options = wordOptions(unit, target, containsLetter, words, matcher)
            if (options.size > 1) {
                add(
                    "reading", ExerciseType.READING_SKILL_TEST,
                    if (containsLetter) "Skill 2 (Word Association): Which word has the letter '${unit.text}' in it?"
                    else "Skill 2 (Word Association): Which word starts with the letter '${unit.text}'?",
                    options, containsLetter
                )
            }
        }

        add(
            "writing_guided", ExerciseType.WRITING_SKILL_TEST,
            "Skill 3 (Guided Tracing): Trace the letter '${unit.text}' along the template outline"
        )
        list[list.lastIndex] = list.last().copy(templateStrokes = strokes)
        add(
            "writing_freehand", ExerciseType.FREEHAND_WRITING_TEST,
            "Skill 4 (Freehand Practice): Write '${unit.text}' on your own without a template!"
        )
        add(
            "speech", ExerciseType.SPEECH_PRECURSOR_TEST,
            "Skill 5 (Speech): Say the letter sound $sound, or one of the example words"
        )

        unit.singleLetterWord?.let { single ->
            list += LessonExercise(
                id = "ex_${unit.id}_single_meaning",
                type = ExerciseType.SINGLE_LETTER_MEANING_TEST,
                targetUnit = unit,
                singleLetterWord = single,
                promptText = "Single-Letter Word Meaning (ஓரெழுத்து ஒருமொழி): '${single.letter}' means ${single.meaningEnglish} (${single.meaningTamil})"
            )
        }
        return list
    }

    /** The letter and its two nearest neighbours in [pool]. */
    private fun letterOptions(unit: PhonicsUnit, pool: List<PhonicsUnit>): List<ExerciseOption> {
        val position = pool.indexOfFirst { it.id == unit.id }
        val distractors = pool.withIndex()
            // Two letters that sound the same (Urdu س and ص) could both be the answer
            .filter { (_, it) -> it.id != unit.id && it.text != unit.text && !soundsLike(it, unit) }
            .distinctBy { it.value.text }
            .sortedBy { abs(it.index - position.coerceAtLeast(0)) }
            .take(LETTER_CHOICES - 1)
            .map { it.value }
        // Rotate so the correct answer isn't always first (aytham isn't in its pool, so give it a fixed offset)
        val all = listOf(unit) + distractors
        return rotate(all, if (position >= 0) position else 1).mapIndexed { n, u ->
            ExerciseOption("listen_${unit.id}_$n", u.text, "", isCorrect = u.id == unit.id)
        }
    }

    private fun soundsLike(a: PhonicsUnit, b: PhonicsUnit): Boolean =
        a.transliteration.isNotBlank() && a.transliteration == b.transliteration

    private fun wordOptions(
        unit: PhonicsUnit,
        target: StartingSoundWord,
        containsLetter: Boolean,
        words: List<StartingSoundWord>,
        matcher: LetterMatcher
    ): List<ExerciseOption> {
        val distractors = words
            .filter { it.wordTamil != target.wordTamil && !matcher.couldBeAnswer(it.wordTamil, unit, containsLetter) }
            .distinctBy { it.wordTamil }
            .take(WORD_CHOICES - 1)
        val all = (listOf(target) + distractors).mapIndexed { n, word ->
            ExerciseOption(
                id = "word_${unit.id}_$n",
                text = word.wordTamil,
                subtext = word.wordEnglish,
                isCorrect = n == 0,
                concept = word.concept
            )
        }
        return rotate(all, abs(unit.text.hashCode() % all.size))
    }

    private fun <T> rotate(items: List<T>, by: Int): List<T> {
        val shift = by % items.size
        return items.drop(shift) + items.take(shift)
    }
}
