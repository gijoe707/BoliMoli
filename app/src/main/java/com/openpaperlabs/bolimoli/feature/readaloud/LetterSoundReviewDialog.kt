package com.openpaperlabs.bolimoli.feature.readaloud

import com.openpaperlabs.bolimoli.core.audio.rememberGuideVoice
import com.openpaperlabs.bolimoli.ui.nav.LocalCurriculum
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.nav.MenuLabel
import com.openpaperlabs.bolimoli.ui.nav.learningLine
import com.openpaperlabs.bolimoli.ui.theme.BoliChipIdle
import com.openpaperlabs.bolimoli.ui.theme.BoliError
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleDark
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessInk
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.kidsSky
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.openpaperlabs.bolimoli.ui.nav.LocalSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.openpaperlabs.bolimoli.core.audio.AppAudioEngine
import com.openpaperlabs.bolimoli.core.speech.SpeechRecognizerEngine
import com.openpaperlabs.bolimoli.core.speech.SpeechState
import com.openpaperlabs.bolimoli.core.text.TamilLetterType
import com.openpaperlabs.bolimoli.core.text.LetterSplitter
import com.openpaperlabs.bolimoli.core.text.TamilTextSegmenter
import com.openpaperlabs.bolimoli.core.text.TamilTransliteration
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight

enum class ReviewMode {
    SPEECH_TEST_1BY1,
    LETTERS_GRID
}

/**
 * The different letters of [text], of any script but Latin.
 */
fun extractDistinctLetters(text: String): List<String> {
    if (text.isBlank()) return emptyList()
    val tamil = text.any { it in '\u0B80'..'\u0BFF' }
    val letters = if (tamil) {
        TamilTextSegmenter.segmentGraphemes(text)
            .filter { it.type != TamilLetterType.OTHER || isOwnLetter(it.text) }
            .map { it.text }
    } else {
        LetterSplitter.split(text).filter(::isOwnLetter)
    }
    return letters.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
}

private fun isOwnLetter(text: String): Boolean =
    Character.isLetter(text.codePointAt(0)) && Character.UnicodeScript.of(text.codePointAt(0)) != Character.UnicodeScript.LATIN

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LetterSoundReviewDialog(
    distinctLetters: List<String>,
    speechLocale: String,
    onStartReading: () -> Unit,
    onOpenLesson: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    if (distinctLetters.isEmpty()) {
        onStartReading()
        return
    }

    val context = LocalContext.current
    val speech = LocalSpeech.current
    val audioEngine = remember(speech) { AppAudioEngine(context, speech) }
    val guide = rememberGuideVoice(audioEngine)
    val curriculum = LocalCurriculum.current

    var reviewMode by remember { mutableStateOf(ReviewMode.SPEECH_TEST_1BY1) }
    var currentIndex by remember { mutableIntStateOf(0) }
    val passedLetters = remember { mutableStateListOf<String>() }

    val currentLetter = distinctLetters[currentIndex.coerceIn(0, distinctLetters.lastIndex)]
    val currentTransliteration = remember(currentLetter) {
        TamilTransliteration.transliterateGrapheme(currentLetter)
    }

    var isListening by remember { mutableStateOf(false) }
    var speechStatusText by remember { mutableStateOf(context.getString(R.string.ui_tap_mic_say, currentLetter)) }

    val speechEngine = remember {
        SpeechRecognizerEngine(
            context = context,
            isolatedSound = true,
            localeTag = speechLocale,
            biasingStrings = distinctLetters
        ) { speechState ->
            when (speechState) {
                is SpeechState.Listening -> {
                    isListening = true
                    speechStatusText = context.getString(R.string.ui_listening_say, currentLetter)
                }
                is SpeechState.Processing -> {
                    isListening = false
                    speechStatusText = context.getString(R.string.ui_checking)
                }
                is SpeechState.Recognized -> {
                    isListening = false
                    val matched = speechState.candidates.any { cand ->
                        SpeechRecognizerEngine.isMatch(cand, currentLetter) ||
                            cand.trim() == currentLetter ||
                            cand.contains(currentLetter)
                    }
                    if (matched) {
                        if (!passedLetters.contains(currentLetter)) {
                            passedLetters.add(currentLetter)
                        }
                        speechStatusText = context.getString(R.string.ui_recognized, currentLetter)
                        guide.say(R.string.ui_guide_said_right)
                    } else {
                        speechStatusText = context.getString(R.string.ui_heard_retry, speechState.topMatch)
                    }
                }
                is SpeechState.Error -> {
                    isListening = false
                    speechStatusText = speechState.message
                }
                else -> {
                    isListening = false
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            audioEngine.release()
            speechEngine.destroy()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            speechEngine.startListening()
        } else {
            speechStatusText = context.getString(R.string.ui_mic_permission)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .clip(RoundedCornerShape(24.dp))
                .kidsSky()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.ui_sound_review),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = BoliTextPrimaryLight
                    )
                    Text(
                        text = stringResource(R.string.ui_distinct_letters, distinctLetters.size),
                        fontSize = 14.sp,
                        color = BoliTextSecondaryLight
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    KidsButton(
                        label = stringResource(R.string.ui_skip_read),
                        onClick = onStartReading,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Mode Selector Tabs (Speech Test 1-by-1 vs Grid)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BoliChipIdle, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val is1by1 = reviewMode == ReviewMode.SPEECH_TEST_1BY1
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (is1by1) BoliPurple else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                speechEngine.stopListening()
                                reviewMode = ReviewMode.SPEECH_TEST_1BY1
                            }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Icon(
                                Icons.Default.RecordVoiceOver,
                                contentDescription = null,
                                tint = if (is1by1) Color.White else BoliTextSecondaryLight,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.ui_speech_test),
                                fontSize = 14.sp,
                                fontWeight = if (is1by1) FontWeight.Bold else FontWeight.Medium,
                                color = if (is1by1) Color.White else BoliTextSecondaryLight
                            )
                        }
                    }

                    val isGrid = reviewMode == ReviewMode.LETTERS_GRID
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isGrid) BoliPurple else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                speechEngine.stopListening()
                                reviewMode = ReviewMode.LETTERS_GRID
                            }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Icon(
                                Icons.Default.GridView,
                                contentDescription = null,
                                tint = if (isGrid) Color.White else BoliTextSecondaryLight,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.ui_letters_grid),
                                fontSize = 14.sp,
                                fontWeight = if (isGrid) FontWeight.Bold else FontWeight.Medium,
                                color = if (isGrid) Color.White else BoliTextSecondaryLight
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Content Views
                when (reviewMode) {
                    ReviewMode.SPEECH_TEST_1BY1 -> {
                        val isCurrentPassed = passedLetters.contains(currentLetter)

                        // Big Card for Current Letter
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clickable { audioEngine.speakText(currentLetter) },
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrentPassed) BoliSuccessContainer else BoliPurpleContainer
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = BoliPurple
                                    ) {
                                        Text(
                                            text = stringResource(R.string.ui_letter_n_of, currentIndex + 1, distinctLetters.size),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                    if (isCurrentPassed) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = stringResource(R.string.ui_done),
                                            tint = BoliSuccessInk
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = currentLetter,
                                    fontSize = 72.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCurrentPassed) BoliSuccessInk else BoliPurpleDark
                                )

                                if (currentTransliteration.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = currentTransliteration,
                                        fontSize = 20.sp,
                                        color = BoliPurple,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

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
                                        color = BoliPurple
                                    )
                                }

                                val unitId = remember(currentLetter) {
                                    curriculum.unitIdForLetter(currentLetter)
                                }
                                if (unitId != null && onOpenLesson != null) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    KidsButton(
                                        label = stringResource(R.string.ui_full_lesson),
                                        onClick = {
                                            speechEngine.stopListening()
                                            onDismiss()
                                            onOpenLesson(unitId)
                                        },
                                        container = Color.White,
                                        lip = StageLip,
                                        contentColor = BoliPurple
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = speechStatusText,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = BoliTextSecondaryLight,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Mic & Next/Prev Controls
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            KidsButton(
                                label = stringResource(R.string.ui_previous),
                                onClick = {
                                    if (currentIndex > 0) {
                                        speechEngine.stopListening()
                                        currentIndex--
                                        speechStatusText = context.getString(R.string.ui_tap_mic_say, distinctLetters[currentIndex])
                                    }
                                },
                                enabled = currentIndex > 0,
                                modifier = Modifier.weight(1f),
                                container = Color.White,
                                lip = StageLip,
                                contentColor = BoliPurple
                            )

                            // Mic Button
                            Surface(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clickable {
                                        val hasPermission = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED

                                        if (isListening) {
                                            speechEngine.stopListening()
                                        } else if (hasPermission) {
                                            speechEngine.startListening()
                                        } else {
                                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                shape = CircleShape,
                                color = when {
                                    isCurrentPassed -> BoliSuccessInk
                                    isListening -> BoliError
                                    else -> BoliPurple
                                },
                                shadowElevation = 6.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Mic,
                                        contentDescription = stringResource(R.string.ui_microphone),
                                        tint = Color.White,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }

                            KidsButton(
                                label = stringResource(if (currentIndex < distinctLetters.size - 1) R.string.ui_next else R.string.ui_start_reading),
                                onClick = {
                                    if (currentIndex < distinctLetters.size - 1) {
                                        speechEngine.stopListening()
                                        currentIndex++
                                        speechStatusText = context.getString(R.string.ui_tap_mic_say, distinctLetters[currentIndex])
                                    } else {
                                        onStartReading()
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        KidsButton(
                            label = learningLine(MenuLabel.SAID_IT),
                            subtitle = stringResource(R.string.ui_said_it),
                            onClick = {
                                if (!passedLetters.contains(currentLetter)) {
                                    passedLetters.add(currentLetter)
                                }
                                speechStatusText = context.getString(R.string.ui_marked_correct)
                                audioEngine.speakText(currentLetter)
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            container = Color.White,
                            lip = StageLip,
                            contentColor = BoliPurple
                        )
                    }

                    ReviewMode.LETTERS_GRID -> {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.ui_touch_letter),
                                fontSize = 14.sp,
                                color = BoliTextSecondaryLight,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            LazyVerticalGrid(
                                columns = GridCells.Fixed(4),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                itemsIndexed(distinctLetters) { idx, letter ->
                                    val isPassed = passedLetters.contains(letter)
                                    val translit = remember(letter) { TamilTransliteration.transliterateGrapheme(letter) }

                                    Card(
                                        modifier = Modifier
                                            .aspectRatio(1f)
                                            .clickable {
                                                audioEngine.speakText(letter)
                                                currentIndex = idx
                                            },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isPassed) BoliSuccessContainer else BoliPurpleContainer
                                        ),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = letter,
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isPassed) BoliSuccessInk else BoliPurpleDark
                                            )
                                            if (translit.isNotBlank()) {
                                                Text(
                                                    text = translit,
                                                    fontSize = 14.sp,
                                                    color = BoliPurple
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            KidsButton(
                                label = stringResource(R.string.ui_start_reading),
                                onClick = onStartReading,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
