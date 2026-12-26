package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.core.curriculum.MeaningLookup
import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.nav.LocalCurriculum
import com.openpaperlabs.bolimoli.ui.nav.LocalHasVoice
import com.openpaperlabs.bolimoli.ui.nav.LocalMeanings
import com.openpaperlabs.bolimoli.ui.nav.LocalPackLabels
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
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessInk
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsAnswer
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsChip
import com.openpaperlabs.bolimoli.ui.theme.KidsChoiceTile
import com.openpaperlabs.bolimoli.ui.theme.KidsConfetti
import com.openpaperlabs.bolimoli.ui.theme.KidsIconButton
import com.openpaperlabs.bolimoli.ui.theme.KidsLatin
import com.openpaperlabs.bolimoli.ui.theme.KidsProgressTrack
import com.openpaperlabs.bolimoli.ui.theme.KidsStageBox
import com.openpaperlabs.bolimoli.ui.theme.KidsStarCoin
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.StarLip
import com.openpaperlabs.bolimoli.ui.theme.BoliStarGold
import com.openpaperlabs.bolimoli.ui.theme.BoliStarInk
import com.openpaperlabs.bolimoli.ui.theme.kidsSky
import android.Manifest
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.openpaperlabs.bolimoli.core.curriculum.ExerciseType
import com.openpaperlabs.bolimoli.core.curriculum.LessonExercise
import com.openpaperlabs.bolimoli.core.curriculum.UnitKind
import com.openpaperlabs.bolimoli.core.curriculum.PhonicsUnit
import com.openpaperlabs.bolimoli.core.progress.ProgressLogic
import com.openpaperlabs.bolimoli.core.speech.ModelSpeech
import com.openpaperlabs.bolimoli.core.speech.SpeechModel
import com.openpaperlabs.bolimoli.core.speech.OnDeviceSpeech
import com.openpaperlabs.bolimoli.core.speech.SpeechRecognizerEngine
import com.openpaperlabs.bolimoli.core.speech.AcousticSoundMatcher
import com.openpaperlabs.bolimoli.core.speech.IsolatedSoundRecorder
import com.openpaperlabs.bolimoli.core.speech.ReferenceSoundBank
import com.openpaperlabs.bolimoli.core.speech.SoundMatch
import com.openpaperlabs.bolimoli.core.speech.SoundSiblings
import com.openpaperlabs.bolimoli.core.speech.SpeechState
import com.openpaperlabs.bolimoli.feature.tracing.TracingCanvas
import com.openpaperlabs.bolimoli.core.mascot.KiliCoach
import com.openpaperlabs.bolimoli.core.speech.speechLog
import com.openpaperlabs.bolimoli.feature.mascot.KiliCheer
import com.openpaperlabs.bolimoli.feature.mascot.KiliHelperRow
import com.openpaperlabs.bolimoli.feature.mascot.KiliHelperState

@Composable
fun LessonScreen(
    unitId: String,
    speechLocale: String = "ta-IN",
    speechCarrier: String? = "இ",
    speechVirama: String? = "\u0BCD",
    onCloseLesson: () -> Unit,
    /** Called once, as soon as the last exercise is finished, so the result is saved even if the child leaves from the menu. */
    onLessonCompleted: (starsEarned: Int, usedSelfCheck: Boolean) -> Unit,
    /** null when this is the last lesson of its category. */
    onNextLesson: (() -> Unit)? = null,
    /** null when the category has no other lesson. */
    onRandomLesson: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val audioEngine = remember(speechLocale, speechCarrier, speechVirama) {
        AppAudioEngine(context, speechLocale, speechCarrier, speechVirama)
    }

    DisposableEffect(Unit) {
        onDispose {
            audioEngine.release()
        }
    }

    val curriculum = LocalCurriculum.current
    val hasVoice = LocalHasVoice.current
    val meanings = LocalMeanings.current
    // The steps stay as they were when the lesson opened, even if a voice is installed meanwhile
    val steps = remember(unitId) { curriculum.exercisesFor(unitId, hasVoice) }
    val exercises = remember(steps, context, meanings) {
        steps.map { step ->
            step.copy(
                promptText = lessonPrompt(context, step, meanings),
                options = step.options.map { it.copy(subtext = if (it.subtext.isBlank()) "" else meanings.of(it.concept, it.subtext)) }
            )
        }
    }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOptionId by remember { mutableStateOf<String?>(null) }
    var isCorrectFeedback by remember { mutableStateOf<Boolean?>(null) }
    var wrongAnswers by remember { mutableIntStateOf(0) }
    var usedSelfCheckInLesson by remember { mutableStateOf(false) }

    if (exercises.isEmpty() || currentIndex >= exercises.size) {
        // Lesson Completion Screen
        val earnedStars = ProgressLogic.starsFor(wrongAnswers, usedSelfCheckInLesson)
        LaunchedEffect(Unit) { onLessonCompleted(earnedStars, usedSelfCheckInLesson) }
        LessonCompletionView(
            starsGained = earnedStars,
            onNext = onNextLesson,
            onRandom = onRandomLesson,
            onBackToPath = onCloseLesson
        )
        return
    }

    val currentExercise = exercises[currentIndex]
    val progress = (currentIndex.toFloat()) / exercises.size.toFloat()

    Column(
        modifier = modifier
            .fillMaxSize()
            .kidsSky()
            .padding(16.dp)
    ) {
        // Top Bar: Exit button, Progress Bar, Stars
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            KidsIconButton(
                icon = Icons.Default.Close,
                contentDescription = stringResource(R.string.ui_close_lesson),
                onClick = onCloseLesson
            )

            KidsProgressTrack(
                progress = progress,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                fill = BoliPurple
            )

            KidsChip(
                emoji = "★",
                label = "${ProgressLogic.starsFor(wrongAnswers, usedSelfCheckInLesson)}",
                container = BoliStarGold,
                lip = StarLip,
                contentColor = BoliStarInk
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Exercise Content area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (currentExercise.type) {
                ExerciseType.PRECURSOR_HEAR_SOUND, ExerciseType.HEAR_AND_SEE -> {
                    PrecursorSoundView(
                        exercise = currentExercise,
                        onPlaySound = {
                            audioEngine.speakText(currentExercise.targetUnit.text)
                            isCorrectFeedback = true
                        }
                    )
                }

                ExerciseType.LISTENING_SKILL_TEST,
                ExerciseType.READING_SKILL_TEST,
                ExerciseType.LISTEN_AND_TAP_LETTER,
                ExerciseType.LISTEN_AND_TAP_PICTURE -> {
                    ListenAndTapView(
                        exercise = currentExercise,
                        selectedOptionId = selectedOptionId,
                        isCorrectFeedback = isCorrectFeedback,
                        onPlaySound = {
                            audioEngine.speakText(currentExercise.targetUnit.text)
                        },
                        onSelectOption = { option ->
                            selectedOptionId = option.id
                            isCorrectFeedback = option.isCorrect
                            if (option.isCorrect) {
                                audioEngine.speakText(option.text)
                            } else {
                                wrongAnswers++
                            }
                        }
                    )
                }

                ExerciseType.WRITING_SKILL_TEST, ExerciseType.TRACE_LETTER -> {
                    TracingCanvas(
                        letterText = currentExercise.targetUnit.text,
                        templateStrokes = currentExercise.templateStrokes,
                        showTemplate = true,
                        onTraceCompleted = {
                            audioEngine.speakText(currentExercise.targetUnit.text)
                            isCorrectFeedback = true
                        }
                    )
                }

                ExerciseType.FREEHAND_WRITING_TEST -> {
                    TracingCanvas(
                        letterText = currentExercise.targetUnit.text,
                        templateStrokes = emptyList(),
                        showTemplate = false,
                        onTraceCompleted = {
                            audioEngine.speakText(currentExercise.targetUnit.text)
                            isCorrectFeedback = true
                        }
                    )
                }

                ExerciseType.SPEECH_PRECURSOR_TEST, ExerciseType.SAY_LETTER -> {
                    // key() gives each letter a fresh recognizer + state (otherwise the previous letter's
                    // target/passed state is reused when two speech exercises follow each other)
                    androidx.compose.runtime.key(currentExercise.id) {
                        SayLetterView(
                            exercise = currentExercise,
                            audioEngine = audioEngine,
                            speechLocale = speechLocale,
                            onSpeechPass = { isSelfCheck ->
                                if (isSelfCheck) usedSelfCheckInLesson = true
                                isCorrectFeedback = true
                            }
                        )
                    }
                }

                ExerciseType.SINGLE_LETTER_MEANING_TEST -> {
                    SingleLetterMeaningView(
                        exercise = currentExercise,
                        onPlaySound = {
                            val letter = currentExercise.singleLetterWord?.letter ?: currentExercise.targetUnit.text
                            audioEngine.speakText(letter)
                            isCorrectFeedback = true
                        }
                    )
                }

                ExerciseType.WORD_VOCABULARY_SPEECH_TEST -> {
                    androidx.compose.runtime.key(currentExercise.id) {
                        VocabularyWordSpeechView(
                            exercise = currentExercise,
                            audioEngine = audioEngine,
                            speechLocale = speechLocale,
                            onSpeechPass = { isSelfCheck ->
                                if (isSelfCheck) usedSelfCheckInLesson = true
                                isCorrectFeedback = true
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val isInfoCard = currentExercise.type == ExerciseType.PRECURSOR_HEAR_SOUND ||
                         currentExercise.type == ExerciseType.HEAR_AND_SEE ||
                         currentExercise.type == ExerciseType.SINGLE_LETTER_MEANING_TEST

        val isContinueEnabled = isInfoCard || isCorrectFeedback == true

        // Bottom Continue Button
        KidsButton(
            label = learningLine(MenuLabel.CONTINUE),
            subtitle = stringResource(R.string.ui_continue),
            onClick = {
                selectedOptionId = null
                isCorrectFeedback = null
                currentIndex++
            },
            enabled = isContinueEnabled,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun HearAndSeeView(
    exercise: LessonExercise,
    onPlaySound: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = exercise.promptText,
            style = MaterialTheme.typography.titleLarge,
            fontFamily = KidsTamil,
            color = BoliTextPrimaryLight
        )

        Spacer(modifier = Modifier.height(24.dp))

        KidsStageBox(modifier = Modifier.size(220.dp)) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clickable { onPlaySound() },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = exercise.targetUnit.text,
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = KidsTamil,
                    color = BoliPurpleDark
                )
                Text(
                    text = stringResource(R.string.ui_tap_to_hear),
                    fontFamily = KidsLatin,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = BoliTextSecondaryLight
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.ui_keyword, exercise.targetUnit.keywordTamil, exercise.targetUnit.startingWords.firstOrNull()?.let { LocalMeanings.current.of(it.concept, it.wordEnglish) } ?: exercise.targetUnit.keywordEnglish),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            color = BoliTextSecondaryLight
        )
    }
}

@Composable
fun ListenAndTapView(
    exercise: LessonExercise,
    selectedOptionId: String?,
    isCorrectFeedback: Boolean?,
    onPlaySound: () -> Unit,
    onSelectOption: (com.openpaperlabs.bolimoli.core.curriculum.ExerciseOption) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = exercise.promptText,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = BoliTextPrimaryLight
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Audio Prompt Play Button
        KidsIconButton(
            icon = Icons.Default.PlayArrow,
            contentDescription = stringResource(R.string.ui_tap_to_hear),
            onClick = onPlaySound,
            container = BoliPurple,
            lip = com.openpaperlabs.bolimoli.ui.theme.BoliPurpleLip,
            iconTint = Color.White
        )

        Spacer(modifier = Modifier.height(32.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            exercise.options.forEach { option ->
                val isSelected = selectedOptionId == option.id
                val state = when {
                    isSelected && isCorrectFeedback == true -> KidsAnswer.Correct
                    isSelected && isCorrectFeedback == false -> KidsAnswer.Wrong
                    else -> KidsAnswer.Idle
                }
                LearningDirection {
                    KidsChoiceTile(
                        label = option.text,
                        subtext = option.subtext,
                        state = state,
                        shakeTrigger = if (state == KidsAnswer.Wrong) 1 else 0,
                        onClick = { onSelectOption(option) }
                    )
                }
            }
        }
    }
}

@Composable
fun LessonCompletionView(
    starsGained: Int,
    onNext: (() -> Unit)?,
    onRandom: (() -> Unit)?,
    onBackToPath: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().kidsSky()) {
        KidsConfetti(Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                    KidsStarCoin(filled = index < starsGained)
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

            Spacer(modifier = Modifier.height(32.dp))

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

@Composable
fun VocabularyWordSpeechView(
    exercise: LessonExercise,
    audioEngine: AppAudioEngine,
    speechLocale: String,
    onSpeechPass: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val cheer = LocalPackLabels.current.spoken("praise")
    val saidRight = LocalPackLabels.current.spoken("said_right")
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
                        audioEngine.speakText(saidRight)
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

@Composable
fun SayLetterView(
    exercise: LessonExercise,
    audioEngine: AppAudioEngine,
    speechLocale: String,
    onSpeechPass: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val cheer = LocalPackLabels.current.spoken("praise")
    val saidRight = LocalPackLabels.current.spoken("said_right")
    val curriculum = LocalCurriculum.current
    val hasVoice = LocalHasVoice.current
    var isListening by remember { mutableStateOf(false) }
    var speechStatusText by remember { mutableStateOf(context.getString(R.string.ui_tap_mic_sound)) }
    var isPassed by remember { mutableStateOf(false) }
    // true while the microphone is captured for the sound-match check (as opposed to the word recognizer)
    var isRecordingSound by remember { mutableStateOf(false) }
    // non-null once the sound check handed over to the word recognizer; shown while it listens for a word
    var wordFallbackNote by remember { mutableStateOf<String?>(null) }
    // bumped whenever another reference sound finished building, to refresh the "sound check ready" caption
    var referenceTick by remember { mutableIntStateOf(0) }

    val unit = exercise.targetUnit
    // The sound is judged against how TTS says this letter AND how it says its sibling letters (minus its short/long twin)
    val peerUnits = remember(unit.id) {
        SoundSiblings.comparisonPeers(unit, curriculum.poolFor(unit))
    }
    val soundRecorder = remember { IsolatedSoundRecorder() }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    // Kili: touch her for help with this letter (its sound, then an example word); she cheers when the sound is accepted
    val kili = remember { KiliHelperState(audioEngine) }
    val kiliPlan = remember(unit.id) { KiliCoach.planForLetter(unit.text, unit.keywordTamil) }
    LaunchedEffect(isPassed) { if (isPassed) kili.cheer(cheer) }

    LaunchedEffect(speechLocale) { OnDeviceSpeech.check(context, speechLocale) }
    val hasModel = remember(speechLocale) { ModelSpeech.find(context, speechLocale) != null }

    // Build the TTS reference sounds (this letter first, then its siblings) in the background
    LaunchedEffect(unit.id) {
        ReferenceSoundBank.ensure(context, audioEngine, listOf(unit) + peerUnits) { referenceTick++ }
    }

    val speechEngine = remember {
        SpeechRecognizerEngine(
            context = context,
            isolatedSound = true,
            localeTag = speechLocale,
            // Bias the recognizer towards the bare letter so it doesn't turn it into a word (அ -> அம்மா)
            biasingStrings = listOf(exercise.targetUnit.text)
        ) { speechState ->
            when (speechState) {
                is SpeechState.Listening -> {
                    isListening = true
                    val keywordHint = exercise.targetUnit.keywordTamil
                    speechStatusText = wordFallbackNote?.let { note ->
                        if (keywordHint.isNotBlank()) note + "\n" + context.getString(R.string.ui_say_word_eg, keywordHint)
                        else note + "\n" + context.getString(R.string.ui_say_word)
                    } ?: context.getString(R.string.ui_listening_say, exercise.targetUnit.text)
                }
                is SpeechState.Processing -> {
                    isListening = false
                    speechStatusText = context.getString(R.string.ui_checking)
                }
                is SpeechState.Recognized -> {
                    isListening = false
                    val match = SpeechRecognizerEngine.evaluateIsolatedSound(speechState.candidates, exercise.targetUnit)
                    if (match != SoundMatch.NONE) {
                        isPassed = true
                        val heard = speechState.candidates.take(3).joinToString(", ") { "'$it'" }
                        speechStatusText = if (match == SoundMatch.EXACT) {
                            context.getString(R.string.ui_recognized, heard)
                        } else {
                            context.getString(R.string.ui_good_heard, heard, exercise.targetUnit.soundLabel)
                        }
                        audioEngine.speakText(saidRight)
                        onSpeechPass(false)
                    } else {
                        // Show top 3 candidates so we can diagnose what ASR returned
                        val topCandidates = speechState.candidates.take(3).joinToString(", ") { "'$it'" }
                        speechStatusText = context.getString(R.string.ui_heard_speak, topCandidates, exercise.targetUnit.soundLabel)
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
            kili.release()
            soundRecorder.cancel()
            speechEngine.destroy()
        }
    }

    // --- Sound check: the child's mic recording vs. the sound Android TTS produces for this letter ---
    // The microphone is used by ONE of the two at a time: first the recorder (acoustic comparison), and only if that
    // does not accept the sound, the word recognizer as fallback.

    fun startWordFallback(reason: String) {
        // Without offline speech the recognizer can only fail: say what was wrong and let the child try again
        if (OnDeviceSpeech.model(speechLocale) == SpeechModel.Unsupported && !hasModel) {
            speechStatusText = reason
            return
        }
        wordFallbackNote = reason
        speechEngine.startListening()
    }

    fun onAcousticResult(result: AcousticSoundMatcher.Result) {
        when (result.verdict) {
            AcousticSoundMatcher.Verdict.MATCH -> {
                isPassed = true
                speechStatusText = context.getString(R.string.ui_sound_matches, unit.soundLabel)
                audioEngine.speakText(saidRight)
                onSpeechPass(false)
            }
            AcousticSoundMatcher.Verdict.NO_MATCH ->
                startWordFallback(context.getString(R.string.ui_no_match, unit.soundLabel))
            AcousticSoundMatcher.Verdict.NOT_VOICED ->
                startWordFallback(context.getString(R.string.ui_not_voiced))
            AcousticSoundMatcher.Verdict.TOO_QUIET,
            AcousticSoundMatcher.Verdict.TOO_SHORT ->
                startWordFallback(context.getString(R.string.ui_unclear))
            AcousticSoundMatcher.Verdict.NOT_ENOUGH_REFERENCES ->
                startWordFallback(context.getString(R.string.ui_no_sound_check))
        }
    }

    fun startAcousticAttempt() {
        wordFallbackNote = null
        val targetRef = ReferenceSoundBank.get(unit)
        val peerRefs = ReferenceSoundBank.available(peerUnits).values
        if (targetRef == null || peerRefs.size < AcousticSoundMatcher.MIN_PEERS) {
            // Reference sounds are still being built, or TTS cannot render this letter: words only.
            ReferenceSoundBank.ensure(context, audioEngine, listOf(unit) + peerUnits) { referenceTick++ }
            startWordFallback(context.getString(R.string.ui_no_sound_check))
            return
        }
        audioEngine.stop() // don't record our own TTS voice
        isListening = true
        isRecordingSound = true
        speechStatusText = context.getString(R.string.ui_listening_sound, unit.soundLabel)
        soundRecorder.start(
            onSpeechStarted = { speechStatusText = context.getString(R.string.ui_hearing) }
        ) { outcome ->
            isRecordingSound = false
            isListening = false
            when (outcome) {
                is IsolatedSoundRecorder.Outcome.Captured -> {
                    speechStatusText = context.getString(R.string.ui_comparing)
                    val samples = outcome.samples
                    Thread {
                        val result = AcousticSoundMatcher.evaluate(
                            recording = samples,
                            target = targetRef,
                            peers = peerRefs,
                            requireVoicing = unit.kind == UnitKind.UYIR // vowels are always voiced; consonants may not be
                        )
                        speechLog("SoundMatch") { "'${unit.text}' -> ${result.verdict}: ${result.detail}" }
                        mainHandler.post { onAcousticResult(result) }
                    }.start()
                }
                IsolatedSoundRecorder.Outcome.NoSpeech -> startWordFallback(context.getString(R.string.ui_no_sound))
                is IsolatedSoundRecorder.Outcome.Failed -> startWordFallback(context.getString(R.string.ui_mic_unavailable))
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startAcousticAttempt()
        } else {
            speechStatusText = context.getString(R.string.ui_mic_permission)
        }
    }

    fun onMicTap() {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        when {
            isRecordingSound -> {
                soundRecorder.cancel()
                isRecordingSound = false
                isListening = false
                speechStatusText = context.getString(R.string.ui_tap_mic_sound)
            }
            isListening -> speechEngine.stopListening()
            hasPermission -> startAcousticAttempt()
            else -> permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun onKiliTap() {
        // Kili talks, so nothing may be recording or listening at the same time
        if (isRecordingSound) {
            soundRecorder.cancel()
            isRecordingSound = false
            isListening = false
        } else if (isListening) {
            speechEngine.stopListening()
            isListening = false
        }
        speechStatusText = context.getString(R.string.ui_kili_helping)
        kili.help("letter:${unit.id}", kiliPlan)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = exercise.promptText,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = BoliTextPrimaryLight
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Target Letter Card
        Card(
            modifier = Modifier
                .width(180.dp)
                .clickable { audioEngine.speakText(exercise.targetUnit.text) },
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isPassed) BoliSuccessContainer else BoliPurpleContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp).padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = exercise.targetUnit.text,
                        fontSize = 96.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPassed) BoliSuccessInk else BoliPurpleDark
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = BoliPurple
                        )
                        Text(stringResource(R.string.ui_tap_to_hear), fontSize = 14.sp, color = BoliTextSecondaryLight)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = speechStatusText,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = BoliTextSecondaryLight
        )

        // referenceTick is read so this caption refreshes as the TTS reference sounds finish building
        val soundCheckReady = referenceTick >= 0 &&
                ReferenceSoundBank.get(unit) != null &&
                ReferenceSoundBank.available(peerUnits).size >= AcousticSoundMatcher.MIN_PEERS
        // Without a voice there is nothing to compare the child with, so there is nothing to wait for
        if (hasVoice) {
            Text(
                text = if (soundCheckReady) {
                    stringResource(R.string.ui_sound_ready)
                } else {
                    stringResource(R.string.ui_sound_preparing)
                },
                fontSize = 14.sp,
                color = BoliTextSecondaryLight
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        KiliHelperRow(helper = kili, onTap = { onKiliTap() })

        Spacer(modifier = Modifier.height(8.dp))

        // Mic Button
        Surface(
            modifier = Modifier
                .size(88.dp)
                .clickable { onMicTap() },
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

        Spacer(modifier = Modifier.height(24.dp))

        // Self-Check Fallback Button
        KidsButton(
            label = learningLine(MenuLabel.SAID_IT),
            subtitle = stringResource(R.string.ui_said_it),
            onClick = {
                isPassed = true
                speechStatusText = context.getString(R.string.ui_marked_correct)
                audioEngine.speakText(exercise.targetUnit.text)
                onSpeechPass(true)
            },
            container = Color.White,
            lip = StageLip,
            contentColor = BoliPurple
        )

        // Example words that contain this sound, with drawn pictures. Tap a card to hear the word.
        if (exercise.targetUnit.startingWords.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.ui_words_with_sound),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = BoliTextSecondaryLight
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                exercise.targetUnit.startingWords.forEach { word ->
                    WordPracticeCard(
                        word = word,
                        onClick = { audioEngine.speakText(word.wordTamil) }
                    )
                }
            }
        }
    }
}

/** The task line of a lesson step, in the interface language. */
private fun lessonPrompt(context: android.content.Context, exercise: LessonExercise, meanings: MeaningLookup): String {
    val unit = exercise.targetUnit
    return when (exercise.type) {
        ExerciseType.PRECURSOR_HEAR_SOUND -> context.getString(R.string.ui_prompt_sound, unit.soundLabel)
        ExerciseType.LISTENING_SKILL_TEST -> context.getString(R.string.ui_prompt_listen)
        ExerciseType.READING_SKILL_TEST ->
            context.getString(if (exercise.asksContains) R.string.ui_prompt_word_contains else R.string.ui_prompt_word, unit.text)
        ExerciseType.WRITING_SKILL_TEST -> context.getString(R.string.ui_prompt_trace, unit.text)
        ExerciseType.FREEHAND_WRITING_TEST -> context.getString(R.string.ui_prompt_write, unit.text)
        ExerciseType.SPEECH_PRECURSOR_TEST -> context.getString(R.string.ui_prompt_say, unit.soundLabel)
        ExerciseType.SINGLE_LETTER_MEANING_TEST -> exercise.singleLetterWord?.let {
            context.getString(R.string.ui_prompt_meaning, it.letter, meanings.of(it.concept, it.meaningEnglish), it.meaningTamil)
        } ?: exercise.promptText
        else -> exercise.promptText
    }
}
