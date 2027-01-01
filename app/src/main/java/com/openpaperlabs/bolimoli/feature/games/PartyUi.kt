package com.openpaperlabs.bolimoli.feature.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import kotlinx.coroutines.delay

/** The big letter or word a game is about. */
@Composable
internal fun GameWord(text: String, size: Int = 48) {
    LearningDirection {
        Text(text, fontSize = size.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight)
    }
}

/** The two teams' points side by side. */
@Composable
internal fun TeamScores(scores: List<Int>, turn: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        scores.forEachIndexed { team, score ->
            Text(
                stringResource(R.string.ui_party_team, team + 1) + ": $score",
                fontSize = 18.sp,
                fontWeight = if (team == turn) FontWeight.Bold else FontWeight.Normal,
                color = if (team == turn) BoliTextPrimaryLight else BoliTextSecondaryLight
            )
        }
    }
}

/** Counts [seconds] down once for each new [round] while [running]. The screen stays on meanwhile. */
@Composable
internal fun rememberCountdown(round: Int, seconds: Int, running: Boolean, onEnd: () -> Unit): Int {
    var left by remember(round) { mutableIntStateOf(seconds) }
    val end by rememberUpdatedState(onEnd)
    val view = LocalView.current
    DisposableEffect(running) {
        view.keepScreenOn = running
        onDispose { view.keepScreenOn = false }
    }
    LaunchedEffect(round, running) {
        if (!running) return@LaunchedEffect
        while (left > 0) {
            delay(1000)
            left--
        }
        end()
    }
    return left
}
