package com.openpaperlabs.bolimoli.core.settings

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BedtimeTest {
    @After
    fun off() = Bedtime.stop()

    @Test
    fun slowsSpeechUntilStopped() {
        assertEquals(1f, Bedtime.speechRate, 0f)
        Bedtime.start(10, 1_000L)
        assertEquals(601_000L, Bedtime.endsAt)
        assertTrue(Bedtime.speechRate < 1f)
        Bedtime.timeUp()
        assertTrue(Bedtime.asleep)
        Bedtime.stop()
        assertFalse(Bedtime.asleep)
        assertEquals(1f, Bedtime.speechRate, 0f)
    }

    @Test
    fun aTimerThatIsOffCannotRunOut() {
        Bedtime.timeUp()
        assertFalse(Bedtime.asleep)
    }
}
