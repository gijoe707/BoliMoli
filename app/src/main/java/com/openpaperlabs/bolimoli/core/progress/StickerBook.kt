package com.openpaperlabs.bolimoli.core.progress

import java.time.LocalDate

/**
 * Stickers a child collects by practising: one for every few new lessons, and one from a chest that can be opened
 * once a week. Nothing is bought, and an earned sticker is never taken away.
 */
object StickerBook {
    const val LESSONS_PER_STICKER = 3
    const val CHEST_DAYS = 4

    /** The drawings of [com.openpaperlabs.bolimoli.feature.curriculum.WordIllustration], in the order they are given. */
    val STICKERS = listOf(
        "elephant", "kite", "parrot", "fish", "star", "ball", "frog", "boat", "owl", "sun",
        "tortoise", "squirrel", "ship", "apple", "snail", "swan", "bear", "camel", "goat", "mouse",
        "ant", "fly", "crow", "crane", "wheel", "swing", "bell", "banyan_tree", "mountain", "rain"
    )

    fun earned(state: ProgressState): List<String> =
        STICKERS.take(state.lessonsFinished / LESSONS_PER_STICKER + state.chestWeeks.size)

    /** The Monday of the week that contains [today], which names the week. */
    private fun monday(today: Long): Long = today - (LocalDate.ofEpochDay(today).dayOfWeek.value - 1)

    /** Days of this week on which the child practised. */
    fun activeDays(state: ProgressState, today: Long): Int =
        (monday(today)..today).count { (state.secondsByEpochDay[it] ?: 0) > 0 }

    fun chestOpened(state: ProgressState, today: Long): Boolean = monday(today) in state.chestWeeks

    fun chestReady(state: ProgressState, today: Long): Boolean =
        !chestOpened(state, today) && activeDays(state, today) >= CHEST_DAYS && earned(state).size < STICKERS.size

    fun openChest(state: ProgressState, today: Long): ProgressState =
        if (chestReady(state, today)) state.copy(chestWeeks = state.chestWeeks + monday(today)) else state
}
