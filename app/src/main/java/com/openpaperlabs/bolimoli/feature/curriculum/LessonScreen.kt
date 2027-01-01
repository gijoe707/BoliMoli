package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.ui.theme.BoliMarigold
import androidx.compose.material3.Icon
import androidx.compose.material.icons.rounded.Star
import com.openpaperlabs.bolimoli.ui.theme.slideInOn
import com.openpaperlabs.bolimoli.core.audio.BoliSoundFx
import com.openpaperlabs.bolimoli.ui.nav.LocalCurriculum
import com.openpaperlabs.bolimoli.ui.nav.LocalHasVoice
import com.openpaperlabs.bolimoli.ui.nav.LocalMeanings
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.nav.MenuLabel
import com.openpaperlabs.bolimoli.ui.nav.learningLine
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsChip
import com.openpaperlabs.bolimoli.ui.theme.KidsIconButton
import com.openpaperlabs.bolimoli.ui.theme.KidsProgressTrack
import com.openpaperlabs.bolimoli.ui.theme.StarLip
import com.openpaperlabs.bolimoli.ui.theme.BoliStarGold
import com.openpaperlabs.bolimoli.ui.theme.BoliStarInk
import com.openpaperlabs.bolimoli.ui.theme.kidsSky
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import com.openpaperlabs.bolimoli.core.audio.rememberGuideVoice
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.openpaperlabs.bolimoli.core.audio.AppAudioEngine
import com.openpaperlabs.bolimoli.core.curriculum.ExerciseType
import com.openpaperlabs.bolimoli.core.progress.ProgressLogic
import com.openpaperlabs.bolimoli.feature.tracing.TracingCanvas

@Composable
fun LessonScreen(
    unitId: String,
    speechLocale: String,
    speechCarrier: String?,
    speechVirama: String?,
    onCloseLesson: () -> Unit,
    /** Called once, as soon as the last exercise is finished, so the result is saved even if the child leaves from the menu. */
    onLessonCompleted: (starsEarned: Int, usedSelfCheck: Boolean, correct: Int, wrong: Int) -> Unit,
    /** null when this is the last lesson of its category. */
    onNextLesson: (() -> Unit)? = null,
    /** null when the category has no other lesson. */
    onRandomLesson: (() -> Unit)? = null,
    /** Shown on the finish page. */
    today: @Composable () -> Unit = {},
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
    // Reads the instruction to a child who cannot read it yet
    val guide = rememberGuideVoice(audioEngine)
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOptionId by remember { mutableStateOf<String?>(null) }
    var isCorrectFeedback by remember { mutableStateOf<Boolean?>(null) }
    var wrongAnswers by remember { mutableIntStateOf(0) }
    var correctAnswers by remember { mutableIntStateOf(0) }
    var usedSelfCheckInLesson by remember { mutableStateOf(false) }

    if (exercises.isEmpty() || currentIndex >= exercises.size) {
        // Lesson Completion Screen
        val earnedStars = ProgressLogic.starsFor(wrongAnswers, usedSelfCheckInLesson)
        LaunchedEffect(Unit) { onLessonCompleted(earnedStars, usedSelfCheckInLesson, correctAnswers, wrongAnswers) }
        LessonCompletionView(
            starsGained = earnedStars,
            onNext = onNextLesson,
            onRandom = onRandomLesson,
            onBackToPath = onCloseLesson,
            today = today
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

            KidsIconButton(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = stringResource(R.string.ui_tap_to_hear),
                onClick = { guide.say(currentExercise.promptText) }
            )
            Spacer(modifier = Modifier.width(8.dp))

            KidsChip(
                emoji = "",
                leading = { Icon(Icons.Rounded.Star, contentDescription = null, tint = BoliMarigold, modifier = Modifier.size(18.dp)) },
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
                .slideInOn(currentIndex)
        ) {
            when (currentExercise.type) {
                ExerciseType.PRECURSOR_HEAR_SOUND -> {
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
                ExerciseType.CUSTOM_CHOICE,
                ExerciseType.MISSING_LETTER,
                ExerciseType.FIND_SOUND,
                ExerciseType.MATCH_PICTURE,
                ExerciseType.BLEND,
                ExerciseType.RECALL -> {
                    ListenAndTapView(
                        exercise = currentExercise,
                        selectedOptionId = selectedOptionId,
                        isCorrectFeedback = isCorrectFeedback,
                        onPlaySound = {
                            audioEngine.speakText(currentExercise.say ?: currentExercise.targetUnit.text)
                        },
                        onSelectOption = { option ->
                            selectedOptionId = option.id
                            isCorrectFeedback = option.isCorrect
                            // Recall is about an earlier letter, so it is not counted against this one
                            val counts = currentExercise.type != ExerciseType.RECALL
                            if (option.isCorrect) {
                                if (counts) correctAnswers++
                                audioEngine.speakText(option.text)
                            } else if (counts) {
                                wrongAnswers++
                            }
                        }
                    )
                }

                ExerciseType.BUILD_WORD -> {
                    androidx.compose.runtime.key(currentExercise.id) {
                        BuildWordView(
                            exercise = currentExercise,
                            onPlaySound = { currentExercise.say?.let { audioEngine.speakText(it) } },
                            onWrong = { wrongAnswers++ },
                            onBuilt = {
                                correctAnswers++
                                BoliSoundFx.play(BoliSoundFx.Sound.CORRECT)
                                currentExercise.say?.let { audioEngine.speakText(it) }
                                isCorrectFeedback = true
                            }
                        )
                    }
                }

                ExerciseType.SAY_AND_ACT -> {
                    SayAndActView(
                        exercise = currentExercise,
                        done = isCorrectFeedback == true,
                        onPlaySound = { currentExercise.say?.let { audioEngine.speakText(it) } },
                        onDone = {
                            BoliSoundFx.play(BoliSoundFx.Sound.CORRECT)
                            isCorrectFeedback = true
                        }
                    )
                }

                ExerciseType.WRITING_SKILL_TEST -> {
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

                ExerciseType.SPEECH_PRECURSOR_TEST -> {
                    // key() gives each letter a fresh recognizer + state (otherwise the previous letter's
                    // target/passed state is reused when two speech exercises follow each other)
                    androidx.compose.runtime.key(currentExercise.id) {
                        SayLetterView(
                            exercise = currentExercise,
                            audioEngine = audioEngine,
                            speechLocale = speechLocale,
                            onSpeechPass = { isSelfCheck ->
                                if (isSelfCheck) usedSelfCheckInLesson = true
                                BoliSoundFx.play(BoliSoundFx.Sound.CORRECT)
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
                                BoliSoundFx.play(BoliSoundFx.Sound.CORRECT)
                                isCorrectFeedback = true
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val isInfoCard = currentExercise.type == ExerciseType.PRECURSOR_HEAR_SOUND ||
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
