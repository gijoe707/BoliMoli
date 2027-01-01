package com.openpaperlabs.bolimoli.core.progress

import org.junit.Assert.assertEquals
import org.junit.Test

class GoalsTest {
    @Test
    fun countsOnlyLessonsSinceTheGoalWasSet() {
        val goal = LessonGoal(target = 3, start = 10, reward = "")
        assertEquals(0, goal.done(10))
        assertEquals(2, goal.done(12))
        assertEquals(3, goal.done(20))
        assertEquals(0, goal.done(4))
    }

    @Test
    fun addsTheLastSevenDaysOfEveryChild() {
        val first = mapOf(100L to 600, 94L to 60, 93L to 6000)
        val second = mapOf(99L to 540)
        assertEquals(20, Goals.togetherMinutes(listOf(first, second), 100L))
    }
}
