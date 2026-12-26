package com.openpaperlabs.bolimoli.core.speech

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WordMatchingSpokenTest {
    @Test
    fun soundsThatAreTheSameInSpeechCount() {
        assertTrue(WordMatching.isSameSpoken("ஆணி", "ஆனி"))
    }

    @Test
    fun transcriptIsOfferedInBothSpellings() {
        assertTrue("ஆனி" in WordMatching.spokenForms("ஆணி"))
        assertTrue(WordMatching.spokenForms(" ").isEmpty())
    }

    @Test
    fun otherWordsDoNot() {
        assertFalse(WordMatching.isSameSpoken("ஆடி", "ஆனி"))
        assertFalse(WordMatching.isSameSpoken("", "ஆனி"))
    }
}
