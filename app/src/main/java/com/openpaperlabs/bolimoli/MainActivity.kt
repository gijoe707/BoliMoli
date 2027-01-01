package com.openpaperlabs.bolimoli

import androidx.compose.ui.res.stringResource
import android.os.Bundle
import android.os.SystemClock
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.LayoutDirection
import com.openpaperlabs.bolimoli.feature.curriculum.LanguageContent
import com.openpaperlabs.bolimoli.feature.curriculum.rememberHasVoice
import com.openpaperlabs.bolimoli.feature.curriculum.rememberLanguageContent
import com.openpaperlabs.bolimoli.feature.curriculum.rememberLanguagesReady
import com.openpaperlabs.bolimoli.feature.curriculum.rememberMeanings
import com.openpaperlabs.bolimoli.ui.nav.LocalCurriculum
import com.openpaperlabs.bolimoli.ui.nav.LocalHasVoice
import com.openpaperlabs.bolimoli.ui.nav.LocalSpeech
import com.openpaperlabs.bolimoli.ui.nav.LocalLearningDirection
import com.openpaperlabs.bolimoli.ui.nav.LocalMeanings
import com.openpaperlabs.bolimoli.ui.nav.LocalPackLabels
import com.openpaperlabs.bolimoli.ui.nav.NoVoiceNote
import com.openpaperlabs.bolimoli.ui.nav.languageName
import com.openpaperlabs.bolimoli.ui.theme.SkyScene
import com.openpaperlabs.bolimoli.ui.theme.SkyVariant
import com.openpaperlabs.bolimoli.core.audio.BackgroundMusicPlayer
import com.openpaperlabs.bolimoli.core.curriculum.LessonCategories
import com.openpaperlabs.bolimoli.core.profile.ProfileLogic
import com.openpaperlabs.bolimoli.core.profile.ProfileStore
import com.openpaperlabs.bolimoli.ui.nav.AppDrawerContent
import com.openpaperlabs.bolimoli.ui.nav.AppTopBar
import kotlinx.coroutines.launch
import com.openpaperlabs.bolimoli.core.progress.ActivityKeys
import com.openpaperlabs.bolimoli.core.progress.PathProgress
import com.openpaperlabs.bolimoli.core.progress.ProgressLogic
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.core.language.LanguageIds
import com.openpaperlabs.bolimoli.core.progress.ProgressStore
import com.openpaperlabs.bolimoli.feature.curriculum.ConsonantFamilyScreen
import com.openpaperlabs.bolimoli.feature.curriculum.ConsonantsScreen
import com.openpaperlabs.bolimoli.feature.curriculum.LearningPathScreen
import com.openpaperlabs.bolimoli.feature.curriculum.LessonScreen
import com.openpaperlabs.bolimoli.feature.curriculum.TamilReadingPracticeScreen
import com.openpaperlabs.bolimoli.feature.curriculum.VocabularySpeechScreen
import com.openpaperlabs.bolimoli.feature.curriculum.VowelsScreen
import com.openpaperlabs.bolimoli.feature.curriculum.TestYourKnowledgeScreen
import com.openpaperlabs.bolimoli.feature.licenses.LicensesScreen
import com.openpaperlabs.bolimoli.feature.onboarding.OnboardingChoices
import com.openpaperlabs.bolimoli.feature.onboarding.OnboardingScreen
import com.openpaperlabs.bolimoli.feature.parent.ParentDashboardScreen
import com.openpaperlabs.bolimoli.feature.profile.ProfileSelectScreen
import com.openpaperlabs.bolimoli.feature.readaloud.CustomTextReaderScreen
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAloudScreen
import com.openpaperlabs.bolimoli.feature.songs.SongsScreen
import com.openpaperlabs.bolimoli.feature.talk.TalkScreen
import com.openpaperlabs.bolimoli.feature.readaloud.ReadingStats
import com.openpaperlabs.bolimoli.ui.theme.BoliMoliTheme

enum class AppScreen {
    ONBOARDING,         // shown at launch until there is a child
    PROFILE_SELECT,     // "who is learning?" - shown at launch when there are 2+ profiles
    LEARNING_PATH,
    VOWELS,             // grid of 12 vowels + ஃ
    CONSONANTS,         // grid of 18 consonants
    CONSONANT_FAMILY,   // one consonant expanded: க், க, கா, கி ...
    LESSON,             // exercise set for ONE letter
    READ_ALOUD,
    CUSTOM_READER,      // paste your own text and read along
    VOCABULARY_SPEECH,
    SONGS,              // a short song for each letter: hear it sung, then read it
    TALK,               // everyday phrases as people really say them
    TEST_KNOWLEDGE,     // test speech + meaning based on 1 to 7+ letter word levels
    TAMIL_READING_PRACTICE,
    PARENT_DASHBOARD,   // parent/teacher analytics dashboard, profile management
    LICENSES            // third-party licenses & credits (music)
}

/** Nothing is spoken on these, so they need no note about a missing voice. */
private val SCREENS_WITHOUT_SPEECH =
    setOf(AppScreen.ONBOARDING, AppScreen.PROFILE_SELECT, AppScreen.PARENT_DASHBOARD, AppScreen.LICENSES)

class MainActivity : AppCompatActivity() {
    private lateinit var backgroundMusic: BackgroundMusicPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ProfileStore(this).loadInterfaceLanguage().let { tag ->
            AppCompatDelegate.setApplicationLocales(
                if (tag.isBlank()) LocaleListCompat.getEmptyLocaleList()
                else LocaleListCompat.forLanguageTags(tag)
            )
        }
        // The app is light even when the phone is in dark mode, so the system icons must always be the dark ones
        val lightBars = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { false }
        enableEdgeToEdge(statusBarStyle = lightBars, navigationBarStyle = lightBars)
        backgroundMusic = BackgroundMusicPlayer(this)
        setContent {
            BoliMoliTheme {
                // The list of languages is read from the assets; the sky shows for that moment
                if (rememberLanguagesReady()) {
                    TamilPhonicsApp(backgroundMusic = backgroundMusic)
                } else {
                    SkyScene(SkyVariant.Day, Modifier.fillMaxSize())
                }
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
    // Exactly one profile is entered straight away; none means the onboarding makes the first one.
    var activeProfileId by rememberSaveable { mutableStateOf<String?>(ProfileLogic.autoSelectId(profiles)) }
    val activeProfile = profiles.firstOrNull { it.id == activeProfileId }

    fun screenWithoutChild() = if (profiles.isEmpty()) AppScreen.ONBOARDING else AppScreen.PROFILE_SELECT

    // Navigation state survives rotation; the lesson itself still restarts.
    var currentScreen by rememberSaveable {
        mutableStateOf(if (activeProfileId == null) screenWithoutChild() else AppScreen.LEARNING_PATH)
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
    val wantedLanguageId = activeProfile?.learningLanguageId
        ?.takeIf { it in LanguageIds.learningOrder } ?: LanguageIds.learningOrder.first()
    val loadedContent = rememberLanguageContent(wantedLanguageId)
    if (loadedContent == null) {
        SkyScene(SkyVariant.Day, Modifier.fillMaxSize())
        return
    }
    val content: LanguageContent = loadedContent
    // Everything below follows the language that is loaded, so letters, texts and progress always belong together
    val activeLearningLanguageId = content.id
    val meanings = rememberMeanings(interfaceLanguageTag.ifBlank { "en" }, activeLearningLanguageId)
    val hasVoice = rememberHasVoice(content.pack.speech.ttsLocale, context as? androidx.lifecycle.LifecycleOwner)
    val progressStore = remember(activeProfileId, activeLearningLanguageId) {
        activeProfileId?.let { ProgressStore(context, it, activeLearningLanguageId) }
    }
    var progress by remember(activeProfileId, activeLearningLanguageId) { 
        mutableStateOf(
            progressStore?.load()?.let { ProgressLogic.moveOldVocabulary(it, content.categoriesByWord()) }
                ?: ProgressState()
        )
    }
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

    fun createProfile(name: String, avatar: String) {
        profileStore.createProfile(name, avatar)
        profiles = profileStore.loadProfiles()
    }

    fun finishOnboarding(choices: OnboardingChoices) {
        val child = profileStore.createProfile(choices.name, choices.avatar)
        profileStore.updateLearningLanguage(child.id, choices.learningLanguageId)
        ProgressStore(context, child.id, choices.learningLanguageId).run {
            save(load().copy(dailyGoalMinutes = choices.dailyGoalMinutes))
        }
        profiles = profileStore.loadProfiles()
        selectProfile(child.id)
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
                currentScreen = screenWithoutChild()
            }
        }
    }

    // A language just chosen outside the parent section, which shows the download itself
    var offerSpeechFor by remember { mutableStateOf<String?>(null) }

    fun chooseLearningLanguage(languageId: String) {
        val profile = activeProfile ?: return
        if (languageId == profile.learningLanguageId) return
        profileStore.updateLearningLanguage(profile.id, languageId)
        profiles = profileStore.loadProfiles()
        offerSpeechFor = languageId.takeIf { currentScreen != AppScreen.PARENT_DASHBOARD }
        activeUnitId = null
        // An open lesson or story belongs to the language before
        storyReadingPosition = 0
        storyResumeId = null
        storyReadingStats = ""
        if (currentScreen == AppScreen.LESSON || currentScreen == AppScreen.CONSONANT_FAMILY) {
            currentScreen = AppScreen.LEARNING_PATH
        }
    }

    // Safety net: without an active profile the only places to be are the onboarding and the picker
    LaunchedEffect(activeProfile, currentScreen) {
        if (activeProfile == null) {
            currentScreen = screenWithoutChild()
        }
    }

    val today = ProgressLogic.today()
    val totalStars = progress.totalStars
    val streakDays = ProgressLogic.displayStreak(progress, today)
    val dailyGoalMinutes = progress.dailyGoalMinutes
    val minutesLearnedToday = ProgressLogic.minutesToday(progress, today)
    val weeklyMinutes = ProgressLogic.weeklyMinutes(progress, today)
    val completedUnitIds = progress.completedUnitIds
    // What each stop of the home path contains in the current language
    val stopProgress = remember(progress, content) {
        PathProgress.stops(
            state = progress,
            vowelIds = content.curriculum.vowelsPage.map { it.id },
            consonantIds = content.curriculum.consonantUnitIds,
            readingGroupIds = content.reading.sections.flatMap { it.groups }.map { it.id },
            vocabularyCategoryIds = content.categories.map { it.id },
            storyIds = content.stories.map { it.id },
            hasQuiz = content.hasQuiz,
            songIds = content.loaded.songs?.songs.orEmpty().map { it.id },
            phraseIds = content.loaded.talk?.groups.orEmpty().flatMap { it.phrases }.map { it.id }
        )
    }

    // Songs and phrases are optional in a pack
    val hiddenScreens = buildSet {
        if (content.loaded.songs == null) add(AppScreen.SONGS)
        if (content.loaded.talk == null) add(AppScreen.TALK)
    }
    LaunchedEffect(hiddenScreens, currentScreen) {
        if (currentScreen in hiddenScreens) currentScreen = AppScreen.LEARNING_PATH
    }

    // Real time spent in lessons: counted from opening a lesson until leaving it
    // The timer's onDispose runs long after it was set up. Its `progress` is the state of the child and language the
    // time was spent with, at its latest value, so it neither overwrites newer stars nor lands in another's file.
    val screenForTimer = currentScreen
    val unitForTimer = activeUnitId // Next / Random switch lessons without leaving the lesson screen
    DisposableEffect(screenForTimer, unitForTimer, progressStore) {
        val startedAt = SystemClock.elapsedRealtime()
        onDispose {
            if (screenForTimer == AppScreen.LESSON ||
                screenForTimer == AppScreen.READ_ALOUD ||
                screenForTimer == AppScreen.CUSTOM_READER ||
                screenForTimer == AppScreen.VOCABULARY_SPEECH ||
                screenForTimer == AppScreen.SONGS ||
                screenForTimer == AppScreen.TALK ||
                screenForTimer == AppScreen.TEST_KNOWLEDGE ||
                screenForTimer == AppScreen.TAMIL_READING_PRACTICE
            ) {
                val seconds = ((SystemClock.elapsedRealtime() - startedAt) / 1000).toInt()
                commit(ProgressLogic.addStudySeconds(progress, seconds, ProgressLogic.today()))
            }
        }
    }

    // Background music plays on the main (learning path) page, the onboarding and the profile picker.
    // They use the same player, so it carries on without a break when a profile is chosen.
    LaunchedEffect(currentScreen, backgroundMusic) {
        backgroundMusic?.setWantedOnScreen(
            currentScreen == AppScreen.LEARNING_PATH || currentScreen == AppScreen.PROFILE_SELECT ||
                currentScreen == AppScreen.ONBOARDING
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
    // On the picker with nobody signed in, and on the first onboarding step, there is nowhere to go back to,
    // so back leaves the app.
    val showBack = when (currentScreen) {
        AppScreen.LEARNING_PATH -> false
        AppScreen.PROFILE_SELECT -> activeProfile != null
        AppScreen.ONBOARDING -> chromeBack.override != null
        else -> true
    }
    BackHandler(enabled = showBack) {
        leaveScreen()
    }

    // Back closes the menu first, if it is open
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    val skyVariant = when (currentScreen) {
        AppScreen.READ_ALOUD -> SkyVariant.Dusk
        AppScreen.CUSTOM_READER -> SkyVariant.Sunrise
        AppScreen.TEST_KNOWLEDGE -> SkyVariant.Quiz
        AppScreen.PARENT_DASHBOARD -> SkyVariant.Parent
        AppScreen.LICENSES -> SkyVariant.Plain
        else -> SkyVariant.Day
    }
    androidx.compose.foundation.layout.Box(Modifier.fillMaxSize()) {
        SkyScene(skyVariant, Modifier.fillMaxSize())
        androidx.compose.runtime.CompositionLocalProvider(
            com.openpaperlabs.bolimoli.ui.theme.LocalSceneHosted provides true,
            com.openpaperlabs.bolimoli.ui.nav.LocalChromeBack provides chromeBack,
            com.openpaperlabs.bolimoli.ui.nav.LocalLearningLanguageId provides activeLearningLanguageId,
            LocalPackLabels provides content.labels,
            LocalCurriculum provides content.curriculum,
            LocalMeanings provides meanings,
            LocalHasVoice provides hasVoice,
            LocalSpeech provides content.pack.speech,
            LocalLearningDirection provides
                if (content.pack.direction == "rtl") LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            com.openpaperlabs.bolimoli.ui.nav.InterfaceLanguageProvider(interfaceLanguageTag) {
    offerSpeechFor?.let { languageId ->
        com.openpaperlabs.bolimoli.feature.speech.OfflineSpeechOffer(
            localeTag = com.openpaperlabs.bolimoli.core.language.LanguageRegistry.get(languageId).speech.sttLocale,
            onClose = { offerSpeechFor = null }
        )
    }
    ModalNavigationDrawer(
        drawerState = drawerState,
        // Opened only with the menu button, so swipes never clash with tracing or scrolling
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            AppDrawerContent(
                currentScreen = currentScreen,
                profileName = activeProfile?.name,
                profileAvatar = activeProfile?.avatar,
                learningLanguageName = listOf(content.pack.nativeName, languageName(activeLearningLanguageId))
                    .distinct().joinToString(" / "),
                learningLanguageId = activeLearningLanguageId,
                onLearningLanguageChange = { languageId -> chooseLearningLanguage(languageId) },
                interfaceLanguageTag = interfaceLanguageTag,
                onInterfaceLanguageChange = { languageTag ->
                    interfaceLanguageTag = languageTag
                    profileStore.saveInterfaceLanguage(languageTag)
                },
                hiddenScreens = hiddenScreens,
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
            Column {
            AppTopBar(
                onMenuClick = { scope.launch { drawerState.open() } },
                // The picker has no menu: nobody has chosen a profile yet, so nothing else may open
                showMenu = currentScreen == AppScreen.LEARNING_PATH,
                title = com.openpaperlabs.bolimoli.ui.nav.AppMenu.chromeLearningTitle(
                    content.labels,
                    currentScreen
                ),
                subtitle = com.openpaperlabs.bolimoli.ui.nav.AppMenu.chromeTitleRes(currentScreen)?.let {
                    androidx.compose.ui.res.stringResource(it)
                },
                onBackClick = if (showBack) leaveScreen else null,
                // Wherever the background music plays
                showMute = (currentScreen == AppScreen.LEARNING_PATH || currentScreen == AppScreen.PROFILE_SELECT ||
                    currentScreen == AppScreen.ONBOARDING) && musicEnabled,
                isMuted = sessionMuted,
                onToggleMute = { sessionMuted = !sessionMuted },
                stars = if (currentScreen == AppScreen.LEARNING_PATH) totalStars else null,
                streakDays = if (currentScreen == AppScreen.LEARNING_PATH) streakDays else null
            )
            if (!hasVoice && currentScreen !in SCREENS_WITHOUT_SPEECH) {
                NoVoiceNote(languageName(activeLearningLanguageId))
            }
            }
        },
        containerColor = androidx.compose.ui.graphics.Color.Transparent
    ) { innerPadding ->
        when (currentScreen) {
            AppScreen.ONBOARDING -> {
                OnboardingScreen(
                    interfaceLanguageTag = interfaceLanguageTag,
                    onInterfaceLanguageChange = { languageTag ->
                        interfaceLanguageTag = languageTag
                        profileStore.saveInterfaceLanguage(languageTag)
                    },
                    onFinish = { choices -> finishOnboarding(choices) },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppScreen.PROFILE_SELECT -> {
                ProfileSelectScreen(
                    profiles = profiles,
                    onSelect = { id -> selectProfile(id) },
                    // Only when a child is already active (parent chose "Switch profile")
                    onCancel = if (activeProfile != null) {
                        { currentScreen = AppScreen.LEARNING_PATH }
                    } else null,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppScreen.LEARNING_PATH -> {
                LearningPathScreen(
                    currentStars = totalStars,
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
                    onStartTamilReadingPractice = {
                        currentScreen = AppScreen.TAMIL_READING_PRACTICE
                    },
                    onOpenSongs = if (AppScreen.SONGS in hiddenScreens) null else {
                        { currentScreen = AppScreen.SONGS }
                    },
                    onOpenTalk = if (AppScreen.TALK in hiddenScreens) null else {
                        { currentScreen = AppScreen.TALK }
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
                            commit(
                                ProgressLogic.recordLessonCompleted(
                                    state = ProgressLogic.recordAnswers(progress, unitId, correct, wrong),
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
                        stories = content.stories,
                        hasEnglishText = content.isTamil,
                        reviewStatus = content.storyReviewStatus,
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
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }

            AppScreen.TAMIL_READING_PRACTICE -> {
                key(activeLearningLanguageId) {
                    TamilReadingPracticeScreen(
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
                    completedUnitIds = completedUnitIds,
                    starsByUnit = progress.starsByUnit,
                    attemptsByUnit = progress.attemptsByUnit,
                    correctByUnit = progress.correctByUnit,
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
                    onCreateProfile = { name, avatar -> createProfile(name, avatar) },
                    onEditProfile = { id, name, avatar -> editProfile(id, name, avatar) },
                    onDeleteProfile = { id -> deleteProfile(id) },
                    onSwitchProfile = { currentScreen = AppScreen.PROFILE_SELECT },
                    onLearningLanguageChange = { languageId -> chooseLearningLanguage(languageId) },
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
