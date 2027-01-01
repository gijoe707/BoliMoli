package com.openpaperlabs.bolimoli.core.curriculum

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TamilReadingPracticeLogicTest {
    @Test
    fun targetCompletesOnlyWhenEnteredGraphemesMatchInOrder() {
        assertTrue(ReadingPracticeLogic.isTargetComplete("மரம்", listOf("ம", "ர", "ம்")))
        assertFalse(ReadingPracticeLogic.isTargetComplete("மரம்", listOf("ர", "ம", "ம்")))
        assertFalse(ReadingPracticeLogic.isTargetComplete("மரம்", listOf("ம", "ர")))
    }
}
