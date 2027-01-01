package com.openpaperlabs.bolimoli.feature.games

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.audio.AppAudioEngine
import com.openpaperlabs.bolimoli.core.audio.BoliSoundFx
import com.openpaperlabs.bolimoli.core.curriculum.Curriculum
import com.openpaperlabs.bolimoli.core.curriculum.LessonBuilder
import com.openpaperlabs.bolimoli.core.curriculum.UnitKind
import com.openpaperlabs.bolimoli.core.language.SpeechMetadata
import com.openpaperlabs.bolimoli.core.profile.ProfileLogic
import com.openpaperlabs.bolimoli.core.speech.VoiceGame
import com.openpaperlabs.bolimoli.core.speech.VoiceGameProgress
import com.openpaperlabs.bolimoli.core.speech.VoiceLevelListener
import com.openpaperlabs.bolimoli.core.speech.VoiceMeter
import com.openpaperlabs.bolimoli.feature.mascot.KiliCheer
import com.openpaperlabs.bolimoli.ui.nav.LearningDirection
import com.openpaperlabs.bolimoli.ui.theme.AvatarBadge
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.KidsCard
import com.openpaperlabs.bolimoli.ui.theme.KidsProgressTrack
import com.openpaperlabs.bolimoli.ui.theme.kidsSky

@StringRes
private fun VoiceGame.title(): Int = when (this) {
    VoiceGame.WAKE -> R.string.ui_game_wake
    VoiceGame.HOLD -> R.string.ui_game_hold
    VoiceGame.ECHO -> R.string.ui_game_echo
    VoiceGame.JOIN -> R.string.ui_game_join
}

@StringRes
private fun VoiceGame.hint(): Int = when (this) {
    VoiceGame.WAKE -> R.string.ui_game_wake_hint
    VoiceGame.HOLD -> R.string.ui_game_hold_hint
    VoiceGame.ECHO -> R.string.ui_game_echo_hint
    VoiceGame.JOIN -> R.string.ui_game_join_hint
}

/** Games played with the voice. They only listen for sound, so nothing a child says is ever marked wrong. */
@Composable
fun VoiceGamesScreen(curriculum: Curriculum, speech: SpeechMetadata, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val audioEngine = remember(speech) { AppAudioEngine(context, speech) }
    DisposableEffect(audioEngine) { onDispose { audioEngine.release() } }
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    val game = VoiceGame.entries.firstOrNull { it.name == open }
    Column(
        modifier = modifier.fillMaxSize().kidsSky().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (game == null) {
            VoiceGame.entries.forEach { entry ->
                KidsButton(
                    label = stringResource(entry.title()),
                    onClick = { open = entry.name },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            BackHandler { open = null }
            GameView(game, curriculum, audioEngine)
            KidsButton(label = stringResource(R.string.ui_game_other), onClick = { open = null })
        }
    }
}

@Composable
private fun GameView(game: VoiceGame, curriculum: Curriculum, audioEngine: AppAudioEngine) {
    val context = LocalContext.current
    var round by rememberSaveable(game.name) { mutableIntStateOf((0..999).random()) }
    var progress by remember(game, round) { mutableFloatStateOf(0f) }
    var done by remember(game, round) { mutableStateOf(false) }
    var listening by remember(game, round) { mutableStateOf(false) }
    var noMic by remember { mutableStateOf(false) }
    val listener = remember { VoiceLevelListener() }

    // What is asked for in this round
    val letter = remember(curriculum, round) {
        val vowels = curriculum.units.filter { it.kind == UnitKind.VOWEL }.ifEmpty { curriculum.units }
        vowels[round % vowels.size]
    }
    val word = remember(curriculum, round) {
        val words = curriculum.units.flatMap { it.startingWords }
            .filter { ' ' !in it.text && LessonBuilder.graphemes(it.text).size in 2..4 }
        words.getOrNull(round % words.size.coerceAtLeast(1))
    }
    val target = when (game) {
        VoiceGame.WAKE -> ""
        VoiceGame.HOLD -> letter.text
        VoiceGame.ECHO -> word?.text ?: letter.text
        VoiceGame.JOIN -> word?.text ?: letter.text
    }

    fun stop() {
        listener.stop()
        listening = false
    }

    fun finish() {
        stop()
        progress = 1f
        done = true
        BoliSoundFx.play(BoliSoundFx.Sound.CORRECT)
        if (game == VoiceGame.JOIN) audioEngine.speakText(target)
    }

    fun listen() {
        val meter = VoiceMeter()
        val state = VoiceGameProgress(game)
        listening = true
        noMic = false
        listener.start(
            onLevel = { level ->
                state.frame(meter.isVoice(level))
                progress = state.progress
                if (state.done) finish()
            },
            onFailed = {
                stop()
                noMic = true
            }
        )
    }

    // Kili speaks first where there is something to copy, so the microphone does not hear her
    fun begin() {
        if (game == VoiceGame.ECHO) audioEngine.speakTextThen(target) { listen() } else listen()
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) begin() else noMic = true
    }

    DisposableEffect(game, round) { onDispose { listener.stop() } }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { stop() }

    KidsCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                stringResource(game.title()),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = BoliTextPrimaryLight,
                textAlign = TextAlign.Center
            )
            Text(
                stringResource(game.hint()),
                fontSize = 16.sp,
                color = BoliTextSecondaryLight,
                textAlign = TextAlign.Center
            )
            when (game) {
                VoiceGame.WAKE -> {
                    val animal = ProfileLogic.AVATARS[round % ProfileLogic.AVATARS.size]
                    AvatarBadge(animal, 140.dp)
                    Text(
                        stringResource(if (done) R.string.ui_game_awake else R.string.ui_game_asleep),
                        fontSize = 18.sp,
                        color = BoliTextSecondaryLight
                    )
                }
                else -> LearningDirection {
                    val shown = if (game == VoiceGame.JOIN && !done) {
                        LessonBuilder.graphemes(target).joinToString(" + ")
                    } else {
                        target
                    }
                    Text(shown, fontSize = 48.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight)
                }
            }
            KidsProgressTrack(progress = progress, modifier = Modifier.fillMaxWidth())
            if (noMic) {
                Text(
                    stringResource(R.string.ui_game_no_mic),
                    fontSize = 14.sp,
                    color = BoliTextSecondaryLight,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (done) {
        KiliCheer()
        KidsButton(label = stringResource(R.string.ui_again), onClick = { round++ })
    } else {
        KidsButton(
            label = stringResource(if (listening) R.string.ui_game_listening else R.string.ui_game_start),
            enabled = !listening,
            onClick = {
                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED
                if (granted) begin() else permission.launch(Manifest.permission.RECORD_AUDIO)
            }
        )
        // A child is never stuck, with or without a microphone
        KidsButton(label = stringResource(R.string.ui_i_did_it), onClick = { finish() })
    }
}
