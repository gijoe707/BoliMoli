package com.openpaperlabs.bolimoli.feature.curriculum

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.nav.MenuLabel
import com.openpaperlabs.bolimoli.ui.nav.learningLine
import com.openpaperlabs.bolimoli.ui.theme.*
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.openpaperlabs.bolimoli.core.audio.AppAudioEngine
import com.openpaperlabs.bolimoli.core.curriculum.DictionaryWord
import com.openpaperlabs.bolimoli.core.curriculum.TamilDictionaryRepository
import com.openpaperlabs.bolimoli.core.language.PackWord
import com.openpaperlabs.bolimoli.core.speech.SpeechRecognizerEngine
import com.openpaperlabs.bolimoli.core.speech.SpeechState
import com.openpaperlabs.bolimoli.core.mascot.KiliCoach
import com.openpaperlabs.bolimoli.feature.mascot.KiliCheer
import com.openpaperlabs.bolimoli.feature.mascot.KiliHelperRow
import com.openpaperlabs.bolimoli.feature.mascot.KiliHelperState
import com.openpaperlabs.bolimoli.ui.theme.BoliChipIdle
import com.openpaperlabs.bolimoli.ui.theme.BoliDangerDark
import com.openpaperlabs.bolimoli.ui.theme.BoliError
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleDark
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleLip
import com.openpaperlabs.bolimoli.ui.theme.BoliStarGold
import com.openpaperlabs.bolimoli.ui.theme.BoliStarInk
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessInk
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsAnswer
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsChip
import com.openpaperlabs.bolimoli.ui.theme.KidsChoiceTile
import com.openpaperlabs.bolimoli.ui.theme.KidsDoneTick
import com.openpaperlabs.bolimoli.ui.theme.KidsIconButton
import com.openpaperlabs.bolimoli.ui.theme.KidsLatin
import com.openpaperlabs.bolimoli.ui.theme.KidsProgressTrack
import com.openpaperlabs.bolimoli.ui.theme.KidsStage
import com.openpaperlabs.bolimoli.ui.theme.KidsStarCoin
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.StarLip
import com.openpaperlabs.bolimoli.ui.theme.SuccessInkLip

/**
 * Single Activity / Screen for testing word knowledge in ONE continuous test session.
 * Dynamically picks a few random words from each difficulty level (Level 1..7+).
 * Speech Pronunciation and Meaning Comprehension are shown SIMULTANEOUSLY on the card.
 */
@Composable
fun TestYourKnowledgeScreen(
    onBack: () -> Unit,
    /** [finished] is false for the score saved after each word, true once the whole test is done. */
    onActivityCompleted: (stars: Int, finished: Boolean) -> Unit = { _, _ -> },
    speechLocale: String = "ta-IN",
    packWords: List<PackWord>? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val usesTamilContent = packWords == null

    // Audio Engine
    val audioEngine = remember(speechLocale) { AppAudioEngine(context, speechLocale) }
    DisposableEffect(Unit) {
        onDispose { audioEngine.release() }
    }

    // Kili the parrot: touch her for help with the word; she cheers when the word is said right and at the end
    val kili = remember { KiliHelperState(audioEngine) }
    DisposableEffect(Unit) {
        onDispose { kili.release() }
    }

    // Permission state for speech recognition
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasMicPermission = isGranted
    }

    // Dynamic Continuous Test Set (picking random words from each difficulty level 1 to 7)
    var testWords by remember(packWords) {
        mutableStateOf(
            packWords?.let { PackExerciseContent.testWords(it) }
                ?: TamilDictionaryRepository.generateRandomTestSet(wordsPerLevel = 2)
        )
    }

    var currentWordIndex by remember { mutableIntStateOf(0) }
    val currentWord = testWords.getOrNull(currentWordIndex)
    if (currentWord == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .kidsSky()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Test content is not available in this language pack yet.",
                fontFamily = KidsLatin,
                fontSize = 16.sp,
                color = BoliTextSecondaryLight,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            KidsButton(
                label = "Back",
                onClick = onBack,
                container = Color.White,
                lip = StageLip,
                contentColor = BoliPurple,
                modifier = Modifier.fillMaxWidth()
            )
        }
        return
    }

    // Test status states for current word
    var speechState by remember(currentWord) { mutableStateOf<SpeechState>(SpeechState.Idle) }
    var speechPassed by remember(currentWord) { mutableStateOf(false) }
    val kiliPlan = remember(currentWord) { KiliCoach.planForWord(currentWord.wordTamil) }
    LaunchedEffect(speechPassed) {
        if (speechPassed) kili.cheer(if (usesTamilContent) "மிகச் சிறப்பு!" else "Great job!")
    }

    // Score & Progress State
    var totalStars by remember { mutableIntStateOf(0) }
    var isTestComplete by remember { mutableStateOf(false) }
    var usedSelfCheck by remember { mutableStateOf(false) }
    // "I said it!" finishes a word but rules out three stars for the test
    val finishStars = if (usedSelfCheck) 2 else 3

    // Speech Engine instance
    var speechEngine by remember { mutableStateOf<SpeechRecognizerEngine?>(null) }
    DisposableEffect(currentWord, hasMicPermission) {
        if (hasMicPermission) {
            val engine = SpeechRecognizerEngine(
                context = context,
                isolatedSound = false,
                localeTag = speechLocale,
                biasingStrings = listOf(currentWord.wordTamil),
                onStateChanged = { newState ->
                    speechState = newState
                    if (newState is SpeechState.Recognized) {
                        val matchesTarget = newState.candidates.any { candidate ->
                            SpeechRecognizerEngine.isMatch(candidate, currentWord.wordTamil) ||
                                    candidate.contains(currentWord.wordTamil)
                        }
                        if (matchesTarget) {
                            if (!speechPassed) {
                                speechPassed = true
                                totalStars += 1
                            }
                            audioEngine.speakText(if (usesTamilContent) "மிகச் சிறப்பு!" else "Great job!")
                        }
                    }
                }
            )
            speechEngine = engine
        }
        onDispose {
            speechEngine?.stopListening()
            speechEngine = null
        }
    }

    fun onKiliTap() {
        // Kili talks, so the microphone must not be listening at the same time
        speechEngine?.stopListening()
        speechState = SpeechState.Idle
        kili.help("word:${currentWord.wordTamil}", kiliPlan)
    }

    // Meaning Test Choices (1 correct + 3 distractors)
    val meaningChoices = remember(currentWord) {
        val distractors = if (packWords == null) {
            TamilDictionaryRepository.getDistractorsForWord(currentWord, 3)
        } else {
            PackExerciseContent.dictionaryWords(packWords)
                .filter { it.wordTamil != currentWord.wordTamil }
                .shuffled()
                .take(3)
        }
        (listOf(currentWord) + distractors).shuffled()
    }
    var selectedMeaningChoice by remember { mutableStateOf<DictionaryWord?>(null) }
    var meaningPassed by remember { mutableStateOf(false) }

    // Helper to advance to next word or complete test session
    fun advanceToNextWord() {
        speechState = SpeechState.Idle
        speechPassed = false
        selectedMeaningChoice = null
        meaningPassed = false

        if (currentWordIndex < testWords.lastIndex) {
            // Three stars are only for a finished test
            onActivityCompleted(minOf(totalStars, 2), false)
            currentWordIndex++
        } else {
            onActivityCompleted(finishStars, true)
            isTestComplete = true
            audioEngine.speakText(
                if (usesTamilContent) "வாழ்த்துகள்! தொடர் சோதனையை வெற்றிகரமாக நிறைவு செய்தீர்கள்!"
                else "Congratulations! You completed the test."
            )
        }
    }

    fun restartTestWithNewRandomWords() {
        testWords = packWords?.let { PackExerciseContent.testWords(it) }
            ?: TamilDictionaryRepository.generateRandomTestSet(wordsPerLevel = 2)
        currentWordIndex = 0
        speechState = SpeechState.Idle
        speechPassed = false
        selectedMeaningChoice = null
        meaningPassed = false
        isTestComplete = false
        usedSelfCheck = false
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .kidsSky()
            .padding(16.dp)
    ) {
            // Header: Back Button, Title & Stars Counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Continuous Random Word Challenge",
                            fontFamily = KidsLatin,
                            fontSize = 14.sp,
                            color = BoliTextSecondaryLight
                        )
                    }
                }

                KidsChip(
                    emoji = "★",
                    label = "$totalStars",
                    container = BoliStarGold,
                    lip = StarLip,
                    contentColor = BoliStarInk
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Overall Progress Indicator Bar
            KidsStage(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (usesTamilContent) {
                                "கேள்வி ${currentWordIndex + 1} / ${testWords.size}"
                            } else {
                                "Question ${currentWordIndex + 1} / ${testWords.size}"
                            },
                            fontFamily = KidsLatin,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = BoliPurple
                        )
                        Text(
                            text = if (usesTamilContent) {
                                "Level ${currentWord.difficultyLevel} (${currentWord.graphemeCount} Letter Word)"
                            } else {
                                "Level ${currentWord.difficultyLevel}"
                            },
                            fontFamily = KidsLatin,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = BoliPurpleDark
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    KidsProgressTrack(
                        progress = (currentWordIndex + 1).toFloat() / testWords.size.toFloat(),
                        fill = BoliPurple,
                        track = BoliChipIdle
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Test Activity Container (Scrollable)
            if (isTestComplete) {
                // Test Session Completion View
                KidsStage(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        KiliCheer(height = 110.dp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (usesTamilContent) "சோதனை நிறைவு பெற்றது!" else "Test complete!",
                            fontFamily = if (usesTamilContent) KidsTamil else KidsLatin,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = BoliPurpleDark,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        KidsDoneTick(size = 36.dp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            repeat(3) { KidsStarCoin(filled = it < finishStars) }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (usesTamilContent) {
                                "அனைத்து நிலைகளின் (Level 1-7+) ரேண்டம் வார்த்தைகளையும் வெற்றிகரமாகப் பயிற்சி செய்தீர்கள்! ஈட்டிய நட்ச்சத்திரங்கள்: $totalStars ⭐️"
                            } else {
                                "You practised all available levels. Stars earned: $totalStars ⭐️"
                            },
                            fontFamily = KidsLatin,
                            fontSize = 14.sp,
                            color = BoliTextSecondaryLight,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        KidsButton(
                            label = if (usesTamilContent) "புதிய ரேண்டம் சோதனை (New Random Test)" else "New Random Test",
                            onClick = { restartTestWithNewRandomWords() },
                            modifier = Modifier.fillMaxWidth(),
                            leading = {
                                Icon(Icons.Filled.Refresh, contentDescription = "Restart", tint = Color.White)
                            }
                        )
                    }
                }
            } else {
                // Active Question View: Both Speech and Meaning rendered simultaneously!
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Target Word Display Card
                    KidsStage(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (currentWord.illustration.isNotBlank()) {
                                WordIllustration(
                                    key = currentWord.illustration,
                                    modifier = Modifier.size(90.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = currentWord.wordTamil,
                                    fontFamily = KidsTamil,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BoliTextPrimaryLight
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                KidsIconButton(
                                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Listen to pronunciation",
                                    onClick = {
                                        audioEngine.speakText(currentWord.wordTamil)
                                    }
                                )
                            }

                            if (currentWord.transliteration.isNotBlank()) {
                                Text(
                                    text = "Transliteration: /${currentWord.transliteration}/",
                                    fontFamily = KidsLatin,
                                    fontSize = 14.sp,
                                    color = BoliPurple,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // 1. SPEECH TEST SECTION (Always visible)
                    KidsStage(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (usesTamilContent) "1. உச்சரிப்பு சோதனை (Speech Test)" else "1. Pronunciation",
                                    fontFamily = if (usesTamilContent) KidsTamil else KidsLatin,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (speechPassed) BoliSuccessInk else BoliTextPrimaryLight
                                )
                                if (speechPassed) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = "Passed",
                                        tint = BoliSuccessInk
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = if (usesTamilContent) {
                                    "மைக் அழுத்தி '${currentWord.wordTamil}' என்று பேசவும்:"
                                } else {
                                    "Tap the mic and say '${currentWord.wordTamil}':"
                                },
                                fontFamily = if (usesTamilContent) KidsTamil else KidsLatin,
                                fontSize = 14.sp,
                                color = BoliTextSecondaryLight
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            KiliHelperRow(helper = kili, onTap = { onKiliTap() })

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                KidsIconButton(
                                    icon = Icons.Filled.Mic,
                                    contentDescription = "Pronounce Word",
                                    onClick = {
                                        if (!hasMicPermission) {
                                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        } else {
                                            audioEngine.stop()
                                            speechState = SpeechState.Listening
                                            speechEngine?.startListening()
                                        }
                                    },
                                    container = if (speechState is SpeechState.Listening) BoliError
                                    else if (speechPassed) BoliSuccessInk
                                    else BoliPurple,
                                    lip = if (speechState is SpeechState.Listening) BoliDangerDark
                                    else if (speechPassed) SuccessInkLip
                                    else BoliPurpleLip,
                                    iconTint = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            val statusText = when (speechState) {
                                is SpeechState.Listening -> if (usesTamilContent) "கேட்கிறது... பேசவும்!" else "Listening..."
                                is SpeechState.Processing -> if (usesTamilContent) "சரிபார்க்கிறது..." else "Checking..."
                                is SpeechState.Recognized -> {
                                    val r = speechState as SpeechState.Recognized
                                    if (speechPassed) {
                                        if (usesTamilContent) "மிகச் சிறப்பு! (Recognized: ${r.topMatch})"
                                        else "Recognized: ${r.topMatch}"
                                    } else if (usesTamilContent) {
                                        "கேட்டது: ${r.topMatch}. மீண்டும் முயலவும்."
                                    } else {
                                        "Heard: ${r.topMatch}. Try again."
                                    }
                                }
                                is SpeechState.Error -> (speechState as SpeechState.Error).message
                                else -> if (usesTamilContent) {
                                    if (speechPassed) "உச்சரிப்பு ஏற்றுக்கொள்ளப்பட்டது!" else "மைக் அழுத்திப் பேசவும்"
                                } else {
                                    if (speechPassed) "Pronunciation accepted!" else "Tap the mic to speak"
                                }
                            }

                            Text(
                                text = statusText,
                                fontFamily = KidsLatin,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (speechPassed) BoliSuccessInk else BoliPurple,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (!speechPassed) {
                                Spacer(modifier = Modifier.height(8.dp))
                                KidsButton(
                                    label = learningLine(MenuLabel.SAID_IT),
                                    subtitle = stringResource(R.string.ui_said_it),
                                    onClick = {
                                        speechPassed = true
                                        usedSelfCheck = true
                                        totalStars += 1
                                        audioEngine.speakText(
                                            if (usesTamilContent) "சரியாக உச்சரித்ததாக ஏற்றுக்கொள்ளப்பட்டது!"
                                            else "Pronunciation accepted!"
                                        )
                                    },
                                    container = Color.White,
                                    lip = StageLip,
                                    contentColor = BoliPurple,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // 2. MEANING TEST SECTION (Always visible!)
                    KidsStage(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (usesTamilContent) "2. பொருள் அறிதல் (Meaning Test)" else "2. Word meaning",
                                    fontFamily = if (usesTamilContent) KidsTamil else KidsLatin,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (meaningPassed) BoliSuccessInk else BoliTextPrimaryLight
                                )
                                if (meaningPassed) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = "Passed",
                                        tint = BoliSuccessInk
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = if (usesTamilContent) {
                                    "'${currentWord.wordTamil}' என்பதன் சரியான பொருள் எது?"
                                } else {
                                    "Choose the meaning of '${currentWord.wordTamil}':"
                                },
                                fontFamily = if (usesTamilContent) KidsTamil else KidsLatin,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = BoliTextPrimaryLight
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        meaningChoices.forEach { option ->
                            val isSelected = (selectedMeaningChoice == option)
                            val isCorrect = (option.wordTamil == currentWord.wordTamil)
                            val state = when {
                                meaningPassed && isCorrect -> KidsAnswer.Correct
                                isSelected && !isCorrect -> KidsAnswer.Wrong
                                else -> KidsAnswer.Idle
                            }
                            val label = option.meaningTamil.ifBlank { option.meaningEnglish }
                            val subtext = if (option.meaningTamil.isNotBlank()) {
                                option.meaningEnglish.takeIf { it.isNotBlank() }
                            } else {
                                null
                            }
                            KidsChoiceTile(
                                label = label,
                                subtext = subtext,
                                state = state,
                                letterFace = false,
                                onClick = {
                                    if (!meaningPassed) {
                                        selectedMeaningChoice = option
                                        if (isCorrect) {
                                            if (!meaningPassed) {
                                                meaningPassed = true
                                                totalStars += 1
                                            }
                                            audioEngine.speakText(
                                                if (usesTamilContent) "சரியான பொருள்!" else "Correct!"
                                            )
                                        } else {
                                            audioEngine.speakText(
                                                if (usesTamilContent) "தவறு. மீண்டும் முயல்க." else "Try again."
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }

                    val canAdvance = speechPassed && meaningPassed
                    if (canAdvance) {
                        KidsButton(
                            label = if (usesTamilContent) {
                                if (currentWordIndex < testWords.lastIndex) "அடுத்த வார்த்தை (Next Word ➔)"
                                else "சோதனையை நிறைவு செய் (Finish Test)"
                            } else {
                                if (currentWordIndex < testWords.lastIndex) "Next Word ➔" else "Finish Test"
                            },
                            onClick = { advanceToNextWord() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
    }
}
