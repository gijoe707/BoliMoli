package com.openpaperlabs.bolimoli.core.audio

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeechTextRulesTest {
    @Test
    fun tamilPulliUsesCarrierVowel() {
        assertEquals("இல்", SpeechTextRules.forSpeech("ல்", "இ", "\u0BCD"))
    }

    @Test
    fun wordsAndSyllablesEndingInPulliGetNoPrefix() {
        for (text in listOf("மரம்", "பால்", "கல்", "இட்", "அம்", "எண்கள்", "மிகச் சிறப்பு")) {
            assertEquals(text, SpeechTextRules.forSpeech(text, "இ", "\u0BCD"))
            assertEquals(text, SpeechTextRules.forSpeech(text, "இ", null))
        }
    }

    @Test
    fun everyMeiLetterAloneKeepsThePrefix() {
        for (stem in "கஙசஞடணதநபமயரலவழளறன") {
            assertEquals("இ$stem\u0BCD", SpeechTextRules.forSpeech("$stem\u0BCD", "இ", "\u0BCD"))
        }
    }

    @Test
    fun anOpeningDoubledConsonantIsSaidWithoutItsDottedFirstLetter() {
        assertEquals("ட", SpeechTextRules.forSpeech("ட்ட", "இ", "\u0BCD"))
        assertEquals("ப", SpeechTextRules.forSpeech("ப்ப", "இ", "\u0BCD"))
        assertEquals("பட்டம்", SpeechTextRules.forSpeech("பட்டம்", "இ", "\u0BCD"))
    }

    @Test
    fun normalTamilTextIsUnchanged() {
        assertEquals("அம்மா", SpeechTextRules.forSpeech("அம்மா", "இ", "\u0BCD"))
    }

    @Test
    fun devanagariViramaRuleKeepsCarrierOptional() {
        assertEquals("क", SpeechTextRules.forSpeech("क", null, "\u094D"))
        assertEquals("क्", SpeechTextRules.forSpeech("क्", null, "\u094D"))
    }
}
