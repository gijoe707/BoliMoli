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
import com.openpaperlabs.bolimoli.ui.nav.LocalPackLabels
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil

/** Short parent-page labels. The top line follows the learning language. */
enum class ParentLabel {
    PROFILES, ADD, SWITCH, DELETE, CANCEL,
    LETTERS_LEARNED, NEEDS_ATTENTION, TODAY_PRACTICE,
    WEAK_SOUNDS, MASTERY_MAP, DAILY_GOAL, MUSIC,
    EXPORT, SHARE, CLOSE, ACTIVE_PROFILE,
    NEW_PROFILE, EDIT_PROFILE, SAVE;

    /** Its key in the "parent" group of labels.json. */
    val key: String = name.lowercase()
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
fun parentLearning(label: ParentLabel): String = LocalPackLabels.current.parent(label.key)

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
