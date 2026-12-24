package com.openpaperlabs.bolimoli.content

import com.openpaperlabs.bolimoli.core.speech.WordMatching
import com.openpaperlabs.bolimoli.core.text.SentenceSplitter
import com.openpaperlabs.bolimoli.core.text.TamilSyllableSegmenter
import com.openpaperlabs.bolimoli.core.text.TamilTextSegmenter
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAlongText
import com.openpaperlabs.bolimoli.feature.readaloud.extractDistinctLetters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningTextTest {
    private fun letters(word: String) = TamilTextSegmenter.segmentGraphemes(word).map { it.text }

    @Test
    fun wordsAreCutIntoTheLettersAChildSees() {
        val expected = mapOf(
            "அம்மா" to listOf("அ", "ம்", "மா"),
            "வணக்கம்" to listOf("வ", "ண", "க்", "க", "ம்"),
            "கொக்கு" to listOf("கொ", "க்", "கு"),
            "क्षमा" to listOf("क्ष", "मा"),
            "स्त्री" to listOf("स्त्री"),
            "हिंदी" to listOf("हिं", "दी"),
            "ക്ക" to listOf("ക്ക"),
            "അമ്മ" to listOf("അ", "മ്മ"),
            "അവൻ" to listOf("അ", "വ", "ൻ"),
            "ಅಮ್ಮ" to listOf("ಅ", "ಮ್ಮ"),
            "కుక్క" to listOf("కు", "క్క"),
            "বাংলা" to listOf("বাং", "লা"),
            "ਪਾਣੀ" to listOf("ਪਾ", "ਣੀ"),
            "کِتاب" to listOf("کِ", "ت", "ا", "ب"),
            "بھائی" to listOf("بھ", "ا", "ئ", "ی"),
            "ᱥᱟᱱᱛᱟᱲᱤ" to listOf("ᱥ", "ᱟ", "ᱱ", "ᱛ", "ᱟ", "ᱲ", "ᱤ"),
            "ᱢᱟᱹ" to listOf("ᱢ", "ᱟᱹ"),
            "ꯂꯥꯏꯔꯤꯛ" to listOf("ꯂꯥ", "ꯏ", "ꯔꯤ", "ꯛ"),
            "ꯁ꯭ꯀꯨꯜ" to listOf("ꯁ꯭ꯀꯨ", "ꯜ")
        )
        expected.forEach { (word, parts) -> assertEquals(word, parts, letters(word)) }
    }

    @Test
    fun theLettersPutTogetherAreTheWord() {
        val texts = (TestPacks.contents(TestPacks.appFolder) + TestPacks.contents(TestPacks.sampleFolder))
            .flatMap { c -> c.categories.flatMap { it.items }.map { it.tamil } }
        texts.forEach { word ->
            val whole = java.text.Normalizer.normalize(word, java.text.Normalizer.Form.NFC).filterNot { it.isWhitespace() }
            assertEquals(whole, letters(word).joinToString("").filterNot { it.isWhitespace() })
            assertEquals(whole, TamilSyllableSegmenter.segmentSyllables(word).joinToString("").filterNot { it.isWhitespace() })
        }
    }

    @Test
    fun aLetterThatClosesASyllableStaysWithIt() {
        assertEquals(listOf("ꯂꯥ", "ꯏ", "ꯔꯤꯛ"), TamilSyllableSegmenter.segmentSyllables("ꯂꯥꯏꯔꯤꯛ"))
        assertEquals(listOf("അ", "വൻ"), TamilSyllableSegmenter.segmentSyllables("അവൻ"))
        assertEquals(listOf("ᱯᱩ", "ᱥᱤ"), TamilSyllableSegmenter.segmentSyllables("ᱯᱩᱥᱤ"))
        assertEquals(listOf("ᱠᱩᱞ"), TamilSyllableSegmenter.segmentSyllables("ᱠᱩᱞ"))
        assertEquals(listOf("அம்", "மா"), TamilSyllableSegmenter.segmentSyllables("அம்மா"))
    }

    @Test
    fun spokenWordsMatchInEveryScript() {
        assertTrue(WordMatching.isExact("کتاب", "کِتاب"))
        assertTrue(WordMatching.isExact("كتاب", "کتاب")) // Arabic keyboard letters
        assertTrue(WordMatching.isExact("किताब", "किताब"))
        assertTrue(WordMatching.isExact("ꯌꯨꯝ", "ꯌꯨꯝ"))
        assertFalse(WordMatching.isExact("ᱥᱮᱛᱟ", "ᱯᱩᱥᱤ"))
        assertFalse(WordMatching.isExact("क्षमा", "कमल"))
        assertEquals(listOf("بلی", "کہاں", "ہے"), WordMatching.tokenize("بلی کہاں ہے؟"))
        assertEquals(listOf("ᱱᱚᱣᱟ", "ᱫᱚ"), WordMatching.tokenize("ᱱᱚᱣᱟ ᱫᱚ᱾"))
    }

    @Test
    fun sentencesEndAtTheMarksOfEachScript() {
        val expected = mapOf(
            "ایک۔ دو؟ تین" to 3, "ᱢᱤᱫ᱾ ᱵᱟᱨ᱾" to 2, "ꯑꯃ꯫ ꯑꯅꯤ꯫" to 2, "एक। दो॥ तीन" to 3,
            "ஒன்று. இரண்டு! மூன்று?" to 3, "ਇੱਕ।" to 1
        )
        expected.forEach { (text, count) ->
            assertEquals(text, count, SentenceSplitter.split(text).size)
            assertEquals(text, count, ReadAlongText.toSentences(text).size)
        }
    }

    @Test
    fun pastedTextGivesTheLettersOfAnyIndianScript() {
        assertEquals(listOf("அ", "ம்", "மா"), extractDistinctLetters("அம்மா ok 12."))
        assertEquals(listOf("कि", "ता", "ब"), extractDistinctLetters("किताब!"))
        assertEquals(listOf("ب", "ل", "ی"), extractDistinctLetters("بلی۔"))
    }
}
