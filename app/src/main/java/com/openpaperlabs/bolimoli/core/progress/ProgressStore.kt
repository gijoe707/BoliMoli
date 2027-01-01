package com.openpaperlabs.bolimoli.core.progress

import android.content.Context
import android.content.SharedPreferences
import com.openpaperlabs.bolimoli.core.language.LanguageIds
import java.io.File
import com.openpaperlabs.bolimoli.core.language.VocabularyCategoryIds
import java.time.LocalDate

/**
 * Everything the app knows about ONE child's real progress. A new profile starts at zero:
 * no stars, no streak, no completed letters.
 */
data class ProgressState(
    /** Best stars (1-3) earned in each lesson. Replaying a lesson can only improve it, never add more. */
    val starsByUnit: Map<String, Int> = emptyMap(),
    /** Best stars earned in non-lesson activities (e.g. test_your_knowledge, vocabulary_speech, story_1). */
    val starsByActivity: Map<String, Int> = emptyMap(),
    val activityStars: Int = 0,
    /** Consecutive days with at least one finished lesson or activity, as of [lastActiveEpochDay]. */
    val streakDays: Int = 0,
    val lastActiveEpochDay: Long = NEVER,
    /** Every lesson the child finished (including ones finished with the "I said it" self-check). */
    val completedUnitIds: Set<String> = emptySet(),
    /** Finished activities. Separate from the stars, because a quiz has a score before it is finished. */
    val completedActivityKeys: Set<String> = emptySet(),
    /** Lessons finished without the self-check button. Kept for old saves; nothing shown to the child uses it. */
    val genuineCompletedUnitIds: Set<String> = emptySet(),
    /** Questions answered in each letter's lessons, and how many of those answers were right. */
    val attemptsByUnit: Map<String, Int> = emptyMap(),
    val correctByUnit: Map<String, Int> = emptyMap(),
    /** Seconds spent inside lessons and activities in every language, per epoch day. Only recent days are kept. */
    val secondsByEpochDay: Map<Long, Int> = emptyMap(),
    /** What a grown-up promised this child, if anything. */
    val lessonGoal: LessonGoal? = null,
    /** One goal per child, whichever language is practised. */
    val dailyGoalMinutes: Int = DEFAULT_GOAL_MINUTES,
    /** Missed letters by unit id, and missed quiz words by their text, waiting to be practised again. */
    val letterReviews: Map<String, Review> = emptyMap(),
    val wordReviews: Map<String, Review> = emptyMap(),
    /** Lessons finished for the first time, in every language, and the weeks whose chest was opened. */
    val lessonsFinished: Int = 0,
    val chestWeeks: Set<Long> = emptySet(),
    /** Words a minute in stories of this language, see [ReadingPace]. */
    val readingPace: Map<Long, ReadingPace.Day> = emptyMap()
) {
    /** Total stars shown in the header: the sum of the best result of every lesson and activity. */
    val totalStars: Int get() = starsByUnit.values.sum() + activityStars

    companion object {
        const val NEVER = -1L
        const val DEFAULT_GOAL_MINUTES = 15
        val GOAL_CHOICES = listOf(5, 10, 15, 20)
    }
}

/** Pure functions over [ProgressState] so the rules can be unit tested without Android. */
object ProgressLogic {
    private const val KEEP_DAYS = 14
    private const val CLOCK_SLACK_DAYS = 2

    /** One lesson visit never counts for more than this, so a lesson left open in the background doesn't inflate the time. */
    const val MAX_LESSON_VISIT_SECONDS = 10 * 60

    fun today(): Long = LocalDate.now().toEpochDay()

    /**
     * Stars for a finished lesson:
     *  3 = no wrong answers, 2 = one or two wrong answers, 1 = more than that.
     * Using the "I said it" self-check caps the result at 2 stars.
     */
    fun starsFor(wrongAnswers: Int, usedSelfCheck: Boolean): Int {
        val fromAnswers = when {
            wrongAnswers <= 0 -> 3
            wrongAnswers <= 2 -> 2
            else -> 1
        }
        return if (usedSelfCheck) minOf(fromAnswers, 2) else fromAnswers
    }

    /** The streak to show: it is only alive if the child was active today or yesterday. */
    fun displayStreak(state: ProgressState, today: Long): Int {
        if (state.lastActiveEpochDay == ProgressState.NEVER) return 0
        return if (today - state.lastActiveEpochDay <= 1) state.streakDays else 0
    }

    /** Counts today as active. After a missed day the streak starts again at 1. */
    fun touchActive(state: ProgressState, today: Long): ProgressState {
        if (state.lastActiveEpochDay == today) {
            return state.copy(streakDays = maxOf(state.streakDays, 1))
        }
        val sinceLast = today - state.lastActiveEpochDay
        if (state.lastActiveEpochDay != ProgressState.NEVER && sinceLast < 0) {
            // The clock moved back (travel, or a wrong date put right): that earns no day and loses none
            val days = maxOf(state.streakDays, 1)
            // After a long jump the saved day was the wrong one, and waiting for it would stop the streak
            return if (sinceLast < -CLOCK_SLACK_DAYS) state.copy(streakDays = days, lastActiveEpochDay = today)
            else state.copy(streakDays = days)
        }
        val newStreak = if (state.lastActiveEpochDay != ProgressState.NEVER && sinceLast == 1L) state.streakDays + 1 else 1
        return state.copy(
            streakDays = newStreak,
            lastActiveEpochDay = today
        )
    }

    fun recordLessonCompleted(
        state: ProgressState,
        unitId: String,
        stars: Int,
        usedSelfCheck: Boolean,
        today: Long
    ): ProgressState {
        val touched = touchActive(state, today)
        val bestStars = maxOf(touched.starsByUnit[unitId] ?: 0, stars.coerceIn(1, 3))
        return touched.copy(
            starsByUnit = touched.starsByUnit + (unitId to bestStars),
            lessonsFinished =
                if (unitId in touched.completedUnitIds) touched.lessonsFinished else touched.lessonsFinished + 1,
            completedUnitIds = touched.completedUnitIds + unitId,
            genuineCompletedUnitIds =
                if (usedSelfCheck) touched.genuineCompletedUnitIds else touched.genuineCompletedUnitIds + unitId
        )
    }

    /** Adds the answers of one lesson visit to a letter's record. */
    fun recordAnswers(state: ProgressState, unitId: String, correct: Int, wrong: Int): ProgressState {
        if (correct + wrong <= 0) return state
        return state.copy(
            attemptsByUnit = state.attemptsByUnit + (unitId to (state.attemptsByUnit[unitId] ?: 0) + correct + wrong),
            correctByUnit = state.correctByUnit + (unitId to (state.correctByUnit[unitId] ?: 0) + correct)
        )
    }

    fun recordActivityCompleted(
        state: ProgressState,
        activityKey: String,
        starsEarned: Int,
        today: Long,
        /** False for a score saved part-way: the stars count, the activity does not become done. */
        finished: Boolean = true
    ): ProgressState {
        val touched = touchActive(state, today)
        val currentBest = touched.starsByActivity[activityKey] ?: 0
        val newBest = maxOf(currentBest, starsEarned.coerceIn(0, 3))
        val diff = newBest - currentBest
        return touched.copy(
            starsByActivity = touched.starsByActivity + (activityKey to newBest),
            activityStars = touched.activityStars + diff,
            completedActivityKeys =
                if (finished) touched.completedActivityKeys + activityKey else touched.completedActivityKeys
        )
    }

    fun recordPhraseSaid(state: ProgressState, phraseId: String, today: Long): ProgressState {
        val touched = touchActive(state, today)
        return touched.copy(completedActivityKeys = touched.completedActivityKeys + ActivityKeys.phrase(phraseId))
    }

    /** Remembers one spoken vocabulary word. Self-check finishes the word but never counts as heard. */
    fun recordWordSpoken(
        state: ProgressState,
        categoryId: String,
        word: String,
        heardByMicrophone: Boolean,
        today: Long
    ): ProgressState {
        val touched = touchActive(state, today)
        val keys = buildSet {
            add(ActivityKeys.wordSaid(categoryId, word))
            if (heardByMicrophone) add(ActivityKeys.wordHeard(categoryId, word))
        }
        return touched.copy(completedActivityKeys = touched.completedActivityKeys + keys)
    }

    /**
     * Saves from before the done set existed only have stars. Those were awarded at the end of an activity,
     * except for the quiz, which was scored after every word.
     */
    fun restoreCompletedActivities(saved: Set<String>, stars: Map<String, Int>): Set<String> =
        saved + stars.filter { (key, value) -> value > 0 && key != ActivityKeys.QUIZ }.keys

    /**
     * Pack words used to be in one common category. This moves "said" and "heard" words to the categories they are in
     * now, so no finished word is lost. A category in which every word was already said is finished too; it gets no
     * new stars, and the stars of the old category stay in the total.
     *
     * @param categoriesByWord the categories each word of the language is in now
     */
    fun moveOldVocabulary(state: ProgressState, categoriesByWord: Map<String, List<String>>): ProgressState {
        val common = VocabularyCategoryIds.COMMON
        var keys = state.completedActivityKeys
        val touched = mutableSetOf<String>()
        for (prefix in listOf(ActivityKeys.WORD_SAID_PREFIX, ActivityKeys.WORD_HEARD_PREFIX)) {
            val old = "$prefix${common}_"
            keys.filter { it.startsWith(old) }.forEach { key ->
                val word = key.removePrefix(old)
                val homes = categoriesByWord[word].orEmpty()
                if (homes.isNotEmpty() && common !in homes) {
                    keys = keys - key + homes.map { "$prefix${it}_$word" }
                    touched += homes
                }
            }
        }
        if (touched.isEmpty()) return state
        val words = categoriesByWord.flatMap { (word, homes) -> homes.map { it to word } }.groupBy({ it.first }, { it.second })
        val finished = touched.filter { id -> words.getValue(id).all { ActivityKeys.wordSaid(id, it) in keys } }
        return state.copy(completedActivityKeys = keys + finished.map(ActivityKeys::vocabulary))
    }

    fun addStudySeconds(state: ProgressState, seconds: Int, today: Long): ProgressState {
        val capped = seconds.coerceAtMost(MAX_LESSON_VISIT_SECONDS)
        if (capped <= 0) return state
        val updated = (state.secondsByEpochDay + (today to ((state.secondsByEpochDay[today] ?: 0) + capped)))
            .filterKeys { it > today - KEEP_DAYS }
        return touchActive(state.copy(secondsByEpochDay = updated), today)
    }

    fun minutesToday(state: ProgressState, today: Long): Int =
        (state.secondsByEpochDay[today] ?: 0) / 60

    /** Minutes for Monday..Sunday of the week that contains [today]. */
    fun weeklyMinutes(state: ProgressState, today: Long): List<Int> {
        val dayOfWeek = LocalDate.ofEpochDay(today).dayOfWeek.value // Monday = 1
        val monday = today - (dayOfWeek - 1)
        return (0..6).map { (state.secondsByEpochDay[monday + it] ?: 0) / 60 }
    }

    /** Time used to be saved per language. One child's day is the sum of all languages. */
    fun mergeSeconds(perLanguage: List<Map<Long, Int>>): Map<Long, Int> =
        perLanguage.flatMap { it.entries }.groupBy({ it.key }, { it.value }).mapValues { (_, seconds) -> seconds.sum() }

    /** The goal used to be saved per language. The first one a parent changed counts. */
    fun mergeGoal(perLanguage: List<Int>): Int =
        perLanguage.firstOrNull { it != ProgressState.DEFAULT_GOAL_MINUTES } ?: ProgressState.DEFAULT_GOAL_MINUTES

    // --- Storage format ---

    fun encodeSeconds(map: Map<Long, Int>): String =
        map.entries.joinToString(",") { "${it.key}:${it.value}" }

    fun decodeSeconds(text: String): Map<Long, Int> =
        text.split(",")
            .mapNotNull { part ->
                val pieces = part.split(":")
                val day = pieces.getOrNull(0)?.toLongOrNull()
                val seconds = pieces.getOrNull(1)?.toIntOrNull()
                if (day != null && seconds != null) day to seconds else null
            }
            .toMap()

    // ',' and ':' separate entries, so inside an id they are written as %2C and %3A
    private fun escape(id: String) = id.replace("%", "%25").replace(",", "%2C").replace(":", "%3A")
    private fun unescape(id: String) = id.replace("%2C", ",").replace("%3A", ":").replace("%25", "%")

    fun encodeStars(map: Map<String, Int>): String =
        map.entries.joinToString(",") { "${escape(it.key)}:${it.value}" }

    fun decodeStars(text: String): Map<String, Int> =
        decodeCounts(text).mapValues { (_, stars) -> stars.coerceIn(0, 3) }

    /** Counts are saved the way stars are, without the limit of three. */
    fun decodeCounts(text: String): Map<String, Int> =
        text.split(",")
            .mapNotNull { part ->
                val pieces = part.split(":")
                val unitId = pieces.getOrNull(0)?.takeIf { it.isNotBlank() }?.let(::unescape)
                val stars = pieces.getOrNull(1)?.toIntOrNull()
                if (unitId != null && stars != null) unitId to stars else null
            }
            .toMap()
}

/** Ids are saved without their "xx:" prefix, because ':' separates id and stars in the saved text. */
internal object ProgressIds {
    fun strip(id: String, languageId: String): String = id.removePrefix("$languageId:")

    /** Pack lesson ids get their prefix back. Built-in Tamil ids never had one. */
    fun restoreUnitId(id: String, languageId: String): String = when {
        languageId == "ta" -> strip(id, languageId)
        id.contains(':') -> id
        else -> "$languageId:$id"
    }
}

/**
 * Saves and loads one profile's [ProgressState] on the device so progress survives closing the app.
 * Every profile has its own files, so nothing mixes between children: one per language for stars and ticks, and a
 * shared one for the streak, the practice time and the daily goal.
 */
class ProgressStore(context: Context, private val profileId: String, private val languageId: String = "ta") {
    private val appContext = context.applicationContext
    private val prefs = prefsFor(appContext, profileId, languageId)
    private val sharedPrefs = sharedPrefsFor(appContext, profileId)

    fun load(): ProgressState {
        val activityMap = ProgressLogic.decodeStars(prefs.getString(KEY_ACTIVITY_STARS, "") ?: "")
        // Pack lesson ids are saved without their "xx:" prefix, so it is put back here. Built-in Tamil ids and
        // activity keys never had one; adding it made letters lose their ticks and replays count stars twice.
        fun restoreUnitId(id: String): String = ProgressIds.restoreUnitId(id, languageId)
        val stars = ProgressLogic.decodeStars(prefs.getString(KEY_STARS, "") ?: "")
            .mapKeys { (id, _) -> restoreUnitId(id) }
        val completed = (prefs.getStringSet(KEY_COMPLETED, null)?.map { restoreUnitId(it) }?.toSet() ?: emptySet())
        val genuine = (prefs.getStringSet(KEY_GENUINE, null)?.map { restoreUnitId(it) }?.toSet() ?: emptySet())
        // Until the first save after the update, time and goal are still in the files of the languages
        val oldFiles = if (sharedPrefs.contains(KEY_GOAL)) emptyList() else languageFiles(appContext, profileId)
        val activity = activityMap.mapKeys { (id, _) -> ProgressIds.strip(id, languageId) }
        return ProgressState(
            starsByUnit = stars,
            starsByActivity = activity,
            activityStars = activity.values.sum(),
            streakDays = sharedPrefs.getInt(KEY_STREAK, 0),
            // Saves from before stickers count the lessons of the language that is open
            lessonsFinished = sharedPrefs.getInt(KEY_LESSONS_FINISHED, completed.size),
            chestWeeks = sharedPrefs.getStringSet(KEY_CHEST_WEEKS, null).orEmpty().mapNotNull { it.toLongOrNull() }.toSet(),
            lastActiveEpochDay = sharedPrefs.getLong(KEY_LAST_ACTIVE, ProgressState.NEVER),
            completedUnitIds = completed,
            completedActivityKeys = ProgressLogic.restoreCompletedActivities(
                prefs.getStringSet(KEY_COMPLETED_ACTIVITIES, null)?.toSet() ?: emptySet(),
                activity
            ),
            genuineCompletedUnitIds = genuine,
            attemptsByUnit = loadCounts(KEY_ATTEMPTS),
            correctByUnit = loadCounts(KEY_CORRECT),
            letterReviews = ReviewSchedule.decode(loadCounts(KEY_LETTER_REVIEWS)),
            wordReviews = ReviewSchedule.decode(
                ProgressLogic.decodeCounts(prefs.getString(KEY_WORD_REVIEWS, "") ?: "")
            ),
            readingPace = ReadingPace.decode(prefs.getString(KEY_PACE, "") ?: ""),
            lessonGoal = sharedPrefs.getInt(KEY_LESSON_TARGET, 0).takeIf { it > 0 }?.let { target ->
                LessonGoal(target, sharedPrefs.getInt(KEY_LESSON_START, 0), sharedPrefs.getString(KEY_REWARD, "").orEmpty())
            },
            secondsByEpochDay =
                if (oldFiles.isEmpty()) ProgressLogic.decodeSeconds(sharedPrefs.getString(KEY_SECONDS, "") ?: "")
                else ProgressLogic.mergeSeconds(
                    oldFiles.map { ProgressLogic.decodeSeconds(it.getString(KEY_SECONDS, "") ?: "") }
                ),
            dailyGoalMinutes =
                if (oldFiles.isEmpty()) sharedPrefs.getInt(KEY_GOAL, ProgressState.DEFAULT_GOAL_MINUTES)
                else ProgressLogic.mergeGoal(
                    oldFiles.map { it.getInt(KEY_GOAL, ProgressState.DEFAULT_GOAL_MINUTES) }
                )
        )
    }

    private fun loadCounts(key: String): Map<String, Int> =
        ProgressLogic.decodeCounts(prefs.getString(key, "") ?: "")
            .mapKeys { (id, _) -> ProgressIds.restoreUnitId(id, languageId) }

    private fun encodeCounts(counts: Map<String, Int>): String =
        ProgressLogic.encodeStars(counts.mapKeys { (id, _) -> ProgressIds.strip(id, languageId) })

    fun save(state: ProgressState) {
        prefs.edit()
            .putString(KEY_STARS, ProgressLogic.encodeStars(state.starsByUnit.mapKeys { (id, _) -> ProgressIds.strip(id, languageId) }))
            .putString(KEY_ACTIVITY_STARS, ProgressLogic.encodeStars(state.starsByActivity.mapKeys { (id, _) -> ProgressIds.strip(id, languageId) }))
            .putStringSet(KEY_COMPLETED, state.completedUnitIds.map { ProgressIds.strip(it, languageId) }.toMutableSet())
            .putStringSet(KEY_GENUINE, state.genuineCompletedUnitIds.map { ProgressIds.strip(it, languageId) }.toMutableSet())
            .putStringSet(KEY_COMPLETED_ACTIVITIES, state.completedActivityKeys.toMutableSet())
            .putString(KEY_ATTEMPTS, encodeCounts(state.attemptsByUnit))
            .putString(KEY_CORRECT, encodeCounts(state.correctByUnit))
            .putString(KEY_LETTER_REVIEWS, encodeCounts(ReviewSchedule.encode(state.letterReviews)))
            .putString(KEY_WORD_REVIEWS, ProgressLogic.encodeStars(ReviewSchedule.encode(state.wordReviews)))
            .putString(KEY_PACE, ReadingPace.encode(state.readingPace))
            .apply()
        sharedPrefs.edit()
            .putInt(KEY_STREAK, state.streakDays)
            .putInt(KEY_LESSONS_FINISHED, state.lessonsFinished)
            .putStringSet(KEY_CHEST_WEEKS, state.chestWeeks.map { it.toString() }.toMutableSet())
            .putLong(KEY_LAST_ACTIVE, state.lastActiveEpochDay)
            .putString(KEY_SECONDS, ProgressLogic.encodeSeconds(state.secondsByEpochDay))
            .putInt(KEY_GOAL, state.dailyGoalMinutes)
            .putInt(KEY_LESSON_TARGET, state.lessonGoal?.target ?: 0)
            .putInt(KEY_LESSON_START, state.lessonGoal?.start ?: 0)
            .putString(KEY_REWARD, state.lessonGoal?.reward.orEmpty())
            .apply()
    }

    companion object {
        /** The single file the app used before profiles existed. */
        private const val LEGACY_PREFS_NAME = "phonics_progress"
        private const val LEGACY_KEY_MUSIC_ENABLED = "music_enabled"

        private const val KEY_STARS = "stars_by_unit"
        private const val KEY_ACTIVITY_STARS = "stars_by_activity"
        private const val KEY_STREAK = "streak_days"
        private const val KEY_LESSONS_FINISHED = "lessons_finished"
        private const val KEY_CHEST_WEEKS = "chest_weeks"
        private const val KEY_LAST_ACTIVE = "last_active_epoch_day"
        private const val KEY_COMPLETED = "completed_unit_ids"
        private const val KEY_GENUINE = "genuine_completed_unit_ids"
        private const val KEY_COMPLETED_ACTIVITIES = "completed_activity_keys"
        private const val KEY_SECONDS = "seconds_by_day"
        private const val KEY_GOAL = "daily_goal_minutes"
        private const val KEY_LESSON_TARGET = "lesson_goal_target"
        private const val KEY_LESSON_START = "lesson_goal_start"
        private const val KEY_REWARD = "lesson_goal_reward"
        private const val KEY_ATTEMPTS = "attempts_by_unit"
        private const val KEY_LETTER_REVIEWS = "letter_reviews"
        private const val KEY_WORD_REVIEWS = "word_reviews"
        private const val KEY_CORRECT = "correct_by_unit"
        private const val KEY_PACE = "reading_pace"

        private fun fileName(profileId: String, languageId: String) = "${LEGACY_PREFS_NAME}_${profileId}_$languageId"

        private fun prefsFor(context: Context, profileId: String, languageId: String = "ta"): SharedPreferences =
            context.applicationContext.getSharedPreferences(fileName(profileId, languageId), Context.MODE_PRIVATE)

        /** Only the files that exist: opening one that does not would create it. */
        private fun languageFiles(context: Context, profileId: String): List<SharedPreferences> {
            val folder = File(context.applicationContext.dataDir, "shared_prefs")
            return LanguageIds.learningOrder
                .filter { File(folder, "${fileName(profileId, it)}.xml").exists() }
                .map { prefsFor(context, profileId, it) }
        }

        private fun sharedPrefsFor(context: Context, profileId: String): SharedPreferences =
            context.applicationContext.getSharedPreferences(
                "${LEGACY_PREFS_NAME}_${profileId}_shared",
                Context.MODE_PRIVATE
            )

        /** Erases everything saved for a deleted profile. */
        fun delete(context: Context, profileId: String) {
            val app = context.applicationContext
            (LanguageIds.learningOrder + "shared").forEach { app.deleteSharedPreferences(fileName(profileId, it)) }
        }

        /** The parent's music switch as it was saved before it became a device-wide setting. */
        /** The progress saved before there were profiles. */
        fun deleteLegacy(context: Context) {
            context.applicationContext.deleteSharedPreferences(LEGACY_PREFS_NAME)
        }

        fun legacyMusicEnabled(context: Context): Boolean =
            context.applicationContext
                .getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(LEGACY_KEY_MUSIC_ENABLED, true)

        /**
         * Copies the progress saved before profiles existed into [profileId]. The old file is left
         * untouched. Called once, for the first profile ever created.
         */
        fun copyLegacyInto(context: Context, profileId: String) {
            val legacy = context.applicationContext
                .getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
            val editor = prefsFor(context, profileId).edit()
            for ((key, value) in legacy.all) {
                if (key == LEGACY_KEY_MUSIC_ENABLED) continue
                when (value) {
                    is String -> editor.putString(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                }
            }
            editor.apply()
        }
    }
}
