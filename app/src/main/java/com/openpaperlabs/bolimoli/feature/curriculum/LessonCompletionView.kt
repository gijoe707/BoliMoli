package com.openpaperlabs.bolimoli.feature.curriculum

import kotlinx.coroutines.delay
import com.openpaperlabs.bolimoli.core.audio.FamilyVoice
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.DisposableEffect
import com.openpaperlabs.bolimoli.ui.theme.popIn
import androidx.compose.runtime.LaunchedEffect
import com.openpaperlabs.bolimoli.core.audio.BoliSoundFx
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsConfetti
import com.openpaperlabs.bolimoli.ui.theme.KidsLatin
import com.openpaperlabs.bolimoli.ui.theme.KidsStarCoin
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.kidsSky
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.feature.mascot.KiliCheer

@Composable
fun LessonCompletionView(
    starsGained: Int,
    onNext: (() -> Unit)?,
    onRandom: (() -> Unit)?,
    onBackToPath: () -> Unit,
    /** Today's practice and the streak, with this lesson already counted. */
    today: @Composable () -> Unit = {}
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        BoliSoundFx.play(BoliSoundFx.Sound.FINISHED)
        // After the chime, so the two do not talk over each other
        delay(900)
        FamilyVoice.cheer(context)
    }
    DisposableEffect(Unit) { onDispose { FamilyVoice.stopPlaying() } }
    Box(modifier = Modifier.fillMaxSize().kidsSky()) {
        KidsConfetti(Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            KiliCheer(height = 180.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.ui_lesson_complete),
                fontFamily = KidsLatin,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = BoliTextPrimaryLight
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(3) { index ->
                    KidsStarCoin(filled = index < starsGained, modifier = Modifier.popIn(200L * index))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.ui_stars_earned, starsGained),
                fontFamily = KidsLatin,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = BoliTextPrimaryLight
            )

            Spacer(modifier = Modifier.height(16.dp))
            today()
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KidsButton(
                    label = stringResource(R.string.ui_random),
                    onClick = { onRandom?.invoke() },
                    enabled = onRandom != null,
                    container = Color.White,
                    lip = StageLip,
                    contentColor = BoliPurple,
                    modifier = Modifier.weight(1f)
                )
                KidsButton(
                    label = stringResource(R.string.ui_next),
                    onClick = { onNext?.invoke() },
                    enabled = onNext != null,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            KidsButton(
                label = stringResource(R.string.ui_back_to_path),
                onClick = onBackToPath,
                container = Color.White,
                lip = StageLip,
                contentColor = BoliPurple,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
