package com.openpaperlabs.bolimoli.feature.readaloud

import androidx.compose.ui.text.style.TextDirection
import com.openpaperlabs.bolimoli.R
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsDoneTick
import com.openpaperlabs.bolimoli.ui.theme.KidsStarRow
import com.openpaperlabs.bolimoli.core.progress.PathProgress
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.ui.theme.KidsIconButton
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.kidsSky
import android.content.ClipboardManager
import android.content.Context
import com.openpaperlabs.bolimoli.ui.nav.NestedBackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil
import com.openpaperlabs.bolimoli.ui.theme.kidsFieldColors

/**
 * Paste any text, then read it aloud with the same hands-free read-along as the built-in story.
 */
@Composable
fun CustomTextReaderScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenLesson: ((String) -> Unit)? = null,
    draftText: String = "",
    onDraftTextChange: (String) -> Unit = {},
    readingText: String? = null,
    onReadingTextChange: (String?) -> Unit = {},
    readingPosition: Int = 0,
    onReadingPositionChange: (Int) -> Unit = {},
    speechLocale: String = "ta-IN",
    readingStats: ReadingStats = ReadingStats(),
    onReadingStatsChange: (ReadingStats) -> Unit = {},
    progress: ProgressState = ProgressState(),
    onTextCompleted: (key: String, stars: Int) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    var showReviewDialog by remember { mutableStateOf(false) }

    val draftSentences = remember(draftText) { ReadAlongText.toSentences(draftText) }
    val readingSentences = remember(readingText) {
        readingText?.let { ReadAlongText.toSentences(it) } ?: emptyList()
    }
    val isReading = readingText != null && readingSentences.isNotEmpty()
    val readingWords = remember(readingSentences) { readingSentences.flatMap { it.words } }
    val earnsStars = readingWords.size >= StoryStars.MIN_OWN_TEXT_WORDS

    // Every fresh start or exit clears the position and the score together.
    fun restartScore() {
        onReadingPositionChange(0)
        onReadingStatsChange(ReadingStats())
    }

    // Back from reading returns to the text, not out of the screen.
    NestedBackHandler(enabled = isReading) {
        onReadingTextChange(null)
        restartScore()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .kidsSky()
            .padding(16.dp)
    ) {
        // The top bar already names the screen
        if (isReading) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                KidsIconButton(
                    icon = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.ui_edit_text),
                    onClick = {
                        onReadingTextChange(null)
                        restartScore()
                    }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (isReading) {
            ReadAlongPlayer(
                sentences = readingSentences,
                onFinished = {
                    onReadingTextChange(null)
                    restartScore()
                },
                initialStats = readingStats,
                onStatsChanged = onReadingStatsChange,
                onStarsEarned = if (earnsStars) {
                    { stars -> onTextCompleted(StoryStars.ownTextKey(readingWords), stars) }
                } else {
                    null
                },
                wordFontSize = 18.sp,
                onOpenLesson = onOpenLesson,
                initialPosition = readingPosition,
                onPositionChanged = onReadingPositionChange,
                speechLocale = speechLocale,
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = stringResource(R.string.ui_paste_hint),
                    color = BoliTextSecondaryLight,
                    fontSize = 16.sp
                )

                val ownText = PathProgress.ownText(progress)
                if (ownText.done) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KidsDoneTick()
                        KidsStarRow(ownText.stars)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = draftText,
                    onValueChange = onDraftTextChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 220.dp),
                    // The child may paste text of any script
                    textStyle = TextStyle(fontFamily = KidsTamil, fontSize = 20.sp, lineHeight = 30.sp, textDirection = TextDirection.Content),
                    placeholder = { Text(stringResource(R.string.ui_paste_placeholder), fontSize = 20.sp) },
                    shape = RoundedCornerShape(16.dp),
                    colors = kidsFieldColors()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KidsButton(
                        label = stringResource(R.string.ui_paste),
                        onClick = { clipboardText(context)?.let { onDraftTextChange(it) } },
                        modifier = Modifier.weight(1f),
                        container = Color.White,
                        lip = StageLip,
                        contentColor = BoliPurple
                    )
                    KidsButton(
                        label = stringResource(R.string.ui_clear),
                        onClick = { onDraftTextChange("") },
                        enabled = draftText.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                        container = Color.White,
                        lip = StageLip,
                        contentColor = BoliPurple
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                val wordCount = draftSentences.sumOf { it.words.size }
                val bestStars = progress.starsByActivity[StoryStars.ownTextKey(draftSentences.flatMap { it.words })] ?: 0
                if (wordCount in 1 until StoryStars.MIN_OWN_TEXT_WORDS) {
                    Text(
                        text = stringResource(R.string.ui_min_words, StoryStars.MIN_OWN_TEXT_WORDS),
                        color = BoliTextSecondaryLight,
                        fontSize = 14.sp
                    )
                } else if (bestStars > 0) {
                    Text(
                        text = stringResource(R.string.ui_best_stars, bestStars),
                        color = BoliTextSecondaryLight,
                        fontSize = 14.sp
                    )
                }
                Text(
                    text = if (draftSentences.isEmpty()) {
                        stringResource(R.string.ui_nothing_to_read)
                    } else {
                        stringResource(R.string.ui_words_parts, wordCount, draftSentences.size)
                    },
                    color = BoliTextSecondaryLight,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                KidsButton(
                    label = stringResource(R.string.ui_start_reading),
                    onClick = {
                        val distinct = extractDistinctLetters(draftText)
                        if (distinct.isNotEmpty()) {
                            showReviewDialog = true
                        } else {
                            restartScore()
                            onReadingTextChange(draftText)
                        }
                    },
                    enabled = draftSentences.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showReviewDialog) {
        val distinct = remember(draftText) { extractDistinctLetters(draftText) }
        LetterSoundReviewDialog(
            distinctLetters = distinct,
            speechLocale = speechLocale,
            onStartReading = {
                showReviewDialog = false
                restartScore()
                onReadingTextChange(draftText)
            },
            onOpenLesson = onOpenLesson,
            onDismiss = {
                showReviewDialog = false
            }
        )
    }
}

/** The text currently on the clipboard, or null. */
private fun clipboardText(context: Context): String? {
    val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip = manager.primaryClip ?: return null
    if (clip.itemCount == 0) return null
    return clip.getItemAt(0).coerceToText(context)?.toString()?.takeIf { it.isNotBlank() }
}
