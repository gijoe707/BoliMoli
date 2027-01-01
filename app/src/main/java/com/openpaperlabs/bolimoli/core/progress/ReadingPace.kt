package com.openpaperlabs.bolimoli.core.progress

/** How fast stories are read: words a minute, averaged over each day. */
object ReadingPace {
    private const val KEEP_DAYS = 90
    private const val MIN_MILLIS = 5_000L
    private const val MIN_WORDS = 5

    /** Faster than any child reads aloud, so it was not read. */
    private const val MAX_PACE = 250

    /** One day's readings, as their sum and how many there were. */
    data class Day(val total: Int, val count: Int) {
        val average: Int get() = total / count
    }

    fun record(days: Map<Long, Day>, words: Int, millis: Long, today: Long): Map<Long, Day> {
        if (words < MIN_WORDS || millis < MIN_MILLIS) return days
        val pace = (words * 60_000L / millis).toInt()
        if (pace > MAX_PACE) return days
        val before = days[today] ?: Day(0, 0)
        return (days + (today to Day(before.total + pace, before.count + 1))).filterKeys { it > today - KEEP_DAYS }
    }

    /** The average of the seven days that end [weeksBack] weeks before [today], or null with nothing read then. */
    fun weekAverage(days: Map<Long, Day>, today: Long, weeksBack: Int = 0): Int? {
        val end = today - 7L * weeksBack
        val week = days.filterKeys { it > end - 7 && it <= end }.values
        return if (week.isEmpty()) null else week.sumOf { it.total } / week.sumOf { it.count }
    }

    /** This week beside the latest earlier week that has something to compare with. */
    fun change(days: Map<Long, Day>, today: Long): Pair<Int, Int>? {
        val now = weekAverage(days, today) ?: return null
        val before = (1..12).firstNotNullOfOrNull { weekAverage(days, today, it) } ?: return null
        return before to now
    }

    fun encode(days: Map<Long, Day>): String =
        days.entries.joinToString(",") { "${it.key}:${it.value.total}:${it.value.count}" }

    fun decode(text: String): Map<Long, Day> =
        text.split(",").mapNotNull { record ->
            val parts = record.split(":").mapNotNull { it.toLongOrNull() }
            if (parts.size != 3 || parts[2] <= 0) null else parts[0] to Day(parts[1].toInt(), parts[2].toInt())
        }.toMap()
}
