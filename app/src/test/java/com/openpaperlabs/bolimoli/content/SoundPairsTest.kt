package com.openpaperlabs.bolimoli.content

import org.junit.Assert.assertEquals
import org.junit.Test

class SoundPairsTest {
    @Test
    fun everyPairOfEveryPackFindsAllItsLetters() {
        TestPacks.contents(TestPacks.appFolder).forEach { content ->
            assertEquals(content.id, content.loaded.soundPairs.map { it.unitIds.size }, content.soundPairs.map { it.size })
        }
    }
}
