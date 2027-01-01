package com.openpaperlabs.bolimoli.core.progress

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReadingPaceTest {
    @Test
    fun aDayAveragesItsReadingsAndIgnoresImpossibleOnes() {
        var days = ReadingPace.record(emptyMap(), 20, 60_000, 100)
        days = ReadingPace.record(days, 30, 60_000, 100)
        days = ReadingPace.record(days, 100, 6_000, 100)
        days = ReadingPace.record(days, 2, 60_000, 100)
        assertEquals(25, days.getValue(100).average)
        assertEquals(days, ReadingPace.decode(ReadingPace.encode(days)))
    }

    @Test
    fun thisWeekIsSetBesideTheLastOneRead() {
        var days = ReadingPace.record(emptyMap(), 10, 60_000, 80)
        assertNull(ReadingPace.change(days, 80))
        days = ReadingPace.record(days, 20, 60_000, 100)
        assertEquals(10 to 20, ReadingPace.change(days, 100))
    }
}
