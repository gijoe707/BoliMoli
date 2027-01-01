package com.openpaperlabs.bolimoli.core.curriculum

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlacementTest {
    private val ids = List(30) { "u$it" }

    @Test
    fun sampleIsSpreadFromTheStart() {
        assertEquals(listOf(0, 3, 6, 9, 12, 15, 18, 21, 24, 27), Placement.sample(30))
        assertEquals(listOf(0, 1, 2), Placement.sample(3))
    }

    @Test
    fun stopsAfterTwoMissesInARow() {
        assertFalse(Placement.isOver(listOf(true, false, true, false), 10))
        assertTrue(Placement.isOver(listOf(true, false, false), 10))
        assertTrue(Placement.isOver(List(10) { true }, 10))
    }

    @Test
    fun startsAfterTheLastKnownLetterBeforeTheFirstMiss() {
        val sample = Placement.sample(30)
        assertEquals(0, Placement.startAt(sample, listOf(false, false)))
        assertEquals(4, Placement.startAt(sample, listOf(true, true, false, true, false, false)))
        assertEquals(28, Placement.startAt(sample, List(10) { true }))
    }

    @Test
    fun suggestsUnfinishedLessonsAndFallsBackToEarlierOnes() {
        assertEquals(listOf("u4", "u6", "u7"), Placement.suggest(ids, 4, setOf("u5")))
        assertEquals(listOf("u0", "u1", "u2"), Placement.suggest(ids, 30, emptySet()))
        assertEquals(emptyList<String>(), Placement.suggest(ids, 0, ids.toSet()))
    }
}
