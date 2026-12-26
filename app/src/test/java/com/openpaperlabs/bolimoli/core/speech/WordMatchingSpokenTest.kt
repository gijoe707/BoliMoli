package com.openpaperlabs.bolimoli.core.speech

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WordMatchingSpokenTest {
    @Test
    fun transcriptIsOfferedInBothSpellings() {
        assertTrue("ஆனி" in WordMatching.spokenForms("ஆணி"))
    }

    @Test
    fun otherWordsAreNotAdded() {
        assertFalse("ஆனி" in WordMatching.spokenForms("ஆடி"))
        assertTrue(WordMatching.spokenForms(" ").isEmpty())
    }
}
