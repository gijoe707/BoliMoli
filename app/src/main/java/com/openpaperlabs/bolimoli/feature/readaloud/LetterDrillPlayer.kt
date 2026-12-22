package com.openpaperlabs.bolimoli.feature.readaloud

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.openpaperlabs.bolimoli.feature.mascot.KiliCorner
import kotlinx.coroutines.delay

private const val DRILL_COMPLETION_DELAY_MS = 1000L

private val DRILL_GREEN_TEXT = Color(0xFF2E7D32)
private val DRILL_GREEN_BACKGROUND = Color(0xFFE3F5E5)
private val DRILL_YELLOW_BACKGROUND = Color(0xFFFFEE58)
private val DRILL_YELLOW_TEXT = Color(0xFF3E2723)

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
    finishLabel: String = "Continue",
    speechLocale: String = "ta-IN"
) {
    if (letters.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Nothing to read yet.", color = Color(0xFF49454F))
        }
        return
    }

    val context = LocalContext.current
    val audioEngine = remember(speechLocale) { AppAudioEngine(context, speechLocale) }
    val controller = remember(letters, speechLocale) {
        LetterDrillController(context, audioEngine, letters, speechLocale)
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
            if (event == Lifecycle.Event.ON_STOP) controller.stopMic()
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
            controller.showMessage("The microphone is needed to listen. You can still tap \"I said it!\"")
        }
    }

    var showCompletion by remember(controller) { mutableStateOf(false) }
    LaunchedEffect(controller, controller.finished) {
        if (controller.finished) {
            delay(DRILL_COMPLETION_DELAY_MS)
            showCompletion = true
        }
    }

    if (showCompletion) {
        DrillCompletionCard(
            finishLabel = finishLabel,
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
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${current + 1} / ${letters.size}",
                                color = Color(0xFF79747E),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { controller.speakLetter(current) }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Hear this letter",
                                    tint = Color(0xFF6750A4)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = when (currentStatus) {
                                WordStatus.CORRECT -> DRILL_GREEN_BACKGROUND
                                WordStatus.WRONG -> DRILL_YELLOW_BACKGROUND
                                else -> Color(0xFFEADDFF)
                            },
                            modifier = Modifier.clickable { controller.speakLetter(current) }
                        ) {
                            Text(
                                text = letters[current],
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (currentStatus) {
                                    WordStatus.CORRECT -> DRILL_GREEN_TEXT
                                    WordStatus.WRONG -> DRILL_YELLOW_TEXT
                                    else -> Color(0xFF21005D)
                                },
                                modifier = Modifier.padding(horizontal = 40.dp, vertical = 16.dp)
                            )
                        }

                        val hint = controller.hintFor(current)
                        if (hint != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Say it like  $hint",
                                color = Color(0xFF6750A4),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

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
                                    isNext -> Color(0xFFEADDFF)
                                    else -> Color(0xFFF3EDF7)
                                }
                                val foreground = when (status) {
                                    WordStatus.WRONG -> DRILL_YELLOW_TEXT
                                    WordStatus.CORRECT -> DRILL_GREEN_TEXT
                                    WordStatus.SKIPPED -> Color(0xFF79747E)
                                    else -> if (isNext) Color(0xFF21005D) else Color(0xFF1D1B20)
                                }
                                Surface(
                                    modifier = Modifier.clickable { controller.speakLetter(index) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = background
                                ) {
                                    Text(
                                        text = letter,
                                        fontSize = 22.sp,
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
                        .height(6.dp),
                    color = Color(0xFF6750A4),
                    trackColor = Color(0xFFE7E0EC)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = controller.message,
                    color = Color(0xFF49454F),
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                val micColor = when (controller.micState) {
                    MicState.OFF -> Color(0xFF6750A4)
                    MicState.LISTENING -> Color(0xFFC62828)
                    MicState.HELPING -> Color(0xFFF9A825)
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
                            contentDescription = if (controller.micState == MicState.OFF) "Start listening" else "Stop listening",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(onClick = { controller.markCurrentLetterRead() }) {
                    Text("I said it!")
                }
            }
        }

        // Kili only does something when she is touched: she says the letter that was read wrongly, then a word with it
        KiliCorner(
            helper = controller.kili,
            onTap = { controller.onKiliTapped() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 4.dp, bottom = 4.dp)
        )
    }
}

@Composable
private fun DrillCompletionCard(
    finishLabel: String,
    onAgain: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                KiliCheer(height = 130.dp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Well done!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = DRILL_GREEN_TEXT
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row {
                    OutlinedButton(onClick = onAgain) { Text("Again") }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = onFinished,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                    ) { Text(finishLabel) }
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
