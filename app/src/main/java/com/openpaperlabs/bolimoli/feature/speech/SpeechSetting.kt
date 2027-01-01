package com.openpaperlabs.bolimoli.feature.speech

import com.openpaperlabs.bolimoli.ui.theme.BoliDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.height
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.speech.OnDeviceSpeech
import com.openpaperlabs.bolimoli.core.speech.PackButton
import com.openpaperlabs.bolimoli.core.speech.PackState
import com.openpaperlabs.bolimoli.core.speech.SpeechModel
import com.openpaperlabs.bolimoli.core.speech.SpeechPacks
import com.openpaperlabs.bolimoli.core.speech.packButton
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliText
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.StageLip

/** The phone's own offline speech is used for Hindi, where it has it, and wherever it is installed already. */
@Composable
private fun usesPhoneSpeech(localeTag: String): Boolean {
    val context = LocalContext.current
    val phone = OnDeviceSpeech.model(localeTag)
    LaunchedEffect(localeTag) { OnDeviceSpeech.check(context, localeTag) }
    val language = localeTag.substringBefore('-')
    // Asking where a pack is goes through Play, so it is done once for each change of the download, not on every redraw
    val packState = SpeechPacks.state(language)
    val hasPack = remember(language, packState) { SpeechPacks.modelDir(context, language) != null }
    return language !in SpeechPacks.LANGUAGES ||
        phone == SpeechModel.Installed || phone is SpeechModel.Downloading || phone == SpeechModel.Scheduled ||
        (language == "hi" && phone != SpeechModel.Unsupported && !hasPack)
}

/** How speech of [localeTag] is checked, with the download or delete button that changes it. */
@Composable
fun SpeechSetting(localeTag: String, modifier: Modifier = Modifier) {
    if (usesPhoneSpeech(localeTag)) OfflineSpeechSetting(localeTag, modifier)
    else PackSetting(localeTag, modifier)
}

@Composable
private fun PackSetting(localeTag: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val language = localeTag.substringBefore('-')
    val state = SpeechPacks.state(language)
    val confirm = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {}
    var askDelete by remember(language) { mutableStateOf(false) }
    LaunchedEffect(language) { SpeechPacks.refresh(context, language) }
    val canRun = remember { SpeechPacks.canRun(context) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val message = when {
            state == PackState.Installed -> stringResource(R.string.ui_pack_installed)
            !canRun -> stringResource(R.string.ui_pack_cannot_run)
            state == PackState.Unavailable -> stringResource(R.string.ui_pack_unavailable)
            state is PackState.Downloading -> stringResource(R.string.ui_pack_downloading, state.percent)
            state == PackState.NeedsConfirmation -> stringResource(R.string.ui_pack_confirm)
            state is PackState.Failed ->
                stringResource(if (state.noSpace) R.string.ui_pack_no_space else R.string.ui_pack_failed)
            else -> stringResource(R.string.ui_pack_online_or_offline)
        }
        Text(text = message, style = BoliText.body, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        if (state is PackState.Downloading) {
            val progress by animateFloatAsState(state.percent / 100f, label = "download")
            LinearProgressIndicator({ progress }, Modifier.fillMaxWidth().height(8.dp), color = BoliPurple)
            if (state.doneMb != null && state.totalMb != null) {
                Text(stringResource(R.string.ui_pack_size, state.doneMb, state.totalMb), style = BoliText.caption)
            }
        }
        val button: Pair<Int, () -> Unit>? = when (packButton(state, canRun)) {
            PackButton.Delete -> R.string.ui_pack_delete to { askDelete = true }
            PackButton.Download -> R.string.ui_pack_download to { SpeechPacks.download(context, language) }
            PackButton.Retry -> R.string.ui_retry to { SpeechPacks.download(context, language) }
            PackButton.Cancel -> R.string.ui_cancel to { SpeechPacks.cancel(context, language) }
            PackButton.Allow -> R.string.ui_pack_allow to { SpeechPacks.confirm(context, confirm) }
            null -> null
        }
        button?.let { (label, onClick) ->
            KidsButton(
                label = stringResource(label),
                onClick = onClick,
                container = BoliPurpleContainer,
                lip = StageLip,
                contentColor = BoliPurple,
                fillWidth = true
            )
        }
        // Where the download cannot be had, the phone may still offer its own offline speech
        if (state != PackState.Installed && (!canRun || state == PackState.Unavailable || state is PackState.Failed)) {
            val phone = OnDeviceSpeech.model(localeTag)
            if (phone != SpeechModel.Unsupported && phone != SpeechModel.Unknown) OfflineSpeechSetting(localeTag)
        }
    }
    if (askDelete) {
        DeleteDialog(onDismiss = { askDelete = false }) {
            askDelete = false
            SpeechPacks.delete(context, language)
        }
    }
}

@Composable
private fun DeleteDialog(onDismiss: () -> Unit, onDelete: () -> Unit) {
    BoliDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDelete) { Text(stringResource(R.string.ui_pack_delete)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.ui_close)) } },
        text = { Text(stringResource(R.string.ui_pack_delete_body)) }
    )
}

/** Downloads of languages other than [currentLocaleTag], so that unused ones can be deleted. Empty if there are none. */
@Composable
fun OtherDownloads(currentLocaleTag: String, languageName: (String) -> String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val current = currentLocaleTag.substringBefore('-')
    var askDelete by remember { mutableStateOf<String?>(null) }
    val others = SpeechPacks.installed(context).filter { it != current }
    if (others.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.ui_pack_others), style = BoliText.caption)
        others.forEach { language ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(languageName(language), style = BoliText.body, modifier = Modifier.weight(1f))
                TextButton(onClick = { askDelete = language }) { Text(stringResource(R.string.ui_pack_delete)) }
            }
        }
    }
    askDelete?.let { language ->
        DeleteDialog(onDismiss = { askDelete = null }) {
            askDelete = null
            SpeechPacks.delete(context, language)
        }
    }
}
