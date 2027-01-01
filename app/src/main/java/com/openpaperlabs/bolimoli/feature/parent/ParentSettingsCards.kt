package com.openpaperlabs.bolimoli.feature.parent

import com.openpaperlabs.bolimoli.ui.nav.LocalLearningLanguageId
import com.openpaperlabs.bolimoli.ui.nav.LanguagePickerDialog
import com.openpaperlabs.bolimoli.ui.nav.languageName
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.nav.InterfaceLanguageOption
import com.openpaperlabs.bolimoli.ui.theme.BoliChipIdle
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil

/** Daily Goal Settings Card (Updates Main Activity goal in real-time) */
@Composable
fun DailyGoalCard(
    dailyGoalMinutes: Int, onDailyGoalChange: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            ParentLines(ParentLabel.DAILY_GOAL)
            Text(
                text = stringResource(R.string.ui_daily_goal_hint),
                fontSize = 12.sp,
                fontFamily = KidsTamil,
                color = BoliTextSecondaryLight
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                com.openpaperlabs.bolimoli.core.progress.ProgressState.GOAL_CHOICES.forEach { mins ->
                    val isSelected = (dailyGoalMinutes == mins)
                    Button(
                        onClick = { onDailyGoalChange(mins) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) BoliPurple else BoliChipIdle,
                            contentColor = if (isSelected) Color.White else BoliTextPrimaryLight
                        )
                    ) {
                        Text(
                            "${mins}m",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

/** Background music: a parent setting that stays as last set */
@Composable
fun MusicCard(
    musicEnabled: Boolean, onMusicEnabledChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                ParentLines(ParentLabel.MUSIC)
                Text(
                    text = stringResource(R.string.ui_background_music_hint),
                    fontSize = 12.sp,
                    fontFamily = KidsTamil,
                    color = BoliTextSecondaryLight
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = musicEnabled,
                onCheckedChange = onMusicEnabledChange
            )
        }
    }
}

/** Shows the text of the progress report before it is handed to another app. */
@Composable
fun ReportDialog(
    profileName: String,
    streakLabel: String,
    totalMastered: Int,
    totalUnits: Int,
    completionPercent: Int,
    minutesLearnedToday: Int,
    dailyGoalMinutes: Int,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val shareChooser = stringResource(R.string.ui_share_chooser)
    val shareFailed = stringResource(R.string.ui_share_failed)
    val reportText = """
        ${stringResource(R.string.ui_report_title)}
        ${languageName(LocalLearningLanguageId.current)}
        ${stringResource(R.string.ui_report_student)}: $profileName
        ${stringResource(R.string.ui_report_streak)}: $streakLabel
        ${stringResource(R.string.ui_report_letters)}: $totalMastered / $totalUnits
        ${stringResource(R.string.ui_report_completion)}: $completionPercent%
        ${stringResource(R.string.ui_report_minutes)}: $minutesLearnedToday / $dailyGoalMinutes
    """.trimIndent()

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { ParentLines(ParentLabel.EXPORT) },
        text = {
            Text(reportText, fontSize = 13.sp, fontFamily = KidsTamil)
        },
        confirmButton = {
            Button(onClick = {
                val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, reportText)
                    type = "text/plain"
                }
                runCatching { context.startActivity(Intent.createChooser(sendIntent, shareChooser)) }
                    .onFailure { Toast.makeText(context, shareFailed, Toast.LENGTH_LONG).show() }
                onDismiss()
            }) {
                ParentLines(
                    ParentLabel.SHARE,
                    titleColor = Color.White,
                    subtitleColor = Color.White,
                    titleSize = 14.sp,
                    centered = true
                )
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) {
                ParentLines(ParentLabel.CLOSE, titleSize = 14.sp, centered = true)
            }
        }
    )
}

internal enum class MasteryFilter {
    NEEDS_PRACTICE, MASTERED, NOT_STARTED, ALL
}

@Composable
internal fun masteryFilterLabel(filter: MasteryFilter): String = when (filter) {
    MasteryFilter.NEEDS_PRACTICE -> stringResource(R.string.ui_filter_needs_practice)
    MasteryFilter.MASTERED -> stringResource(R.string.ui_filter_mastered)
    MasteryFilter.NOT_STARTED -> stringResource(R.string.ui_filter_not_started)
    MasteryFilter.ALL -> stringResource(R.string.ui_filter_all)
}

@Composable
internal fun ParentLanguageChoice(
    title: String,
    selectedTag: String,
    options: List<InterfaceLanguageOption>,
    onSelect: (String) -> Unit
) {
    var choosing by remember { mutableStateOf(false) }
    val selected = options.firstOrNull { it.tag == selectedTag } ?: options.firstOrNull() ?: return

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = KidsTamil
        )
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { choosing = true }
        ) {
            Text(
                listOf(selected.name, languageName(selected.tag)).distinct().joinToString(" / "),
                modifier = Modifier.weight(1f),
                fontFamily = KidsTamil
            )
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null)
        }
    }
    if (choosing) {
        LanguagePickerDialog(
            title = title,
            options = options,
            selectedTag = selected.tag,
            onDismiss = { choosing = false },
            onSelect = {
                choosing = false
                onSelect(it)
            }
        )
    }
}
