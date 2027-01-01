package com.openpaperlabs.bolimoli.core.progress

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StickerBookTest {
    private val monday = LocalDate.of(2027, 1, 4).toEpochDay()

    private fun practised(vararg days: Long) = ProgressState(secondsByEpochDay = days.associateWith { 60 })

    @Test
    fun aStickerForEveryThreeNewLessons() {
        var state = ProgressState()
        listOf("a", "b", "b", "b").forEach {
            state = ProgressLogic.recordLessonCompleted(state, it, 3, false, monday)
        }
        assertTrue(StickerBook.earned(state).isEmpty())
        state = ProgressLogic.recordLessonCompleted(state, "c", 3, false, monday)
        assertEquals(StickerBook.STICKERS.take(1), StickerBook.earned(state))
    }

    @Test
    fun theChestOpensOnceAWeekAfterFourDays() {
        val threeDays = practised(monday, monday + 1, monday + 2)
        assertFalse(StickerBook.chestReady(threeDays, monday + 2))

        val fourDays = practised(monday, monday + 1, monday + 2, monday + 3)
        assertTrue(StickerBook.chestReady(fourDays, monday + 3))

        val opened = StickerBook.openChest(fourDays, monday + 3)
        assertEquals(1, StickerBook.earned(opened).size)
        assertTrue(StickerBook.chestOpened(opened, monday + 6))
        assertEquals(opened, StickerBook.openChest(opened, monday + 6))
        assertFalse(StickerBook.chestOpened(opened, monday + 7))
    }

    @Test
    fun lastWeeksDaysDoNotCount() {
        val state = practised(monday - 2, monday - 1, monday, monday + 1)
        assertEquals(2, StickerBook.activeDays(state, monday + 1))
    }
}
