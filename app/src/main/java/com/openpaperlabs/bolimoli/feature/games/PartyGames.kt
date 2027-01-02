package com.openpaperlabs.bolimoli.feature.games

import com.openpaperlabs.bolimoli.ui.theme.KidsSecondaryButton
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.audio.BoliSoundFx
import com.openpaperlabs.bolimoli.core.games.PartyRules
import com.openpaperlabs.bolimoli.core.games.Tilt
import com.openpaperlabs.bolimoli.core.games.TiltReader
import com.openpaperlabs.bolimoli.core.print.WorksheetPlan
import com.openpaperlabs.bolimoli.feature.curriculum.LanguageContent
import com.openpaperlabs.bolimoli.feature.curriculum.VocabularyItem
import com.openpaperlabs.bolimoli.feature.curriculum.WordIllustration
import com.openpaperlabs.bolimoli.feature.parent.PrintablePdf
import com.openpaperlabs.bolimoli.ui.nav.LocalMeanings
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Every word of the vocabulary that is one word, which is what the games are played with. */
private fun LanguageContent.gameWords(): List<VocabularyItem> =
    categories.flatMap { it.items }.filter { ' ' !in it.text }.distinctBy { it.text }

private fun LanguageContent.gameLetters(): List<String> =
    curriculum.units.filter { it.kind.name == "VOWEL" || it.kind.name == "CONSONANT" }.map { it.text }

/** Say a word that starts where the last one ended. */
@Composable
internal fun WordChainGame(content: LanguageContent) {
    val audio = rememberGameVoice(content.pack.speech)
    val words = remember(content) { content.gameWords().map { it.text } }
    var game by remember { mutableIntStateOf(0) }
    var used by remember(game) { mutableStateOf(emptySet<String>()) }
    var letter by remember(game) {
        mutableStateOf(PartyRules.chainLetter(words.random(), words) ?: PartyRules.startLetter(words.first()))
    }
    var hint by remember(game) { mutableStateOf<String?>(null) }
    var scores by remember(game) { mutableStateOf(listOf(0, 0)) }
    var turn by remember(game) { mutableIntStateOf(0) }
    var round by remember(game) { mutableIntStateOf(0) }
    val left = rememberCountdown(round, CHAIN_SECONDS, running = true) { turn = 1 - turn; round++ }

    GameCard(stringResource(R.string.ui_party_chain), stringResource(R.string.ui_party_chain_hint)) {
        TeamScores(scores, turn)
        GameWord(letter, 72)
        Text(stringResource(R.string.ui_party_seconds, left), fontSize = 20.sp, color = BoliTextSecondaryLight)
        hint?.let { GameWord(it, 32) }
    }
    KidsButton(label = stringResource(R.string.ui_said_it), onClick = {
        // The word said is not known, so the chain goes on from a word that could have been it
        val said = hint ?: PartyRules.chainHints(letter, words, used).randomOrNull()
        if (said != null) {
            used = used + said
            letter = PartyRules.chainLetter(said, words) ?: letter
        }
        hint = null
        scores = scores.mapIndexed { team, score -> if (team == turn) score + 1 else score }
        turn = 1 - turn
        round++
        BoliSoundFx.play(BoliSoundFx.Sound.CORRECT)
    })
    KidsSecondaryButton(label = stringResource(R.string.ui_party_hint), onClick = {
        hint = PartyRules.chainHints(letter, words, used).randomOrNull()
        hint?.let(audio::speakText)
    })
    KidsSecondaryButton(label = stringResource(R.string.ui_again), onClick = { game++ })
}

/** The phone on the forehead: the others act the word, and a tip of the phone takes the next. */
@Composable
internal fun ActAndGuessGame(content: LanguageContent) {
    val context = LocalContext.current
    val meanings = LocalMeanings.current
    val words = remember(content) {
        val acted = setOf("animals", "actions", "food", "fruits_vegetables", "vehicles")
        val chosen = content.categories.filter { it.id in acted }.flatMap { it.items }
        chosen.ifEmpty { content.gameWords() }
    }
    var round by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var deck by remember { mutableStateOf(words.shuffled()) }
    var at by remember { mutableIntStateOf(0) }
    var guessed by remember { mutableStateOf(emptyList<String>()) }
    val left = rememberCountdown(round, ACT_SECONDS, running) {
        running = false
        BoliSoundFx.play(BoliSoundFx.Sound.FINISHED)
    }

    fun answer(tilt: Tilt) {
        if (!running) return
        if (tilt == Tilt.GUESSED) {
            guessed = guessed + deck[at % deck.size].text
            BoliSoundFx.play(BoliSoundFx.Sound.CORRECT)
        } else {
            BoliSoundFx.play(BoliSoundFx.Sound.TRY_AGAIN)
        }
        at++
    }
    val tilted by rememberUpdatedState(::answer)
    DisposableEffect(running) {
        val sensors = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val reader = TiltReader()
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val tilt = reader.read(event.values[2])
                if (tilt != Tilt.NONE) tilted(tilt)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (running) {
            sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
                sensors.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
            }
        }
        onDispose { sensors.unregisterListener(listener) }
    }

    GameCard(stringResource(R.string.ui_party_act), stringResource(R.string.ui_party_act_hint)) {
        if (running) {
            val word = deck[at % deck.size]
            GameWord(word.text, 64)
            Text(meanings.of(word.concept, word.english), fontSize = 20.sp, color = BoliTextSecondaryLight)
            Text(stringResource(R.string.ui_party_seconds, left), fontSize = 20.sp, color = BoliTextSecondaryLight)
        } else if (round > 0) {
            Text(stringResource(R.string.ui_party_time_up), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            GameWord("${guessed.size}", 72)
            guessed.forEach { GameWord(it, 24) }
        }
    }
    if (running) {
        KidsButton(label = stringResource(R.string.ui_party_got), onClick = { answer(Tilt.GUESSED) })
        KidsSecondaryButton(label = stringResource(R.string.ui_party_pass), onClick = { answer(Tilt.PASS) })
    } else {
        KidsButton(label = stringResource(R.string.ui_game_start), onClick = {
            deck = words.shuffled()
            at = 0
            guessed = emptyList()
            round++
            running = true
        })
    }
}

/** Kili calls letters; the players mark them on a paper ticket. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LetterHousieGame(content: LanguageContent) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val audio = rememberGameVoice(content.pack.speech)
    val letters = remember(content) { content.gameLetters() }
    var game by remember { mutableIntStateOf(0) }
    val order = remember(game, letters) { letters.shuffled() }
    var called by remember(game) { mutableIntStateOf(0) }
    val title = stringResource(R.string.ui_party_housie)

    GameCard(title, stringResource(R.string.ui_party_housie_hint)) {
        if (called > 0) GameWord(order[called - 1], 96)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)) {
            order.take(called).forEach { GameWord(it, 20) }
        }
    }
    KidsButton(
        label = stringResource(R.string.ui_party_call),
        enabled = called < order.size,
        onClick = {
            called++
            audio.speakText(order[called - 1])
        }
    )
    if (called > 0) KidsSecondaryButton(label = stringResource(R.string.ui_tap_to_hear), onClick = { audio.speakText(order[called - 1]) })
    KidsSecondaryButton(label = stringResource(R.string.ui_party_tickets), onClick = {
        scope.launch {
            runCatching {
                val file = withContext(Dispatchers.IO) {
                    PrintablePdf.tickets(context, title, PartyRules.tickets(letters, 8, 9, letters.hashCode()))
                }
                PrintablePdf.print(context, file)
            }.onFailure { Toast.makeText(context, R.string.ui_print_failed, Toast.LENGTH_LONG).show() }
        }
    })
    KidsSecondaryButton(label = stringResource(R.string.ui_again), onClick = { game++ })
}

/** Pass the phone, saying a word, before the beat stops. Nobody is put out. */
@Composable
internal fun HotPotatoGame(content: LanguageContent) {
    // "Say a word of this kind" makes no sense for opposites
    val kinds = remember(content) { content.categories.filter { it.id != "opposites" } }
    var category by remember { mutableStateOf(kinds.random()) }
    var round by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var beat by remember { mutableIntStateOf(0) }
    val length = remember(round) { (12..30).random() }
    rememberCountdown(round, length, running) {
        running = false
        BoliSoundFx.play(BoliSoundFx.Sound.FINISHED)
    }
    // The beat quickens until the music stops
    LaunchedEffect(running, round) {
        var gap = 900L
        while (running) {
            delay(gap)
            beat++
            BoliSoundFx.play(BoliSoundFx.Sound.TRY_AGAIN)
            gap = (gap - 30).coerceAtLeast(350)
        }
    }

    GameCard(stringResource(R.string.ui_party_potato), stringResource(R.string.ui_party_potato_hint)) {
        GameWord(category.title, 32)
        if (running) {
            GameWord(if (beat % 2 == 0) "●" else "○", 64)
        } else if (round > 0) {
            Text(stringResource(R.string.ui_party_time_up), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
    }
    if (!running) {
        KidsButton(label = stringResource(R.string.ui_game_start), onClick = {
            if (round > 0) category = kinds.random()
            round++
            running = true
        })
    }
}

/** Find something in the house that starts with the letter. */
@Composable
internal fun TreasureHuntGame(content: LanguageContent) {
    val audio = rememberGameVoice(content.pack.speech)
    // Only letters that some word starts with, so there is something to find
    val letters = remember(content) {
        val starts = content.gameWords().map { PartyRules.startLetter(it.text) }.toSet()
        content.gameLetters().filter { it in starts }.ifEmpty { content.gameLetters() }
    }
    var round by remember { mutableIntStateOf(0) }
    val letter = remember(round) { letters.random() }
    var scores by remember { mutableStateOf(listOf(0, 0)) }

    GameCard(stringResource(R.string.ui_party_hunt), stringResource(R.string.ui_party_hunt_hint)) {
        TeamScores(scores, turn = -1)
        GameWord(letter, 96)
    }
    KidsSecondaryButton(label = stringResource(R.string.ui_tap_to_hear), onClick = { audio.speakText(letter) })
    // Whichever team found it first takes the star
    repeat(2) { team ->
        KidsButton(label = stringResource(R.string.ui_party_found, team + 1), onClick = {
            scores = scores.mapIndexed { n, score -> if (n == team) score + 1 else score }
            BoliSoundFx.play(BoliSoundFx.Sound.CORRECT)
            round++
        })
    }
    KidsSecondaryButton(label = stringResource(R.string.ui_party_pass), onClick = { round++ })
}

/** Describe the word without saying it, or the two others of its kind. */
@Composable
internal fun DontSayItGame(content: LanguageContent) {
    val meanings = LocalMeanings.current
    val categories = remember(content) { content.categories.filter { it.items.size >= 3 } }
    var game by remember { mutableIntStateOf(0) }
    val cards = remember(game, categories) { categories.random().items.shuffled().take(3) }
    var scores by remember { mutableStateOf(listOf(0, 0)) }
    var turn by remember { mutableIntStateOf(0) }

    GameCard(stringResource(R.string.ui_party_taboo), stringResource(R.string.ui_party_taboo_hint)) {
        TeamScores(scores, turn)
        cards.first().let { card ->
            GameWord(card.text, 48)
            Text(meanings.of(card.concept, card.english), fontSize = 18.sp, color = BoliTextSecondaryLight)
        }
        Text(stringResource(R.string.ui_party_taboo_not), fontSize = 16.sp, color = BoliTextSecondaryLight)
        cards.drop(1).forEach { GameWord(it.text, 24) }
    }
    KidsButton(label = stringResource(R.string.ui_party_got), onClick = {
        scores = scores.mapIndexed { team, score -> if (team == turn) score + 1 else score }
        BoliSoundFx.play(BoliSoundFx.Sound.CORRECT)
        turn = 1 - turn
        game++
    })
    KidsSecondaryButton(label = stringResource(R.string.ui_party_pass), onClick = { turn = 1 - turn; game++ })
}

/** Two teams read a story a line each; the quicker reader is a matter of honour, not of score. */
@Composable
internal fun ReadingRelayGame(content: LanguageContent) {
    val audio = rememberGameVoice(content.pack.speech)
    var game by remember { mutableIntStateOf(0) }
    val story = remember(game, content) { content.stories.random() }
    var line by remember(game) { mutableIntStateOf(0) }
    var started by remember(game) { mutableStateOf(0L) }
    var seconds by remember(game) { mutableStateOf(listOf(0L, 0L)) }
    val turn = line % 2

    GameCard(stringResource(R.string.ui_party_relay), stringResource(R.string.ui_party_relay_hint)) {
        GameWord(story.title, 24)
        val sentence = story.sentences.getOrNull(line)
        if (sentence != null) {
            if (started > 0) {
                Text(stringResource(R.string.ui_party_team, turn + 1), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                GameWord(sentence.text, 28)
            }
        } else {
            seconds.forEachIndexed { team, spent ->
                Text(
                    stringResource(R.string.ui_party_team, team + 1) + ": " +
                        stringResource(R.string.ui_party_seconds, (spent / 1000).toInt()),
                    fontSize = 20.sp
                )
            }
        }
    }
    val sentence = story.sentences.getOrNull(line)
    if (sentence == null) {
        KidsButton(label = stringResource(R.string.ui_again), onClick = { game++ })
    } else if (started == 0L) {
        KidsButton(label = stringResource(R.string.ui_game_start), onClick = { started = System.currentTimeMillis() })
    } else {
        KidsButton(label = stringResource(R.string.ui_said_it), onClick = {
            val now = System.currentTimeMillis()
            seconds = seconds.mapIndexed { team, spent -> if (team == turn) spent + (now - started) else spent }
            started = now
            line++
            BoliSoundFx.play(BoliSoundFx.Sound.CORRECT)
        })
        KidsSecondaryButton(label = stringResource(R.string.ui_tap_to_hear), onClick = { audio.speakText(sentence.text) })
    }
}

private const val CHAIN_SECONDS = 30
private const val ACT_SECONDS = 60
