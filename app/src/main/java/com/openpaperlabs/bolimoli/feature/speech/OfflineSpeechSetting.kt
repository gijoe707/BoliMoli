package com.openpaperlabs.bolimoli.feature.speech

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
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
import androidx.core.content.ContextCompat
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.speech.OnDeviceSpeech
import com.openpaperlabs.bolimoli.core.speech.SpeechModel
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliText
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.StageLip

/**
 * Shown when a language has just been chosen: offers its download if the model is not on the phone, and stays
 * out of the way if it is there already or cannot be had.
 */
@Composable
fun OfflineSpeechOffer(localeTag: String, onClose: () -> Unit) {
    val context = LocalContext.current
    val model = OnDeviceSpeech.model(localeTag)
    var open by remember(localeTag) { mutableStateOf(false) }
    LaunchedEffect(localeTag) { OnDeviceSpeech.check(context, localeTag) }
    LaunchedEffect(localeTag, model) {
        when {
            model == SpeechModel.Missing || model is SpeechModel.Downloading -> open = true
            // Nothing to offer
            !open && (model == SpeechModel.Installed || model == SpeechModel.Unsupported) -> onClose()
        }
    }
    if (open) {
        AlertDialog(
            onDismissRequest = onClose,
            confirmButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.ui_close)) } },
            text = { OfflineSpeechSetting(localeTag) }
        )
    }
}

/** Says whether speech of [localeTag] works without internet, and downloads what it needs. */
@Composable
fun OfflineSpeechSetting(localeTag: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val model = OnDeviceSpeech.model(localeTag)
    // The phone only answers once the app may use the microphone. The download is tried either way.
    val askForMicrophone = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        OnDeviceSpeech.download(context, localeTag)
    }
    LaunchedEffect(localeTag) { OnDeviceSpeech.check(context, localeTag) }
    if (model == SpeechModel.Unknown) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val message = when (model) {
            SpeechModel.Unknown,
            SpeechModel.Missing -> R.string.ui_offline_speech_hint
            is SpeechModel.Downloading -> R.string.ui_offline_speech_downloading
            SpeechModel.Installed -> R.string.ui_offline_speech_ready
            SpeechModel.Scheduled -> R.string.ui_offline_speech_later
            SpeechModel.Unsupported -> R.string.ui_offline_speech_unsupported
            SpeechModel.Failed -> R.string.ui_offline_speech_failed
        }
        val percent = (model as? SpeechModel.Downloading)?.percent
        Text(
            text = stringResource(message) + if (percent != null) " $percent%" else "",
            style = BoliText.body,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        if (model is SpeechModel.Downloading) {
            if (percent == null) LinearProgressIndicator(Modifier.fillMaxWidth(), color = BoliPurple)
            else LinearProgressIndicator({ percent / 100f }, Modifier.fillMaxWidth(), color = BoliPurple)
        } else if (model != SpeechModel.Installed && model != SpeechModel.Unsupported) {
            KidsButton(
                label = stringResource(R.string.ui_offline_speech_download),
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                        PackageManager.PERMISSION_GRANTED
                    if (granted) OnDeviceSpeech.download(context, localeTag)
                    else askForMicrophone.launch(Manifest.permission.RECORD_AUDIO)
                },
                container = BoliPurpleContainer,
                lip = StageLip,
                contentColor = BoliPurple,
                fillWidth = true
            )
        }
    }
}
