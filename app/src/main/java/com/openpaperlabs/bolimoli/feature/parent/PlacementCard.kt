package com.openpaperlabs.bolimoli.feature.parent

import com.openpaperlabs.bolimoli.ui.theme.BoliText
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.curriculum.PhonicsUnit
import com.openpaperlabs.bolimoli.core.curriculum.Placement
import com.openpaperlabs.bolimoli.core.language.SpeechMetadata
import com.openpaperlabs.bolimoli.feature.games.rememberGameVoice
import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.theme.BoliCard
import com.openpaperlabs.bolimoli.ui.theme.BoliDialog
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight

private const val CHOICES = 3

/** A few listen-and-tap questions that end in the lessons to open next. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlacementCard(
    letters: List<PhonicsUnit>,
    completedUnitIds: Set<String>,
    speech: SpeechMetadata,
    onOpenLesson: (String) -> Unit
) {
    if (letters.size < CHOICES) return
    var running by remember(letters) { mutableStateOf(false) }
    var answers by remember(letters) { mutableStateOf(emptyList<Boolean>()) }
    val sample = remember(letters) { Placement.sample(letters.size) }
    val over = Placement.isOver(answers, sample.size)

    BoliCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.ui_place), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight)
            Text(stringResource(R.string.ui_place_hint), fontSize = 14.sp, color = BoliTextSecondaryLight)
            if (over) {
                val next = Placement.suggest(letters.map { it.id }, Placement.startAt(sample, answers), completedUnitIds)
                Text(stringResource(R.string.ui_place_result), fontSize = 14.sp, color = BoliTextPrimaryLight)
                LearningDirection {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        next.forEach { id ->
                            OutlinedButton(onClick = { onOpenLesson(id) }) {
                                Text(letters.first { it.id == id }.text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            OutlinedButton(onClick = {
                answers = emptyList()
                running = true
            }) {
                Text(stringResource(if (over) R.string.ui_again else R.string.ui_place_start))
            }
        }
    }

    if (running && !over) {
        val audio = rememberGameVoice(speech)
        val asked = letters[sample[answers.size]]
        val choices = remember(asked.id) {
            (letters.filter { it.text != asked.text }.distinctBy { it.text }.shuffled().take(CHOICES - 1) + asked).shuffled()
        }
        BoliDialog(
            onDismissRequest = { running = false },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { running = false }) { Text(stringResource(R.string.ui_close)) }
            },
            title = { Text(stringResource(R.string.ui_place_question, answers.size + 1, sample.size), style = BoliText.heading) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedButton(onClick = { audio.speakText(asked.text) }) {
                        Text(stringResource(R.string.ui_tap_to_hear))
                    }
                    LearningDirection {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            choices.forEach { choice ->
                                OutlinedButton(onClick = { answers = answers + (choice.id == asked.id) }) {
                                    Text(choice.text, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                    // "I don't know" is better than a lucky guess
                    TextButton(onClick = { answers = answers + false }) {
                        Text(stringResource(R.string.ui_place_unsure))
                    }
                }
            }
        )
    }
}
