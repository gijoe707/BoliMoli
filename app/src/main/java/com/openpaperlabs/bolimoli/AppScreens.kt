package com.openpaperlabs.bolimoli

import com.openpaperlabs.bolimoli.feature.parent.GoalStatus
import com.openpaperlabs.bolimoli.core.progress.ProgressStore
import com.openpaperlabs.bolimoli.core.progress.Goals
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.openpaperlabs.bolimoli.feature.games.GamesScreen
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.core.curriculum.LessonCategories
import com.openpaperlabs.bolimoli.core.progress.ActivityKeys
import com.openpaperlabs.bolimoli.core.progress.ItemProgress
import com.openpaperlabs.bolimoli.core.progress.ProgressLogic
import com.openpaperlabs.bolimoli.core.progress.StickerBook
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.core.progress.ReviewSchedule
import com.openpaperlabs.bolimoli.feature.curriculum.ConsonantFamilyScreen
import com.openpaperlabs.bolimoli.feature.curriculum.ConsonantsScreen
import com.openpaperlabs.bolimoli.feature.curriculum.LanguageContent
import com.openpaperlabs.bolimoli.feature.curriculum.LearningPathScreen
import com.openpaperlabs.bolimoli.feature.curriculum.TodayCard
import com.openpaperlabs.bolimoli.feature.curriculum.LessonScreen
import com.openpaperlabs.bolimoli.feature.curriculum.ReadingPracticeScreen
import com.openpaperlabs.bolimoli.feature.curriculum.TestYourKnowledgeScreen
import com.openpaperlabs.bolimoli.feature.curriculum.VocabularySpeechScreen
import com.openpaperlabs.bolimoli.feature.curriculum.VowelsScreen
import com.openpaperlabs.bolimoli.feature.licenses.LicensesScreen
import com.openpaperlabs.bolimoli.feature.onboarding.OnboardingScreen
import com.openpaperlabs.bolimoli.feature.parent.ParentDashboardScreen
import com.openpaperlabs.bolimoli.feature.profile.ProfileSelectScreen
import com.openpaperlabs.bolimoli.feature.readaloud.CustomTextReaderScreen
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAloudScreen
import com.openpaperlabs.bolimoli.feature.readaloud.ReadingStats
import com.openpaperlabs.bolimoli.feature.settings.SettingsScreen
import com.openpaperlabs.bolimoli.feature.songs.SongsScreen
import com.openpaperlabs.bolimoli.feature.talk.TalkScreen
import com.openpaperlabs.bolimoli.ui.nav.languageName

/** The screen that [AppStateHolder.currentScreen] names. */
@Composable
fun AppScreenContent(
    app: AppStateHolder,
    content: LanguageContent,
    // The state itself: a callback kept by a screen must add to what is saved now, not to an older copy
    progressState: State<ProgressState>,
    commit: (ProgressState) -> Unit,
    awardStars: (activityKey: String, stars: Int) -> Unit,
    recordPace: (words: Int, millis: Long) -> Unit,
    stopProgress: List<ItemProgress>,
    hiddenScreens: Set<AppScreen>,
    innerPadding: PaddingValues
) {
    var currentScreen by app::currentScreen
    var customDraftText by app::customDraftText
    var customReadingText by app::customReadingText
    var customReadingPosition by app::customReadingPosition
    var customReadingStats by app::customReadingStats
    var storyReadingPosition by app::storyReadingPosition
    var storyResumeId by app::storyResumeId
    var storyReadingStats by app::storyReadingStats
    var activeUnitId by app::activeUnitId
    var activeFamilyIndex by app::activeFamilyIndex
    var lessonReturnScreen by app::lessonReturnScreen
    var sessionMuted by app::sessionMuted
    var musicEnabled by app::musicEnabled
    var interfaceLanguageTag by app::interfaceLanguageTag
    var profiles by app::profiles
    var activeProfileId by app::activeProfileId
    val progress by progressState
    val profileStore = app.profileStore
    val activeProfile = app.activeProfile
    val activeLearningLanguageId = content.id
    val today = ProgressLogic.today()
    val streakDays = ProgressLogic.displayStreak(progress, today)
    val dailyGoalMinutes = progress.dailyGoalMinutes
    val minutesLearnedToday = ProgressLogic.minutesToday(progress, today)
    val weeklyMinutes = ProgressLogic.weeklyMinutes(progress, today)
    val completedUnitIds = progress.completedUnitIds

    val context = LocalContext.current
    var togetherGoal by remember { mutableIntStateOf(profileStore.loadTogetherGoal()) }
    // The other children's time is read from their files; it does not change while they are not the one playing
    val otherChildrenSeconds = remember(profiles, activeProfileId) {
        profiles.filter { it.id != activeProfileId }
            .map { ProgressStore(context, it.id, it.learningLanguageId).load().secondsByEpochDay }
    }
    val goals = GoalStatus(
        lesson = progress.lessonGoal,
        lessonsFinished = progress.lessonsFinished,
        togetherTarget = if (profiles.size > 1) togetherGoal else 0,
        togetherMinutes = Goals.togetherMinutes(otherChildrenSeconds + progress.secondsByEpochDay, today)
    )

    when (currentScreen) {
        AppScreen.ONBOARDING -> {
            OnboardingScreen(
                interfaceLanguageTag = interfaceLanguageTag,
                onInterfaceLanguageChange = { languageTag ->
                    interfaceLanguageTag = languageTag
                    profileStore.saveInterfaceLanguage(languageTag)
                },
                onFinish = { choices -> app.finishOnboarding(choices) },
                modifier = Modifier.padding(innerPadding)
            )
        }

        AppScreen.PROFILE_SELECT -> {
            ProfileSelectScreen(
                profiles = profiles,
                onSelect = { id -> app.selectProfile(id) },
                // Only when a child is already active (parent chose "Switch profile")
                onCancel = if (activeProfile != null) {
                    { currentScreen = AppScreen.LEARNING_PATH }
                } else null,
                modifier = Modifier.padding(innerPadding)
            )
        }

        AppScreen.LEARNING_PATH -> {
            // Letters of this language that still exist
            val dueLetters = ReviewSchedule.due(progress.letterReviews, today)
                .filter { content.curriculum.unit(it) != null }
            LearningPathScreen(
                reviewCount = dueLetters.size,
                stickers = StickerBook.earned(progress),
                chestReady = StickerBook.chestReady(progress, today),
                chestOpened = StickerBook.chestOpened(progress, today),
                onOpenChest = { commit(StickerBook.openChest(progress, today)) },
                onReview = {
                    activeUnitId = dueLetters.firstOrNull()
                    lessonReturnScreen = AppScreen.LEARNING_PATH
                    if (activeUnitId != null) currentScreen = AppScreen.LESSON
                },
                currentStreak = streakDays,
                minutesLearnedToday = minutesLearnedToday,
                dailyGoalMinutes = dailyGoalMinutes,
                stopProgress = stopProgress,
                usesTamilFont = content.isTamil,
                vowelCountLabel = if (content.isTamil) {
                    stringResource(R.string.ui_path_vowels_ta)
                } else {
                    stringResource(R.string.ui_path_vowels, content.curriculum.vowelsPage.size)
                },
                consonantCountLabel = if (content.isTamil) {
                    stringResource(R.string.ui_path_consonants_ta)
                } else {
                    stringResource(R.string.ui_path_consonants, content.curriculum.families.size)
                },
                learningLanguageTitle = listOf(content.pack.nativeName, languageName(activeLearningLanguageId))
                    .distinct().joinToString(" — "),
                onOpenVowels = {
                    currentScreen = AppScreen.VOWELS
                },
                onOpenConsonants = {
                    currentScreen = AppScreen.CONSONANTS
                },
                onStartCustomReader = {
                    currentScreen = AppScreen.CUSTOM_READER
                },
                onStartReadAloud = {
                    currentScreen = AppScreen.READ_ALOUD
                },
                onStartVocabularySpeech = {
                    currentScreen = AppScreen.VOCABULARY_SPEECH
                },
                onStartTestKnowledge = {
                    currentScreen = AppScreen.TEST_KNOWLEDGE
                },
                onStartReadingPractice = {
                    currentScreen = AppScreen.TAMIL_READING_PRACTICE
                },
                onOpenSongs = if (AppScreen.SONGS in hiddenScreens) null else {
                    { currentScreen = AppScreen.SONGS }
                },
                onOpenTalk = if (AppScreen.TALK in hiddenScreens) null else {
                    { currentScreen = AppScreen.TALK }
                },
                avatar = activeProfile?.avatar,
                wornItem = activeProfile?.item.orEmpty(),
                onWearItem = { app.wearItem(it) },
                goals = goals,
                onOpenGames = { currentScreen = AppScreen.GAMES },
                modifier = Modifier.padding(innerPadding)
            )
        }

        AppScreen.VOWELS -> {
            VowelsScreen(
                onBack = {
                    currentScreen = AppScreen.LEARNING_PATH
                },
                onOpenUnit = { unitId ->
                    activeUnitId = unitId
                    lessonReturnScreen = AppScreen.VOWELS
                    currentScreen = AppScreen.LESSON
                },
                progress = progress,
                modifier = Modifier.padding(innerPadding)
            )
        }

        AppScreen.CONSONANTS -> {
            ConsonantsScreen(
                onBack = {
                    currentScreen = AppScreen.LEARNING_PATH
                },
                onOpenFamily = { familyIndex ->
                    activeFamilyIndex = familyIndex
                    currentScreen = AppScreen.CONSONANT_FAMILY
                },
                progress = progress,
                onOpenUnit = { unitId ->
                    activeUnitId = unitId
                    lessonReturnScreen = AppScreen.CONSONANTS
                    currentScreen = AppScreen.LESSON
                },
                modifier = Modifier.padding(innerPadding)
            )
        }

        AppScreen.CONSONANT_FAMILY -> {
            ConsonantFamilyScreen(
                familyIndex = activeFamilyIndex,
                onBack = {
                    currentScreen = AppScreen.CONSONANTS
                },
                onOpenUnit = { unitId ->
                    activeUnitId = unitId
                    lessonReturnScreen = AppScreen.CONSONANT_FAMILY
                    currentScreen = AppScreen.LESSON
                },
                progress = progress,
                modifier = Modifier.padding(innerPadding)
            )
        }

        AppScreen.LESSON -> {
            val curriculum = content.curriculum
            val unitId = activeUnitId ?: curriculum.units.first().id
            // Next / Random stay inside the lesson's own category (vowels page, or that consonant's page)
            val nextUnitId = LessonCategories.nextUnitId(curriculum, unitId)
            val hasOtherLessons = LessonCategories.unitsFor(curriculum, unitId).size > 1
            val goNext: () -> Unit = { nextUnitId?.let { activeUnitId = it } }
            val goRandom: () -> Unit = {
                LessonCategories.randomUnitId(curriculum, unitId, completedUnitIds)?.let { activeUnitId = it }
            }
            // key(unitId) gives every lesson a fresh start when Next / Random switches to another one
            key(unitId) {
                LessonScreen(
                    unitId = unitId,
                    speechLocale = content.pack.speech.ttsLocale,
                    speechCarrier = content.pack.speech.loneConsonantCarrier,
                    speechVirama = content.pack.speech.virama,
                    onCloseLesson = {
                        currentScreen = lessonReturnScreen
                    },
                    onLessonCompleted = { stars, usedSelfCheck, correct, wrong ->
                        val today = ProgressLogic.today()
                        val answered = ProgressLogic.recordAnswers(progress, unitId, correct, wrong)
                        commit(
                            ProgressLogic.recordLessonCompleted(
                                state = answered.copy(
                                    letterReviews = ReviewSchedule.record(answered.letterReviews, unitId, wrong == 0, today)
                                ),
                                unitId = unitId,
                                stars = stars,
                                usedSelfCheck = usedSelfCheck,
                                today = today
                            )
                        )
                    },
                    onNextLesson = if (nextUnitId != null) goNext else null,
                    onRandomLesson = if (hasOtherLessons) goRandom else null,
                    today = { TodayCard(streakDays, minutesLearnedToday, dailyGoalMinutes) },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        AppScreen.READ_ALOUD -> {
            key(activeLearningLanguageId) {
                ReadAloudScreen(
                    onBack = {
                        currentScreen = AppScreen.LEARNING_PATH
                    },
                    onOpenLesson = { unitId ->
                        activeUnitId = unitId
                        lessonReturnScreen = AppScreen.READ_ALOUD
                        currentScreen = AppScreen.LESSON
                    },
                    readingPosition = storyReadingPosition,
                    onReadingPositionChange = { storyReadingPosition = it },
                    progress = progress,
                    resumeStoryId = storyResumeId,
                    onResumeStoryChange = { storyResumeId = it },
                    readingStats = ReadingStats.decode(storyReadingStats),
                    onReadingStatsChange = { storyReadingStats = it.encode() },
                    onStoryCompleted = { storyId, stars -> awardStars(ActivityKeys.story(storyId), stars) },
                    // Reads the progress of the moment, so the stars just saved are kept
                    onPaceMeasured = recordPace,
                    stories = content.stories,
                    hasEnglishText = content.stories.any { story -> story.sentences.any { it.englishTranslation.isNotBlank() } },
                    speechLocale = content.pack.speech.sttLocale,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        AppScreen.CUSTOM_READER -> {
            CustomTextReaderScreen(
                onBack = {
                    currentScreen = AppScreen.LEARNING_PATH
                },
                onOpenLesson = { unitId ->
                    activeUnitId = unitId
                    lessonReturnScreen = AppScreen.CUSTOM_READER
                    currentScreen = AppScreen.LESSON
                },
                draftText = customDraftText,
                onDraftTextChange = { customDraftText = it },
                readingText = customReadingText,
                onReadingTextChange = { customReadingText = it },
                readingPosition = customReadingPosition,
                onReadingPositionChange = { customReadingPosition = it },
                readingStats = ReadingStats.decode(customReadingStats),
                onReadingStatsChange = { customReadingStats = it.encode() },
                progress = progress,
                onTextCompleted = { key, stars -> awardStars(key, stars) },
                speechLocale = content.pack.speech.sttLocale,
                profileId = app.activeProfileId.orEmpty(),
                modifier = Modifier.padding(innerPadding)
            )
        }

        AppScreen.VOCABULARY_SPEECH -> {
            key(activeLearningLanguageId) {
                VocabularySpeechScreen(
                    onBack = {
                        currentScreen = AppScreen.LEARNING_PATH
                    },
                    onActivityCompleted = { categoryId, stars ->
                        awardStars(ActivityKeys.vocabulary(categoryId), stars)
                    },
                    onWordSpoken = { categoryId, word, heardByMicrophone ->
                        commit(
                            ProgressLogic.recordWordSpoken(
                                state = progress,
                                categoryId = categoryId,
                                word = word,
                                heardByMicrophone = heardByMicrophone,
                                today = ProgressLogic.today()
                            )
                        )
                    },
                    progress = progress,
                    speechLocale = content.pack.speech.ttsLocale,
                    content = content,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        AppScreen.SONGS -> content.loaded.songs?.let { songs ->
            key(activeLearningLanguageId) {
                SongsScreen(
                    book = songs,
                    languageId = activeLearningLanguageId,
                    speech = content.pack.speech,
                    progress = progress,
                    onSongRead = { songId, stars -> awardStars(ActivityKeys.song(songId), stars) },
                    onOpenLesson = { unitId ->
                        activeUnitId = unitId
                        lessonReturnScreen = AppScreen.SONGS
                        currentScreen = AppScreen.LESSON
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        AppScreen.TALK -> content.loaded.talk?.let { talk ->
            key(activeLearningLanguageId) {
                TalkScreen(
                    talk = talk,
                    speech = content.pack.speech,
                    progress = progress,
                    onPhraseSaid = { phraseId ->
                        commit(ProgressLogic.recordPhraseSaid(progress, phraseId, ProgressLogic.today()))
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        AppScreen.GAMES -> key(activeLearningLanguageId) {
            GamesScreen(content, Modifier.padding(innerPadding))
        }

        AppScreen.TEST_KNOWLEDGE -> {
            key(activeLearningLanguageId) {
                TestYourKnowledgeScreen(
                    onBack = {
                        currentScreen = AppScreen.LEARNING_PATH
                    },
                    onActivityCompleted = { stars, finished ->
                        commit(
                            ProgressLogic.recordActivityCompleted(
                                state = progress,
                                activityKey = ActivityKeys.QUIZ,
                                starsEarned = stars,
                                today = ProgressLogic.today(),
                                finished = finished
                            )
                        )
                    },
                    speechLocale = content.pack.speech.ttsLocale,
                    content = content,
                    wordsToReview = ReviewSchedule.due(progress.wordReviews, today),
                    onWordAnswered = { word, correct ->
                        commit(
                            progress.copy(
                                wordReviews = ReviewSchedule.record(progress.wordReviews, word, correct, ProgressLogic.today())
                            )
                        )
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        AppScreen.TAMIL_READING_PRACTICE -> {
            key(activeLearningLanguageId) {
                ReadingPracticeScreen(
                    pack = content.reading,
                    usesTamilFont = content.isTamil,
                    speechLocale = content.pack.speech.sttLocale,
                    modifier = Modifier.padding(innerPadding),
                    progress = progress,
                    onStarsEarned = { key, stars -> awardStars(key, stars) }
                )
            }
        }

        AppScreen.PARENT_DASHBOARD -> {
            ParentDashboardScreen(
                onBack = {
                    currentScreen = AppScreen.LEARNING_PATH
                },
                onOpenLesson = { unitId ->
                    activeUnitId = unitId
                    lessonReturnScreen = AppScreen.PARENT_DASHBOARD
                    currentScreen = AppScreen.LESSON
                },
                speech = content.pack.speech,
                completedUnitIds = completedUnitIds,
                starsByUnit = progress.starsByUnit,
                attemptsByUnit = progress.attemptsByUnit,
                correctByUnit = progress.correctByUnit,
                minutesLearnedToday = minutesLearnedToday,
                dailyGoalMinutes = dailyGoalMinutes,
                onDailyGoalChange = { commit(progress.copy(dailyGoalMinutes = it)) },
                goals = goals,
                onLessonGoal = { commit(progressState.value.copy(lessonGoal = it)) },
                onTogetherGoal = {
                    togetherGoal = it
                    profileStore.saveTogetherGoal(it)
                },
                currentStreak = streakDays,
                weeklyMinutes = weeklyMinutes,
                readingPace = progress.readingPace,
                missedWords = progress.wordReviews.keys.toList(),
                onOpenSettings = { currentScreen = AppScreen.SETTINGS },
                profiles = profiles,
                activeProfileId = activeProfileId,
                interfaceLanguageTag = interfaceLanguageTag,
                onInterfaceLanguageChange = { languageTag ->
                    interfaceLanguageTag = languageTag
                    profileStore.saveInterfaceLanguage(languageTag)
                },
                onCreateProfile = { name, avatar -> app.createProfile(name, avatar) },
                onEditProfile = { id, name, avatar -> app.editProfile(id, name, avatar) },
                onDeleteProfile = { id -> app.deleteProfile(id) },
                onSwitchProfile = { currentScreen = AppScreen.PROFILE_SELECT },
                onLearningLanguageChange = { languageId -> app.chooseLearningLanguage(languageId) },
                modifier = Modifier.padding(innerPadding)
            )
        }

        AppScreen.SETTINGS -> {
            SettingsScreen(
                musicEnabled = musicEnabled,
                onMusicEnabledChange = { enabled ->
                    musicEnabled = enabled
                    profileStore.saveMusicEnabled(enabled)
                    // Switching music back on also clears the child's mute
                    if (enabled) sessionMuted = false
                },
                onDeleteAllData = { app.deleteAllData() },
                modifier = Modifier.padding(innerPadding)
            )
        }

        AppScreen.LICENSES -> {
            LicensesScreen(
                onBack = {
                    currentScreen = AppScreen.LEARNING_PATH
                },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
