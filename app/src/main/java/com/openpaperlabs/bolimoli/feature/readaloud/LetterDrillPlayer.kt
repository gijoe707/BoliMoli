package com.openpaperlabs.bolimoli.feature.readaloud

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
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.openpaperlabs.bolimoli.ui.nav.LocalSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.openpaperlabs.bolimoli.core.audio.AppAudioEngine
import com.openpaperlabs.bolimoli.feature.mascot.KiliCheer
import com.openpaperlabs.bolimoli.feature.mascot.KiliHelperRow
import kotlinx.coroutines.delay
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil
import com.openpaperlabs.bolimoli.ui.theme.TryAgainAmber
import com.openpaperlabs.bolimoli.ui.theme.TryAgainInk

private const val DRILL_COMPLETION_DELAY_MS = 1000L

private val DRILL_GREEN_TEXT = BoliSuccessInk
private val DRILL_GREEN_BACKGROUND = Art.cFFE3F5E5
private val DRILL_YELLOW_BACKGROUND = Art.cFFFFEE58
private val DRILL_YELLOW_TEXT = BoliStarInk

/**
 * The letter drill screen (see [LetterDrillController]): the letter to read, the whole row of letters of the group
 * as chips (grey/lavender while waiting, green when read, yellow when it needs another try), a microphone that stays
 * open, and Kili.
 *
 * @param onFinished called when the child leaves the "Well done" card with the main button.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LetterDrillPlayer(
    letters: List<String>,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    finishLabel: String? = null,
    finishSubtitle: String? = null,
    speechLocale: String = "ta-IN",
    /** Called with the stars earned when the last letter is read. */
    onStarsEarned: ((Int) -> Unit)? = null
) {
    if (letters.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.ui_nothing_to_read), color = BoliTextSecondaryLight)
        }
        return
    }

    val context = LocalContext.current
    val curriculum = LocalCurriculum.current
    val speech = LocalSpeech.current
    val audioEngine = remember(speech) { AppAudioEngine(context, speech) }
    val controller = remember(letters, speechLocale) {
        LetterDrillController(context, audioEngine, letters, curriculum, speechLocale)
    }

    DisposableEffect(controller) {
        onDispose { controller.release() }
    }
    DisposableEffect(audioEngine) {
        onDispose { audioEngine.release() }
    }

    // The microphone is closed as soon as the screen leaves the foreground.
    val lifecycleOwner = remember(context) { context.findDrillLifecycleOwner() }
    DisposableEffect(lifecycleOwner, controller) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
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

    val latestOnStarsEarned by rememberUpdatedState(onStarsEarned)
    var showCompletion by remember(controller) { mutableStateOf(false) }
    LaunchedEffect(controller, controller.finished) {
        if (controller.finished) {
            latestOnStarsEarned?.invoke(StoryStars.starsFor(letters.size, controller.stats()))
            delay(DRILL_COMPLETION_DELAY_MS)
            showCompletion = true
        }
    }

    if (showCompletion) {
        DrillCompletionCard(
            stats = if (onStarsEarned != null) controller.stats() else null,
            letterCount = letters.size,
            finishLabel = finishLabel,
            finishSubtitle = finishSubtitle,
            onAgain = {
                controller.reset()
                showCompletion = false
            },
            onFinished = onFinished,
            modifier = modifier
        )
        return
    }

    val current = controller.position.coerceAtMost(letters.lastIndex)
    val currentStatus = controller.statuses[current]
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
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${current + 1} / ${letters.size}",
                                color = BoliTextSecondaryLight,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            KidsIconButton(
                                icon = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = stringResource(R.string.ui_tap_to_hear),
                                onClick = { controller.speakLetter(current) }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = when (currentStatus) {
                                WordStatus.CORRECT -> DRILL_GREEN_BACKGROUND
                                WordStatus.WRONG -> DRILL_YELLOW_BACKGROUND
                                else -> BoliPurpleContainer
                            },
                            modifier = Modifier.clickable { controller.speakLetter(current) }
                        ) {
                            Text(
                                text = letters[current],
                                fontFamily = KidsTamil,
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (currentStatus) {
                                    WordStatus.CORRECT -> DRILL_GREEN_TEXT
                                    WordStatus.WRONG -> DRILL_YELLOW_TEXT
                                    else -> BoliPurpleDark
                                },
                                modifier = Modifier.padding(horizontal = 40.dp, vertical = 16.dp)
                            )
                        }

                        val hint = controller.hintFor(current)
                        if (hint != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.ui_say_like, hint),
                                color = BoliPurple,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        LearningDirection {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                letters.forEachIndexed { index, letter ->
                                    val status = controller.statuses[index]
                                    val isNext = index == controller.position
                                    val background = when {
                                        status == WordStatus.WRONG -> DRILL_YELLOW_BACKGROUND
                                        status == WordStatus.CORRECT -> DRILL_GREEN_BACKGROUND
                                        status == WordStatus.SKIPPED -> Color.Transparent
                                        isNext -> BoliPurpleContainer
                                        else -> BoliChipIdle
                                    }
                                    val foreground = when (status) {
                                        WordStatus.WRONG -> DRILL_YELLOW_TEXT
                                        WordStatus.CORRECT -> DRILL_GREEN_TEXT
                                        WordStatus.SKIPPED -> BoliTextSecondaryLight
                                        else -> if (isNext) BoliPurpleDark else BoliTextPrimaryLight
                                    }
                                    Surface(
                                        modifier = Modifier.clickable { controller.speakLetter(index) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = background
                                    ) {
                                        Text(
                                            text = letter,
                                            fontSize = 24.sp,
                                            fontWeight = if (status == WordStatus.CORRECT || status == WordStatus.WRONG) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Medium
                                            },
                                            color = foreground,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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
                    progress = { done.toFloat() / letters.size.coerceAtLeast(1) },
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
                    onClick = { controller.markCurrentLetterRead() },
                    container = Color.White,
                    lip = StageLip,
                    contentColor = BoliPurple
                )
            }
        }

    }
}

@Composable
private fun DrillCompletionCard(
    stats: ReadingStats?,
    letterCount: Int,
    finishLabel: String?,
    finishSubtitle: String?,
    onAgain: () -> Unit,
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
                    color = DRILL_GREEN_TEXT
                )
                if (stats != null) EarnedStars(letterCount, stats)
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KidsButton(
                        label = stringResource(R.string.ui_again),
                        onClick = onAgain,
                        modifier = Modifier.weight(1f),
                        container = Color.White,
                        lip = StageLip,
                        contentColor = BoliPurple
                    )
                    KidsButton(
                        label = finishLabel ?: learningLine(MenuLabel.CONTINUE),
                        subtitle = finishSubtitle ?: if (finishLabel == null) {
                            stringResource(R.string.ui_continue)
                        } else {
                            null
                        },
                        onClick = onFinished,
                        modifier = Modifier.weight(1f),
                        fillWidth = true
                    )
                }
            }
        }
    }
}

private tailrec fun Context.findDrillLifecycleOwner(): LifecycleOwner? = when (this) {
    is LifecycleOwner -> this
    is ContextWrapper -> baseContext.findDrillLifecycleOwner()
    else -> null
}
