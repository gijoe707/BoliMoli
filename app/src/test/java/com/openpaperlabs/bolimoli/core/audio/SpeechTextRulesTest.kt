package com.openpaperlabs.bolimoli.core.audio

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeechTextRulesTest {
    @Test
    fun tamilPulliUsesCarrierVowel() {
        assertEquals("இல்", SpeechTextRules.forSpeech("ல்", "இ", "\u0BCD"))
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
