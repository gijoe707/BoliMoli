package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.core.language.PackStory
import com.openpaperlabs.bolimoli.core.language.PackWord
import com.openpaperlabs.bolimoli.core.language.PackJsonParser
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PackExerciseContentTest {
    @Test
    fun exerciseAdaptersUseSelectedPackWordsAndStories() {
        val words = listOf(
            PackWord("hi:1", "कमल", "", "Lotus", 2, "", ""),
            PackWord("hi:2", "नदी", "", "River", 3, "", "")
        )
        val stories = listOf(
            PackStory("hi:story", "दो मित्र", "1", "रीमा पुस्तक पढ़ती है।")
        )

        assertEquals("कमल", PackExerciseContent.vocabularyCategories(words).single().items.first().tamil)
        assertEquals("कमल", PackExerciseContent.testWords(PackExerciseContent.dictionaryWords(words), wordsPerLevel = 1).first().wordTamil)
        assertEquals(2, PackExerciseContent.dictionaryWords(words).first().difficultyLevel)
        assertEquals("दो मित्र", PackExerciseContent.stories(stories).single().titleTamil)
        assertEquals("रीमा", PackExerciseContent.stories(stories).single().sentences.single().words.first())
    }

    @Test
    fun missingPackContentDoesNotFallBackToTamilContent() {
        assertTrue(PackExerciseContent.vocabularyCategories(emptyList()).isEmpty())
        assertTrue(PackExerciseContent.testWords(emptyList()).isEmpty())
        assertTrue(PackExerciseContent.stories(emptyList()).isEmpty())
    }

    @Test
    fun allBundledNonTamilPacksProvideTheirOwnExerciseInputs() {
        val projectRoot = File(System.getProperty("user.dir") ?: ".").let {
            if (it.name == "app") it.parentFile else it
        }
        val assets = File(projectRoot, "app/src/main/assets/curriculum")
        listOf("hi", "te", "kn", "ml").forEach { languageId ->
            val words = PackJsonParser.parseWordsJson(
                File(assets, "$languageId/words.json").readText(Charsets.UTF_8)
            )
            val stories = PackJsonParser.parseStoriesJson(
                File(assets, "$languageId/stories.json").readText(Charsets.UTF_8)
            )

            val texts = words.map { it.text }.toSet()
            val shown = PackExerciseContent.vocabularyCategories(words).flatMap { it.items }
            assertEquals(words.size, shown.size)
            assertEquals(texts, shown.map { it.tamil }.toSet())
            val tested = PackExerciseContent.testWords(PackExerciseContent.dictionaryWords(words))
            assertTrue(tested.isNotEmpty() && tested.all { it.wordTamil in texts })
            assertEquals(stories.map { it.title }, PackExerciseContent.stories(stories).map { it.titleTamil })
        }
    }
}
