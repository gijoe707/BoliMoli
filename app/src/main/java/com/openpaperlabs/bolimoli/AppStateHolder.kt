package com.openpaperlabs.bolimoli

import com.openpaperlabs.bolimoli.core.shelf.ShelfStore
import com.openpaperlabs.bolimoli.core.audio.FamilyVoice
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.openpaperlabs.bolimoli.core.profile.ChildProfile
import com.openpaperlabs.bolimoli.core.profile.ProfileLogic
import com.openpaperlabs.bolimoli.core.profile.ProfileStore
import com.openpaperlabs.bolimoli.core.progress.ProgressStore
import com.openpaperlabs.bolimoli.feature.onboarding.OnboardingChoices
import kotlinx.coroutines.launch

/**
 * Where the app is and who is using it. Navigation, the open lesson and reading positions survive rotation;
 * who is learning does too, but not a fresh launch: with 2+ profiles the app asks every time.
 */
class AppStateHolder(val profileStore: ProfileStore, private val context: Context) {
    // --- Profiles: every child has their own stars, streak and progress ---
    var profiles by mutableStateOf(profileStore.loadProfiles())

    // Exactly one profile is entered straight away; none means the onboarding makes the first one
    var activeProfileId by mutableStateOf<String?>(ProfileLogic.autoSelectId(profiles))
    val activeProfile: ChildProfile? get() = profiles.firstOrNull { it.id == activeProfileId }

    var currentScreen by mutableStateOf(if (activeProfileId == null) screenWithoutChild() else AppScreen.LEARNING_PATH)
    var activeUnitId by mutableStateOf<String?>(null)
    var activeFamilyIndex by mutableStateOf(1)

    /** Where "close lesson" / back from a lesson returns to (the vowels page or a consonant's page). */
    var lessonReturnScreen by mutableStateOf(AppScreen.LEARNING_PATH)

    // Custom text reader and read-along practice
    var customDraftText by mutableStateOf("")
    var customReadingText by mutableStateOf<String?>(null)
    var customReadingPosition by mutableIntStateOf(0)
    var customReadingStats by mutableStateOf("")
    var storyReadingPosition by mutableIntStateOf(0)
    var storyResumeId by mutableStateOf<String?>(null)
    var storyReadingStats by mutableStateOf("")

    /**
     * The child's mute button on the main page. Not saved to disk, so music is back on at every new launch.
     * (The parent's on/off setting is saved separately and applies to every profile.)
     */
    var sessionMuted by mutableStateOf(false)
    var musicEnabled by mutableStateOf(profileStore.loadMusicEnabled())
    var interfaceLanguageTag by mutableStateOf(profileStore.loadInterfaceLanguage())

    /** A language just chosen outside the parent section, which shows the download itself. */
    var offerSpeechFor by mutableStateOf<String?>(null)

    fun screenWithoutChild() = if (profiles.isEmpty()) AppScreen.ONBOARDING else AppScreen.PROFILE_SELECT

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
        // A sibling added later usually learns what the family is learning now
        val language = profiles.firstOrNull { it.id == activeProfileId }?.learningLanguageId ?: "ta"
        profileStore.createProfile(name, avatar, language)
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

    fun wearItem(item: String) {
        val id = activeProfileId ?: return
        profileStore.updateItem(id, item)
        profiles = profileStore.loadProfiles()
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

    /** Forgets every child. Downloaded languages stay. */
    fun deleteAllData() {
        profileStore.loadProfiles().forEach { profileStore.deleteProfile(it.id) }
        ProgressStore.deleteLegacy(context)
        FamilyVoice.deleteAll(context)
        ShelfStore.deleteAll(context)
        profileStore.saveTogetherGoal(0)
        profiles = profileStore.loadProfiles()
        activeProfileId = null
        activeUnitId = null
        customDraftText = ""
        customReadingText = null
        customReadingStats = ""
        storyResumeId = null
        storyReadingStats = ""
        currentScreen = screenWithoutChild()
    }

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

    /** What is kept across rotation and process death; profiles and settings are read from disk again. */
    private fun saved(): List<Any?> = listOf(
        activeProfileId, currentScreen, activeUnitId, activeFamilyIndex, lessonReturnScreen,
        customDraftText, customReadingText, customReadingPosition, customReadingStats,
        storyReadingPosition, storyResumeId, storyReadingStats, sessionMuted
    )

    private fun restore(values: List<Any?>) {
        activeProfileId = values[0] as String?
        currentScreen = values[1] as AppScreen
        activeUnitId = values[2] as String?
        activeFamilyIndex = values[3] as Int
        lessonReturnScreen = values[4] as AppScreen
        customDraftText = values[5] as String
        customReadingText = values[6] as String?
        customReadingPosition = values[7] as Int
        customReadingStats = values[8] as String
        storyReadingPosition = values[9] as Int
        storyResumeId = values[10] as String?
        storyReadingStats = values[11] as String
        sessionMuted = values[12] as Boolean
    }

    companion object {
        fun saver(profileStore: ProfileStore, context: Context) = Saver<AppStateHolder, List<Any?>>(
            save = { it.saved() },
            restore = { values -> AppStateHolder(profileStore, context).apply { restore(values) } }
        )
    }
}

@Composable
fun rememberAppState(): AppStateHolder {
    val context = LocalContext.current
    val profileStore = remember { ProfileStore(context) }
    return rememberSaveable(saver = AppStateHolder.saver(profileStore, context)) {
        AppStateHolder(profileStore, context)
    }
}
