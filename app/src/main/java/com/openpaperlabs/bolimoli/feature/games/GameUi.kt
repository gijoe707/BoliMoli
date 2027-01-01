package com.openpaperlabs.bolimoli.feature.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.core.audio.AppAudioEngine
import com.openpaperlabs.bolimoli.core.language.SpeechMetadata
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsCard

/** The voice of the learning language, let go when the game is left. */
@Composable
internal fun rememberGameVoice(speech: SpeechMetadata): AppAudioEngine {
    val context = LocalContext.current
    val engine = remember(speech) { AppAudioEngine(context, speech) }
    DisposableEffect(engine) { onDispose { engine.release() } }
    return engine
}

/** The card every game is played on: its name, what to do, and the game. */
@Composable
internal fun GameCard(title: String, hint: String, content: @Composable ColumnScope.() -> Unit) {
    KidsCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight, textAlign = TextAlign.Center)
            Text(hint, fontSize = 16.sp, color = BoliTextSecondaryLight, textAlign = TextAlign.Center)
            content()
        }
    }
}
