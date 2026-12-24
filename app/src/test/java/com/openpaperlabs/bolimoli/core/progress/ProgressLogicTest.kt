package com.openpaperlabs.bolimoli.core.progress

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressLogicTest {

    @Test
    fun testStarsFor_scoringRules() {
        // 0 wrong answers -> 3 stars
        assertEquals(3, ProgressLogic.starsFor(wrongAnswers = 0, usedSelfCheck = false))
        // 1 or 2 wrong answers -> 2 stars
        assertEquals(2, ProgressLogic.starsFor(wrongAnswers = 1, usedSelfCheck = false))
        assertEquals(2, ProgressLogic.starsFor(wrongAnswers = 2, usedSelfCheck = false))
        // 3 or more wrong answers -> 1 star
        assertEquals(1, ProgressLogic.starsFor(wrongAnswers = 3, usedSelfCheck = false))
        // Self-check caps at 2 stars
        assertEquals(2, ProgressLogic.starsFor(wrongAnswers = 0, usedSelfCheck = true))
    }

    @Test
    fun testStreakCalculation() {
        val today = 1000L
        var state = ProgressState()

        // Initial state -> 0 streak
        assertEquals(0, ProgressLogic.displayStreak(state, today))

        // Complete lesson today -> streak 1
        state = ProgressLogic.recordLessonCompleted(state, "unit_a", stars = 3, usedSelfCheck = false, today = today)
        assertEquals(1, ProgressLogic.displayStreak(state, today))

        // Complete lesson next day (today + 1) -> streak 2
        val nextDay = today + 1
        state = ProgressLogic.recordLessonCompleted(state, "unit_aa", stars = 3, usedSelfCheck = false, today = nextDay)
        assertEquals(2, ProgressLogic.displayStreak(state, nextDay))

        // Miss 2 days -> streak resets to 0
        val laterDay = nextDay + 3
        assertEquals(0, ProgressLogic.displayStreak(state, laterDay))

        // Back again -> a new streak, not the old one
        state = ProgressLogic.recordLessonCompleted(state, "unit_i", stars = 3, usedSelfCheck = false, today = laterDay)
        assertEquals(1, ProgressLogic.displayStreak(state, laterDay))
        state = ProgressLogic.addStudySeconds(state, 60, laterDay)
        assertEquals(1, ProgressLogic.displayStreak(state, laterDay))
        state = ProgressLogic.addStudySeconds(state, 60, laterDay + 1)
        assertEquals(2, ProgressLogic.displayStreak(state, laterDay + 1))
    }

    @Test
    fun timeAndGoalSavedPerLanguageBecomeOnePerChild() {
        assertEquals(
            mapOf(1000L to 150, 1001L to 60),
            ProgressLogic.mergeSeconds(listOf(mapOf(1000L to 120), emptyMap(), mapOf(1000L to 30, 1001L to 60)))
        )
        assertEquals(20, ProgressLogic.mergeGoal(listOf(15, 20, 5)))
        assertEquals(15, ProgressLogic.mergeGoal(listOf(15, 15)))
    }

    @Test
    fun testRecordActivityCompleted_updatesStarsAndStreak() {
        val today = 1000L
        var state = ProgressState()

        state = ProgressLogic.recordActivityCompleted(state, "quiz_level_1", starsEarned = 2, today = today)
        assertEquals(2, state.totalStars)
        assertEquals(1, ProgressLogic.displayStreak(state, today))

        // Replaying same activity with better score updates best score
        state = ProgressLogic.recordActivityCompleted(state, "quiz_level_1", starsEarned = 3, today = today)
        assertEquals(3, state.totalStars)
    }

    @Test
    fun testAddStudySeconds_cappingAndMinutesToday() {
        val today = 1000L
        var state = ProgressState()

        // 120 seconds -> 2 minutes
        state = ProgressLogic.addStudySeconds(state, 120, today)
        assertEquals(2, ProgressLogic.minutesToday(state, today))

        // Exceeding MAX_LESSON_VISIT_SECONDS (600s = 10 mins) gets capped
        state = ProgressLogic.addStudySeconds(state, 1200, today)
        // 120 + 600 = 720 seconds -> 12 minutes
        assertEquals(12, ProgressLogic.minutesToday(state, today))
    }

    private val day = 1000L
    private fun lesson(state: ProgressState, id: String, stars: Int = 3, selfCheck: Boolean = false) =
        ProgressLogic.recordLessonCompleted(state, id, stars, selfCheck, day)

    @Test
    fun savedFormKeepsSelfCheckLessonAndActivity() {
        for (language in listOf("ta", "hi")) {
            val unitId = if (language == "ta") "unit_a" else "hi:a"
            val key = ActivityKeys.story("$language:story_1")
            var state = lesson(ProgressState(), unitId, stars = 2, selfCheck = true)
            state = ProgressLogic.recordActivityCompleted(state, key, 3, day)

            val savedStars = ProgressLogic.encodeStars(state.starsByUnit.mapKeys { ProgressIds.strip(it.key, language) })
            val savedDone = state.completedUnitIds.map { ProgressIds.strip(it, language) }
            val savedActivities = ProgressLogic.encodeStars(state.starsByActivity)

            val stars = ProgressLogic.decodeStars(savedStars).mapKeys { ProgressIds.restoreUnitId(it.key, language) }
            val done = savedDone.map { ProgressIds.restoreUnitId(it, language) }.toSet()
            val activities = ProgressLogic.decodeStars(savedActivities)
            assertEquals(state.starsByUnit, stars)
            assertEquals(state.completedUnitIds, done)
            assertEquals(state.starsByActivity, activities)
            assertEquals(
                state.completedActivityKeys,
                ProgressLogic.restoreCompletedActivities(state.completedActivityKeys, activities)
            )
            assertTrue(PathProgress.unit(state, unitId).done)
        }
    }

    @Test
    fun olderSavesTickScoredActivitiesButNotTheQuiz() {
        val stars = mapOf("story_1" to 2, ActivityKeys.QUIZ to 3, "story_2" to 0)
        assertEquals(setOf("story_1"), ProgressLogic.restoreCompletedActivities(emptySet(), stars))
    }

    @Test
    fun groupNeedsEveryItemAndTakesTheWeakestStars() {
        var state = lesson(ProgressState(), "a")
        assertEquals(ItemProgress(done = false), PathProgress.units(state, listOf("a", "b")))
        state = lesson(state, "b", stars = 2, selfCheck = true)
        assertEquals(ItemProgress(done = true, stars = 2), PathProgress.units(state, listOf("a", "b")))
        // A worse replay changes nothing
        assertEquals(state, lesson(state, "b", stars = 1, selfCheck = true))
    }

    @Test
    fun quizIsDoneOnlyWhenFinished() {
        var state = ProgressLogic.recordActivityCompleted(ProgressState(), ActivityKeys.QUIZ, 2, day, finished = false)
        assertFalse(PathProgress.activity(state, ActivityKeys.QUIZ).done)
        state = ProgressLogic.recordActivityCompleted(state, ActivityKeys.QUIZ, 2, day)
        assertTrue(PathProgress.activity(state, ActivityKeys.QUIZ).done)
    }

    @Test
    fun readingGroupNeedsLettersAndWords() {
        var state = ProgressLogic.recordActivityCompleted(ProgressState(), ActivityKeys.drill("g"), 3, day)
        assertFalse(PathProgress.readingGroup(state, "g").done)
        state = ProgressLogic.recordActivityCompleted(state, ActivityKeys.words("g"), 2, day)
        assertEquals(ItemProgress(done = true, stars = 2), PathProgress.readingGroup(state, "g"))
    }

    @Test
    fun spokenWordIsRememberedWithoutAddingStars() {
        val state = ProgressLogic.recordWordSpoken(ProgressState(), "days", "சனி", heardByMicrophone = false, today = day)
        assertEquals(setOf(ActivityKeys.wordSaid("days", "சனி")), state.completedActivityKeys)
        assertEquals(0, state.totalStars)
    }

    @Test
    fun bounceIsTheFirstUnfinishedItem() {
        val done = ItemProgress(done = true, stars = 3)
        val open = ItemProgress(done = false)
        val empty = ItemProgress(done = false, hasWork = false)
        assertEquals(0, PathProgress.nextUp(listOf(open, open)))
        assertEquals(0, PathProgress.nextUp(listOf(open, done, empty, open)))
        assertEquals(2, PathProgress.nextUp(listOf(done, empty, open, done, open)))
        assertEquals(0, PathProgress.nextUp(listOf(open, done)))
        assertEquals(null, PathProgress.nextUp(listOf(done, empty)))
    }
}
