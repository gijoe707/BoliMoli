package com.openpaperlabs.bolimoli.ui.nav

import androidx.annotation.StringRes
import com.openpaperlabs.bolimoli.AppScreen
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.language.PackLabels
import com.openpaperlabs.bolimoli.ui.theme.StopIcon

/** Which menu row this is. The learning-language line is chosen from this key. */
enum class MenuLabel {
    HOME, LETTERS, VOWELS, CONSONANTS, PRACTICE, VOCABULARY,
    GROUPED_READING, QUIZ, READING, STORIES, CUSTOM, PARENTS,
    PARENT_DASHBOARD, SWITCH_PROFILE, LICENSES, LESSON, CONTINUE, SAID_IT,
    PRACTISE_WORDS, SONGS, TALK;

    /** Its key in the "menu" group of labels.json. */
    val key: String = name.lowercase()
}

/** One place the menu can jump to. [titleRes] is the interface-language line. */
data class MenuDestination(
    val screen: AppScreen,
    val label: MenuLabel,
    @StringRes val titleRes: Int
)

/** An accordion group in the hamburger menu. */
data class MenuSection(
    val id: String,
    val label: MenuLabel,
    @StringRes val titleRes: Int,
    val icon: StopIcon,
    val items: List<MenuDestination>
)

/** The menu structure. Add new screens here so they are reachable from every page. */
object AppMenu {
    val home = MenuDestination(AppScreen.LEARNING_PATH, MenuLabel.HOME, R.string.ui_home)

    val sections: List<MenuSection> = listOf(
        MenuSection(
            id = "letters", label = MenuLabel.LETTERS, titleRes = R.string.ui_menu_letters,
            icon = StopIcon.LettersGroup,
            items = listOf(
                MenuDestination(AppScreen.VOWELS, MenuLabel.VOWELS, R.string.ui_menu_vowels),
                MenuDestination(AppScreen.CONSONANTS, MenuLabel.CONSONANTS, R.string.ui_menu_consonants),
                MenuDestination(AppScreen.SONGS, MenuLabel.SONGS, R.string.ui_menu_songs)
            )
        ),
        MenuSection(
            id = "practice", label = MenuLabel.PRACTICE, titleRes = R.string.ui_practice,
            icon = StopIcon.PracticeGroup,
            items = listOf(
                MenuDestination(AppScreen.VOCABULARY_SPEECH, MenuLabel.VOCABULARY, R.string.ui_menu_vocabulary),
                MenuDestination(AppScreen.TALK, MenuLabel.TALK, R.string.ui_menu_talk),
                MenuDestination(AppScreen.TAMIL_READING_PRACTICE, MenuLabel.GROUPED_READING, R.string.ui_menu_grouped_reading),
                MenuDestination(AppScreen.TEST_KNOWLEDGE, MenuLabel.QUIZ, R.string.ui_menu_quiz),
                // No learning-language label of its own yet: packs name the Practice group
                MenuDestination(AppScreen.VOICE_GAMES, MenuLabel.PRACTICE, R.string.ui_menu_voice)
            )
        ),
        MenuSection(
            id = "reading", label = MenuLabel.READING, titleRes = R.string.ui_menu_reading,
            icon = StopIcon.ReadingGroup,
            items = listOf(
                MenuDestination(AppScreen.READ_ALOUD, MenuLabel.STORIES, R.string.ui_menu_stories),
                MenuDestination(AppScreen.CUSTOM_READER, MenuLabel.CUSTOM, R.string.ui_menu_custom)
            )
        ),
        MenuSection(
            id = "parents", label = MenuLabel.PARENTS, titleRes = R.string.ui_menu_parents,
            icon = StopIcon.ParentsGroup,
            items = listOf(
                MenuDestination(AppScreen.PARENT_DASHBOARD, MenuLabel.PARENT_DASHBOARD, R.string.ui_parent_dashboard),
                MenuDestination(AppScreen.PROFILE_SELECT, MenuLabel.SWITCH_PROFILE, R.string.ui_switch_profile),
                MenuDestination(AppScreen.LICENSES, MenuLabel.LICENSES, R.string.ui_menu_licenses)
            )
        )
    )

    /** The same picture as on the home path. Vowels and consonants show a real letter of the learning language. */
    fun iconFor(screen: AppScreen, labels: PackLabels): StopIcon {
        return when (screen) {
            AppScreen.VOWELS -> StopIcon.Letter(labels.letter("vowel"))
            AppScreen.CONSONANTS -> StopIcon.Letter(labels.letter("consonant"))
            AppScreen.TAMIL_READING_PRACTICE -> StopIcon.Reading
            AppScreen.VOCABULARY_SPEECH -> StopIcon.Vocabulary
            AppScreen.READ_ALOUD -> StopIcon.Stories
            AppScreen.SONGS -> StopIcon.Songs
            AppScreen.TALK -> StopIcon.Talk
            AppScreen.VOICE_GAMES -> StopIcon.Talk
            AppScreen.TEST_KNOWLEDGE -> StopIcon.Quiz
            AppScreen.CUSTOM_READER -> StopIcon.OwnText
            AppScreen.PARENT_DASHBOARD -> StopIcon.ParentDashboard
            AppScreen.PROFILE_SELECT -> StopIcon.Profiles
            AppScreen.LICENSES -> StopIcon.Licenses
            else -> StopIcon.Home
        }
    }

    /** Every screen the menu can open. */
    val allDestinations: List<MenuDestination> = listOf(home) + sections.flatMap { it.items }

    /** The menu entry to highlight while [screen] is showing (a consonant's page counts as Consonants). */
    fun highlightFor(screen: AppScreen): AppScreen? = when (screen) {
        AppScreen.CONSONANT_FAMILY -> AppScreen.CONSONANTS
        AppScreen.LESSON -> null
        AppScreen.SETTINGS -> AppScreen.PARENT_DASHBOARD
        else -> screen
    }

    /** Interface-language title for the top bar, or null when the bar shows no title. */
    @StringRes
    fun chromeTitleRes(screen: AppScreen): Int? = when (screen) {
        AppScreen.LEARNING_PATH, AppScreen.PROFILE_SELECT, AppScreen.ONBOARDING -> null
        AppScreen.CONSONANT_FAMILY -> R.string.ui_menu_consonants
        AppScreen.LESSON -> R.string.ui_menu_lesson
        AppScreen.SETTINGS -> R.string.ui_settings
        else -> allDestinations.firstOrNull { it.screen == screen }?.titleRes
    }

    /** The accordion section that holds [screen], or null for Home and for lessons. */
    fun sectionIdFor(screen: AppScreen): String? {
        val target = highlightFor(screen) ?: return null
        return sections.firstOrNull { section -> section.items.any { it.screen == target } }?.id
    }

    /** Learning-language line for the top bar, or null when the bar shows no title. */
    fun chromeLearningTitle(labels: PackLabels, screen: AppScreen): String? {
        val label = when (screen) {
            AppScreen.LEARNING_PATH, AppScreen.PROFILE_SELECT -> return null
            AppScreen.CONSONANT_FAMILY -> MenuLabel.CONSONANTS
            AppScreen.LESSON -> MenuLabel.LESSON
            else -> allDestinations.firstOrNull { it.screen == screen }?.label ?: return null
        }
        return labels.menu(label.key)
    }
}
