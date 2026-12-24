package com.openpaperlabs.bolimoli.content

import com.openpaperlabs.bolimoli.core.progress.ActivityKeys
import com.openpaperlabs.bolimoli.core.progress.PathProgress
import com.openpaperlabs.bolimoli.core.progress.ProgressLogic
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Progress saved before words had categories. */
class OldProgressTest {
    private val old = ProgressState(
        starsByUnit = mapOf("hi:unit_c_1" to 3),
        starsByActivity = mapOf("vocab_pack-vocabulary" to 2, "story_1" to 3),
        activityStars = 5,
        completedUnitIds = setOf("hi:unit_c_1"),
        completedActivityKeys = setOf(
            "vocab_pack-vocabulary", "story_1",
            "said_pack-vocabulary_आम", "heard_pack-vocabulary_आम", "said_pack-vocabulary_कमल",
            "said_pack-vocabulary_पुराना"
        )
    )
    private val now = mapOf(
        "आम" to listOf("fruits_vegetables"), "अनार" to listOf("fruits_vegetables"),
        "कमल" to listOf("flowers"), "नदी" to listOf("pack-vocabulary")
    )

    @Test
    fun finishedWordsMoveToTheirCategory() {
        val moved = ProgressLogic.moveOldVocabulary(old, now)
        val keys = moved.completedActivityKeys
        assertTrue(ActivityKeys.wordSaid("fruits_vegetables", "आम") in keys)
        assertTrue(ActivityKeys.wordHeard("fruits_vegetables", "आम") in keys)
        assertTrue(ActivityKeys.wordSaid("flowers", "कमल") in keys)
        assertFalse(ActivityKeys.wordHeard("flowers", "कमल") in keys)
        // A word that is in no category now is kept where it was
        assertTrue("said_pack-vocabulary_पुराना" in keys)
        assertEquals(3, keys.count { it.startsWith("said_") })
    }

    @Test
    fun starsAndFinishedLettersAndStoriesStay() {
        val moved = ProgressLogic.moveOldVocabulary(old, now)
        assertEquals(old.totalStars, moved.totalStars)
        assertEquals(old.starsByUnit, moved.starsByUnit)
        assertEquals(old.starsByActivity, moved.starsByActivity)
        assertEquals(old.completedUnitIds, moved.completedUnitIds)
        assertTrue(PathProgress.activity(moved, ActivityKeys.story("hi:story_1")).done)
        assertTrue(PathProgress.activity(moved, ActivityKeys.vocabulary("pack-vocabulary")).done)
    }

    @Test
    fun aCategoryIsDoneOnlyWhenAllItsWordsWereSaid() {
        val moved = ProgressLogic.moveOldVocabulary(old, now)
        assertTrue(PathProgress.activity(moved, ActivityKeys.vocabulary("flowers")).done)
        assertFalse(PathProgress.activity(moved, ActivityKeys.vocabulary("fruits_vegetables")).done)
    }

    @Test
    fun movingTwiceChangesNothingMore() {
        val once = ProgressLogic.moveOldVocabulary(old, now)
        assertEquals(once, ProgressLogic.moveOldVocabulary(once, now))
    }

    /** Progress saved before packs had categories must come through, for words with and without one. */
    @Test
    fun progressOfTodaysPacksIsUntouched() {
        TestPacks.contents(TestPacks.appFolder).filterNot { it.isTamil }.forEach { content ->
            val words = content.loaded.words.map { it.text }
            val saved = words.fold(ProgressState()) { s, w -> ProgressLogic.recordWordSpoken(s, "pack-vocabulary", w, true, 1L) }
            val loaded = ProgressLogic.moveOldVocabulary(saved, content.categoriesByWord())
            words.filter { w -> content.loaded.words.any { it.text == w && it.category == null } }.forEach {
                assertTrue(ActivityKeys.wordSaid("pack-vocabulary", it) in loaded.completedActivityKeys)
            }
            words.forEach { w ->
                assertTrue(content.categoriesByWord().getValue(w).all { ActivityKeys.wordSaid(it, w) in loaded.completedActivityKeys })
            }
        }
    }
}
