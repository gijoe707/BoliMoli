package com.openpaperlabs.bolimoli.feature.readaloud

import com.openpaperlabs.bolimoli.core.premium.Premium
import com.openpaperlabs.bolimoli.ui.nav.InterfaceDirection
import com.openpaperlabs.bolimoli.ui.nav.LocalMeanings
import com.openpaperlabs.bolimoli.ui.nav.LocalDictionary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Check
import com.openpaperlabs.bolimoli.ui.theme.boliMotionEnabled
import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.nav.LocalCurriculum
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.nav.MenuLabel
import com.openpaperlabs.bolimoli.ui.nav.learningLine
import com.openpaperlabs.bolimoli.ui.theme.BoliChipIdle
import com.openpaperlabs.bolimoli.ui.theme.BoliError
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleDark
import com.openpaperlabs.bolimoli.ui.theme.BoliStarInk
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessInk
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTrack
import com.openpaperlabs.bolimoli.ui.theme.Art
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsIconButton
import com.openpaperlabs.bolimoli.ui.theme.KidsStage
import com.openpaperlabs.bolimoli.ui.theme.KidsStarCoin
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.openpaperlabs.bolimoli.ui.nav.LocalSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.openpaperlabs.bolimoli.core.audio.AppAudioEngine
import com.openpaperlabs.bolimoli.core.settings.AppSettings
import com.openpaperlabs.bolimoli.ui.nav.LocalHasVoice
import com.openpaperlabs.bolimoli.ui.nav.LocalReadingHints
import com.openpaperlabs.bolimoli.core.text.TamilSyllableSegmenter
import com.openpaperlabs.bolimoli.core.text.TamilTextSegmenter
import com.openpaperlabs.bolimoli.feature.mascot.KiliCheer
import com.openpaperlabs.bolimoli.feature.mascot.KiliHelperRow
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.openpaperlabs.bolimoli.ui.theme.TryAgainAmber
import com.openpaperlabs.bolimoli.ui.theme.TryAgainInk

/** The previous sentence stays on screen this long, so the burst around its last word can finish. */
private const val SENTENCE_SWITCH_DELAY_MS = 1000L
private const val COMPLETION_DELAY_MS = 1100L
private const val LISTEN_FIRST_DELAY_MS = 600L
private const val BURST_DURATION_MS = 800f

private val GREEN_TEXT = BoliSuccessInk
private val GREEN_BACKGROUND = Art.cFFE3F5E5
private val YELLOW_BACKGROUND = Art.cFFFFEE58
private val YELLOW_TEXT = BoliStarInk

private val BURST_COLORS = listOf(
    Art.cFFE91E63, Art.cFFFFC107, Art.cFF4CAF50,
    Art.cFF2196F3, Art.cFF9C27B0, Art.cFFFF5722
)
private const val BURST_PARTICLES = 14

/**
 * The reading screen shared by the built-in story and by pasted text.
 *
 * One tap on the microphone and the child just reads: words turn green (with a short party burst around them) as
 * they are read; a word said wrongly turns yellow while the helper says it, and the microphone comes back by itself.
 * Nothing is announced aloud when a word is right or wrong.
 */
private const val SENTENCES_PER_PAGE = 3

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReadAlongPlayer(
    sentences: List<ReadAloudSentence>,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    wordFontSize: TextUnit = 18.sp,
    onOpenLesson: ((String) -> Unit)? = null,
    initialPosition: Int = 0,
    onPositionChanged: ((Int) -> Unit)? = null,
    /** Reading drill: made-up words (see [ReadAlongController]). */
    drillMode: Boolean = false,
    speechLocale: String,
    initialStats: ReadingStats = ReadingStats(),
    onStatsChanged: ((ReadingStats) -> Unit)? = null,
    /** Set for stories: called with the stars earned when the last word is read. */
    onStarsEarned: ((Int) -> Unit)? = null,
    /** Set for stories: words and time of a story read without "I said it!". */
    onPaceMeasured: ((words: Int, millis: Long) -> Unit)? = null,
    /** Stories: asked between the last word and the completion card. */
    questions: List<com.openpaperlabs.bolimoli.core.language.PackQuestion> = emptyList(),
    /** Stories: a new page is read to the child first, unless switched off in the settings. */
    listenFirst: Boolean = false,
    /** Songs: how strictly each word is judged, and other spellings of the lyrics (see [ReadAlongTracker]). */
    grading: List<WordGrading> = emptyList(),
    writtenForms: Map<String, List<String>> = emptyMap(),
    /** Songs: every line starts on a row of its own. */
    lineByLine: Boolean = false
) {
    if (sentences.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.ui_nothing_to_read), color = BoliTextSecondaryLight)
        }
        return
    }

    val context = LocalContext.current
    val speech = LocalSpeech.current
    val audioEngine = remember(speech) { AppAudioEngine(context, speech) }
    val controller = remember(sentences, speechLocale) {
        ReadAlongController(
            context,
            audioEngine,
            sentences,
            initialPosition,
            onPositionChanged,
            drillMode,
            speechLocale,
            initialStats,
            onStatsChanged,
            grading,
            writtenForms
        )
    }

    DisposableEffect(controller) {
        onDispose { controller.release() }
    }
    DisposableEffect(audioEngine) {
        onDispose { audioEngine.release() }
    }

    // The microphone is closed as soon as the screen leaves the foreground.
    val lifecycleOwner = remember(context) { context.findLifecycleOwner() }
    DisposableEffect(lifecycleOwner, controller) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                controller.pauseReading()
                controller.stopMic()
                controller.pauseClock()
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose { lifecycleOwner?.lifecycle?.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            controller.startMic()
        } else {
            controller.showMessage(context.getString(R.string.ui_mic_needed))
        }
    }

    // Show the sentence being read; switch a moment after it is complete so its last burst is seen.
    var shownSentence by remember(controller) { mutableIntStateOf(0) }
    LaunchedEffect(controller, controller.currentSentence) {
        val target = controller.currentSentence
        if (target < shownSentence) {
            shownSentence = target
        } else if (target > shownSentence) {
            delay(SENTENCE_SWITCH_DELAY_MS)
            shownSentence = target
        }
    }

    // A reading belongs to the sentences on screen.
    LaunchedEffect(controller, shownSentence / SENTENCES_PER_PAGE) { controller.stopReading() }

    val hasVoice = LocalHasVoice.current
    val hints = LocalReadingHints.current
    LaunchedEffect(controller, shownSentence / SENTENCES_PER_PAGE) {
        if (!listenFirst || !AppSettings.listenFirst || !hasVoice) return@LaunchedEffect
        val from = shownSentence / SENTENCES_PER_PAGE * SENTENCES_PER_PAGE
        val to = minOf(from + SENTENCES_PER_PAGE - 1, sentences.lastIndex)
        // Only a page the child has not started on
        if (controller.position > controller.startIndexOf(from)) return@LaunchedEffect
        delay(LISTEN_FIRST_DELAY_MS)
        if (controller.readingState == ReadingState.IDLE && controller.micState == MicState.OFF) {
            controller.readSentencesAloud(from, to)
        }
    }

    var asking by remember(controller) { mutableStateOf(questions.isNotEmpty()) }
    val scored = onStarsEarned != null
    val latestOnStarsEarned by rememberUpdatedState(onStarsEarned)
    var showCompletion by remember(controller) { mutableStateOf(false) }
    LaunchedEffect(controller, controller.finished) {
        if (controller.finished) {
            // Saved straight away, so leaving during the last burst does not lose the stars.
            val stats = controller.stats()
            latestOnStarsEarned?.invoke(StoryStars.starsFor(controller.words.size, stats))
            if (stats.selfChecks == 0) onPaceMeasured?.invoke(controller.words.size, stats.activeMillis)
            delay(COMPLETION_DELAY_MS)
            showCompletion = true
        }
    }

    if (showCompletion && asking) {
        StoryQuestions(questions, onDone = { asking = false }, modifier = modifier)
        return
    }

    if (showCompletion) {
        CompletionCard(
            stats = if (scored) controller.stats() else null,
            wordCount = controller.words.size,
            onReadAgain = {
                controller.reset()
                shownSentence = 0
                asking = questions.isNotEmpty()
                showCompletion = false
            },
            onFinished = onFinished,
            modifier = modifier
        )
        return
    }

    val groupSize = SENTENCES_PER_PAGE
    val currentBlock = shownSentence / groupSize
    val startSentenceIndex = currentBlock * groupSize
    val endSentenceIndex = minOf(startSentenceIndex + groupSize - 1, sentences.lastIndex)

    val done = controller.statuses.count { it == WordStatus.CORRECT || it == WordStatus.SKIPPED }

    Box(modifier = modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize()) {
        KidsStage(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            expand = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (sentences.size <= 3) stringResource(R.string.ui_sentences_all, sentences.size) else stringResource(R.string.ui_sentences_range, startSentenceIndex + 1, endSentenceIndex + 1, sentences.size),
                            color = BoliTextSecondaryLight,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        KidsIconButton(
                            icon = when (controller.readingState) {
                                ReadingState.IDLE -> Icons.AutoMirrored.Filled.VolumeUp
                                ReadingState.READING -> Icons.Default.Pause
                                ReadingState.PAUSED -> Icons.Default.PlayArrow
                            },
                            contentDescription = stringResource(
                                if (controller.readingState == ReadingState.READING) R.string.ui_stop else R.string.ui_tap_to_hear
                            ),
                            onClick = {
                                when (controller.readingState) {
                                    ReadingState.READING -> controller.pauseReading()
                                    ReadingState.PAUSED -> controller.resumeReading()
                                    ReadingState.IDLE -> {
                                        controller.noteHelp()
                                        controller.readSentencesAloud(startSentenceIndex, endSentenceIndex)
                                    }
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val blockSentences = (startSentenceIndex..endSentenceIndex).map { sentences[it] }
                    val blockFirstWordIndex = controller.startIndexOf(startSentenceIndex)

                    key(currentBlock) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LearningDirection {
                                val rows = if (lineByLine) blockSentences.map { listOf(it) } else listOf(blockSentences)
                                var rowStart = blockFirstWordIndex
                                rows.forEach { row ->
                                    val firstOfRow = rowStart
                                    val rowWords = row.flatMap { it.words }
                                    rowStart += rowWords.size
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        rowWords.forEachIndexed { indexInRow, word ->
                                            val global = firstOfRow + indexInRow
                                            ReadAlongWordChip(
                                                word = word,
                                                status = controller.statuses[global],
                                                isNext = global == controller.position,
                                                isDemo = global == controller.demoWord,
                                                fontSize = wordFontSize,
                                                onClick = { controller.onWordTapped(global) },
                                                hint = if (AppSettings.soundHints && Premium.isPlus) hints.of(word) else null
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // English translations for the block
                            blockSentences.forEach { s ->
                                if (s.englishTranslation.isNotBlank()) {
                                    Text(
                                        text = "• ${s.englishTranslation}",
                                        color = BoliTextSecondaryLight,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                progress = { done.toFloat() / controller.words.size.coerceAtLeast(1) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp),
                color = BoliPurple,
                trackColor = BoliTrack
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = controller.message,
                color = BoliTextSecondaryLight,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            val micColor = when (controller.micState) {
                MicState.OFF -> BoliPurple
                MicState.LISTENING -> BoliError
                MicState.HELPING -> TryAgainAmber
            }
            Surface(
                modifier = Modifier
                    .size(84.dp)
                    .clickable {
                        if (controller.micState != MicState.OFF) {
                            controller.stopMic()
                        } else if (
                            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                            PackageManager.PERMISSION_GRANTED
                        ) {
                            controller.startMic()
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                shape = CircleShape,
                color = micColor,
                shadowElevation = 8.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Mic,
                        contentDescription = stringResource(if (controller.micState == MicState.OFF) R.string.ui_start_listening else R.string.ui_stop_listening),
                        tint = if (controller.micState == MicState.HELPING) TryAgainInk else Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            KiliHelperRow(
                helper = controller.kili,
                onTap = { controller.onKiliTapped() }
            )

            Spacer(modifier = Modifier.height(8.dp))

            KidsButton(
                label = learningLine(MenuLabel.SAID_IT),
                subtitle = stringResource(R.string.ui_said_it),
                onClick = { controller.markCurrentWordRead() },
                container = Color.White,
                lip = StageLip,
                contentColor = BoliPurple
            )
        }
    }

    }

    val activeBreakdown = controller.activeBreakdownWord
    if (activeBreakdown != null) {
        WordBreakdownDialog(
            state = activeBreakdown,
            onPlayPart = { text -> controller.playSoundPart(text) },
            onPlaySyllables = { syls -> controller.playSyllablesSequence(syls) },
            onSwitchMode = { mode -> controller.setBreakdownMode(mode) },
            onOpenLesson = onOpenLesson,
            onDismiss = { controller.closeBreakdownDialog() }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordBreakdownDialog(
    state: BreakdownWordState,
    onPlayPart: (String) -> Unit,
    onPlaySyllables: (List<String>) -> Unit,
    onSwitchMode: (BreakdownMode) -> Unit,
    onOpenLesson: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val curriculum = LocalCurriculum.current
    val graphemes = remember(state.word) { TamilTextSegmenter.segmentGraphemes(state.word) }
    val syllables = remember(state.word) { TamilSyllableSegmenter.segmentSyllables(state.word) }
    val transliteration = remember(graphemes, curriculum) { curriculum.transliterationOf(graphemes.map { it.text }) }

    Dialog(onDismissRequest = onDismiss) {
        KidsStage(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Row: Word & Close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.word,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = BoliTextPrimaryLight
                        )
                        if (transliteration.isNotBlank()) {
                            Text(
                                text = transliteration,
                                fontSize = 16.sp,
                                color = BoliTextSecondaryLight
                            )
                        }
                    }
                    KidsIconButton(
                        icon = Icons.Default.Close,
                        contentDescription = stringResource(R.string.ui_close),
                        onClick = onDismiss
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val known = LocalDictionary.current.find(state.word)
                val meanings = LocalMeanings.current
                InterfaceDirection {
                    Text(
                        text = if (known != null) {
                            stringResource(R.string.ui_meaning, meanings.of(known.concept, known.english))
                        } else {
                            stringResource(R.string.ui_no_meaning)
                        },
                        fontSize = 18.sp,
                        fontWeight = if (known != null) FontWeight.Bold else FontWeight.Normal,
                        color = if (known != null) BoliPurpleDark else BoliTextSecondaryLight,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                known?.concept?.takeIf { Premium.isPlus }?.let { InterfaceDirection { LanguageBridge(it) } }

                Spacer(modifier = Modifier.height(12.dp))

                // Attempt Badge & Subtitle
                val attemptText = when (state.misses) {
                    1 -> stringResource(R.string.ui_attempt1)
                    2 -> stringResource(R.string.ui_attempt2)
                    else -> stringResource(R.string.ui_full_word_mode)
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BoliChipIdle
                ) {
                    Text(
                        text = attemptText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BoliTextSecondaryLight,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Mode Selector Tabs (Letters | Syllables | Full Word)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BoliChipIdle, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val modes = listOf(
                        BreakdownMode.LETTERS to stringResource(R.string.ui_menu_letters),
                        BreakdownMode.SYLLABLES to stringResource(R.string.ui_syllables),
                        BreakdownMode.FULL_WORD to stringResource(R.string.ui_full_word)
                    )
                    modes.forEach { (mode, label) ->
                        val isSelected = state.mode == mode
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) BoliPurple else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSwitchMode(mode) }
                        ) {
                            Text(
                                text = label,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else BoliTextSecondaryLight,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Content area according to selected mode
                when (state.mode) {
                    BreakdownMode.LETTERS -> {
                        Text(
                            text = stringResource(R.string.ui_tap_letter_below),
                            fontSize = 14.sp,
                            color = BoliTextSecondaryLight,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LearningDirection {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                graphemes.forEach { g ->
                                    val unitId = remember(g.text) { curriculum.unitIdForLetter(g.text) }
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = BoliPurpleContainer,
                                        shadowElevation = 2.dp,
                                        modifier = Modifier.clickable { onPlayPart(g.text) }
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        ) {
                                            Text(
                                                text = g.text,
                                                fontSize = 28.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BoliPurpleDark
                                            )
                                            if (g.transliteration.isNotBlank()) {
                                                Text(
                                                    text = g.transliteration,
                                                    fontSize = 14.sp,
                                                    color = BoliPurple
                                                )
                                            }
                                            if (unitId != null && onOpenLesson != null) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = BoliPurple,
                                                    modifier = Modifier.clickable {
                                                        onDismiss()
                                                        onOpenLesson(unitId)
                                                    }
                                                ) {
                                                    Text(
                                                        text = stringResource(R.string.ui_practice),
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    BreakdownMode.SYLLABLES -> {
                        Text(
                            text = stringResource(R.string.ui_tap_syllable),
                            fontSize = 14.sp,
                            color = BoliTextSecondaryLight,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LearningDirection {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                syllables.forEach { syl ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = BoliPurpleContainer,
                                        shadowElevation = 2.dp,
                                        modifier = Modifier.clickable { onPlayPart(syl) }
                                    ) {
                                        Text(
                                            text = syl,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BoliPurpleDark,
                                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (syllables.size > 1) {
                            Spacer(modifier = Modifier.height(16.dp))
                            KidsButton(
                                label = stringResource(R.string.ui_listen_syllables),
                                onClick = { onPlaySyllables(syllables) },
                                modifier = Modifier.fillMaxWidth(),
                                container = Color.White,
                                lip = StageLip,
                                contentColor = BoliPurple,
                                leading = {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = null,
                                        tint = BoliPurple
                                    )
                                }
                            )
                        }
                    }

                    BreakdownMode.FULL_WORD -> {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = BoliPurpleContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPlayPart(state.word) }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Text(
                                    text = state.word,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BoliPurpleDark
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = null,
                                        tint = BoliPurple
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.ui_tap_to_hear),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = BoliPurple
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Three star coins and what they were based on. Put it in a centred column. */
@Composable
internal fun EarnedStars(
    wordCount: Int,
    stats: ReadingStats,
    earned: Int = StoryStars.starsFor(wordCount, stats)
) {
    val seconds = stats.activeMillis / 1000
    Spacer(modifier = Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(3) { KidsStarCoin(filled = it < earned) }
    }
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        text = stringResource(
            R.string.ui_run_stats,
            "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}",
            stats.mistakes,
            stats.helps
        ),
        fontSize = 14.sp,
        color = BoliTextSecondaryLight,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun CompletionCard(
    stats: ReadingStats?,
    wordCount: Int,
    onReadAgain: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        KidsStage(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                KiliCheer(height = 130.dp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.ui_well_done),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = GREEN_TEXT
                )
                if (stats != null) EarnedStars(wordCount, stats)
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KidsButton(
                        label = stringResource(R.string.ui_read_again),
                        onClick = onReadAgain,
                        modifier = Modifier.weight(1f),
                        container = Color.White,
                        lip = StageLip,
                        contentColor = BoliPurple
                    )
                    KidsButton(
                        label = stringResource(R.string.ui_finish),
                        onClick = onFinished,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * One word: grey/purple while waiting, green (with a short burst of confetti around it) once read correctly,
 * yellow while it needs another try. Tap it to hear it.
 */
@Composable
private fun ReadAlongWordChip(
    word: String,
    status: WordStatus,
    isNext: Boolean,
    isDemo: Boolean,
    fontSize: TextUnit,
    onClick: () -> Unit,
    hint: String? = null
) {
    // 0 -> 1 while the burst plays; 1 means "not playing".
    var burst by remember { mutableFloatStateOf(1f) }
    var celebrated by remember { mutableStateOf(false) }
    val motion = boliMotionEnabled()
    LaunchedEffect(status) {
        if (motion && status == WordStatus.CORRECT && !celebrated) {
            celebrated = true
            burst = 0f
            val start = withFrameNanos { it }
            while (true) {
                val t = (withFrameNanos { it } - start) / 1_000_000f / BURST_DURATION_MS
                if (t >= 1f) break
                burst = 1f - (1f - t) * (1f - t) // ease out
            }
            burst = 1f
        }
    }

    val background: Color
    val textColor: Color
    when {
        status == WordStatus.WRONG -> {
            background = YELLOW_BACKGROUND
            textColor = YELLOW_TEXT
        }
        status == WordStatus.CORRECT -> {
            background = GREEN_BACKGROUND
            textColor = GREEN_TEXT
        }
        status == WordStatus.SKIPPED -> {
            background = Color.Transparent
            textColor = BoliTextSecondaryLight
        }
        isDemo || isNext -> {
            background = BoliPurpleContainer
            textColor = BoliPurpleDark
        }
        else -> {
            background = BoliChipIdle
            textColor = BoliTextPrimaryLight
        }
    }

    Box(contentAlignment = Alignment.Center) {
        Surface(
            modifier = Modifier.clickable(onClick = onClick),
            shape = RoundedCornerShape(12.dp),
            color = background,
            shadowElevation = if (isNext && status == WordStatus.PENDING) 2.dp else 0.dp
        ) {
            // A mark beside the colour, for those who cannot tell green from yellow
            val mark = when (status) {
                WordStatus.CORRECT -> Icons.Filled.Check
                WordStatus.WRONG -> Icons.Filled.Refresh
                else -> null
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = word,
                    fontSize = fontSize,
                    fontWeight = if (status == WordStatus.CORRECT || status == WordStatus.WRONG) FontWeight.Bold else FontWeight.Medium,
                    color = textColor
                )
                if (mark != null) {
                    Icon(mark, contentDescription = null, tint = textColor, modifier = Modifier.padding(start = 2.dp).size(14.dp))
                }
            }
            if (hint != null) {
                Text(hint, fontSize = 14.sp, color = textColor, modifier = Modifier.padding(horizontal = 8.dp))
            }
            }
        }
        PartyBurst(progress = burst, modifier = Modifier.matchParentSize())
    }
}

/** Confetti flying outwards from the edge of the word. [progress] 0..1; nothing is drawn outside that range. */
@Composable
private fun PartyBurst(progress: Float, modifier: Modifier = Modifier) {
    if (progress <= 0f || progress >= 1f) return
    Canvas(modifier = modifier) {
        val halfWidth = size.width / 2f
        val halfHeight = size.height / 2f
        val reach = 20.dp.toPx() * progress
        val fade = 1f - progress
        for (i in 0 until BURST_PARTICLES) {
            val angle = (2.0 * PI * i / BURST_PARTICLES).toFloat()
            val distance = if (i % 2 == 0) reach else reach * 0.6f
            val x = halfWidth + cos(angle) * (halfWidth + distance)
            val y = halfHeight + sin(angle) * (halfHeight + distance)
            val color = BURST_COLORS[i % BURST_COLORS.size].copy(alpha = fade)
            val shrink = 1f - 0.4f * progress
            if (i % 3 == 0) {
                val side = 6.dp.toPx() * shrink
                drawRect(color = color, topLeft = Offset(x - side / 2f, y - side / 2f), size = Size(side, side))
            } else {
                drawCircle(color = color, radius = 3.5f.dp.toPx() * shrink, center = Offset(x, y))
            }
        }
    }
}

internal tailrec fun Context.findLifecycleOwner(): LifecycleOwner? = when (this) {
    is LifecycleOwner -> this
    is ContextWrapper -> baseContext.findLifecycleOwner()
    else -> null
}
