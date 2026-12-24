package com.openpaperlabs.bolimoli.content

import com.openpaperlabs.bolimoli.core.curriculum.CurriculumRepository
import com.openpaperlabs.bolimoli.core.language.PackJsonParser
import com.openpaperlabs.bolimoli.feature.curriculum.LanguageContent
import com.openpaperlabs.bolimoli.feature.curriculum.VOCABULARY_CATEGORIES
import com.openpaperlabs.bolimoli.feature.readaloud.STORIES_LIBRARY
import java.io.File
import java.lang.Character.UnicodeScript
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Every pack in the assets, and the samples, keep the rules of docs/language-pack-contract.md. */
class LanguagePackFilesTest {
    private val app = TestPacks.contents(TestPacks.appFolder)
    private val all = app + TestPacks.contents(TestPacks.sampleFolder)

    @Test
    fun everyListedLanguageHasAPackAndEveryPackIsListed() {
        val listed = PackJsonParser.parseIndexJson(TestPacks.source(TestPacks.appFolder).read("index.json"))
        assertEquals(listed.toSet().size, listed.size)
        assertEquals(emptyList<String>(), listed.filterNot { File(TestPacks.appFolder, "$it/pack.json").exists() })
        assertEquals(TestPacks.folders(TestPacks.appFolder), listed.sorted())
    }

    /** Loading fails on a missing label, so a pack that is here has all of them. This checks that none is empty. */
    @Test
    fun everyPackLoadsWithEveryLabel() {
        assertTrue(all.size >= 9)
        all.forEach { content -> assertTrue(content.id, content.labels.allTexts().all { it.isNotBlank() }) }
    }

    @Test
    fun aMissingLabelIsAnError() {
        val labels = TestPacks.source(TestPacks.appFolder).read("hi/labels.json")
        val broken = labels.replace("\"said_it\"", "\"said_it_\"")
        assertTrue(broken != labels)
        val error = runCatching { PackJsonParser.parseLabelsJson(broken) }.exceptionOrNull()
        assertTrue("$error", error?.message.orEmpty().contains("menu.said_it"))
    }

    @Test
    fun onlyLettersOfThePacksOwnScript() {
        assertEquals(emptyList<String>(), all.flatMap(PackRules::foreignLetters))
    }

    /** The Malayalam list once had the Gujarati letter that looks like ഠ. */
    @Test
    fun aLetterOfAnotherScriptIsFound() {
        assertEquals("\u0AA0", PackRules.foreign("\u0AA0", UnicodeScript.MALAYALAM))
        assertEquals("", PackRules.foreign("\u0D20", UnicodeScript.MALAYALAM))
        assertEquals("a", PackRules.foreign("کتاب a ۔ 1", UnicodeScript.ARABIC))
        val malayalam = app.single { it.id == "ml" }.loaded.units.single { it.id == "ml:unit_c_12" }
        assertEquals("\u0D20", malayalam.text)
        assertTrue(app.single { it.id == "te" }.loaded.units.any { it.text == "ళ" })
        assertTrue(app.single { it.id == "kn" }.loaded.units.any { it.text == "ಳ" })
    }

    @Test
    fun idsAreUniqueAndStartWithTheLanguage() {
        all.forEach { content ->
            val ids = PackRules.ids(content)
            assertEquals(content.id, ids.toSet().size, ids.size)
            assertEquals(emptyList<String>(), ids.filterNot { it.startsWith("${content.id}:") })
        }
    }

    /** Children's stars are saved under these ids. The list is from 2026-12-24. */
    @Test
    fun noIdHasDisappeared() {
        val present = app.flatMap { content ->
            PackRules.ids(content) + content.reading.sections.flatMap { it.groups }.map { it.id }
        }.toSet() +
            CurriculumRepository.ALL_UNITS.map { "ta kotlin ${it.id}" } +
            VOCABULARY_CATEGORIES.map { "ta kotlin category ${it.id}" } +
            STORIES_LIBRARY.map { "ta kotlin story ${it.id}" }
        val saved = TestPacks.resource("pack-ids-2026-12-24.txt").lines().filter { it.isNotBlank() }
        assertTrue(saved.size > 700)
        assertEquals(emptyList<String>(), saved.filterNot { it in present })
    }

    @Test
    fun choiceStepsHaveOneRightAnswerAndNoRepeats() {
        all.forEach { content ->
            assertTrue(content.id, PackRules.choiceSteps(content).isNotEmpty())
            assertEquals(content.id, emptyList<String>(), PackRules.badChoices(content))
            assertEquals(content.id, emptyList<String>(), PackRules.missingLessons(content).map { it.id })
        }
    }

    /** Bases, vowels and categories are checked by PackValidator while loading; an unknown one fails the load. */
    @Test
    fun noWordIsTwiceInACategory() {
        assertEquals(emptyList<String>(), all.flatMap { c -> PackRules.repeatedWords(c).map { "${c.id} $it" } })
    }

    @Test
    fun readingGroupIdsAreUnique() {
        all.forEach { content ->
            val ids = content.reading.sections.flatMap { it.groups }.map { it.id }
            assertEquals(content.id, ids.toSet().size, ids.size)
        }
    }

    @Test
    fun completePacksReachTheMinimums() {
        all.filter { it.pack.complete }.forEach { assertEquals(it.id, emptyList<String>(), PackMinimums.problems(it)) }
    }

    /** The samples are far below the minimums, so this shows that the check above would notice. */
    @Test
    fun theMinimumsAreReallyChecked() {
        val sample = all.last { it.id == "ur" }
        val problems = PackMinimums.problems(sample)
        assertTrue(problems.any { it.startsWith("vocabulary.1 is ") })
        assertTrue(problems.any { it.startsWith("stories.3 is 0 of 5") })
        assertTrue(problems.any { it.startsWith("reading.2 is 0 of 8") })
        assertTrue(problems.any { it.startsWith("difficulty.7 is ") })
        assertEquals(emptyList<String>(), problems.filter { it.startsWith("No transliteration") })
        val hindi = app.single { it.id == "hi" }.loaded
        val silent = hindi.copy(units = hindi.units.map { it.copy(transliteration = "") })
        val reading = TestPacks.source(TestPacks.appFolder).read("hi/reading-practice.json")
        assertTrue(PackMinimums.problems(LanguageContent.of(silent, reading)).any { it.startsWith("No transliteration") })
    }
}
