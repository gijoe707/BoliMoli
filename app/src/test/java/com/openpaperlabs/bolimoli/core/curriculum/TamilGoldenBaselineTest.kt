package com.openpaperlabs.bolimoli.core.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TamilGoldenBaselineTest {
    @Test
    fun tamilUnitCountsAndOrderRemainStable() {
        assertEquals(247, CurriculumRepository.ALL_UNITS.size)
        assertEquals("unit_a", CurriculumRepository.ALL_UNITS.first().id)
        assertEquals("unit_uyirmei_18_11", CurriculumRepository.ALL_UNITS.last().id)
        assertEquals(12, CurriculumRepository.VOWEL_UNITS.size)
        assertEquals(18, CurriculumRepository.CONSONANT_FAMILIES.size)
        assertTrue(CurriculumRepository.CONSONANT_FAMILIES.all { it.units.size == 13 })
    }

    @Test
    fun tamilExerciseSequenceRemainsStable() {
        val exercises = CurriculumRepository.getExercisesForUnit("unit_a")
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
        assertEquals(12, CurriculumRepository.poolFor(CurriculumRepository.UNIT_A).size)
        assertEquals(18, CurriculumRepository.poolFor(CurriculumRepository.UNIT_IK).size)
        assertEquals(12, CurriculumRepository.poolFor(CurriculumRepository.UNIT_KA).size)
    }
}
