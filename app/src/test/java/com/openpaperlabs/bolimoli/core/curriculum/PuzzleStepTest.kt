package com.openpaperlabs.bolimoli.core.curriculum

import com.openpaperlabs.bolimoli.content.TestPacks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleStepTest {
    private val puzzles = setOf(
        ExerciseType.MISSING_LETTER, ExerciseType.FIND_SOUND, ExerciseType.MATCH_PICTURE,
        ExerciseType.BLEND, ExerciseType.BUILD_WORD, ExerciseType.RECALL, ExerciseType.SAY_AND_ACT
    )

    @Test
    fun aWordIsMaskedOnlyWhereTheLetterStandsAlone() {
        assertEquals("_ल", LessonBuilder.maskLetter("फल", "फ"))
        assertNull(LessonBuilder.maskLetter("फूल", "फ"))
        assertNull(LessonBuilder.maskLetter("फ", "फ"))
    }

    @Test
    fun everyPuzzleHasOneRightAnswer() {
        val tamil = TestPacks.app("ta").curriculum
        val steps = tamil.units.flatMap { tamil.exercisesFor(it.id) }.filter { it.type in puzzles }
        assertTrue(steps.map { it.type }.toSet() == puzzles)
        steps.filter { it.options.isNotEmpty() }
            .forEach { step -> assertEquals(step.id, 1, step.options.count { it.isCorrect }) }
        // A word to build has all its letters, and not already in order
        steps.filter { it.type == ExerciseType.BUILD_WORD }.forEach { step ->
            val parts = LessonBuilder.graphemes(step.targetWord!!.text)
            assertEquals(step.id, parts.sorted(), step.parts.sorted())
            assertTrue(step.id, parts.distinct().size == 1 || parts != step.parts)
        }
        assertTrue(tamil.units.all { unit -> tamil.exercisesFor(unit.id).count { it.type in puzzles } <= 1 })
    }
}
