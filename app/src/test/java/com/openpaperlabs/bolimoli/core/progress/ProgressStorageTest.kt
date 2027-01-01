package com.openpaperlabs.bolimoli.core.progress

import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressStorageTest {
    @Test
    fun `ids with separators survive saving`() {
        val stars = mapOf("own_a,b:c" to 2, "100%_sure%2C" to 3, "hi:letter" to 1)
        assertEquals(stars, ProgressLogic.decodeStars(ProgressLogic.encodeStars(stars)))
    }

    @Test
    fun `old saves without escapes still load`() {
        assertEquals(mapOf("a" to 2, "b" to 3), ProgressLogic.decodeStars("a:2,b:3"))
    }

    @Test
    fun `a clock moved back adds no day to the streak`() {
        val state = ProgressState(streakDays = 4, lastActiveEpochDay = 100)
        val back = ProgressLogic.touchActive(state, 99)
        assertEquals(4, back.streakDays)
        assertEquals(100, back.lastActiveEpochDay)
        assertEquals(5, ProgressLogic.touchActive(back, 101).streakDays)
    }

    @Test
    fun `a saved day far in the future is put right`() {
        val state = ProgressState(streakDays = 4, lastActiveEpochDay = 500)
        val fixed = ProgressLogic.touchActive(state, 100)
        assertEquals(100, fixed.lastActiveEpochDay)
        assertEquals(5, ProgressLogic.touchActive(fixed, 101).streakDays)
    }

    @Test
    fun `answers add up over lessons and are not capped like stars`() {
        val twice = ProgressLogic.recordAnswers(ProgressLogic.recordAnswers(ProgressState(), "a", 3, 1), "a", 4, 0)
        assertEquals(8, twice.attemptsByUnit["a"])
        assertEquals(7, twice.correctByUnit["a"])
        assertEquals(twice.attemptsByUnit, ProgressLogic.decodeCounts(ProgressLogic.encodeStars(twice.attemptsByUnit)))
    }
}
