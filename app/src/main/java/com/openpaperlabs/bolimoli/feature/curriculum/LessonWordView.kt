package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.core.audio.rememberGuideVoice
import com.openpaperlabs.bolimoli.ui.nav.LocalMeanings
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.nav.MenuLabel
import com.openpaperlabs.bolimoli.ui.nav.learningLine
import com.openpaperlabs.bolimoli.ui.theme.BoliChipIdle
import com.openpaperlabs.bolimoli.ui.theme.BoliError
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessInk
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.openpaperlabs.bolimoli.core.audio.AppAudioEngine
import com.openpaperlabs.bolimoli.core.curriculum.LessonExercise
import com.openpaperlabs.bolimoli.core.speech.SpeechRecognizerEngine
import com.openpaperlabs.bolimoli.core.speech.SpeechState
import com.openpaperlabs.bolimoli.core.mascot.KiliCoach
import com.openpaperlabs.bolimoli.feature.mascot.KiliHelperRow
import com.openpaperlabs.bolimoli.feature.mascot.KiliHelperState

@Composable
fun VocabularyWordSpeechView(
    exercise: LessonExercise,
    audioEngine: AppAudioEngine,
    speechLocale: String,
    onSpeechPass: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val cheer = stringResource(R.string.ui_guide_praise)
    val guide = rememberGuideVoice(audioEngine)
    val word = exercise.targetWord ?: exercise.targetUnit.startingWords.firstOrNull()
    val targetWordText = word?.wordTamil ?: exercise.targetUnit.keywordTamil

    var isListening by remember(exercise.id, targetWordText) { mutableStateOf(false) }
    var speechStatusText by remember(exercise.id, targetWordText) {
        mutableStateOf(context.getString(R.string.ui_tap_mic_say, targetWordText))
    }
    var isPassed by remember(exercise.id, targetWordText) { mutableStateOf(false) }

    // Kili: touch her for help with this word (spell it, then in parts, then the whole word); she cheers on a pass
    val kili = remember { KiliHelperState(audioEngine) }
    val kiliPlan = remember(targetWordText) { KiliCoach.planForWord(targetWordText) }
    LaunchedEffect(isPassed) { if (isPassed) kili.cheer(cheer) }

    val speechEngine = remember(exercise.id, targetWordText) {
        SpeechRecognizerEngine(context = context, localeTag = speechLocale) { speechState ->
            when (speechState) {
                is SpeechState.Listening -> {
                    isListening = true
                    speechStatusText = context.getString(R.string.ui_listening_say, targetWordText)
                }
                is SpeechState.Processing -> {
                    isListening = false
                    speechStatusText = context.getString(R.string.ui_checking)
                }
                is SpeechState.Recognized -> {
                    isListening = false
                    val isAccurate = speechState.candidates.any { SpeechRecognizerEngine.isMatch(it, targetWordText) }
                    if (isAccurate) {
                        isPassed = true
                        speechStatusText = context.getString(R.string.ui_recognized, targetWordText)
                        guide.say(R.string.ui_guide_said_right)
                        onSpeechPass(false)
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

    DisposableEffect(exercise.id, targetWordText) {
        onDispose {
            kili.release()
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

    fun onKiliTap() {
        // Kili talks, so the microphone must not be listening at the same time
        speechEngine.stopListening()
        isListening = false
        speechStatusText = context.getString(R.string.ui_kili_helping)
        kili.help("word:$targetWordText", kiliPlan)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = learningLine(MenuLabel.VOCABULARY),
                    fontFamily = KidsTamil,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = BoliTextSecondaryLight
                )
                Text(
                    text = stringResource(R.string.ui_menu_vocabulary),
                    fontFamily = KidsTamil,
                    fontSize = 14.sp,
                    color = BoliTextSecondaryLight
                )
            }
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
                .clickable { audioEngine.speakText(targetWordText) },
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isPassed) BoliSuccessContainer else BoliChipIdle
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = targetWordText,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isPassed) BoliSuccessInk else BoliTextPrimaryLight
                )

                if (word != null && word.syllables.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.ui_syllables_of, word.syllables.joinToString(" - ")),
                        fontSize = 18.sp,
                        color = BoliPurple
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = word?.let { LocalMeanings.current.of(it.concept, it.wordEnglish) } ?: exercise.targetUnit.keywordEnglish,
                    fontSize = 18.sp,
                    color = BoliTextSecondaryLight
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = speechStatusText,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = BoliTextSecondaryLight
        )

        Spacer(modifier = Modifier.height(20.dp))

        KiliHelperRow(helper = kili, onTap = { onKiliTap() })

        Spacer(modifier = Modifier.height(8.dp))

        // Mic Button
        Surface(
            modifier = Modifier
                .size(88.dp)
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
                isPassed -> BoliSuccessInk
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
                    modifier = Modifier.size(44.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        KidsButton(
            label = learningLine(MenuLabel.SAID_IT),
            subtitle = stringResource(R.string.ui_said_it),
            onClick = {
                isPassed = true
                speechStatusText = context.getString(R.string.ui_marked_correct)
                audioEngine.speakText(targetWordText)
                onSpeechPass(true)
            },
            container = Color.White,
            lip = StageLip,
            contentColor = BoliPurple
        )
    }
}
