package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.core.curriculum.ExerciseType
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsAnswer
import com.openpaperlabs.bolimoli.ui.theme.KidsChoiceTile
import com.openpaperlabs.bolimoli.ui.theme.KidsIconButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.openpaperlabs.bolimoli.core.curriculum.LessonExercise

@Composable
fun ListenAndTapView(
    exercise: LessonExercise,
    selectedOptionId: String?,
    isCorrectFeedback: Boolean?,
    onPlaySound: () -> Unit,
    onSelectOption: (com.openpaperlabs.bolimoli.core.curriculum.ExerciseOption) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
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

        if (exercise.type == ExerciseType.MATCH_PICTURE) {
            exercise.targetWord?.let { WordIllustration(it.illustration, Modifier.size(120.dp)) }
            Spacer(modifier = Modifier.height(12.dp))
        }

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
