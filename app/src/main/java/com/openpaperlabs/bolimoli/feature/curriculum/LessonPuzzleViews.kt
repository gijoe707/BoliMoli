package com.openpaperlabs.bolimoli.feature.curriculum

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.curriculum.LessonExercise
import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleLip
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsDepth
import com.openpaperlabs.bolimoli.ui.theme.KidsIconButton
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.kidsShake

@Composable
private fun PuzzleColumn(exercise: LessonExercise, onPlaySound: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = exercise.promptText,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = BoliTextPrimaryLight,
            textAlign = TextAlign.Center
        )
        exercise.targetWord?.illustration?.takeIf { it.isNotBlank() }?.let {
            WordIllustration(it, Modifier.size(120.dp))
        }
        KidsIconButton(
            icon = Icons.Default.PlayArrow,
            contentDescription = stringResource(R.string.ui_tap_to_hear),
            onClick = onPlaySound,
            container = BoliPurple,
            lip = BoliPurpleLip,
            iconTint = Color.White
        )
        content()
    }
}

@Composable
private fun PartTile(text: String, container: Color, enabled: Boolean = true, shake: Int = 0, onClick: (() -> Unit)? = null) {
    KidsDepth(
        container = container,
        lip = StageLip,
        modifier = Modifier.kidsShake(shake),
        shape = RoundedCornerShape(18.dp),
        enabled = enabled,
        onClick = onClick
    ) {
        Text(text, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight)
    }
}

/** Shuffled letters are tapped in order until they make the word. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BuildWordView(exercise: LessonExercise, onPlaySound: () -> Unit, onWrong: () -> Unit, onBuilt: () -> Unit) {
    val word = exercise.targetWord?.text ?: return
    var built by remember { mutableStateOf("") }
    var used by remember { mutableStateOf(emptySet<Int>()) }
    var missed by remember { mutableStateOf(-1 to 0) }
    var tries by remember { mutableIntStateOf(0) }
    PuzzleColumn(exercise, onPlaySound) {
        LearningDirection {
            PartTile(built.ifEmpty { " _ " }, if (built == word) BoliSuccessContainer else Color.White)
        }
        Spacer(Modifier.height(8.dp))
        LearningDirection {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                exercise.parts.forEachIndexed { index, part ->
                    PartTile(
                        text = part,
                        container = BoliPurpleContainer,
                        enabled = index !in used,
                        shake = if (missed.first == index) missed.second else 0
                    ) {
                        // Compared as text, so either of two equal letters will do
                        if (word.startsWith(built + part)) {
                            built += part
                            used = used + index
                            if (built == word) onBuilt()
                        } else {
                            missed = index to ++tries
                            onWrong()
                        }
                    }
                }
            }
        }
    }
}

/** The child says the word and claps its parts. Nothing is listened for, so it is their own word for it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SayAndActView(exercise: LessonExercise, done: Boolean, onPlaySound: () -> Unit, onDone: () -> Unit) {
    PuzzleColumn(exercise, onPlaySound) {
        LearningDirection {
            Text(
                exercise.targetWord?.text.orEmpty(),
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = BoliTextPrimaryLight
            )
        }
        LearningDirection {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                exercise.parts.forEach { PartTile(it, if (done) BoliSuccessContainer else Color.White) }
            }
        }
        KidsButton(label = stringResource(R.string.ui_i_did_it), onClick = onDone, enabled = !done)
    }
}
