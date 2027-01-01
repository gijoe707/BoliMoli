package com.openpaperlabs.bolimoli.core.speech

import org.junit.Assert.assertEquals
import org.junit.Test

class ListeningBackoffTest {
    @Test
    fun `waits longer each time, up to a limit`() {
        assertEquals(listOf(0L, 250L, 500L, 1000L, 2000L, 4000L, 4000L), (0..6).map { ListeningBackoff.delayMs(it) })
        assertEquals(4000L, ListeningBackoff.delayMs(100))
    }
}
