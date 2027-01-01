package com.openpaperlabs.bolimoli.feature.readaloud

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadAlongFixesTest {
    @Test
    fun `listening goes on after I said it on a missed word`() {
        val tracker = ReadAlongTracker(listOf("கடல்", "மரம்", "பழம்"))
        tracker.startTranscript()
        tracker.accept(listOf("யானை"), lastWordComplete = true)
        assertTrue(tracker.isBlocked)
        tracker.markCurrentRead()
        tracker.accept(listOf("யானை மரம்"), lastWordComplete = true)
        assertEquals(2, tracker.position)
    }

    @Test
    fun `a very long paste is cut at a word`() {
        val long = "word ".repeat(10_000)
        val cut = ReadAlongText.limit(long)
        assertTrue(cut.length <= ReadAlongText.MAX_TEXT_CHARS)
        assertTrue(cut.endsWith("word"))
    }

    @Test
    fun `letters of a Hindi text are split by Hindi rules`() {
        assertEquals(listOf("क्ष", "मा"), extractDistinctLetters("क्षमा क्षमा"))
    }
}
