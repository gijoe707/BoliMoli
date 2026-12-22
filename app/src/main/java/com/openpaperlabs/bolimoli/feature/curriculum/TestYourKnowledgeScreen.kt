package com.openpaperlabs.bolimoli.feature.curriculum

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.material3.Surface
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

/**
 * Single Activity / Screen for testing word knowledge in ONE continuous test session.
 * Dynamically picks a few random words from each difficulty level (Level 1..7+).
 * Speech Pronunciation and Meaning Comprehension are shown SIMULTANEOUSLY on the card.
 */
@Composable
fun TestYourKnowledgeScreen(
    onBack: () -> Unit,
    onActivityCompleted: (Int) -> Unit = {},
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
        Surface(modifier = modifier.fillMaxSize(), color = Color(0xFFF7F5FA)) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Test content is not available in this language pack yet.")
                OutlinedButton(onClick = onBack, modifier = Modifier.padding(top = 16.dp)) {
                    Text("Back")
                }
            }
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

        onActivityCompleted(totalStars)

        if (currentWordIndex < testWords.lastIndex) {
            currentWordIndex++
        } else {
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
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = Color(0xFFF7F5FA)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header: Back Button, Title & Stars Counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF1D1B20)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = if (usesTamilContent) "அறிவு சோதனை" else "Test Your Knowledge",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6750A4)
                        )
                        Text(
                            text = "Continuous Random Word Challenge",
                            fontSize = 12.sp,
                            color = Color(0xFF79747E)
                        )
                    }
                }

                // Star Counter
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFFFF8E1),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = "Stars",
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$totalStars Stars",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Overall Progress Indicator Bar
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (usesTamilContent) {
                                "கேள்வி ${currentWordIndex + 1} / ${testWords.size}"
                            } else {
                                "Question ${currentWordIndex + 1} / ${testWords.size}"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF6750A4)
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFEADDFF)
                        ) {
                            Text(
                                text = if (usesTamilContent) {
                                    "Level ${currentWord.difficultyLevel} (${currentWord.graphemeCount} Letter Word)"
                                } else {
                                    "Level ${currentWord.difficultyLevel}"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF21005D),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (currentWordIndex + 1).toFloat() / testWords.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = Color(0xFF6750A4),
                        trackColor = Color(0xFFE7E0EC)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Test Activity Container (Scrollable)
            if (isTestComplete) {
                // Test Session Completion View
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEADDFF)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        KiliCheer(height = 110.dp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (usesTamilContent) "சோதனை நிறைவு பெற்றது!" else "Test complete!",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (usesTamilContent) {
                                "அனைத்து நிலைகளின் (Level 1-7+) ரேண்டம் வார்த்தைகளையும் வெற்றிகரமாகப் பயிற்சி செய்தீர்கள்! ஈட்டிய நட்ச்சத்திரங்கள்: $totalStars ⭐️"
                            } else {
                                "You practised all available levels. Stars earned: $totalStars ⭐️"
                            },
                            fontSize = 14.sp,
                            color = Color(0xFF49454F),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { restartTestWithNewRandomWords() },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Restart")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (usesTamilContent) "புதிய ரேண்டம் சோதனை (New Random Test)" else "New Random Test",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            } else {
                // Active Question View: Both Speech and Meaning rendered simultaneously!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Target Word Display Card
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
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1D1B20)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                IconButton(
                                    onClick = {
                                        audioEngine.speakText(currentWord.wordTamil)
                                    },
                                    modifier = Modifier
                                        .background(BoliPurpleContainer, CircleShape)
                                        .size(40.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Listen to pronunciation",
                                        tint = BoliPurple
                                    )
                                }
                            }

                            if (currentWord.transliteration.isNotBlank()) {
                                Text(
                                    text = "Transliteration: /${currentWord.transliteration}/",
                                    fontSize = 14.sp,
                                    color = BoliPurple,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // 1. SPEECH TEST SECTION (Always visible)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (speechPassed) Color(0xFFE8F5E9) else Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (usesTamilContent) "1. உச்சரிப்பு சோதனை (Speech Test)" else "1. Pronunciation",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (speechPassed) Color(0xFF2E7D32) else Color(0xFF1D1B20)
                                )
                                if (speechPassed) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = "Passed",
                                        tint = Color(0xFF2E7D32)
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
                                fontSize = 14.sp,
                                color = Color(0xFF49454F)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            KiliHelperRow(helper = kili, onTap = { onKiliTap() })

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        if (!hasMicPermission) {
                                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        } else {
                                            audioEngine.stop()
                                            speechState = SpeechState.Listening
                                            speechEngine?.startListening()
                                        }
                                    },
                                    modifier = Modifier
                                        .size(60.dp)
                                        .background(
                                            if (speechState is SpeechState.Listening) Color(0xFFE53935)
                                            else if (speechPassed) Color(0xFF2E7D32)
                                            else Color(0xFF6750A4),
                                            CircleShape
                                        )
                                ) {
                                    Icon(
                                        Icons.Filled.Mic,
                                        contentDescription = "Pronounce Word",
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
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
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (speechPassed) Color(0xFF2E7D32) else Color(0xFF6750A4),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (!speechPassed) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        speechPassed = true
                                        totalStars += 1
                                        audioEngine.speakText(
                                            if (usesTamilContent) "சரியாக உச்சரித்ததாக ஏற்றுக்கொள்ளப்பட்டது!"
                                            else "Pronunciation accepted!"
                                        )
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(
                                        if (usesTamilContent) "சரியாகப் பேசினேன் (Self Check)" else "I said it (Self Check)",
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    // 2. MEANING TEST SECTION (Always visible!)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (meaningPassed) Color(0xFFE8F5E9) else Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (usesTamilContent) "2. பொருள் அறிதல் (Meaning Test)" else "2. Word meaning",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (meaningPassed) Color(0xFF2E7D32) else Color(0xFF1D1B20)
                                )
                                if (meaningPassed) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = "Passed",
                                        tint = Color(0xFF2E7D32)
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
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1D1B20)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Multiple Choice Options
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                meaningChoices.forEach { option ->
                                    val isSelected = (selectedMeaningChoice == option)
                                    val isCorrect = (option.wordTamil == currentWord.wordTamil)

                                    val containerBg = when {
                                        meaningPassed && isCorrect -> Color(0xFFC8E6C9)
                                        isSelected && !isCorrect -> Color(0xFFFFCDD2)
                                        isSelected -> Color(0xFFEADDFF)
                                        else -> Color(0xFFF5F5F5)
                                    }

                                    val borderStroke = when {
                                        meaningPassed && isCorrect -> Color(0xFF2E7D32)
                                        isSelected && !isCorrect -> Color(0xFFD32F2F)
                                        else -> Color.Transparent
                                    }

                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = !meaningPassed) {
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
                                            .border(2.dp, borderStroke, RoundedCornerShape(16.dp)),
                                        shape = RoundedCornerShape(16.dp),
                                        color = containerBg
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                if (option.meaningTamil.isNotBlank()) {
                                                    Text(
                                                        text = option.meaningTamil,
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF1D1B20)
                                                    )
                                                }
                                                Text(
                                                    text = option.meaningEnglish,
                                                    fontSize = 13.sp,
                                                    color = Color(0xFF49454F)
                                                )
                                            }
                                            if (meaningPassed && isCorrect) {
                                                Icon(
                                                    Icons.Filled.CheckCircle,
                                                    contentDescription = "Correct",
                                                    tint = Color(0xFF2E7D32)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // NEXT WORD BUTTON (Enabled when speech & meaning are both completed)
                    val canAdvance = speechPassed && meaningPassed
                    if (canAdvance) {
                        Button(
                            onClick = { advanceToNextWord() },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                        ) {
                            Text(
                                text = if (usesTamilContent) {
                                    if (currentWordIndex < testWords.lastIndex) "அடுத்த வார்த்தை (Next Word ➔)"
                                    else "சோதனையை நிறைவு செய் (Finish Test)"
                                } else {
                                    if (currentWordIndex < testWords.lastIndex) "Next Word ➔" else "Finish Test"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
