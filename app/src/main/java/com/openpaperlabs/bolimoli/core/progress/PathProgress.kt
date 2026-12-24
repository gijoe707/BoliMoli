package com.openpaperlabs.bolimoli.core.progress

/** Done and quality of one item, or of a group of items, as the child sees it. */
data class ItemProgress(
    val done: Boolean,
    /** 0-3. Only meaningful when [done]. */
    val stars: Int = 0,
    /** False when the current language has nothing to do here. Such a stop is never done and never bounces. */
    val hasWork: Boolean = true
)

/** Keys for finished activities. None may contain ':' or ',', because those separate entries in the star storage. */
object ActivityKeys {
    /** Best score is saved during a test, but the key only counts as done once a whole test was finished. */
    const val QUIZ = "test_knowledge"
    const val OWN_TEXT_PREFIX = "own_"

    private fun local(id: String) = id.substringAfter(':')

    fun story(storyId: String) = local(storyId)
    fun drill(groupId: String) = "drill_" + local(groupId)
    fun words(groupId: String) = "words_" + local(groupId)
    fun vocabulary(categoryId: String) = "vocab_" + local(categoryId)

    /** The word was finished, by microphone or by "I said it!". Kept in the done set only, it adds no stars. */
    fun wordSaid(categoryId: String, word: String) = "said_${local(categoryId)}_$word"

    const val WORD_SAID_PREFIX = "said_"
    const val WORD_HEARD_PREFIX = "heard_"

    fun song(songId: String) = "song_" + local(songId).removePrefix("song_")

    /** An everyday phrase that was said. Kept in the done set only, it adds no stars. */
    fun phrase(phraseId: String) = "phrase_" + local(phraseId).removePrefix("p_")

    /** The word was accepted by the microphone. */
    fun wordHeard(categoryId: String, word: String) = "heard_${local(categoryId)}_$word"
}

/** Works out ticks, group stars, the home path and the bouncing item. */
object PathProgress {
    fun unit(state: ProgressState, unitId: String) =
        ItemProgress(unitId in state.completedUnitIds, state.starsByUnit[unitId] ?: 0)

    fun activity(state: ProgressState, key: String) =
        ItemProgress(key in state.completedActivityKeys, state.starsByActivity[key] ?: 0)

    /** Done only when every item is done; the stars are those of the weakest item. */
    fun group(items: List<ItemProgress>): ItemProgress {
        if (items.isEmpty()) return ItemProgress(done = false, hasWork = false)
        val done = items.all { it.done }
        return ItemProgress(done = done, stars = if (done) items.minOf { it.stars } else 0)
    }

    fun units(state: ProgressState, unitIds: List<String>) = group(unitIds.map { unit(state, it) })

    /** A reading practice group needs both its letters and its words. */
    fun readingGroup(state: ProgressState, groupId: String) = group(
        listOf(
            activity(state, ActivityKeys.drill(groupId)),
            activity(state, ActivityKeys.words(groupId))
        )
    )

    fun ownText(state: ProgressState): ItemProgress {
        val finished = state.completedActivityKeys.filter { it.startsWith(ActivityKeys.OWN_TEXT_PREFIX) }
        return ItemProgress(finished.isNotEmpty(), finished.maxOfOrNull { state.starsByActivity[it] ?: 0 } ?: 0)
    }

    /** The seven stops every language has, in the order they are drawn, and then the optional songs and talk stops. */
    fun stops(
        state: ProgressState,
        vowelIds: List<String>,
        consonantIds: List<String>,
        readingGroupIds: List<String>,
        vocabularyCategoryIds: List<String>,
        storyIds: List<String>,
        hasQuiz: Boolean,
        songIds: List<String> = emptyList(),
        phraseIds: List<String> = emptyList()
    ): List<ItemProgress> = listOf(
        units(state, vowelIds),
        units(state, consonantIds),
        group(readingGroupIds.map { readingGroup(state, it) }),
        group(vocabularyCategoryIds.map { activity(state, ActivityKeys.vocabulary(it)) }),
        group(storyIds.map { activity(state, ActivityKeys.story(it)) }),
        if (hasQuiz) activity(state, ActivityKeys.QUIZ) else group(emptyList()),
        ownText(state),
        group(songIds.map { activity(state, ActivityKeys.song(it)) }),
        group(phraseIds.map { activity(state, ActivityKeys.phrase(it)) })
    )

    /** The item that bounces: the first unfinished one. Null when there is nothing left to do. */
    fun nextUp(items: List<ItemProgress>): Int? =
        items.indexOfFirst { it.hasWork && !it.done }.takeIf { it >= 0 }
}
