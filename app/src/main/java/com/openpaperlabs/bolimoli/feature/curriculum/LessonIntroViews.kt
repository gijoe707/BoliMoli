package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.ui.nav.LocalMeanings
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleDark
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessInk
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
fun PrecursorSoundView(
    exercise: LessonExercise,
    onPlaySound: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White
        ) {
            Text(
                text = stringResource(R.string.ui_precursor),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = BoliTextSecondaryLight,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = exercise.promptText,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = BoliTextPrimaryLight
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .width(200.dp)
                .clickable { onPlaySound() },
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = BoliPurpleContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Box(
                // Taller scripts, such as Urdu, need more than the usual square
                modifier = Modifier.fillMaxWidth().heightIn(min = 200.dp).padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = exercise.targetUnit.text,
                        fontSize = 80.sp,
                        fontWeight = FontWeight.Bold,
                        color = BoliPurpleDark
                    )
                    if (exercise.targetUnit.phonicsSound.isNotBlank()) {
                        Text(
                            text = exercise.targetUnit.phonicsSound,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Medium,
                            color = BoliPurple
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = BoliPurple)
                        Text(stringResource(R.string.ui_tap_to_hear), fontSize = 14.sp, color = BoliTextSecondaryLight)
                    }
                }
            }
        }
    }
}

@Composable
fun SingleLetterMeaningView(
    exercise: LessonExercise,
    onPlaySound: () -> Unit
) {
    val singleWord = exercise.singleLetterWord ?: exercise.targetUnit.singleLetterWord

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = BoliSuccessContainer
        ) {
            Text(
                text = stringResource(R.string.ui_single_letter_word),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = BoliSuccessInk,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = exercise.promptText,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = BoliTextPrimaryLight
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable { onPlaySound() },
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = BoliPurpleContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = singleWord?.letter ?: exercise.targetUnit.text,
                    fontSize = 90.sp,
                    fontWeight = FontWeight.Bold,
                    color = BoliPurpleDark
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.ui_meaning, singleWord?.meaningTamil.orEmpty()),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = BoliTextPrimaryLight
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = singleWord?.let { LocalMeanings.current.of(it.concept, it.meaningEnglish) }.orEmpty(),
                    fontSize = 20.sp,
                    color = BoliTextSecondaryLight
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = BoliPurple)
                    Text(stringResource(R.string.ui_tap_to_hear), fontSize = 16.sp, color = BoliPurple)
                }
            }
        }
    }
}
