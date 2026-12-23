package com.openpaperlabs.bolimoli.feature.readaloud

import org.junit.Assert.assertEquals
import org.junit.Test

class StoryStarsTest {
    private fun stars(mistakes: Int = 0, helps: Int = 0, seconds: Long = 60) =
        StoryStars.starsFor(25, ReadingStats(mistakes, helps, seconds * 1000))

    @Test
    fun mistakesAndHelpsShareOneAllowance() {
        assertEquals(3, stars(mistakes = 1, helps = 1))
        assertEquals(2, stars(mistakes = 2, helps = 1))
        assertEquals(1, stars(mistakes = 4, helps = 3))
    }

    @Test
    fun slowReadingCostsOneStarButNeverTheLast() {
        assertEquals(2, stars(seconds = 200))
        assertEquals(1, stars(mistakes = 20, seconds = 200))
    }

    @Test
    fun selfCheckNeverEarnsThreeStarsAndSurvivesSaving() {
        val stats = ReadingStats(helps = 1, activeMillis = 60_000, selfChecks = 1)
        assertEquals(2, StoryStars.starsFor(25, stats))
        assertEquals(stats, ReadingStats.decode(stats.encode()))
    }

    @Test
    fun packStoryKeysDropTheLanguagePrefix() {
        assertEquals("story_1", StoryStars.activityKey("hi:story_1"))
        assertEquals("story_fox_grapes", StoryStars.activityKey("story_fox_grapes"))
    }
}
