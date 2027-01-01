package com.openpaperlabs.bolimoli.content

import com.openpaperlabs.bolimoli.core.curriculum.ExerciseType
import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import com.openpaperlabs.bolimoli.core.language.PackJsonParser
import com.openpaperlabs.bolimoli.core.language.PackValidator
import com.openpaperlabs.bolimoli.feature.curriculum.LanguageContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** A change to exercises.json alone changes the lesson. */
class LessonPlanTest {
    private val plan = """{
        "schemaVersion": 1,
        "lessonFlow": ["speech", "custom", "precursor"],
        "lessonFlowByKind": {"CONSONANT": ["precursor"]},
        "customExercises": [{"id": "hi:x_1", "unitId": "hi:unit_v_1", "prompt": "कौन सा?",
            "options": ["अ", "आ"], "correctIndex": 0}]
    }"""

    private fun hindi() = TestPacks.app("hi").loaded.copy(lessonPlan = PackJsonParser.parseLessonPlanJson(plan))

    @Test
    fun theFlowOrdersTheStepsAndAddsThePacksOwn() {
        val pack = hindi()
        val content = LanguageContent.of(pack, LanguageRegistry.read("hi/reading-practice.json"))
        val steps = content.curriculum.exercisesFor(pack.units.first { it.id == "hi:unit_v_1" }.id)
        assertEquals(
            listOf(ExerciseType.SPEECH_PRECURSOR_TEST, ExerciseType.CUSTOM_CHOICE, ExerciseType.PRECURSOR_HEAR_SOUND),
            steps.map { it.type }
        )
        assertEquals("कौन सा?", steps[1].promptText)
        assertEquals("अ", steps[1].options.single { it.isCorrect }.text)

        val consonant = pack.units.first { it.kind == "CONSONANT" }.id
        assertEquals(listOf(ExerciseType.PRECURSOR_HEAR_SOUND), content.curriculum.exercisesFor(consonant).map { it.type })
    }

    @Test
    fun mistakesInThePlanAreReported() {
        val pack = hindi()
        assertTrue(PackValidator.validate(pack).isEmpty())
        val wrong = pack.lessonPlan.copy(
            flow = listOf("dance"),
            custom = pack.lessonPlan.custom.map { it.copy(unitId = "hi:none", correctIndex = 5) }
        )
        assertEquals(3, PackValidator.validate(pack.copy(lessonPlan = wrong)).size)
    }
}
