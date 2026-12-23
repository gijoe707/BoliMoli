package com.openpaperlabs.bolimoli

import androidx.compose.ui.res.stringResource
import android.os.Bundle
import android.os.SystemClock
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.openpaperlabs.bolimoli.core.audio.AppAudioEngine
import com.openpaperlabs.bolimoli.core.audio.BackgroundMusicPlayer
import com.openpaperlabs.bolimoli.core.curriculum.LessonCategories
import com.openpaperlabs.bolimoli.core.profile.ProfileLogic
import com.openpaperlabs.bolimoli.core.profile.ProfileStore
import com.openpaperlabs.bolimoli.ui.nav.AppDrawerContent
import com.openpaperlabs.bolimoli.ui.nav.AppTopBar
import kotlinx.coroutines.launch
import com.openpaperlabs.bolimoli.core.curriculum.CurriculumRepository
import com.openpaperlabs.bolimoli.core.curriculum.UnitKind
import com.openpaperlabs.bolimoli.core.progress.ActivityKeys
import com.openpaperlabs.bolimoli.core.progress.PathProgress
import com.openpaperlabs.bolimoli.core.progress.ProgressLogic
import com.openpaperlabs.bolimoli.feature.curriculum.VOCABULARY_CATEGORIES
import com.openpaperlabs.bolimoli.feature.curriculum.loadReadingPractice
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.core.language.LanguageIds
import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import com.openpaperlabs.bolimoli.core.curriculum.PackCurriculumSource
import com.openpaperlabs.bolimoli.core.progress.ProgressStore
import com.openpaperlabs.bolimoli.feature.curriculum.ConsonantFamilyScreen
import com.openpaperlabs.bolimoli.feature.curriculum.ConsonantsScreen
import com.openpaperlabs.bolimoli.feature.curriculum.LearningPathScreen
import com.openpaperlabs.bolimoli.feature.curriculum.LessonScreen
import com.openpaperlabs.bolimoli.feature.curriculum.TamilReadingPracticeScreen
import com.openpaperlabs.bolimoli.feature.curriculum.VocabularySpeechScreen
import com.openpaperlabs.bolimoli.feature.curriculum.PackExerciseContent
import com.openpaperlabs.bolimoli.feature.curriculum.VowelsScreen
import com.openpaperlabs.bolimoli.feature.curriculum.TestYourKnowledgeScreen
import com.openpaperlabs.bolimoli.feature.licenses.LicensesScreen
import com.openpaperlabs.bolimoli.feature.parent.ParentDashboardScreen
import com.openpaperlabs.bolimoli.feature.profile.ProfileSelectScreen
import com.openpaperlabs.bolimoli.feature.readaloud.CustomTextReaderScreen
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAloudScreen
import com.openpaperlabs.bolimoli.feature.readaloud.ReadingStats
import com.openpaperlabs.bolimoli.feature.readaloud.STORIES_LIBRARY
import com.openpaperlabs.bolimoli.ui.theme.BoliMoliTheme

enum class AppScreen {
    PROFILE_SELECT,     // "who is learning?" - shown at launch when there are 0 or 2+ profiles
    LEARNING_PATH,
    VOWELS,             // grid of 12 vowels + ஃ
    CONSONANTS,         // grid of 18 consonants
    CONSONANT_FAMILY,   // one consonant expanded: க், க, கா, கி ...
    LESSON,             // exercise set for ONE letter
    READ_ALOUD,
    CUSTOM_READER,      // paste your own text and read along
    VOCABULARY_SPEECH,
    TEST_KNOWLEDGE,     // test speech + meaning based on 1 to 7+ letter word levels
    TAMIL_READING_PRACTICE,
    PARENT_DASHBOARD,   // parent/teacher analytics dashboard, profile management
    LICENSES            // third-party licenses & credits (music)
}

class MainActivity : AppCompatActivity() {
    private lateinit var backgroundMusic: BackgroundMusicPlayer
    private lateinit var audioEngine: AppAudioEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ProfileStore(this).loadInterfaceLanguage().let { tag ->
            AppCompatDelegate.setApplicationLocales(
                if (tag.isBlank()) LocaleListCompat.getEmptyLocaleList()
                else LocaleListCompat.forLanguageTags(tag)
            )
        }
        enableEdgeToEdge()
        backgroundMusic = BackgroundMusicPlayer(this)
        audioEngine = AppAudioEngine(this)
        setContent {
            BoliMoliTheme {
                TamilPhonicsApp(backgroundMusic = backgroundMusic)
            }
        }
    }

    // Music only plays while the app is on screen
    override fun onStart() {
        super.onStart()
        backgroundMusic.setAppVisible(true)
    }

    override fun onStop() {
        backgroundMusic.setAppVisible(false)
        super.onStop()
    }

    override fun onDestroy() {
        audioEngine.release()
        backgroundMusic.release()
        super.onDestroy()
    }
}

@Composable
fun TamilPhonicsApp(backgroundMusic: BackgroundMusicPlayer? = null) {
    val context = LocalContext.current

    // --- Profiles: every child has their own stars, streak and progress ---
    val profileStore = remember { ProfileStore(context) }
    var profiles by remember { mutableStateOf(profileStore.loadProfiles()) }
    // Who is learning. Survives rotation, but NOT a fresh launch: with 2+ profiles the app asks every time.
    // Exactly one profile is entered straight away; none means the picker invites the parent to create one.
    var activeProfileId by rememberSaveable { mutableStateOf<String?>(ProfileLogic.autoSelectId(profiles)) }
    val activeProfile = profiles.firstOrNull { it.id == activeProfileId }

    // Navigation state survives rotation; the lesson itself still restarts.
    var currentScreen by rememberSaveable {
        mutableStateOf(if (activeProfileId == null) AppScreen.PROFILE_SELECT else AppScreen.LEARNING_PATH)
    }
    var activeUnitId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeFamilyIndex by rememberSaveable { mutableStateOf(1) }
    // Where "close lesson" / back from a lesson returns to (the vowels page or a consonant's page)
    var lessonReturnScreen by rememberSaveable { mutableStateOf(AppScreen.LEARNING_PATH) }

    // Persisted state for Custom Text Reader & Read Aloud practice
    var customDraftText by rememberSaveable { mutableStateOf("") }
    var customReadingText by rememberSaveable { mutableStateOf<String?>(null) }
    var customReadingPosition by rememberSaveable { mutableIntStateOf(0) }
    var customReadingStats by rememberSaveable { mutableStateOf("") }
    var storyReadingPosition by rememberSaveable { mutableIntStateOf(0) }
    var storyResumeId by rememberSaveable { mutableStateOf<String?>(null) }
    var storyReadingStats by rememberSaveable { mutableStateOf("") }

    // The child's mute button on the main page. Not saved, so music is back on at every new launch.
    // (The parent's on/off setting is saved separately in the ProfileStore and applies to every profile.)
    var sessionMuted by rememberSaveable { mutableStateOf(false) }
    var musicEnabled by remember { mutableStateOf(profileStore.loadMusicEnabled()) }
    var interfaceLanguageTag by remember { mutableStateOf(profileStore.loadInterfaceLanguage()) }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Real progress of the ACTIVE profile, saved on the device. A new profile starts at zero
    // (no XP, no streak, no ticks). Switching profile loads that child's own file.
    val activeLearningLanguageId = activeProfile?.learningLanguageId
        ?.takeIf { it in LanguageIds.learningOrder } ?: "ta"
    val activeLoadedPack = remember(activeLearningLanguageId) {
        runCatching { LanguageRegistry.loadPack(context, activeLearningLanguageId) }.getOrNull()
    }
    val activePackUnits = remember(activeLoadedPack) {
        activeLoadedPack?.let(PackCurriculumSource::toPhonicsUnits)
    }
    val progressStore = remember(activeProfileId, activeLearningLanguageId) {
        activeProfileId?.let { ProgressStore(context, it, activeLearningLanguageId) }
    }
    var progress by remember(activeProfileId, activeLearningLanguageId) { mutableStateOf(progressStore?.load() ?: ProgressState()) }
    fun commit(updated: ProgressState) {
        progress = updated
        progressStore?.save(updated)
    }
    // Completion stars for practice activities: only the best score per key counts towards the total.
    fun awardStars(activityKey: String, stars: Int) {
        commit(
            ProgressLogic.recordActivityCompleted(
                state = progress,
                activityKey = activityKey,
                starsEarned = stars,
                today = ProgressLogic.today()
            )
        )
    }

    // --- Profile actions ---
    fun selectProfile(id: String) {
        if (id != activeProfileId) {
            // Typed text, reading positions and the open lesson belong to the previous child
            customDraftText = ""
            customReadingText = null
            customReadingPosition = 0
            customReadingStats = ""
            storyReadingPosition = 0
            storyResumeId = null
            storyReadingStats = ""
            activeUnitId = null
            lessonReturnScreen = AppScreen.LEARNING_PATH
        }
        activeProfileId = id
        currentScreen = AppScreen.LEARNING_PATH
    }

    fun createProfile(name: String, avatar: String, openIt: Boolean) {
        val created = profileStore.createProfile(name, avatar)
        profiles = profileStore.loadProfiles()
        if (openIt) selectProfile(created.id)
    }

    fun editProfile(id: String, name: String, avatar: String) {
        profileStore.updateProfile(id, name, avatar)
        profiles = profileStore.loadProfiles()
    }

    fun deleteProfile(id: String) {
        profileStore.deleteProfile(id)
        profiles = profileStore.loadProfiles()
        if (id == activeProfileId) {
            val onlyOne = ProfileLogic.autoSelectId(profiles)
            if (onlyOne != null) {
                selectProfile(onlyOne)
            } else {
                activeProfileId = null
                currentScreen = AppScreen.PROFILE_SELECT
            }
        }
    }

    // Safety net: without an active profile the only place to be is the picker
    LaunchedEffect(activeProfile, currentScreen) {
        if (activeProfile == null && currentScreen != AppScreen.PROFILE_SELECT) {
            currentScreen = AppScreen.PROFILE_SELECT
        }
    }

    val today = ProgressLogic.today()
    val totalStars = progress.totalStars
    val streakDays = ProgressLogic.displayStreak(progress, today)
    val dailyGoalMinutes = progress.dailyGoalMinutes
    val minutesLearnedToday = ProgressLogic.minutesToday(progress, today)
    val weeklyMinutes = ProgressLogic.weeklyMinutes(progress, today)
    val completedUnitIds = progress.completedUnitIds
    // What each stop of the home path contains in the current language. Tamil uses the built-in curriculum.
    val isTamil = activeLearningLanguageId == "ta"
    val readingGroupIds = remember(activeLearningLanguageId, activeLoadedPack) {
        runCatching {
            loadReadingPractice(context, activeLearningLanguageId, activeLoadedPack)
                .sections.flatMap { it.groups }.map { it.id }
        }.getOrDefault(emptyList())
    }
    val stopProgress = remember(progress, activeLoadedPack, readingGroupIds) {
        val units = activePackUnits.orEmpty()
        PathProgress.stops(
            state = progress,
            vowelIds = if (isTamil) {
                (CurriculumRepository.VOWEL_UNITS + CurriculumRepository.UNIT_AYTHAM).map { it.id }
            } else {
                units.filter { it.kind == UnitKind.UYIR || it.kind == UnitKind.AYTHAM }.map { it.id }
            },
            consonantIds = if (isTamil) {
                CurriculumRepository.CONSONANT_FAMILIES.flatMap { it.units }.map { it.id }
            } else {
                units.filter { it.kind == UnitKind.MEI }.map { it.id }
            },
            readingGroupIds = readingGroupIds,
            vocabularyCategoryIds = if (isTamil) {
                VOCABULARY_CATEGORIES.map { it.id }
            } else {
                PackExerciseContent.vocabularyCategories(activeLoadedPack?.words.orEmpty()).map { it.id }
            },
            storyIds = if (isTamil) {
                STORIES_LIBRARY.map { it.id }
            } else {
                PackExerciseContent.stories(activeLoadedPack?.stories.orEmpty()).map { it.id }
            },
            hasQuiz = isTamil || activeLoadedPack?.words.orEmpty().isNotEmpty()
        )
    }

    // Real time spent in lessons: counted from opening a lesson until leaving it
    // The timer's onDispose runs long after it was set up, so it must read the LATEST progress,
    // otherwise it would overwrite stars saved in the meantime with an old copy.
    val latestProgress by rememberUpdatedState(progress)
    val screenForTimer = currentScreen
    val unitForTimer = activeUnitId // Next / Random switch lessons without leaving the lesson screen
    DisposableEffect(screenForTimer, unitForTimer) {
        val startedAt = SystemClock.elapsedRealtime()
        onDispose {
            if (screenForTimer == AppScreen.LESSON ||
                screenForTimer == AppScreen.READ_ALOUD ||
                screenForTimer == AppScreen.CUSTOM_READER ||
                screenForTimer == AppScreen.VOCABULARY_SPEECH ||
                screenForTimer == AppScreen.TEST_KNOWLEDGE ||
                screenForTimer == AppScreen.TAMIL_READING_PRACTICE
            ) {
                val seconds = ((SystemClock.elapsedRealtime() - startedAt) / 1000).toInt()
                commit(ProgressLogic.addStudySeconds(latestProgress, seconds, ProgressLogic.today()))
            }
        }
    }

    // Background music plays on the main (learning path) page and on the profile picker.
    // Both use the same player, so it carries on without a break when a profile is chosen.
    LaunchedEffect(currentScreen, backgroundMusic) {
        backgroundMusic?.setWantedOnScreen(
            currentScreen == AppScreen.LEARNING_PATH || currentScreen == AppScreen.PROFILE_SELECT
        )
    }
    // Music is allowed only if the parent setting is on AND the child has not muted it
    LaunchedEffect(musicEnabled, sessionMuted, backgroundMusic) {
        backgroundMusic?.setAllowed(musicEnabled && !sessionMuted)
    }

    // A screen can claim back for an inner level (open story, word list, pasted text).
    // The same action runs from the top bar and from the system back.
    val chromeBack = remember { com.openpaperlabs.bolimoli.ui.nav.ChromeBackController() }
    val leaveScreen: () -> Unit = {
        val nested = chromeBack.override
        if (nested != null) {
            nested()
        } else {
            currentScreen = when (currentScreen) {
                AppScreen.CONSONANT_FAMILY -> AppScreen.CONSONANTS
                AppScreen.LESSON -> lessonReturnScreen
                else -> AppScreen.LEARNING_PATH
            }
        }
    }

    // System back goes up one level instead of leaving the app.
    // On the picker with nobody signed in there is nowhere to go back to, so back leaves the app.
    BackHandler(
        enabled = currentScreen != AppScreen.LEARNING_PATH &&
            !(currentScreen == AppScreen.PROFILE_SELECT && activeProfile == null)
    ) {
        leaveScreen()
    }

    // Back closes the menu first, if it is open
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    val skyVariant = when (currentScreen) {
        AppScreen.READ_ALOUD -> com.openpaperlabs.bolimoli.ui.theme.SkyVariant.Dusk
        AppScreen.CUSTOM_READER -> com.openpaperlabs.bolimoli.ui.theme.SkyVariant.Sunrise
        AppScreen.TEST_KNOWLEDGE -> com.openpaperlabs.bolimoli.ui.theme.SkyVariant.Quiz
        AppScreen.PARENT_DASHBOARD -> com.openpaperlabs.bolimoli.ui.theme.SkyVariant.Parent
        AppScreen.LICENSES -> com.openpaperlabs.bolimoli.ui.theme.SkyVariant.Plain
        else -> com.openpaperlabs.bolimoli.ui.theme.SkyVariant.Day
    }
    val showBack = currentScreen != AppScreen.LEARNING_PATH &&
        !(currentScreen == AppScreen.PROFILE_SELECT && activeProfile == null)
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
        com.openpaperlabs.bolimoli.ui.theme.SkyScene(skyVariant, Modifier.fillMaxSize())
        androidx.compose.runtime.CompositionLocalProvider(
            com.openpaperlabs.bolimoli.ui.theme.LocalSceneHosted provides true,
            com.openpaperlabs.bolimoli.ui.nav.LocalChromeBack provides chromeBack,
            com.openpaperlabs.bolimoli.ui.nav.LocalLearningLanguageId provides activeLearningLanguageId
        ) {
            com.openpaperlabs.bolimoli.ui.nav.InterfaceLanguageProvider(interfaceLanguageTag) {
    ModalNavigationDrawer(
        drawerState = drawerState,
        // Opened only with the menu button, so swipes never clash with tracing or scrolling
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            AppDrawerContent(
                currentScreen = currentScreen,
                profileName = activeProfile?.name,
                profileAvatar = activeProfile?.avatar,
                learningLanguageName = LanguageRegistry.get(activeLearningLanguageId).let {
                    "${it.nativeName} / ${it.englishName}"
                },
                learningLanguageId = activeLearningLanguageId,
                onLearningLanguageChange = {
                    if (activeProfile != null) {
                        val choices = LanguageIds.learningOrder
                        val currentIndex = choices.indexOf(activeLearningLanguageId).coerceAtLeast(0)
                        val nextLanguage = choices[(currentIndex + 1) % choices.size]
                        profileStore.updateLearningLanguage(activeProfile.id, nextLanguage)
                        profiles = profileStore.loadProfiles()
                        activeUnitId = null
                    }
                },
                interfaceLanguageTag = interfaceLanguageTag,
                onInterfaceLanguageChange = { languageTag ->
                    interfaceLanguageTag = languageTag
                    profileStore.saveInterfaceLanguage(languageTag)
                },
                onNavigate = { target ->
                    currentScreen = target
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                onMenuClick = { scope.launch { drawerState.open() } },
                // The picker has no menu: nobody has chosen a profile yet, so nothing else may open
                showMenu = currentScreen == AppScreen.LEARNING_PATH,
                title = com.openpaperlabs.bolimoli.ui.nav.AppMenu.chromeLearningTitle(
                    activeLearningLanguageId,
                    currentScreen
                ),
                subtitle = com.openpaperlabs.bolimoli.ui.nav.AppMenu.chromeTitleRes(currentScreen)?.let {
                    androidx.compose.ui.res.stringResource(it)
                },
                onBackClick = if (showBack) leaveScreen else null,
                showMute = (currentScreen == AppScreen.LEARNING_PATH || currentScreen == AppScreen.PROFILE_SELECT) &&
                    musicEnabled,
                isMuted = sessionMuted,
                onToggleMute = { sessionMuted = !sessionMuted },
                stars = if (currentScreen == AppScreen.LEARNING_PATH) totalStars else null,
                streakDays = if (currentScreen == AppScreen.LEARNING_PATH) streakDays else null
            )
        },
        containerColor = androidx.compose.ui.graphics.Color.Transparent
    ) { innerPadding ->
        when (currentScreen) {
            AppScreen.PROFILE_SELECT -> {
                ProfileSelectScreen(
                    profiles = profiles,
                    onSelect = { id -> selectProfile(id) },
                    onCreateFirst = { name, avatar -> createProfile(name, avatar, openIt = true) },
                    // Only when a child is already active (parent chose "Switch profile")
                    onCancel = if (activeProfile != null) {
                        { currentScreen = AppScreen.LEARNING_PATH }
                    } else null,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppScreen.LEARNING_PATH -> {
                val pathUnits = if (activeLearningLanguageId == "ta") null else activePackUnits
                val vowelCount = pathUnits?.count {
                    it.kind == com.openpaperlabs.bolimoli.core.curriculum.UnitKind.UYIR ||
                        it.kind == com.openpaperlabs.bolimoli.core.curriculum.UnitKind.AYTHAM
                }
                val consonantCount = pathUnits?.count {
                    it.kind == com.openpaperlabs.bolimoli.core.curriculum.UnitKind.MEI
                }
                LearningPathScreen(
                    currentStars = totalStars,
                    currentStreak = streakDays,
                    minutesLearnedToday = minutesLearnedToday,
                    dailyGoalMinutes = dailyGoalMinutes,
                    stopProgress = stopProgress,
                    learningLanguageId = activeLearningLanguageId,
                    pathUnits = pathUnits,
                    sampleWord = if (activeLearningLanguageId == "ta") null else activeLoadedPack?.words?.firstOrNull()?.text,
                    sampleStory = if (activeLearningLanguageId == "ta") null else activeLoadedPack?.stories?.firstOrNull()?.title,
                    vowelCountLabel = if (vowelCount == null) {
                        stringResource(R.string.ui_path_vowels_ta)
                    } else {
                        stringResource(R.string.ui_path_vowels, vowelCount)
                    },
                    consonantCountLabel = if (consonantCount == null) {
                        stringResource(R.string.ui_path_consonants_ta)
                    } else {
                        stringResource(R.string.ui_path_consonants, consonantCount)
                    },
                    learningLanguageTitle = activeLoadedPack?.pack?.let {
                        "${it.nativeName} — ${it.englishName}"
                    } ?: "தமிழ் கற்போம்",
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
                    onStartTamilReadingPractice = {
                        currentScreen = AppScreen.TAMIL_READING_PRACTICE
                    },
                    onOpenParentDashboard = {
                        currentScreen = AppScreen.PARENT_DASHBOARD
                    },
                    onOpenLicenses = {
                        currentScreen = AppScreen.LICENSES
                    },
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
                    packUnits = if (activeLearningLanguageId == "ta") null else activePackUnits,
                    titleTamil = activeLoadedPack?.pack?.nativeName ?: "உயிர் எழுத்துகள்",
                    subtitle = stringResource(R.string.ui_tap_to_practise),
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
                    packUnits = if (activeLearningLanguageId == "ta") null else activePackUnits,
                    progress = progress,
                    onOpenPackUnit = { unitId ->
                        activeUnitId = unitId
                        lessonReturnScreen = AppScreen.CONSONANTS
                        currentScreen = AppScreen.LESSON
                    },
                    titleTamil = activeLoadedPack?.pack?.nativeName ?: "மெய் எழுத்துகள்",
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
                val unitId = activeUnitId ?: "unit_a"
                // Next / Random stay inside the lesson's own category (vowels page, or that consonant's page)
                val nextUnitId = LessonCategories.nextUnitId(unitId)
                val hasOtherLessons = LessonCategories.unitsFor(unitId).size > 1
                val goNext: () -> Unit = { nextUnitId?.let { activeUnitId = it } }
                val goRandom: () -> Unit = {
                    LessonCategories.randomUnitId(unitId, completedUnitIds)?.let { activeUnitId = it }
                }
                // key(unitId) gives every lesson a fresh start when Next / Random switches to another one
                key(unitId) {
                    LessonScreen(
                        unitId = unitId,
                        packUnit = activePackUnits?.firstOrNull { it.id == unitId },
                        speechLocale = activeLoadedPack?.pack?.speech?.ttsLocale ?: "ta-IN",
                        speechCarrier = activeLoadedPack?.pack?.speech?.loneConsonantCarrier,
                        speechVirama = activeLoadedPack?.pack?.speech?.virama,
                        onCloseLesson = {
                            currentScreen = lessonReturnScreen
                        },
                        onLessonCompleted = { stars, usedSelfCheck ->
                            commit(
                                ProgressLogic.recordLessonCompleted(
                                    state = progress,
                                    unitId = unitId,
                                    stars = stars,
                                    usedSelfCheck = usedSelfCheck,
                                    today = ProgressLogic.today()
                                )
                            )
                        },
                        onNextLesson = if (nextUnitId != null) goNext else null,
                        onRandomLesson = if (hasOtherLessons) goRandom else null,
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
                        stories = if (activeLearningLanguageId == "ta") {
                            null
                        } else {
                            activeLoadedPack?.let { PackExerciseContent.stories(it.stories) } ?: emptyList()
                        },
                        languageName = activeLoadedPack?.pack?.nativeName ?: "Tamil",
                        reviewStatus = if (activeLearningLanguageId == "ta") {
                            "approved"
                        } else {
                            activeLoadedPack?.pack?.reviewStatus ?: "draft"
                        },
                        speechLocale = activeLoadedPack?.pack?.speech?.sttLocale ?: "ta-IN",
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
                    speechLocale = activeLoadedPack?.pack?.speech?.sttLocale ?: "ta-IN",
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
                        speechLocale = activeLoadedPack?.pack?.speech?.ttsLocale ?: "ta-IN",
                        packWords = if (activeLearningLanguageId == "ta") null else activeLoadedPack?.words.orEmpty(),
                        modifier = Modifier.padding(innerPadding)
                    )
                }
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
                        speechLocale = activeLoadedPack?.pack?.speech?.ttsLocale ?: "ta-IN",
                        packWords = if (activeLearningLanguageId == "ta") null else activeLoadedPack?.words.orEmpty(),
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }

            AppScreen.TAMIL_READING_PRACTICE -> {
                key(activeLearningLanguageId) {
                    TamilReadingPracticeScreen(
                        languageId = activeLearningLanguageId,
                        languagePack = activeLoadedPack,
                        speechLocale = activeLoadedPack?.pack?.speech?.sttLocale ?: "ta-IN",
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
                    completedUnitIds = completedUnitIds,
                    starsByUnit = progress.starsByUnit,
                    minutesLearnedToday = minutesLearnedToday,
                    dailyGoalMinutes = dailyGoalMinutes,
                    onDailyGoalChange = { commit(progress.copy(dailyGoalMinutes = it)) },
                    currentStreak = streakDays,
                    weeklyMinutes = weeklyMinutes,
                    musicEnabled = musicEnabled,
                    onMusicEnabledChange = { enabled ->
                        musicEnabled = enabled
                        profileStore.saveMusicEnabled(enabled)
                        // Switching music back on also clears the child's mute
                        if (enabled) sessionMuted = false
                    },
                    profiles = profiles,
                    activeProfileId = activeProfileId,
                    interfaceLanguageTag = interfaceLanguageTag,
                    onInterfaceLanguageChange = { languageTag ->
                        interfaceLanguageTag = languageTag
                        profileStore.saveInterfaceLanguage(languageTag)
                    },
                    onCreateProfile = { name, avatar -> createProfile(name, avatar, openIt = false) },
                    onEditProfile = { id, name, avatar -> editProfile(id, name, avatar) },
                    onDeleteProfile = { id -> deleteProfile(id) },
                    onSwitchProfile = { currentScreen = AppScreen.PROFILE_SELECT },
                    onLearningLanguageChange = { languageId ->
                        if (activeProfile != null) {
                            profileStore.updateLearningLanguage(activeProfile.id, languageId)
                            profiles = profileStore.loadProfiles()
                        }
                    },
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
    } // ModalNavigationDrawer
            }
        }
    }
}
