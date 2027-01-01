package com.openpaperlabs.bolimoli.core.print

import kotlin.random.Random

/** What goes on the printed pages. Kept apart from the drawing so it can be tested. */
object WorksheetPlan {
    const val LETTERS = 6
    const val GRID_COLUMNS = 6
    const val GRID_ROWS = 8

    /** Letters that need practice first, then letters not learned yet, then any. */
    fun letters(needPractice: List<String>, notStarted: List<String>, all: List<String>, count: Int = LETTERS): List<String> =
        (needPractice + notStarted + all).distinct().take(count)

    /**
     * The find-and-circle grid: [target] several times among [others].
     * The same [seed] gives the same sheet, so printing again does not change it.
     */
    fun findGrid(target: String, others: List<String>, seed: Int): List<String> {
        val size = GRID_COLUMNS * GRID_ROWS
        val wrong = others.filter { it != target }.distinct()
        val targets = if (wrong.isEmpty()) size else size / 4
        val random = Random(seed)
        return (List(targets) { target } + List(size - targets) { wrong.random(random) }).shuffled(random)
    }

    private val MILESTONES = listOf(5, 10, 25, 50, 100, 200)

    /** The highest milestone reached with [learned] letters, or null before the first. */
    fun milestone(learned: Int, total: Int): Int? =
        if (total > 0 && learned >= total) total else MILESTONES.lastOrNull { learned >= it && it < total }
}
