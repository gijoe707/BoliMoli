package com.openpaperlabs.bolimoli.core.curriculum

/**
 * A short check of where a child might start. Letters spread across the alphabet are asked in
 * teaching order, and it stops after two misses in a row. It only suggests: nothing is marked learned.
 */
object Placement {
    const val QUESTIONS = 10
    private const val MISSES_TO_STOP = 2
    private const val SUGGESTIONS = 3

    /** Positions of the letters to ask, spread evenly over [size] and starting with the first. */
    fun sample(size: Int, count: Int = QUESTIONS): List<Int> =
        if (size <= count) (0 until size).toList() else List(count) { it * size / count }

    /** [answers] holds whether each asked letter was known, in order. */
    fun isOver(answers: List<Boolean>, asked: Int): Boolean =
        answers.size >= asked ||
            (answers.size >= MISSES_TO_STOP && answers.takeLast(MISSES_TO_STOP).none { it })

    /** Just after the last letter known before the first miss, so nothing in between is skipped. */
    fun startAt(sample: List<Int>, answers: List<Boolean>): Int {
        val miss = answers.indexOf(false)
        val knownUpTo = if (miss < 0) answers.size - 1 else miss - 1
        return if (knownUpTo < 0) 0 else sample[knownUpTo] + 1
    }

    /** The lessons to open next: the first unfinished ones from [startAt], or before it when none follow. */
    fun suggest(unitIds: List<String>, startAt: Int, completed: Set<String>): List<String> {
        val ahead = unitIds.drop(startAt).filter { it !in completed }
        return ahead.ifEmpty { unitIds.filter { it !in completed } }.take(SUGGESTIONS)
    }
}
