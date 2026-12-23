package com.openpaperlabs.bolimoli.feature.parent

import com.openpaperlabs.bolimoli.ui.nav.needsInterfaceLine
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.nav.LocalLearningLanguageId
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil

/** Short parent-page labels. The top line follows the learning language. */
enum class ParentLabel {
    PROFILES, ADD, SWITCH, DELETE, CANCEL,
    LETTERS_LEARNED, NEEDS_ATTENTION, TODAY_PRACTICE,
    WEAK_SOUNDS, MASTERY_MAP, DAILY_GOAL, MUSIC,
    EXPORT, SHARE, CLOSE, ACTIVE_PROFILE,
    NEW_PROFILE, EDIT_PROFILE, SAVE
}

@StringRes
fun ParentLabel.interfaceRes(): Int = when (this) {
    ParentLabel.PROFILES -> R.string.ui_profiles
    ParentLabel.ADD -> R.string.ui_add
    ParentLabel.SWITCH -> R.string.ui_switch
    ParentLabel.DELETE -> R.string.ui_delete
    ParentLabel.CANCEL -> R.string.ui_cancel
    ParentLabel.LETTERS_LEARNED -> R.string.ui_letters_learned
    ParentLabel.NEEDS_ATTENTION -> R.string.ui_needs_attention
    ParentLabel.TODAY_PRACTICE -> R.string.ui_today_practice
    ParentLabel.WEAK_SOUNDS -> R.string.ui_weak_sounds
    ParentLabel.MASTERY_MAP -> R.string.ui_mastery_map
    ParentLabel.DAILY_GOAL -> R.string.ui_daily_goal_settings
    ParentLabel.MUSIC -> R.string.ui_background_music
    ParentLabel.EXPORT -> R.string.ui_export_report
    ParentLabel.SHARE -> R.string.ui_share
    ParentLabel.CLOSE -> R.string.ui_close
    ParentLabel.ACTIVE_PROFILE -> R.string.ui_active_profile
    ParentLabel.NEW_PROFILE -> R.string.ui_new_profile
    ParentLabel.EDIT_PROFILE -> R.string.ui_edit_profile
    ParentLabel.SAVE -> R.string.ui_save
}

@Composable
fun parentLearning(label: ParentLabel): String {
    val table = LEARNING[LocalLearningLanguageId.current] ?: LEARNING.getValue("ta")
    return table.getValue(label)
}

/** Learning language on the first line, interface language on the second. */
@Composable
fun ParentLines(
    label: ParentLabel,
    titleColor: Color = BoliTextPrimaryLight,
    titleSize: TextUnit = 16.sp,
    subtitleColor: Color = BoliTextSecondaryLight,
    titleAlign: TextAlign = TextAlign.Start,
    centered: Boolean = false
) {
    Column(
        modifier = if (centered) Modifier.fillMaxWidth() else Modifier,
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    ) {
        Text(
            text = parentLearning(label),
            modifier = if (centered) Modifier.fillMaxWidth() else Modifier,
            fontFamily = KidsTamil,
            fontWeight = FontWeight.Bold,
            fontSize = titleSize,
            color = titleColor,
            textAlign = if (centered) TextAlign.Center else titleAlign,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (needsInterfaceLine()) {
            Text(
                text = stringResource(label.interfaceRes()),
                modifier = if (centered) Modifier.fillMaxWidth() else Modifier,
                fontFamily = KidsTamil,
                fontSize = 12.sp,
                color = subtitleColor,
                textAlign = if (centered) TextAlign.Center else titleAlign,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private val LEARNING: Map<String, Map<ParentLabel, String>> = mapOf(
    "ta" to mapOf(
        ParentLabel.PROFILES to "சுயவிவரங்கள்",
        ParentLabel.ADD to "சேர்",
        ParentLabel.SWITCH to "மாற்று",
        ParentLabel.DELETE to "நீக்கு",
        ParentLabel.CANCEL to "ரத்து",
        ParentLabel.LETTERS_LEARNED to "கற்ற எழுத்துகள்",
        ParentLabel.NEEDS_ATTENTION to "கவனிக்க வேண்டும்",
        ParentLabel.TODAY_PRACTICE to "இன்றைய பயிற்சி",
        ParentLabel.WEAK_SOUNDS to "கவனிக்க வேண்டிய ஒலிகள்",
        ParentLabel.MASTERY_MAP to "தேர்ச்சி வரைபடம்",
        ParentLabel.DAILY_GOAL to "தினசரி இலக்கு",
        ParentLabel.MUSIC to "பின்னணி இசை",
        ParentLabel.EXPORT to "அறிக்கை பகிர்தல்",
        ParentLabel.SHARE to "பகிர்",
        ParentLabel.CLOSE to "மூடு",
        ParentLabel.ACTIVE_PROFILE to "செயலில் உள்ள மாணவர்",
        ParentLabel.NEW_PROFILE to "புதிய சுயவிவரம்",
        ParentLabel.EDIT_PROFILE to "சுயவிவரத்தைத் திருத்து",
        ParentLabel.SAVE to "சேமி"
    ),
    "ml" to mapOf(
        ParentLabel.PROFILES to "പ്രൊഫൈലുകൾ",
        ParentLabel.ADD to "ചേർക്കുക",
        ParentLabel.SWITCH to "മാറ്റുക",
        ParentLabel.DELETE to "നീക്കം ചെയ്യുക",
        ParentLabel.CANCEL to "റദ്ദാക്കുക",
        ParentLabel.LETTERS_LEARNED to "പഠിച്ച അക്ഷരങ്ങൾ",
        ParentLabel.NEEDS_ATTENTION to "ശ്രദ്ധിക്കണം",
        ParentLabel.TODAY_PRACTICE to "ഇന്നത്തെ പരിശീലനം",
        ParentLabel.WEAK_SOUNDS to "ശ്രദ്ധ വേണ്ട ശബ്ദങ്ങൾ",
        ParentLabel.MASTERY_MAP to "വൈദഗ്ധ്യ ഭൂപടം",
        ParentLabel.DAILY_GOAL to "ദിവസ ലക്ഷ്യം",
        ParentLabel.MUSIC to "പശ്ചാത്തല സംഗീതം",
        ParentLabel.EXPORT to "റിപ്പോർട്ട് പങ്കിടുക",
        ParentLabel.SHARE to "പങ്കിടുക",
        ParentLabel.CLOSE to "അടയ്ക്കുക",
        ParentLabel.ACTIVE_PROFILE to "സജീവ പ്രൊഫൈൽ",
        ParentLabel.NEW_PROFILE to "പുതിയ പ്രൊഫൈൽ",
        ParentLabel.EDIT_PROFILE to "പ്രൊഫൈൽ തിരുത്തുക",
        ParentLabel.SAVE to "സംരക്ഷിക്കുക"
    ),
    "hi" to mapOf(
        ParentLabel.PROFILES to "प्रोफ़ाइल",
        ParentLabel.ADD to "जोड़ें",
        ParentLabel.SWITCH to "बदलें",
        ParentLabel.DELETE to "हटाएँ",
        ParentLabel.CANCEL to "रद्द करें",
        ParentLabel.LETTERS_LEARNED to "सीखे अक्षर",
        ParentLabel.NEEDS_ATTENTION to "ध्यान दें",
        ParentLabel.TODAY_PRACTICE to "आज का अभ्यास",
        ParentLabel.WEAK_SOUNDS to "कमज़ोर ध्वनियाँ",
        ParentLabel.MASTERY_MAP to "निपुणता नक्शा",
        ParentLabel.DAILY_GOAL to "दैनिक लक्ष्य",
        ParentLabel.MUSIC to "पृष्ठभूमि संगीत",
        ParentLabel.EXPORT to "रिपोर्ट साझा करें",
        ParentLabel.SHARE to "साझा करें",
        ParentLabel.CLOSE to "बंद करें",
        ParentLabel.ACTIVE_PROFILE to "सक्रिय प्रोफ़ाइल",
        ParentLabel.NEW_PROFILE to "नई प्रोफ़ाइल",
        ParentLabel.EDIT_PROFILE to "प्रोफ़ाइल बदलें",
        ParentLabel.SAVE to "सहेजें"
    ),
    "te" to mapOf(
        ParentLabel.PROFILES to "ప్రొఫైల్‌లు",
        ParentLabel.ADD to "చేర్చు",
        ParentLabel.SWITCH to "మార్చు",
        ParentLabel.DELETE to "తొలగించు",
        ParentLabel.CANCEL to "రద్దు",
        ParentLabel.LETTERS_LEARNED to "నేర్చిన అక్షరాలు",
        ParentLabel.NEEDS_ATTENTION to "గమనించండి",
        ParentLabel.TODAY_PRACTICE to "నేటి అభ్యాసం",
        ParentLabel.WEAK_SOUNDS to "బలహీన ధ్వనులు",
        ParentLabel.MASTERY_MAP to "నైపుణ్య పటం",
        ParentLabel.DAILY_GOAL to "రోజువారీ లక్ష్యం",
        ParentLabel.MUSIC to "నేపథ్య సంగీతం",
        ParentLabel.EXPORT to "నివేదిక పంచుకోండి",
        ParentLabel.SHARE to "పంచుకోండి",
        ParentLabel.CLOSE to "మూసివేయి",
        ParentLabel.ACTIVE_PROFILE to "చురుకైన ప్రొఫైల్",
        ParentLabel.NEW_PROFILE to "కొత్త ప్రొఫైల్",
        ParentLabel.EDIT_PROFILE to "ప్రొఫైల్ మార్చండి",
        ParentLabel.SAVE to "సేవ్ చేయండి"
    ),
    "kn" to mapOf(
        ParentLabel.PROFILES to "ಪ್ರೊಫೈಲ್‌ಗಳು",
        ParentLabel.ADD to "ಸೇರಿಸಿ",
        ParentLabel.SWITCH to "ಬದಲಿಸಿ",
        ParentLabel.DELETE to "ಅಳಿಸಿ",
        ParentLabel.CANCEL to "ರದ್ದು",
        ParentLabel.LETTERS_LEARNED to "ಕಲಿತ ಅಕ್ಷರಗಳು",
        ParentLabel.NEEDS_ATTENTION to "ಗಮನಿಸಿ",
        ParentLabel.TODAY_PRACTICE to "ಇಂದಿನ ಅಭ್ಯಾಸ",
        ParentLabel.WEAK_SOUNDS to "ದುರ್ಬಲ ಧ್ವನಿಗಳು",
        ParentLabel.MASTERY_MAP to "ಪ್ರಾವೀಣ್ಯ ನಕ್ಷೆ",
        ParentLabel.DAILY_GOAL to "ದೈನಂದಿನ ಗುರಿ",
        ParentLabel.MUSIC to "ಹಿನ್ನೆಲೆ ಸಂಗೀತ",
        ParentLabel.EXPORT to "ವರದಿ ಹಂಚಿ",
        ParentLabel.SHARE to "ಹಂಚಿ",
        ParentLabel.CLOSE to "ಮುಚ್ಚಿ",
        ParentLabel.ACTIVE_PROFILE to "ಸಕ್ರಿಯ ಪ್ರೊಫೈಲ್",
        ParentLabel.NEW_PROFILE to "ಹೊಸ ಪ್ರೊಫೈಲ್",
        ParentLabel.EDIT_PROFILE to "ಪ್ರೊಫೈಲ್ ಸಂಪಾದಿಸಿ",
        ParentLabel.SAVE to "ಉಳಿಸಿ"
    )
)
