package com.openpaperlabs.bolimoli.feature.readaloud

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadAlongMoveOnTest {
    @Test
    fun aWordGivenUpStaysMarkedAndReadingGoesOn() {
        val tracker = ReadAlongTracker(listOf("அம்மா", "வீடு"))
        tracker.accept(listOf("பூனை"), lastWordComplete = true)
        assertEquals(WordStatus.WRONG, tracker.statuses[0])

        assertTrue(tracker.giveUp(0).isEmpty())
        assertEquals(1, tracker.position)
        assertEquals(WordStatus.WRONG, tracker.statuses[0])

        tracker.startTranscript()
        assertTrue(ReadAlongEvent.Finished in tracker.accept(listOf("வீடு"), lastWordComplete = true))
    }

    @Test
    fun onlyTheWrongWordInHandCanBeGivenUp() {
        val tracker = ReadAlongTracker(listOf("அம்மா", "வீடு"))
        assertTrue(tracker.giveUp(0).isEmpty())
        assertEquals(0, tracker.position)
    }

    @Test
    fun givingUpTheLastWordFinishes() {
        val tracker = ReadAlongTracker(listOf("அம்மா"))
        tracker.accept(listOf("பூனை"), lastWordComplete = true)
        assertEquals(listOf(ReadAlongEvent.Finished), tracker.giveUp(0))
    }
}
