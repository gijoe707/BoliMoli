package com.openpaperlabs.bolimoli.core.progress

/** A grown-up's promise to one child: so many lessons, then the reward. [start] is the lessons finished before it. */
data class LessonGoal(val target: Int, val start: Int, val reward: String) {
    fun done(lessonsFinished: Int): Int = (lessonsFinished - start).coerceIn(0, target)
}

object Goals {
    val LESSON_TARGETS = listOf(3, 5, 10)
    val TOGETHER_MINUTES = listOf(30, 60, 120)

    /** Minutes all the children practised in the seven days ending [today]. */
    fun togetherMinutes(secondsByDayOfEachChild: List<Map<Long, Int>>, today: Long): Int =
        secondsByDayOfEachChild.sumOf { days -> (today - 6..today).sumOf { days[it] ?: 0 } } / 60
}
