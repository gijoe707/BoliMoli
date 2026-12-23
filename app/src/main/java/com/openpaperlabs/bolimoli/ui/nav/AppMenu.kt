package com.openpaperlabs.bolimoli.ui.nav

import androidx.annotation.StringRes
import com.openpaperlabs.bolimoli.AppScreen
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.theme.StopIcon

/** Which menu row this is. The learning-language line is chosen from this key. */
enum class MenuLabel {
    HOME, LETTERS, VOWELS, CONSONANTS, PRACTICE, VOCABULARY,
    GROUPED_READING, QUIZ, READING, STORIES, CUSTOM, PARENTS,
    PARENT_DASHBOARD, SWITCH_PROFILE, LICENSES, LESSON, CONTINUE, SAID_IT,
    PRACTISE_WORDS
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
    val items: List<MenuDestination>
)

/** The menu structure. Add new screens here so they are reachable from every page. */
object AppMenu {
    val home = MenuDestination(AppScreen.LEARNING_PATH, MenuLabel.HOME, R.string.ui_home)

    val sections: List<MenuSection> = listOf(
        MenuSection(
            id = "letters", label = MenuLabel.LETTERS, titleRes = R.string.ui_menu_letters,
            items = listOf(
                MenuDestination(AppScreen.VOWELS, MenuLabel.VOWELS, R.string.ui_menu_vowels),
                MenuDestination(AppScreen.CONSONANTS, MenuLabel.CONSONANTS, R.string.ui_menu_consonants)
            )
        ),
        MenuSection(
            id = "practice", label = MenuLabel.PRACTICE, titleRes = R.string.ui_practice,
            items = listOf(
                MenuDestination(AppScreen.VOCABULARY_SPEECH, MenuLabel.VOCABULARY, R.string.ui_menu_vocabulary),
                MenuDestination(AppScreen.TAMIL_READING_PRACTICE, MenuLabel.GROUPED_READING, R.string.ui_menu_grouped_reading),
                MenuDestination(AppScreen.TEST_KNOWLEDGE, MenuLabel.QUIZ, R.string.ui_menu_quiz)
            )
        ),
        MenuSection(
            id = "reading", label = MenuLabel.READING, titleRes = R.string.ui_menu_reading,
            items = listOf(
                MenuDestination(AppScreen.READ_ALOUD, MenuLabel.STORIES, R.string.ui_menu_stories),
                MenuDestination(AppScreen.CUSTOM_READER, MenuLabel.CUSTOM, R.string.ui_menu_custom)
            )
        ),
        MenuSection(
            id = "parents", label = MenuLabel.PARENTS, titleRes = R.string.ui_menu_parents,
            items = listOf(
                MenuDestination(AppScreen.PARENT_DASHBOARD, MenuLabel.PARENT_DASHBOARD, R.string.ui_parent_dashboard),
                MenuDestination(AppScreen.PROFILE_SELECT, MenuLabel.SWITCH_PROFILE, R.string.ui_switch_profile),
                MenuDestination(AppScreen.LICENSES, MenuLabel.LICENSES, R.string.ui_menu_licenses)
            )
        )
    )

    /** The same picture as on the home path. Vowels and consonants show a real letter of the learning language. */
    fun iconFor(screen: AppScreen, languageId: String): StopIcon {
        val (vowel, consonant) = SCRIPT_LETTERS[languageId] ?: SCRIPT_LETTERS.getValue("ta")
        return when (screen) {
            AppScreen.VOWELS -> StopIcon.Letter(vowel)
            AppScreen.CONSONANTS -> StopIcon.Letter(consonant)
            AppScreen.TAMIL_READING_PRACTICE -> StopIcon.Reading
            AppScreen.VOCABULARY_SPEECH -> StopIcon.Vocabulary
            AppScreen.READ_ALOUD -> StopIcon.Stories
            AppScreen.TEST_KNOWLEDGE -> StopIcon.Quiz
            AppScreen.CUSTOM_READER -> StopIcon.OwnText
            AppScreen.PARENT_DASHBOARD -> StopIcon.ParentDashboard
            AppScreen.PROFILE_SELECT -> StopIcon.Profiles
            AppScreen.LICENSES -> StopIcon.Licenses
            else -> StopIcon.Home
        }
    }

    private val SCRIPT_LETTERS = mapOf(
        "ta" to ("அ" to "க"), "hi" to ("अ" to "क"), "te" to ("అ" to "క"),
        "kn" to ("ಅ" to "ಕ"), "ml" to ("അ" to "ക")
    )

    /** Every screen the menu can open. */
    val allDestinations: List<MenuDestination> = listOf(home) + sections.flatMap { it.items }

    /** The menu entry to highlight while [screen] is showing (a consonant's page counts as Consonants). */
    fun highlightFor(screen: AppScreen): AppScreen? = when (screen) {
        AppScreen.CONSONANT_FAMILY -> AppScreen.CONSONANTS
        AppScreen.LESSON -> null
        else -> screen
    }

    /** Interface-language title for the top bar, or null when the bar shows no title. */
    @StringRes
    fun chromeTitleRes(screen: AppScreen): Int? = when (screen) {
        AppScreen.LEARNING_PATH, AppScreen.PROFILE_SELECT -> null
        AppScreen.CONSONANT_FAMILY -> R.string.ui_menu_consonants
        AppScreen.LESSON -> R.string.ui_menu_lesson
        else -> allDestinations.firstOrNull { it.screen == screen }?.titleRes
    }

    /** The accordion section that holds [screen], or null for Home and for lessons. */
    fun sectionIdFor(screen: AppScreen): String? {
        val target = highlightFor(screen) ?: return null
        return sections.firstOrNull { section -> section.items.any { it.screen == target } }?.id
    }

    /** Learning-language line for the top bar, or null when the bar shows no title. */
    fun chromeLearningTitle(languageId: String, screen: AppScreen): String? {
        val label = when (screen) {
            AppScreen.LEARNING_PATH, AppScreen.PROFILE_SELECT -> return null
            AppScreen.CONSONANT_FAMILY -> MenuLabel.CONSONANTS
            AppScreen.LESSON -> MenuLabel.LESSON
            else -> allDestinations.firstOrNull { it.screen == screen }?.label ?: return null
        }
        return learningLabel(languageId, label)
    }

    /** Top line of a menu row, in the language the child is learning. */
    fun learningLabel(languageId: String, label: MenuLabel): String {
        val table = LEARNING_LABELS[languageId] ?: LEARNING_LABELS.getValue("ta")
        return table.getValue(label)
    }

    private val LEARNING_LABELS: Map<String, Map<MenuLabel, String>> = mapOf(
        "ta" to mapOf(
            MenuLabel.HOME to "முகப்பு",
            MenuLabel.LETTERS to "எழுத்துகள்",
            MenuLabel.VOWELS to "உயிர் எழுத்துகள்",
            MenuLabel.CONSONANTS to "மெய் எழுத்துகள்",
            MenuLabel.PRACTICE to "பயிற்சி",
            MenuLabel.VOCABULARY to "வார்த்தை உச்சரிப்பு",
            MenuLabel.GROUPED_READING to "வாசிப்புப் பயிற்சி",
            MenuLabel.QUIZ to "அறிவு சோதனை",
            MenuLabel.READING to "வாசிப்பு",
            MenuLabel.STORIES to "கதை வாசித்தல்",
            MenuLabel.CUSTOM to "உரை வாசிப்பு",
            MenuLabel.PARENTS to "பெற்றோர் மற்றும் தகவல்",
            MenuLabel.PARENT_DASHBOARD to "பெற்றோர் பகுதி",
            MenuLabel.SWITCH_PROFILE to "சுயவிவரத்தை மாற்று",
            MenuLabel.LICENSES to "உரிமங்கள்",
            MenuLabel.LESSON to "பாடம்",
            MenuLabel.CONTINUE to "தொடரவும்",
            MenuLabel.SAID_IT to "நான் சொன்னேன்",
            MenuLabel.PRACTISE_WORDS to "சொல் பயிற்சி"
        ),
        "ml" to mapOf(
            MenuLabel.HOME to "മുഖപ്പ്",
            MenuLabel.LETTERS to "അക്ഷരങ്ങൾ",
            MenuLabel.VOWELS to "സ്വരാക്ഷരങ്ങൾ",
            MenuLabel.CONSONANTS to "വ്യഞ്ജനാക്ഷരങ്ങൾ",
            MenuLabel.PRACTICE to "പരിശീലനം",
            MenuLabel.VOCABULARY to "പദങ്ങളും ഉച്ചാരണവും",
            MenuLabel.GROUPED_READING to "വായനാ പരിശീലനം",
            MenuLabel.QUIZ to "അറിവ് പരിശോധന",
            MenuLabel.READING to "വായന",
            MenuLabel.STORIES to "കഥ വായന",
            MenuLabel.CUSTOM to "സ്വന്തം എഴുത്ത്",
            MenuLabel.PARENTS to "രക്ഷിതാക്കളും വിവരവും",
            MenuLabel.PARENT_DASHBOARD to "രക്ഷിതാക്കളുടെ ഭാഗം",
            MenuLabel.SWITCH_PROFILE to "പ്രൊഫൈൽ മാറ്റുക",
            MenuLabel.LICENSES to "അനുമതികൾ",
            MenuLabel.LESSON to "പാഠം",
            MenuLabel.CONTINUE to "തുടരുക",
            MenuLabel.SAID_IT to "ഞാൻ പറഞ്ഞു",
            MenuLabel.PRACTISE_WORDS to "വാക്ക് പരിശീലനം"
        ),
        "hi" to mapOf(
            MenuLabel.HOME to "मुखपृष्ठ",
            MenuLabel.LETTERS to "अक्षर",
            MenuLabel.VOWELS to "स्वर",
            MenuLabel.CONSONANTS to "व्यंजन",
            MenuLabel.PRACTICE to "अभ्यास",
            MenuLabel.VOCABULARY to "शब्द और उच्चारण",
            MenuLabel.GROUPED_READING to "पढ़ने का अभ्यास",
            MenuLabel.QUIZ to "ज्ञान परीक्षा",
            MenuLabel.READING to "पठन",
            MenuLabel.STORIES to "कहानी पढ़ना",
            MenuLabel.CUSTOM to "अपना पाठ पढ़ें",
            MenuLabel.PARENTS to "माता-पिता और जानकारी",
            MenuLabel.PARENT_DASHBOARD to "अभिभावक भाग",
            MenuLabel.SWITCH_PROFILE to "प्रोफ़ाइल बदलें",
            MenuLabel.LICENSES to "लाइसेंस",
            MenuLabel.LESSON to "पाठ",
            MenuLabel.CONTINUE to "जारी रखें",
            MenuLabel.SAID_IT to "मैंने कहा",
            MenuLabel.PRACTISE_WORDS to "शब्द अभ्यास"
        ),
        "te" to mapOf(
            MenuLabel.HOME to "ముఖపుట",
            MenuLabel.LETTERS to "అక్షరాలు",
            MenuLabel.VOWELS to "అచ్చులు",
            MenuLabel.CONSONANTS to "హల్లులు",
            MenuLabel.PRACTICE to "అభ్యాసం",
            MenuLabel.VOCABULARY to "పదాలు మరియు ఉచ్చారణ",
            MenuLabel.GROUPED_READING to "చదువు అభ్యాసం",
            MenuLabel.QUIZ to "జ్ఞాన పరీక్ష",
            MenuLabel.READING to "చదువు",
            MenuLabel.STORIES to "కథలు చదవడం",
            MenuLabel.CUSTOM to "మీ పాఠం",
            MenuLabel.PARENTS to "తల్లిదండ్రులు మరియు సమాచారం",
            MenuLabel.PARENT_DASHBOARD to "తల్లిదండ్రుల విభాగం",
            MenuLabel.SWITCH_PROFILE to "ప్రొఫైల్ మార్చండి",
            MenuLabel.LICENSES to "లైసెన్సులు",
            MenuLabel.LESSON to "పాఠం",
            MenuLabel.CONTINUE to "కొనసాగించండి",
            MenuLabel.SAID_IT to "నేను చెప్పాను",
            MenuLabel.PRACTISE_WORDS to "పదాల అభ్యాసం"
        ),
        "kn" to mapOf(
            MenuLabel.HOME to "ಮುಖಪುಟ",
            MenuLabel.LETTERS to "ಅಕ್ಷರಗಳು",
            MenuLabel.VOWELS to "ಸ್ವರಗಳು",
            MenuLabel.CONSONANTS to "ವ್ಯಂಜನಗಳು",
            MenuLabel.PRACTICE to "ಅಭ್ಯಾಸ",
            MenuLabel.VOCABULARY to "ಪದಗಳು ಮತ್ತು ಉಚ್ಚಾರ",
            MenuLabel.GROUPED_READING to "ಓದುವ ಅಭ್ಯಾಸ",
            MenuLabel.QUIZ to "ಜ್ಞಾನ ಪರೀಕ್ಷೆ",
            MenuLabel.READING to "ಓದು",
            MenuLabel.STORIES to "ಕಥೆ ಓದುವಿಕೆ",
            MenuLabel.CUSTOM to "ನಿಮ್ಮ ಬರಹ",
            MenuLabel.PARENTS to "ಪೋಷಕರು ಮತ್ತು ಮಾಹಿತಿ",
            MenuLabel.PARENT_DASHBOARD to "ಪೋಷಕರ ವಿಭಾಗ",
            MenuLabel.SWITCH_PROFILE to "ಪ್ರೊಫೈಲ್ ಬದಲಿಸಿ",
            MenuLabel.LICENSES to "ಪರವಾನಗಿಗಳು",
            MenuLabel.LESSON to "ಪಾಠ",
            MenuLabel.CONTINUE to "ಮುಂದುವರಿಸಿ",
            MenuLabel.SAID_IT to "ನಾನು ಹೇಳಿದೆ",
            MenuLabel.PRACTISE_WORDS to "ಪದ ಅಭ್ಯಾಸ"
        )
    )
}
