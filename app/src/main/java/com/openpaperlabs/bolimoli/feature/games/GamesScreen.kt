package com.openpaperlabs.bolimoli.feature.games

import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.speech.VoiceGame
import com.openpaperlabs.bolimoli.feature.curriculum.LanguageContent
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.kidsSky

/** One game on the list. [id] is what is remembered while it is open. */
private class Game(
    val id: String,
    @StringRes val title: Int,
    @StringRes val section: Int,
    val content: @Composable () -> Unit
)

/** Every game in one place. A game the language has no content for is not listed. */
@Composable
fun GamesScreen(content: LanguageContent, modifier: Modifier = Modifier) {
    val games = buildList {
        VoiceGame.entries.forEach { game ->
            add(Game(game.name, game.title(), R.string.ui_menu_voice) {
                VoiceGameView(game, content.curriculum, content.pack.speech)
            })
        }
        if (content.loaded.soundPairs.isNotEmpty()) {
            add(Game("tricky", R.string.ui_game_tricky, R.string.ui_games_listening) { TrickySoundsGame(content) })
        }
    }
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    val game = games.firstOrNull { it.id == open }
    Column(
        modifier = modifier.fillMaxSize().kidsSky().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (game == null) {
            games.groupBy { it.section }.forEach { (section, entries) ->
                Text(stringResource(section), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight)
                entries.forEach { entry ->
                    KidsButton(
                        label = stringResource(entry.title),
                        onClick = { open = entry.id },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            BackHandler { open = null }
            game.content()
            KidsButton(label = stringResource(R.string.ui_game_other), onClick = { open = null })
        }
    }
}
