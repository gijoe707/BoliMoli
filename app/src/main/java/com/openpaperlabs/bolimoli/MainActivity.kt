package com.openpaperlabs.bolimoli

import com.openpaperlabs.bolimoli.core.premium.Premium
import com.openpaperlabs.bolimoli.core.premium.PlayBilling
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.Box
import com.openpaperlabs.bolimoli.core.settings.AppSettings
import com.openpaperlabs.bolimoli.core.audio.BoliSoundFx
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.os.LocaleListCompat
import com.openpaperlabs.bolimoli.core.audio.BackgroundMusicPlayer
import com.openpaperlabs.bolimoli.core.language.LanguageIds
import com.openpaperlabs.bolimoli.core.profile.ProfileStore
import com.openpaperlabs.bolimoli.core.progress.PathProgress
import com.openpaperlabs.bolimoli.core.progress.ProgressLogic
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.core.progress.ProgressStore
import com.openpaperlabs.bolimoli.core.progress.ReadingPace
import com.openpaperlabs.bolimoli.feature.curriculum.LanguageContent
import com.openpaperlabs.bolimoli.feature.curriculum.rememberHasVoice
import com.openpaperlabs.bolimoli.feature.curriculum.rememberLanguageContent
import com.openpaperlabs.bolimoli.feature.curriculum.rememberLanguagesReady
import com.openpaperlabs.bolimoli.feature.curriculum.rememberMeanings
import com.openpaperlabs.bolimoli.ui.nav.AppDrawerContent
import com.openpaperlabs.bolimoli.ui.nav.AppTopBar
import com.openpaperlabs.bolimoli.ui.nav.LocalCurriculum
import com.openpaperlabs.bolimoli.ui.nav.LocalReadingHints
import com.openpaperlabs.bolimoli.core.curriculum.ReadingHints
import com.openpaperlabs.bolimoli.ui.nav.LocalHasVoice
import com.openpaperlabs.bolimoli.ui.nav.LocalLearningDirection
import com.openpaperlabs.bolimoli.ui.nav.LocalMeanings
import com.openpaperlabs.bolimoli.ui.nav.LocalPackLabels
import com.openpaperlabs.bolimoli.ui.nav.LocalSpeech
import com.openpaperlabs.bolimoli.ui.nav.NoVoiceNote
import com.openpaperlabs.bolimoli.ui.nav.languageName
import com.openpaperlabs.bolimoli.ui.theme.BoliMoliTheme
import com.openpaperlabs.bolimoli.ui.theme.SkyScene
import com.openpaperlabs.bolimoli.ui.theme.SkyVariant
import kotlinx.coroutines.launch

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
    GAMES,              // voice, listening and party games
    TEST_KNOWLEDGE,     // test speech + meaning based on 1 to 7+ letter word levels
    TAMIL_READING_PRACTICE,
    PARENT_DASHBOARD,   // parent/teacher analytics dashboard, profile management
    LICENSES,           // third-party licenses & credits (music)
    SETTINGS            // choices for the whole phone, and what the app keeps
}

/** Nothing is spoken on these, so they need no note about a missing voice. */
private val SCREENS_WITHOUT_SPEECH =
    setOf(AppScreen.ONBOARDING, AppScreen.PROFILE_SELECT, AppScreen.PARENT_DASHBOARD, AppScreen.LICENSES, AppScreen.SETTINGS)

class MainActivity : AppCompatActivity() {
    private lateinit var backgroundMusic: BackgroundMusicPlayer

    override fun onResume() {
        super.onResume()
        // A purchase can be made, cancelled or finish while the app is away
        PlayBilling.refresh(this)
    }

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
        AppSettings.load(this)
        Premium.load(this)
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

    val app = rememberAppState()
    val profileStore = app.profileStore
    var profiles by app::profiles
    var activeProfileId by app::activeProfileId
    val activeProfile = app.activeProfile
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
    var offerSpeechFor by app::offerSpeechFor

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
    val progressState = remember(activeProfileId, activeLearningLanguageId) {
        mutableStateOf(
            progressStore?.load()?.let { ProgressLogic.moveOldVocabulary(it, content.categoriesByWord()) }
                ?: ProgressState()
        )
    }
    var progress by progressState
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

    // Reads the progress of the moment, so stars saved a moment before are kept
    fun recordPace(words: Int, millis: Long) {
        commit(progress.copy(readingPace = ReadingPace.record(progress.readingPace, words, millis, ProgressLogic.today())))
    }

    // Safety net: without an active profile the only places to be are the onboarding and the picker
    LaunchedEffect(activeProfile, currentScreen) {
        if (activeProfile == null) {
            currentScreen = app.screenWithoutChild()
        }
    }

    val today = ProgressLogic.today()
    val totalStars = progress.totalStars
    val streakDays = ProgressLogic.displayStreak(progress, today)
    val dailyGoalMinutes = progress.dailyGoalMinutes
    val minutesLearnedToday = ProgressLogic.minutesToday(progress, today)
    val weeklyMinutes = ProgressLogic.weeklyMinutes(progress, today)
    val completedUnitIds = progress.completedUnitIds
    val readingHints = remember(content.curriculum, completedUnitIds) { ReadingHints(content.curriculum.units, completedUnitIds) }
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
                screenForTimer == AppScreen.GAMES ||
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
    val bedtimeAsleep = com.openpaperlabs.bolimoli.core.settings.Bedtime.asleep
    LaunchedEffect(musicEnabled, sessionMuted, bedtimeAsleep, backgroundMusic) {
        backgroundMusic?.setAllowed(musicEnabled && !sessionMuted && !bedtimeAsleep)
        BoliSoundFx.muted = sessionMuted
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
                AppScreen.SETTINGS -> AppScreen.PARENT_DASHBOARD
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
        AppScreen.PARENT_DASHBOARD, AppScreen.SETTINGS -> SkyVariant.Parent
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
            LocalReadingHints provides readingHints,
            LocalMeanings provides meanings,
            com.openpaperlabs.bolimoli.ui.nav.LocalDictionary provides content.dictionary,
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
                profileItem = activeProfile?.item.orEmpty(),
                learningLanguageName = listOf(content.pack.nativeName, languageName(activeLearningLanguageId))
                    .distinct().joinToString(" / "),
                learningLanguageId = activeLearningLanguageId,
                onLearningLanguageChange = { languageId -> app.chooseLearningLanguage(languageId) },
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
        // On a tablet or a phone on its side, screens keep a readable width. The sky behind them fills the rest.
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.widthIn(max = 640.dp)) {
                AppScreenContent(
                    app = app,
                    content = content,
                    progressState = progressState,
                    commit = ::commit,
                    awardStars = ::awardStars,
                    recordPace = ::recordPace,
                    stopProgress = stopProgress,
                    hiddenScreens = hiddenScreens,
                    innerPadding = innerPadding
                )
            }
        }
    }
    } // ModalNavigationDrawer
            }
        }
        com.openpaperlabs.bolimoli.feature.parent.BedtimeLayer()
    }
}
