package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.core.audio.rememberGuideVoice
import com.openpaperlabs.bolimoli.ui.nav.LocalCurriculum
import com.openpaperlabs.bolimoli.ui.nav.LocalHasVoice
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.nav.MenuLabel
import com.openpaperlabs.bolimoli.ui.nav.learningLine
import com.openpaperlabs.bolimoli.ui.theme.BoliError
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleDark
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessInk
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import android.Manifest
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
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
import com.openpaperlabs.bolimoli.core.curriculum.LessonExercise
import com.openpaperlabs.bolimoli.core.curriculum.UnitKind
import com.openpaperlabs.bolimoli.core.speech.SpeechRecognizerEngine
import com.openpaperlabs.bolimoli.core.speech.AcousticSoundMatcher
import com.openpaperlabs.bolimoli.core.speech.IsolatedSoundRecorder
import com.openpaperlabs.bolimoli.core.speech.ReferenceSoundBank
import com.openpaperlabs.bolimoli.core.speech.SoundMatch
import com.openpaperlabs.bolimoli.core.speech.SoundSiblings
import com.openpaperlabs.bolimoli.core.speech.SpeechState
import com.openpaperlabs.bolimoli.core.mascot.KiliCoach
import com.openpaperlabs.bolimoli.core.speech.speechLog
import com.openpaperlabs.bolimoli.feature.mascot.KiliHelperRow
import com.openpaperlabs.bolimoli.feature.mascot.KiliHelperState

@Composable
fun SayLetterView(
    exercise: LessonExercise,
    audioEngine: AppAudioEngine,
    speechLocale: String,
    onSpeechPass: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val cheer = stringResource(R.string.ui_guide_praise)
    val guide = rememberGuideVoice(audioEngine)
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
                        guide.say(R.string.ui_guide_said_right)
                        onSpeechPass(false)
                    } else {
                        // Show top 3 candidates so we can diagnose what ASR returned
                        val topCandidates = speechState.candidates.take(3).joinToString(", ") { "'$it'" }
                        speechStatusText = context.getString(R.string.ui_heard_speak, topCandidates, exercise.targetUnit.soundLabel)
                    }
                }
                is SpeechState.Error -> {
                    isListening = false
                    // After a sound that did not match, a recognizer that cannot run (no internet) is not the news
                    speechStatusText = wordFallbackNote ?: speechState.message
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
        wordFallbackNote = reason
        speechEngine.startListening()
    }

    fun onAcousticResult(result: AcousticSoundMatcher.Result) {
        when (result.verdict) {
            AcousticSoundMatcher.Verdict.MATCH -> {
                isPassed = true
                speechStatusText = context.getString(R.string.ui_sound_matches, unit.soundLabel)
                guide.say(R.string.ui_guide_said_right)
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
