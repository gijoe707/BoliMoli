package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.core.curriculum.MeaningLookup
import com.openpaperlabs.bolimoli.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.openpaperlabs.bolimoli.core.curriculum.ExerciseType
import com.openpaperlabs.bolimoli.core.curriculum.LessonBuilder
import com.openpaperlabs.bolimoli.core.curriculum.LessonExercise

/** The task line of a lesson step, in the interface language. */
internal fun lessonPrompt(context: android.content.Context, exercise: LessonExercise, meanings: MeaningLookup): String {
    val unit = exercise.targetUnit
    return when (exercise.type) {
        ExerciseType.PRECURSOR_HEAR_SOUND -> context.getString(R.string.ui_prompt_sound, unit.soundLabel)
        ExerciseType.LISTENING_SKILL_TEST -> context.getString(R.string.ui_prompt_listen)
        ExerciseType.READING_SKILL_TEST ->
            context.getString(if (exercise.asksContains) R.string.ui_prompt_word_contains else R.string.ui_prompt_word, unit.text)
        ExerciseType.WRITING_SKILL_TEST -> context.getString(R.string.ui_prompt_trace, unit.text)
        ExerciseType.FREEHAND_WRITING_TEST -> context.getString(R.string.ui_prompt_write, unit.text)
        ExerciseType.SPEECH_PRECURSOR_TEST -> context.getString(R.string.ui_prompt_say, unit.soundLabel)
        ExerciseType.SINGLE_LETTER_MEANING_TEST -> exercise.singleLetterWord?.let {
            context.getString(R.string.ui_prompt_meaning, it.letter, meanings.of(it.concept, it.meaningEnglish), it.meaning)
        }.orEmpty()
        ExerciseType.MISSING_LETTER -> exercise.targetWord?.let { word ->
            val meaning = meanings.of(word.concept, word.wordEnglish)
            val masked = LessonBuilder.maskLetter(word.text, unit.text).orEmpty()
            context.getString(R.string.ui_prompt_missing, if (meaning.isBlank()) masked else "$masked ($meaning)")
        }.orEmpty()
        ExerciseType.FIND_SOUND -> context.getString(R.string.ui_prompt_first_sound)
        ExerciseType.MATCH_PICTURE -> context.getString(R.string.ui_prompt_picture)
        ExerciseType.BLEND -> context.getString(R.string.ui_prompt_blend, exercise.parts.joinToString(" + "))
        ExerciseType.BUILD_WORD -> exercise.targetWord?.let { word ->
            val meaning = meanings.of(word.concept, word.wordEnglish)
            context.getString(R.string.ui_prompt_build) + if (meaning.isBlank()) "" else " ($meaning)"
        }.orEmpty()
        ExerciseType.RECALL -> context.getString(R.string.ui_prompt_recall)
        ExerciseType.SAY_AND_ACT -> context.getString(R.string.ui_prompt_clap)
        else -> exercise.promptText
    }
}
