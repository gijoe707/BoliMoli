package com.openpaperlabs.bolimoli.feature.parent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.progress.ProgressLogic
import com.openpaperlabs.bolimoli.core.progress.ReadingPace
import com.openpaperlabs.bolimoli.ui.theme.BoliCard
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight

private const val PLAN_LETTERS = 3

/** Reading speed over time, and a short plan for this week made from what the child misses. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InsightsCard(
    readingPace: Map<Long, ReadingPace.Day>,
    weak: List<LetterMasteryItem>,
    missedWords: List<String>,
    onOpenLesson: (String) -> Unit
) {
    val today = ProgressLogic.today()
    val change = ReadingPace.change(readingPace, today)
    val now = ReadingPace.weekAverage(readingPace, today)

    BoliCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Heading(stringResource(R.string.ui_pace))
            Line(
                when {
                    change != null -> stringResource(R.string.ui_pace_change, change.first, change.second)
                    now != null -> stringResource(R.string.ui_pace_now, now)
                    else -> stringResource(R.string.ui_pace_none)
                }
            )
            Heading(stringResource(R.string.ui_plan))
            val letters = weak.take(PLAN_LETTERS)
            if (letters.isNotEmpty()) {
                Line(stringResource(R.string.ui_plan_letters))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    letters.forEach { item ->
                        OutlinedButton(onClick = { onOpenLesson(item.unitId) }) {
                            Text(item.letter, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            if (missedWords.isNotEmpty()) {
                Line(stringResource(R.string.ui_plan_words, missedWords.take(PLAN_LETTERS).joinToString(", ")))
            }
            Line(stringResource(R.string.ui_plan_story))
        }
    }
}

@Composable
private fun Heading(text: String) {
    Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight)
}

@Composable
private fun Line(text: String) {
    Text(text, fontSize = 14.sp, color = BoliTextSecondaryLight)
}
