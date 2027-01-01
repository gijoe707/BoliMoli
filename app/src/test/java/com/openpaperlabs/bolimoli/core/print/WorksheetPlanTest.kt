package com.openpaperlabs.bolimoli.core.print

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WorksheetPlanTest {
    @Test
    fun weakLettersComeFirstAndNoneRepeats() {
        val letters = WorksheetPlan.letters(listOf("c"), listOf("b", "c"), listOf("a", "b", "c", "d"), 3)
        assertEquals(listOf("c", "b", "a"), letters)
    }

    @Test
    fun theFindGridHidesTheLetterAFixedNumberOfTimes() {
        val grid = WorksheetPlan.findGrid("a", listOf("a", "b", "c"), 7)
        assertEquals(48, grid.size)
        assertEquals(12, grid.count { it == "a" })
        assertEquals(grid, WorksheetPlan.findGrid("a", listOf("a", "b", "c"), 7))
    }

    @Test
    fun aCertificateMarksTheHighestMilestone() {
        assertNull(WorksheetPlan.milestone(4, 247))
        assertEquals(25, WorksheetPlan.milestone(30, 247))
        assertEquals(30, WorksheetPlan.milestone(30, 30))
    }
}
