package com.openpaperlabs.bolimoli.content

import com.openpaperlabs.bolimoli.core.curriculum.ExerciseType
import com.openpaperlabs.bolimoli.core.curriculum.LessonCategories
import com.openpaperlabs.bolimoli.core.curriculum.LessonExercise
import com.openpaperlabs.bolimoli.core.progress.PathProgress
import com.openpaperlabs.bolimoli.core.progress.ProgressLogic
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.core.speech.SpeechRecognizerEngine
import com.openpaperlabs.bolimoli.core.text.TamilTextSegmenter
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Four small packs, one for each kind of script: joined letters, right to left, full vowel letters, final letters. */
class SamplePacksTest {
    private val packs = TestPacks.contents(TestPacks.sampleFolder).associateBy { it.id }
    private fun pack(id: String) = packs.getValue(id)
    private fun lesson(id: String, unit: String): List<LessonExercise> = pack(id).curriculum.exercisesFor("$id:$unit")
    private fun LessonExercise.right() = options.single { it.isCorrect }.text

    @Test
    fun samplesAreNotInTheApp() {
        val shipped = TestPacks.folders(TestPacks.appFolder)
        assertEquals(emptyList<String>(), listOf("ur", "sat", "mni").filter { it in shipped && pack(it).loaded.units.size == unitsShipped(it) })
    }

    private fun unitsShipped(id: String) = TestPacks.contents(TestPacks.appFolder).single { it.id == id }.loaded.units.size

    @Test
    fun aConsonantHasItsVowelForms() {
        val expected = mapOf(
            "hi" to listOf("क", "का", "कि", "की"),
            "ur" to listOf("ب", "با", "بی", "بو", "بے"),
            "sat" to listOf("ᱠ", "ᱠᱟ", "ᱠᱤ", "ᱠᱩ"),
            "mni" to listOf("ꯀ", "ꯀꯥ", "ꯀꯤ", "ꯀꯨ", "ꯛ")
        )
        expected.forEach { (id, letters) ->
            assertEquals(letters, pack(id).curriculum.families.first().units.map { it.text })
        }
        // क्ष has no forms in the sample: its tile opens the lesson
        assertTrue(pack("hi").curriculum.families.last().uyirmei.isEmpty())
    }

    @Test
    fun nextAndRandomStayOnThePage() {
        packs.values.forEach { content ->
            val curriculum = content.curriculum
            curriculum.units.forEach { unit ->
                val page = LessonCategories.unitsFor(curriculum, unit.id)
                assertTrue(unit.id, unit in page)
                val next = LessonCategories.nextUnitId(curriculum, unit.id)
                if (unit == page.last()) assertNull(next) else assertEquals(page[page.indexOf(unit) + 1].id, next)
                val random = LessonCategories.randomUnitId(curriculum, unit.id, emptySet(), Random(1))
                assertTrue(unit.id, page.size == 1 || (random != unit.id && page.any { it.id == random }))
            }
        }
        val hindi = pack("hi").curriculum
        assertEquals("hi:s_kaa", LessonCategories.nextUnitId(hindi, "hi:c_ka"))
        assertNull(LessonCategories.nextUnitId(hindi, "hi:s_kii"))
        // Consonants without forms share the consonants page
        assertEquals("hi:c_dda", LessonCategories.nextUnitId(hindi, "hi:c_nga"))
    }

    @Test
    fun theConsonantStopIsDoneWhenEveryFamilyIsDone() {
        val content = pack("ur")
        fun stop(done: Collection<String>): Boolean {
            val state = done.fold(ProgressState()) { s, id -> ProgressLogic.recordLessonCompleted(s, id, 3, false, 1L) }
            return PathProgress.stops(
                state, content.curriculum.vowelsPage.map { it.id }, content.curriculum.consonantUnitIds,
                emptyList(), emptyList(), emptyList(), true
            )[1].done
        }
        val all = content.curriculum.families.flatMap { it.units }.map { it.id }
        assertTrue(stop(all))
        assertFalse(stop(all - "ur:s_ke"))
        assertFalse(stop(content.curriculum.families.map { it.mei.id }))
    }

    @Test
    fun theWordStepUsesRealWords() {
        val ka = lesson("hi", "c_ka").single { it.type == ExerciseType.READING_SKILL_TEST }
        assertEquals(4, ka.options.size)
        assertFalse(ka.asksContains)
        // क्षमा begins with the letter क्ष, not with क, and is no wrong answer either
        assertTrue(ka.right() in listOf("किताब", "कमल"))
        assertTrue(ka.options.none { it.text == "क्षमा" })
        assertEquals("क्षमा", lesson("hi", "c_ksha").single { it.type == ExerciseType.READING_SKILL_TEST }.right())
        assertEquals("پھول", lesson("ur", "c_phe").single { it.type == ExerciseType.READING_SKILL_TEST }.right())
        assertEquals("پانی", lesson("ur", "c_pe").single { it.type == ExerciseType.READING_SKILL_TEST }.right())
    }

    @Test
    fun aLetterThatStartsNoWordAsksWhichWordHasIt() {
        listOf(Triple("hi", "c_dda", "लड़का"), Triple("ur", "c_rre", "لڑکا"), Triple("sat", "c_rr", "ᱚᱲᱟᱜ")).forEach { (id, unit, word) ->
            val step = lesson(id, unit).single { it.type == ExerciseType.READING_SKILL_TEST }
            assertTrue(step.asksContains)
            assertEquals(word, step.right())
        }
    }

    @Test
    fun aStepThatCannotBeAnsweredIsLeftOut() {
        // No word has ङ in it
        assertTrue(lesson("hi", "c_nga").none { it.type == ExerciseType.READING_SKILL_TEST })
        // Nothing to hear without a voice
        val silent = pack("ur").curriculum.exercisesFor("ur:c_be", hasVoice = false)
        assertTrue(silent.none { it.type == ExerciseType.LISTENING_SKILL_TEST })
        assertEquals(lesson("ur", "c_be").size - 1, silent.size)
    }

    @Test
    fun listeningHasThreeLetters() {
        packs.values.forEach { content ->
            content.curriculum.units.forEach { unit ->
                val step = content.curriculum.exercisesFor(unit.id).single { it.type == ExerciseType.LISTENING_SKILL_TEST }
                assertEquals(unit.id, 3, step.options.size)
                assertEquals(unit.text, step.right())
            }
        }
    }

    @Test
    fun noStrokesAreInvented() {
        packs.values.flatMap { c -> c.curriculum.units.flatMap { c.curriculum.exercisesFor(it.id) } }
            .forEach { assertTrue(it.id, it.templateStrokes.isEmpty()) }
    }

    @Test
    fun wordsOpenTheLessonOfTheirLetters() {
        val letters = TamilTextSegmenter.segmentGraphemes("किताब").map { it.text }
        assertEquals(listOf("कि", "ता", "ब"), letters)
        assertEquals("hi:s_ki", pack("hi").curriculum.unitIdForLetter("कि"))
        assertEquals("ur:c_be", pack("ur").curriculum.unitIdForLetter("بَ"))
        assertNull(pack("ur").curriculum.unitIdForLetter("ژ"))
    }

    @Test
    fun aSpokenLetterIsKnownInEveryScript() {
        mapOf("hi" to "c_ka", "ur" to "c_be", "sat" to "c_m", "mni" to "c_s").forEach { (id, unitId) ->
            val unit = pack(id).curriculum.unit("$id:$unitId")!!
            assertTrue(id, SpeechRecognizerEngine.isMatch(unit.text, unit.text))
        }
    }

    @Test
    fun storiesAreCutAtTheirOwnMarks() {
        assertEquals(4, pack("hi").stories.single().sentences.size)
        assertEquals(4, pack("ur").stories.single().sentences.size)
        assertEquals(3, pack("sat").stories.single().sentences.size)
        assertEquals(3, pack("mni").stories.single().sentences.size)
        assertEquals(listOf("بلی", "کہاں", "ہے؟"), pack("ur").stories.single().sentences[2].words)
    }

    @Test
    fun onlyUrduRunsRightToLeft() {
        assertEquals(mapOf("hi" to "ltr", "ur" to "rtl", "sat" to "ltr", "mni" to "ltr"), packs.mapValues { it.value.pack.direction })
        assertEquals(listOf("بـ", "ـبـ", "ـب"), pack("ur").loaded.units.single { it.id == "ur:c_be" }.sampleForms)
    }

    @Test
    fun vocabularyIsByCategoryAndGrade() {
        val hindi = pack("hi").categories
        assertEquals(listOf("family", "animals", "flowers", "greetings", "food", "fruits_vegetables", "school", "describing"), hindi.map { it.id })
        assertEquals(listOf("आम", "अनार", "इमली"), hindi.single { it.id == "fruits_vegetables" }.items.map { it.tamil })
        hindi.forEach { assertEquals(pack("hi").labels.category(it.id), it.titleTamil) }
    }

    @Test
    fun readingPracticeShowsSectionsAndGroups() {
        packs.values.forEach { content ->
            val group = content.reading.sections.single().groups.single()
            assertEquals("${content.id}:group_1", group.id)
            assertEquals(1, group.grade)
            assertTrue(group.letters.size >= 6 && group.words.size == 3)
            assertFalse(group.showHandwrittenReference)
        }
    }
}
