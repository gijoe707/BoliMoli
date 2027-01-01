package com.openpaperlabs.bolimoli.core

import com.openpaperlabs.bolimoli.core.progress.ProgressLogic
import com.openpaperlabs.bolimoli.core.progress.Review
import com.openpaperlabs.bolimoli.core.progress.ReviewSchedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewScheduleTest {
    @Test
    fun aMissedLetterComesBackFurtherApartAndThenLeaves() {
        var reviews = ReviewSchedule.record(emptyMap(), "unit_a", correct = false, today = 100)
        assertTrue(ReviewSchedule.due(reviews, 100).isEmpty())
        var day = 101L
        for (next in listOf(3L, 7L, 21L)) {
            assertEquals(listOf("unit_a"), ReviewSchedule.due(reviews, day))
            reviews = ReviewSchedule.record(reviews, "unit_a", correct = true, today = day)
            assertEquals(day + next, reviews.getValue("unit_a").dueEpochDay)
            day += next
        }
        assertTrue(ReviewSchedule.record(reviews, "unit_a", correct = true, today = day).isEmpty())
    }

    @Test
    fun anEarlyRightAnswerChangesNothingAndAMissStartsOver() {
        val reviews = mapOf("a" to Review(2, 110))
        assertEquals(reviews, ReviewSchedule.record(reviews, "a", correct = true, today = 105))
        assertEquals(Review(0, 106), ReviewSchedule.record(reviews, "a", correct = false, today = 105)["a"])
        assertTrue(ReviewSchedule.record(emptyMap(), "a", correct = true, today = 105).isEmpty())
    }

    @Test
    fun survivesBeingSaved() {
        val reviews = mapOf("hi:unit_1" to Review(3, 20_800), "அம்மா" to Review(0, 20_801))
        val text = ProgressLogic.encodeStars(ReviewSchedule.encode(reviews))
        assertEquals(reviews, ReviewSchedule.decode(ProgressLogic.decodeCounts(text)))
    }
}
