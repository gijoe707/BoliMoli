package com.openpaperlabs.bolimoli.core.progress

/** Something the child missed: how many times it has been remembered since, and when it is due again. */
data class Review(val box: Int, val dueEpochDay: Long)

/**
 * Brings back what a child missed, further apart each time it is remembered: after 1, 3, 7 and 21 days. Remembered
 * at all four, it leaves the list; missed again, it starts over.
 */
object ReviewSchedule {
    val INTERVALS = listOf(1L, 3L, 7L, 21L)

    fun record(reviews: Map<String, Review>, key: String, correct: Boolean, today: Long): Map<String, Review> {
        if (!correct) return reviews + (key to Review(0, today + INTERVALS[0]))
        val known = reviews[key] ?: return reviews
        // Practising before the day does not move it on: remembering it a minute later proves little
        if (today < known.dueEpochDay) return reviews
        val box = known.box + 1
        return if (box >= INTERVALS.size) reviews - key else reviews + (key to Review(box, today + INTERVALS[box]))
    }

    /** What to practise today, the longest waiting first. */
    fun due(reviews: Map<String, Review>, today: Long): List<String> =
        reviews.entries.filter { it.value.dueEpochDay <= today }.sortedBy { it.value.dueEpochDay }.map { it.key }

    /** One number per entry, so that it is saved the way stars are. */
    fun encode(reviews: Map<String, Review>): Map<String, Int> =
        reviews.mapValues { (_, review) -> (review.dueEpochDay * 10 + review.box).toInt() }

    fun decode(saved: Map<String, Int>): Map<String, Review> =
        saved.mapValues { (_, value) -> Review((value % 10).coerceIn(0, INTERVALS.lastIndex), (value / 10).toLong()) }
}
