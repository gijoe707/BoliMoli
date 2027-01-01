package com.openpaperlabs.bolimoli.content

import com.openpaperlabs.bolimoli.core.curriculum.WordLookup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WordLookupTest {
    @Test
    fun findsAWordWithItsPunctuationButDoesNotGuess() {
        val tamil = WordLookup.of(TestPacks.app("ta").loaded)
        assertEquals("Mother", tamil.find("அம்மா.")?.english)
        assertEquals("Mother", tamil.find("\"அம்மா\",")?.english)
        assertNull(tamil.find("அம்மாவுக்கு"))
        assertNull(tamil.find("."))
        // A final vowel sign is part of the word, not punctuation
        val hindi = WordLookup.of(TestPacks.app("hi").loaded)
        assertEquals("One", hindi.find("एक।")?.english)
        assertEquals("Two", hindi.find("दो!")?.english)
    }
}
