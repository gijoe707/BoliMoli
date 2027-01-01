package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.nav.LocalMeanings
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleDark
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsAnswer
import com.openpaperlabs.bolimoli.ui.theme.KidsChoiceTile
import com.openpaperlabs.bolimoli.ui.theme.KidsIconButton
import com.openpaperlabs.bolimoli.ui.theme.KidsLatin
import com.openpaperlabs.bolimoli.ui.theme.KidsStageBox
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.core.curriculum.LessonExercise

@Composable
fun HearAndSeeView(
    exercise: LessonExercise,
    onPlaySound: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = exercise.promptText,
            style = MaterialTheme.typography.titleLarge,
            fontFamily = KidsTamil,
            color = BoliTextPrimaryLight
        )

        Spacer(modifier = Modifier.height(24.dp))

        KidsStageBox(modifier = Modifier.size(220.dp)) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clickable { onPlaySound() },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = exercise.targetUnit.text,
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = KidsTamil,
                    color = BoliPurpleDark
                )
                Text(
                    text = stringResource(R.string.ui_tap_to_hear),
                    fontFamily = KidsLatin,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = BoliTextSecondaryLight
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.ui_keyword, exercise.targetUnit.keywordTamil, exercise.targetUnit.startingWords.firstOrNull()?.let { LocalMeanings.current.of(it.concept, it.wordEnglish) } ?: exercise.targetUnit.keywordEnglish),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = BoliTextSecondaryLight
        )
    }
}

@Composable
fun ListenAndTapView(
    exercise: LessonExercise,
    selectedOptionId: String?,
    isCorrectFeedback: Boolean?,
    onPlaySound: () -> Unit,
    onSelectOption: (com.openpaperlabs.bolimoli.core.curriculum.ExerciseOption) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = exercise.promptText,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = BoliTextPrimaryLight
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Audio Prompt Play Button
        KidsIconButton(
            icon = Icons.Default.PlayArrow,
            contentDescription = stringResource(R.string.ui_tap_to_hear),
            onClick = onPlaySound,
            container = BoliPurple,
            lip = com.openpaperlabs.bolimoli.ui.theme.BoliPurpleLip,
            iconTint = Color.White
        )

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            exercise.options.forEach { option ->
                val isSelected = selectedOptionId == option.id
                val state = when {
                    isSelected && isCorrectFeedback == true -> KidsAnswer.Correct
                    isSelected && isCorrectFeedback == false -> KidsAnswer.Wrong
                    else -> KidsAnswer.Idle
                }
                LearningDirection {
                    KidsChoiceTile(
                        label = option.text,
                        subtext = option.subtext,
                        state = state,
                        shakeTrigger = if (state == KidsAnswer.Wrong) 1 else 0,
                        onClick = { onSelectOption(option) }
                    )
                }
            }
        }
    }
}
