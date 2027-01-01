package com.openpaperlabs.bolimoli.feature.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.audio.BoliSoundFx
import com.openpaperlabs.bolimoli.feature.curriculum.LanguageContent
import com.openpaperlabs.bolimoli.feature.mascot.KiliCheer
import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsDepth
import com.openpaperlabs.bolimoli.ui.theme.KidsProgressTrack
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.kidsShake

private const val ROUNDS = 6

/** Two or three letters that sound close: one is said, and the child taps it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TrickySoundsGame(content: LanguageContent) {
    val audio = rememberGameVoice(content.pack.speech)
    val pairs = content.loaded.soundPairs
    var pairIndex by rememberSaveable { mutableIntStateOf((0..999).random()) }
    val letters = remember(content, pairIndex) {
        pairs[pairIndex % pairs.size].unitIds.mapNotNull { content.curriculum.unit(it) }
    }
    var round by remember(pairIndex) { mutableIntStateOf(0) }
    // Each round asks for one of the letters, chosen afresh
    var asked by remember(pairIndex, round) { mutableStateOf(letters.random()) }
    var found by remember(pairIndex, round) { mutableStateOf(false) }
    var missed by remember(pairIndex) { mutableStateOf("" to 0) }

    GameCard(stringResource(R.string.ui_game_tricky), stringResource(R.string.ui_game_tricky_hint)) {
        KidsProgressTrack(progress = round / ROUNDS.toFloat(), modifier = Modifier.fillMaxWidth())
        if (round < ROUNDS) {
            KidsButton(label = stringResource(R.string.ui_tap_to_hear), onClick = { audio.speakText(asked.text) })
            LearningDirection {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    letters.forEach { letter ->
                        KidsDepth(
                            container = if (found && letter.id == asked.id) BoliSuccessContainer else Color.White,
                            lip = StageLip,
                            modifier = Modifier.kidsShake(if (missed.first == letter.id) missed.second else 0),
                            shape = RoundedCornerShape(24.dp),
                            onClick = {
                                if (found) return@KidsDepth
                                if (letter.id == asked.id) {
                                    found = true
                                    BoliSoundFx.play(BoliSoundFx.Sound.CORRECT)
                                } else {
                                    // Hearing the one tapped, then the one asked for, is the lesson
                                    missed = letter.id to missed.second + 1
                                    audio.speakSequenceThen(listOf(letter.text, asked.text), 600) {}
                                }
                            }
                        ) {
                            Text(letter.text, fontSize = 48.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight)
                        }
                    }
                }
            }
            if (found) KidsButton(label = stringResource(R.string.ui_next), onClick = { round++ })
        } else {
            KiliCheer()
            KidsButton(label = stringResource(R.string.ui_again), onClick = { pairIndex++ })
        }
    }
}
