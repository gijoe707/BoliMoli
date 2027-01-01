package com.openpaperlabs.bolimoli.core.curriculum

import com.openpaperlabs.bolimoli.core.language.PackCustomExercise
import com.openpaperlabs.bolimoli.core.language.PackLessonPlan
import java.text.BreakIterator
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
    private const val BLANK = "_"
    private const val MAX_PARTS = 5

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
        hasVoice: Boolean = true,
        flow: List<String> = PackLessonPlan.STEPS,
        custom: List<PackCustomExercise> = emptyList()
    ): List<LessonExercise> {
        val list = mutableListOf<LessonExercise>()
        val made = mutableMapOf<String, List<LessonExercise>>()
        // The lesson screen writes each step's task line, in the interface language
        fun add(
            step: String,
            type: ExerciseType,
            options: List<ExerciseOption> = emptyList(),
            containsLetter: Boolean = false
        ) {
            made[step] = listOf(
                LessonExercise(
                    id = "ex_${unit.id}_$step",
                    type = type,
                    targetUnit = unit,
                    options = options,
                    asksContains = containsLetter
                )
            )
        }

        add("precursor", ExerciseType.PRECURSOR_HEAR_SOUND)

        val letters = letterOptions(unit, pool)
        if (hasVoice && letters.size > 1) add("listening", ExerciseType.LISTENING_SKILL_TEST, letters)

        val target = unit.startingWords.firstOrNull()
        if (target != null) {
            val containsLetter = !matcher.startsWith(target.text, unit)
            val options = wordOptions(unit, target, containsLetter, words, matcher)
            if (options.size > 1) add("reading", ExerciseType.READING_SKILL_TEST, options, containsLetter)
        }

        add("writing_guided", ExerciseType.WRITING_SKILL_TEST)
        made["writing_guided"] = made.getValue("writing_guided").map { it.copy(templateStrokes = strokes) }
        add("writing_freehand", ExerciseType.FREEHAND_WRITING_TEST)
        add("speech", ExerciseType.SPEECH_PRECURSOR_TEST)

        made["custom"] = custom.map { exercise ->
            LessonExercise(
                id = "ex_${unit.id}_${exercise.id}",
                type = ExerciseType.CUSTOM_CHOICE,
                targetUnit = unit,
                promptText = exercise.prompt,
                say = exercise.say,
                options = exercise.options.mapIndexed { n, text ->
                    ExerciseOption("custom_${unit.id}_$n", text, "", isCorrect = n == exercise.correctIndex)
                }
            )
        }

        unit.singleLetterWord?.let { single ->
            made["single_letter_meaning"] = listOf(
                LessonExercise(
                    id = "ex_${unit.id}_single_meaning",
                    type = ExerciseType.SINGLE_LETTER_MEANING_TEST,
                    targetUnit = unit,
                    singleLetterWord = single
                )
            )
        }
        // Further practice with a real word. A lesson gets one of them, unless the pack names them in its flow
        fun puzzle(
            step: String,
            type: ExerciseType,
            word: StartingSoundWord?,
            options: List<ExerciseOption> = emptyList(),
            parts: List<String> = emptyList(),
            say: String? = word?.text?.takeIf { hasVoice }
        ) {
            val needsChoice = type != ExerciseType.BUILD_WORD && type != ExerciseType.SAY_AND_ACT
            if (needsChoice && options.size < 2) return
            made[step] = listOf(
                LessonExercise(
                    id = "ex_${unit.id}_$step",
                    type = type,
                    targetUnit = unit,
                    options = options,
                    targetWord = word,
                    say = say,
                    parts = parts
                )
            )
        }

        val candidates = (unit.startingWords + words).distinctBy { it.text }
        candidates.firstOrNull { maskLetter(it.text, unit.text) != null }?.let { word ->
            puzzle("missing_letter", ExerciseType.MISSING_LETTER, word, letters)
        }
        if (hasVoice && target != null && matcher.startsWith(target.text, unit)) {
            val startsIt = pool.filter { it.id == unit.id || !matcher.startsWith(target.text, it) }
            puzzle("find_sound", ExerciseType.FIND_SOUND, target, letterOptions(unit, startsIt))
        }
        candidates.firstOrNull { it.illustration.isNotBlank() }?.let { word ->
            puzzle("match_picture", ExerciseType.MATCH_PICTURE, word, pictureOptions(unit, word, words))
        }
        // A word short enough to take apart
        val short = candidates.filter { ' ' !in it.text && graphemes(it.text).size in 2..MAX_PARTS }
        short.firstOrNull()?.let { word ->
            val parts = graphemes(word.text)
            // Read out part by part, so the play button does not give the word away
            puzzle(
                "blend", ExerciseType.BLEND, word, wordChoices(unit, word, words), parts,
                parts.joinToString(", ").takeIf { hasVoice }
            )
            puzzle("say_act", ExerciseType.SAY_AND_ACT, word, parts = parts)
        }
        (short.firstOrNull { it.illustration.isNotBlank() } ?: short.lastOrNull())?.let { word ->
            puzzle("build_word", ExerciseType.BUILD_WORD, word, parts = shuffled(graphemes(word.text)))
        }
        val earlier = pool.getOrNull(pool.indexOfFirst { it.id == unit.id } - 1)
        if (hasVoice && earlier != null) {
            puzzle("recall", ExerciseType.RECALL, null, letterOptions(earlier, pool), say = earlier.text)
        }

        val puzzles = PackLessonPlan.PUZZLES.mapNotNull { made[it] }
        if (puzzles.isNotEmpty()) made["puzzle"] = puzzles[(unit.id.hashCode() and Int.MAX_VALUE) % puzzles.size]

        flow.forEach { step -> list += made[step].orEmpty() }
        return list
    }

    /** [word] with the first place where [letter] stands alone blanked, or null if there is none or nothing is left. */
    fun maskLetter(word: String, letter: String): String? {
        val parts = graphemes(word).toMutableList()
        val at = parts.indexOf(letter)
        if (at < 0 || parts.size < 2) return null
        parts[at] = BLANK
        return parts.joinToString("")
    }

    /** The letters of [word] as a reader sees them: a consonant and its vowel sign stay together. */
    fun graphemes(word: String): List<String> {
        val breaks = BreakIterator.getCharacterInstance()
        breaks.setText(word)
        val parts = mutableListOf<String>()
        var start = breaks.first()
        var end = breaks.next()
        while (end != BreakIterator.DONE) {
            parts += word.substring(start, end)
            start = end
            end = breaks.next()
        }
        return parts
    }

    /** The parts out of order, the same way every time. Unchanged only if they are all alike. */
    private fun shuffled(parts: List<String>): List<String> =
        (1 until parts.size).map { rotate(parts.reversed(), it) }.firstOrNull { it != parts } ?: parts.reversed()

    private fun wordChoices(
        unit: PhonicsUnit,
        target: StartingSoundWord,
        words: List<StartingSoundWord>
    ): List<ExerciseOption> {
        val others = words
            // A single letter among the choices would give itself away
            .filter { it.text != target.text && ' ' !in it.text && graphemes(it.text).size > 1 }
            .distinctBy { it.text }
            .take(WORD_CHOICES - 1)
        val all = (listOf(target) + others).mapIndexed { n, word ->
            ExerciseOption("blend_${unit.id}_$n", word.text, "", isCorrect = n == 0)
        }
        return rotate(all, abs(unit.text.hashCode() % all.size))
    }

    private fun pictureOptions(
        unit: PhonicsUnit,
        target: StartingSoundWord,
        words: List<StartingSoundWord>
    ): List<ExerciseOption> {
        val others = words
            .filter { it.text != target.text && it.illustration != target.illustration }
            .distinctBy { it.text }
            .take(WORD_CHOICES - 1)
        val all = (listOf(target) + others).mapIndexed { n, word ->
            ExerciseOption("picture_${unit.id}_$n", word.text, "", isCorrect = n == 0)
        }
        return rotate(all, abs(unit.text.hashCode() % all.size))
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
            .filter { it.text != target.text && !matcher.couldBeAnswer(it.text, unit, containsLetter) }
            .distinctBy { it.text }
            .take(WORD_CHOICES - 1)
        val all = (listOf(target) + distractors).mapIndexed { n, word ->
            ExerciseOption(
                id = "word_${unit.id}_$n",
                text = word.text,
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
