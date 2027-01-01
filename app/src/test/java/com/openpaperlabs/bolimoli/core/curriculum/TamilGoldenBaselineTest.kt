package com.openpaperlabs.bolimoli.core.curriculum

import com.openpaperlabs.bolimoli.content.TestPacks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TamilGoldenBaselineTest {
    private val tamil = TestPacks.app("ta").curriculum

    private fun poolSize(id: String) = tamil.poolFor(tamil.unit(id)!!).size

    @Test
    fun tamilUnitCountsAndOrderRemainStable() {
        assertEquals(247, tamil.units.size)
        assertEquals("unit_a", tamil.units.first().id)
        assertEquals("unit_uyirmei_18_11", tamil.units.last().id)
        assertEquals(12, tamil.vowelsPage.count { it.kind == UnitKind.VOWEL })
        assertEquals(18, tamil.families.size)
        assertTrue(tamil.families.all { it.units.size == 13 })
    }

    @Test
    fun tamilExerciseSequenceRemainsStable() {
        val exercises = tamil.exercisesFor("unit_a")
        assertEquals(
            listOf(
                ExerciseType.PRECURSOR_HEAR_SOUND,
                ExerciseType.LISTENING_SKILL_TEST,
                ExerciseType.READING_SKILL_TEST,
                ExerciseType.WRITING_SKILL_TEST,
                ExerciseType.FREEHAND_WRITING_TEST,
                ExerciseType.SPEECH_PRECURSOR_TEST
            ),
            exercises.take(6).map { it.type }
        )
    }

    @Test
    fun tamilPoolsRemainLanguageSpecific() {
        assertEquals(12, poolSize("unit_a"))
        assertEquals(18, poolSize("unit_ik"))
        assertEquals(12, poolSize("unit_ka"))
    }

    @Test
    fun tamilTracingShapesAreStillThere() {
        val traced = tamil.units.filter { unit ->
            tamil.exercisesFor(unit.id).any { it.templateStrokes.isNotEmpty() }
        }
        assertEquals(listOf("unit_a", "unit_aa", "unit_ka"), traced.map { it.id })
    }
}
