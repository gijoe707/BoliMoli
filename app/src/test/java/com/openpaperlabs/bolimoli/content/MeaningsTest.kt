package com.openpaperlabs.bolimoli.content

import com.openpaperlabs.bolimoli.core.curriculum.MeaningLookup
import com.openpaperlabs.bolimoli.core.curriculum.TamilDictionaryRepository
import com.openpaperlabs.bolimoli.feature.curriculum.LanguageContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class MeaningsTest {
    @Test
    fun theWordWithTheSameConceptIsTheMeaning() {
        TestPacks.contents(TestPacks.sampleFolder)
        val urdu = LanguageContent.loadMeanings("ur", "hi")
        assertEquals("کتاب", urdu.of("book", "Book"))
        assertEquals("Lotus", urdu.of("lotus", "Lotus"))
        assertEquals("Book", urdu.of(null, "Book"))
    }

    @Test
    fun withoutAPackOrInTheSameLanguageTheMeaningIsEnglish() {
        TestPacks.contents(TestPacks.sampleFolder)
        assertSame(MeaningLookup.ENGLISH, LanguageContent.loadMeanings("hi", "hi"))
        assertSame(MeaningLookup.ENGLISH, LanguageContent.loadMeanings("gu", "hi"))
        assertSame(MeaningLookup.ENGLISH, LanguageContent.loadMeanings("en", "hi"))
    }

    @Test
    fun tamilWordsHaveConceptsToo() {
        TestPacks.installApp()
        val tamil = LanguageContent.loadMeanings("ta", "hi")
        assertEquals("மரம்", tamil.of("tree", "Tree"))
        assertEquals("அம்மா", tamil.of("mother", "Mother"))
        assertEquals("வெங்காயம்", tamil.of("onion", "Onion"))
        assertTrue(TamilDictionaryRepository.ALL_WORDS.all { !it.concept.isNullOrBlank() })
    }

    @Test
    fun noTwoQuizAnswersMeanTheSame() {
        TestPacks.contents(TestPacks.appFolder).forEach { content ->
            repeat(20) {
                content.quizWords().forEach { word ->
                    val choices = content.quizChoices(word) { it.meaningTamil.ifBlank { it.meaningEnglish } }
                    assertEquals(1, choices.count { it.wordTamil == word.wordTamil })
                    assertTrue(choices.size in 2..4)
                    assertEquals(choices.size, choices.map { it.meaningTamil.ifBlank { it.meaningEnglish } }.toSet().size)
                }
            }
        }
    }
}
