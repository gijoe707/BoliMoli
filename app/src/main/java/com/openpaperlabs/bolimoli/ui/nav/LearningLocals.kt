package com.openpaperlabs.bolimoli.ui.nav

import android.view.View
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.curriculum.Curriculum
import com.openpaperlabs.bolimoli.core.curriculum.ReadingHints
import com.openpaperlabs.bolimoli.core.curriculum.MeaningLookup
import com.openpaperlabs.bolimoli.core.curriculum.WordLookup
import com.openpaperlabs.bolimoli.core.language.PackLabels
import com.openpaperlabs.bolimoli.core.language.SpeechMetadata
import java.util.Locale

// What every screen may need to know about the language being learned. MainActivity provides all of it.

/** The language the child is learning. */
val LocalLearningLanguageId = staticCompositionLocalOf { "ta" }

/** Texts in the learning language, from the pack's labels.json. */
val LocalPackLabels = staticCompositionLocalOf<PackLabels> { error("No language pack loaded") }

val LocalCurriculum = staticCompositionLocalOf<Curriculum> { error("No language pack loaded") }
val LocalReadingHints = staticCompositionLocalOf { ReadingHints.NONE }

/** Word meanings in the interface language. */
val LocalMeanings = staticCompositionLocalOf { MeaningLookup.ENGLISH }

/** The words of the learning language that have a meaning to show. */
val LocalDictionary = staticCompositionLocalOf { WordLookup.EMPTY }

/** The voice, recognizer locale and speech rules of the learning language. */
val LocalSpeech = staticCompositionLocalOf<SpeechMetadata> { error("No language pack loaded") }

/** False when the phone cannot speak the learning language. */
val LocalHasVoice = staticCompositionLocalOf { true }

val LocalLearningDirection = staticCompositionLocalOf { LayoutDirection.Ltr }

/** Lays out learning text in its own direction, whatever the direction of the interface is. */
@Composable
fun LearningDirection(content: @Composable () -> Unit) =
    CompositionLocalProvider(LocalLayoutDirection provides LocalLearningDirection.current, content = content)

/** Back to the direction of the interface, for its texts inside [LearningDirection]. */
@Composable
fun InterfaceDirection(content: @Composable () -> Unit) {
    val rtl = LocalConfiguration.current.layoutDirection == View.LAYOUT_DIRECTION_RTL
    CompositionLocalProvider(
        LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
        content = content
    )
}

/** The name of a language in the interface language. */
@Composable
fun languageName(languageId: String): String {
    val res = languageNameRes(languageId)
    if (res != null) return stringResource(res)
    return Locale.forLanguageTag(languageId).getDisplayLanguage(LocalConfiguration.current.locales[0])
}

@StringRes
private fun languageNameRes(languageId: String): Int? = when (languageId) {
    "en" -> R.string.ui_lang_en
    "as" -> R.string.ui_lang_as
    "bn" -> R.string.ui_lang_bn
    "brx" -> R.string.ui_lang_brx
    "doi" -> R.string.ui_lang_doi
    "gu" -> R.string.ui_lang_gu
    "hi" -> R.string.ui_lang_hi
    "kn" -> R.string.ui_lang_kn
    "ks" -> R.string.ui_lang_ks
    "kok" -> R.string.ui_lang_kok
    "mai" -> R.string.ui_lang_mai
    "ml" -> R.string.ui_lang_ml
    "mni" -> R.string.ui_lang_mni
    "mr" -> R.string.ui_lang_mr
    "ne" -> R.string.ui_lang_ne
    "or" -> R.string.ui_lang_or
    "pa" -> R.string.ui_lang_pa
    "sa" -> R.string.ui_lang_sa
    "sat" -> R.string.ui_lang_sat
    "sd" -> R.string.ui_lang_sd
    "ta" -> R.string.ui_lang_ta
    "te" -> R.string.ui_lang_te
    "ur" -> R.string.ui_lang_ur
    else -> null
}
