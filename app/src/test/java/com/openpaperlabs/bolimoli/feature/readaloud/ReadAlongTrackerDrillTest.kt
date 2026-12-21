package com.openpaperlabs.bolimoli.feature.readaloud

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadAlongTrackerDrillTest {

    @Test
    fun drillModeAcceptsAWordHeardWithoutItsPulli() {
        val tracker = ReadAlongTracker(listOf("டட்", "பப்"), ignorePulli = true)

        // The recognizer writes "டட" for a spoken "டட்": fine in the drill.
        val events = tracker.accept(listOf("டட"), lastWordComplete = true)

        assertTrue(events.any { it is ReadAlongEvent.WordCorrect && it.index == 0 })
        assertEquals(1, tracker.position)
    }

    @Test
    fun normalModeStillTreatsAMissingPulliOnAShortWordAsWrong() {
        val tracker = ReadAlongTracker(listOf("டட்", "பப்"))

        val events = tracker.accept(listOf("டட"), lastWordComplete = true)

        assertTrue(events.any { it is ReadAlongEvent.WordWrong && it.index == 0 })
        assertEquals(0, tracker.position)
    }

    @Test
    fun drillModeStillRejectsADifferentWord() {
        val tracker = ReadAlongTracker(listOf("டட்", "பப்"), ignorePulli = true)

        val events = tracker.accept(listOf("மம"), lastWordComplete = true)

        assertTrue(events.any { it is ReadAlongEvent.WordWrong && it.index == 0 })
        assertEquals(0, tracker.position)
    }
}
