package com.openpaperlabs.bolimoli.feature.readaloud

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.audio.BoliSoundFx
import com.openpaperlabs.bolimoli.core.language.PackQuestion
import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.theme.BoliText
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsStage

/** A few questions about the story just read. A wrong choice is greyed out and the child picks again; no score. */
@Composable
fun StoryQuestions(questions: List<PackQuestion>, onDone: () -> Unit, modifier: Modifier = Modifier) {
    var index by remember(questions) { mutableIntStateOf(0) }
    var wrong by remember(questions) { mutableStateOf(emptySet<Int>()) }
    val question = questions[index]
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        KidsStage(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stringResource(R.string.ui_story_questions), style = BoliText.caption)
                LearningDirection {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(question.question, style = BoliText.heading, modifier = Modifier.fillMaxWidth())
                        question.options.forEachIndexed { option, text ->
                            KidsButton(
                                label = text,
                                enabled = option !in wrong,
                                onClick = {
                                    if (option != question.answer) {
                                        BoliSoundFx.play(BoliSoundFx.Sound.TRY_AGAIN)
                                        wrong = wrong + option
                                    } else {
                                        BoliSoundFx.play(BoliSoundFx.Sound.CORRECT)
                                        wrong = emptySet()
                                        if (index == questions.lastIndex) onDone() else index++
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("story_option_$option")
                            )
                        }
                    }
                }
            }
        }
    }
}
