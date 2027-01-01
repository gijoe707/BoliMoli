package com.openpaperlabs.bolimoli.feature.readaloud

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import com.openpaperlabs.bolimoli.core.language.PackWord
import com.openpaperlabs.bolimoli.core.settings.AppSettings
import com.openpaperlabs.bolimoli.feature.games.rememberGameVoice
import com.openpaperlabs.bolimoli.ui.nav.LocalLearningLanguageId
import com.openpaperlabs.bolimoli.ui.nav.languageName
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The same everyday word as another language writes and says it, matched by the packs' shared concept. */
@Composable
internal fun LanguageBridge(concept: String) {
    val learning = LocalLearningLanguageId.current
    val others = remember(learning) { LanguageRegistry.installed.keys.filter { it != learning } }
    val chosen = AppSettings.bridgeLanguage.takeIf { it in others }
    var choosing by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box {
            TextButton(onClick = { choosing = true }) {
                Text(
                    if (chosen == null) stringResource(R.string.ui_bridge)
                    else stringResource(R.string.ui_bridge_in, languageName(chosen))
                )
            }
            DropdownMenu(expanded = choosing, onDismissRequest = { choosing = false }) {
                others.forEach { id ->
                    DropdownMenuItem(
                        text = { Text("${LanguageRegistry.get(id).nativeName}  ·  ${languageName(id)}") },
                        onClick = {
                            AppSettings.chooseBridgeLanguage(id)
                            choosing = false
                        }
                    )
                }
            }
        }
        if (chosen != null) BridgeWord(chosen, concept)
    }
}

@Composable
private fun BridgeWord(languageId: String, concept: String) {
    // Reading a word list off the main thread; the pair says which request the answer is for
    val found by produceState<Pair<String, PackWord?>?>(null, languageId, concept) {
        value = null
        value = "$languageId/$concept" to withContext(Dispatchers.IO) {
            LanguageRegistry.loadWords(languageId).sortedBy { it.grade }.firstOrNull { it.concept == concept }
        }
    }
    val answer = found?.takeIf { it.first == "$languageId/$concept" } ?: return
    val word = answer.second
    if (word == null) {
        Text(stringResource(R.string.ui_bridge_none), fontSize = 14.sp, color = BoliTextSecondaryLight)
        return
    }
    val audio = rememberGameVoice(LanguageRegistry.get(languageId).speech)
    Text(word.text, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight)
    Text(word.transliteration, fontSize = 14.sp, color = BoliTextSecondaryLight)
    TextButton(onClick = { audio.speakText(word.text) }) { Text(stringResource(R.string.ui_tap_to_hear)) }
}
