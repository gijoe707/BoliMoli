package com.openpaperlabs.bolimoli.feature.games

import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector
import com.openpaperlabs.bolimoli.ui.theme.KidsSecondaryButton
import com.openpaperlabs.bolimoli.ui.theme.KidsMenuCard
import com.openpaperlabs.bolimoli.core.premium.Premium
import com.openpaperlabs.bolimoli.feature.premium.PlusGate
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
import com.openpaperlabs.bolimoli.ui.theme.kidsSky

/** One game on the list. [id] is what is remembered while it is open. */
private class Game(
    val id: String,
    @StringRes val title: Int,
    @StringRes val section: Int,
    val content: @Composable () -> Unit
)

/** The party game anyone can play. */
private const val FREE_GAME = "act"

private fun icon(id: String): ImageVector = when (id) {
    VoiceGame.WAKE.name -> Icons.Rounded.Pets
    VoiceGame.HOLD.name -> Icons.Rounded.Timer
    VoiceGame.ECHO.name -> Icons.Rounded.RecordVoiceOver
    VoiceGame.JOIN.name -> Icons.Rounded.Extension
    "tricky" -> Icons.Rounded.Hearing
    "chain" -> Icons.Rounded.Link
    "act" -> Icons.Rounded.TheaterComedy
    "potato" -> Icons.Rounded.LocalFireDepartment
    "hunt" -> Icons.Rounded.Search
    "housie" -> Icons.Rounded.GridView
    "taboo" -> Icons.Rounded.Block
    else -> Icons.AutoMirrored.Rounded.MenuBook
}

/** Every game in one place. A game the language has no content for is not listed. */
@Composable
fun GamesScreen(content: LanguageContent, modifier: Modifier = Modifier) {
    val games = buildList {
        VoiceGame.entries.forEach { game ->
            add(Game(game.name, game.title(), R.string.ui_menu_voice) {
                VoiceGameView(game, content.curriculum, content.pack.speech)
            })
        }
        if (content.soundPairs.isNotEmpty()) {
            add(Game("tricky", R.string.ui_game_tricky, R.string.ui_games_listening) { TrickySoundsGame(content) })
        }
        fun party(id: String, @StringRes title: Int, play: @Composable () -> Unit) =
            add(Game(id, title, R.string.ui_games_party, play))
        if (content.categories.isNotEmpty()) {
            party("chain", R.string.ui_party_chain) { WordChainGame(content) }
            party("act", R.string.ui_party_act) { ActAndGuessGame(content) }
            party("potato", R.string.ui_party_potato) { HotPotatoGame(content) }
            party("hunt", R.string.ui_party_hunt) { TreasureHuntGame(content) }
        }
        party("housie", R.string.ui_party_housie) { LetterHousieGame(content) }
        if (content.categories.any { it.items.size >= 3 }) {
            party("taboo", R.string.ui_party_taboo) { DontSayItGame(content) }
        }
        if (content.stories.isNotEmpty()) party("relay", R.string.ui_party_relay) { ReadingRelayGame(content) }
    }
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    var selling by rememberSaveable { mutableStateOf(false) }
    fun locked(id: String) = !Premium.isPlus && id != FREE_GAME
    val game = games.firstOrNull { it.id == open && !locked(it.id) }
    Column(
        modifier = modifier.fillMaxSize().kidsSky().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (game == null) {
            games.groupBy { it.section }.forEach { (section, entries) ->
                Text(stringResource(section), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight)
                entries.forEach { entry ->
                    KidsMenuCard(
                        icon = icon(entry.id),
                        title = stringResource(entry.title),
                        locked = locked(entry.id),
                        onClick = { if (locked(entry.id)) selling = true else open = entry.id },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            BackHandler { open = null }
            game.content()
            KidsSecondaryButton(label = stringResource(R.string.ui_game_other), onClick = { open = null })
        }
    }
    if (selling) PlusGate { selling = false }
}
