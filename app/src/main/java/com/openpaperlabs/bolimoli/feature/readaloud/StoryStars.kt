package com.openpaperlabs.bolimoli.feature.readaloud

/** What happened during one read-through of a story. */
data class ReadingStats(
    /** Times a word was heard wrongly. */
    val mistakes: Int = 0,
    /** Kili taps, word break-downs, "hear these sentences" and "I said it!". */
    val helps: Int = 0,
    val activeMillis: Long = 0L
) {
    fun encode(): String = "$mistakes,$helps,$activeMillis"

    companion object {
        fun decode(text: String): ReadingStats {
            val parts = text.split(",")
            return ReadingStats(
                mistakes = parts.getOrNull(0)?.toIntOrNull() ?: 0,
                helps = parts.getOrNull(1)?.toIntOrNull() ?: 0,
                activeMillis = parts.getOrNull(2)?.toLongOrNull() ?: 0L
            )
        }
    }
}

/** Counts mistakes, helps and reading time while an activity is running. */
class StatsRecorder(private val now: () -> Long) {
    private var mistakes = 0
    private var helps = 0
    private var activeMillis = 0L
    private var startedAt: Long? = null

    fun start() {
        if (startedAt == null) startedAt = now()
    }

    fun pause() {
        startedAt?.let { activeMillis += now() - it }
        startedAt = null
    }

    fun mistake() {
        start()
        mistakes++
    }

    fun help() {
        start()
        helps++
    }

    fun reset() {
        mistakes = 0
        helps = 0
        activeMillis = 0L
        startedAt = null
    }

    fun stats(): ReadingStats =
        ReadingStats(mistakes, helps, activeMillis + (startedAt?.let { now() - it } ?: 0L))
}

/** Pure scoring rules, so they are easy to tune and test. */
object StoryStars {
    /** Pasted texts shorter than this earn no stars, so single words cannot be pasted over and over for them. */
    const val MIN_OWN_TEXT_WORDS = 5

    /** One key per distinct pasted text: re-reading it improves the best score, it does not add stars again. */
    fun ownTextKey(words: List<String>): String =
        "own_" + Integer.toHexString(words.joinToString(" ").hashCode())

    private const val SECONDS_PER_WORD = 5
    private const val GRACE_SECONDS = 20

    /** The longest read that does not cost a star. */
    fun timeLimitMillis(wordCount: Int): Long =
        (wordCount * SECONDS_PER_WORD + GRACE_SECONDS) * 1000L

    /**
     * 1-3 stars; finishing always earns at least one.
     * Mistakes and helps are allowed in proportion to story length, then a slow read costs one star.
     */
    fun starsFor(wordCount: Int, stats: ReadingStats): Int {
        val struggles = stats.mistakes + stats.helps
        val accuracy = when {
            struggles <= maxOf(1, wordCount / 10) -> 3
            struggles <= maxOf(3, wordCount / 4) -> 2
            else -> 1
        }
        val slow = stats.activeMillis > timeLimitMillis(wordCount)
        return if (slow) maxOf(1, accuracy - 1) else accuracy
    }

    /** Key in the profile's activity stars. Pack ids such as "hi:story_1" lose their prefix (':' breaks storage). */
    fun activityKey(storyId: String): String = storyId.substringAfter(':')
}
