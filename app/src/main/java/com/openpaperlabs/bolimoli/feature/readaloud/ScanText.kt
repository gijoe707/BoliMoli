package com.openpaperlabs.bolimoli.feature.readaloud

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.ocr.OcrPacks
import com.openpaperlabs.bolimoli.core.ocr.OcrText
import com.openpaperlabs.bolimoli.core.ocr.TextRecognizer
import com.openpaperlabs.bolimoli.core.premium.Premium
import com.openpaperlabs.bolimoli.core.speech.PackState
import com.openpaperlabs.bolimoli.feature.premium.PlusGate
import com.openpaperlabs.bolimoli.ui.nav.LocalLearningLanguageId
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** Buttons that turn a photo of a page into text to read. Not shown for a script the phone cannot recognise. */
@Composable
internal fun ScanText(onText: (String) -> Unit) {
    val model = OcrText.model(LocalLearningLanguageId.current) ?: return
    val context = LocalContext.current
    val packs = OcrPacks.downloads
    val pack = packs.state(model)
    LaunchedEffect(model) { packs.refresh(context, model) }
    // Asking where a pack is goes through Play, so it is done once for each change of the download
    val dataDir = remember(model, pack) { OcrPacks.dataDir(context, model) }
    val confirm = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {}
    val scope = rememberCoroutineScope()
    val found by rememberUpdatedState(onText)
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<Int?>(null) }
    var selling by rememberSaveable { mutableStateOf(false) }
    val photo = remember { File(context.cacheDir, "scans/page.jpg") }

    fun read(picture: Uri) {
        // Asked again: the screen may have been remade while the camera was open
        val models = OcrPacks.dataDir(context, model) ?: return
        busy = true
        message = null
        scope.launch {
            val text = withContext(Dispatchers.IO) {
                TextRecognizer.read(context, picture, models, model).also { photo.delete() }
            }
            busy = false
            if (text.isNullOrEmpty()) {
                message = R.string.ui_scan_failed
            } else {
                message = R.string.ui_scan_check
                // Only a page that was read counts as the free one
                if (!Premium.isPlus) Premium.useFreeScan()
                found(text)
            }
        }
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { taken ->
        if (taken) read(Uri.fromFile(photo)) else photo.delete()
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { picked ->
        picked?.let(::read)
    }

    fun allowed(action: () -> Unit) {
        if (!Premium.isPlus && Premium.freeScanUsed) {
            selling = true
            return
        }
        try {
            action()
        } catch (e: ActivityNotFoundException) {
            message = R.string.ui_scan_failed
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // The model of this script is downloaded the first time it is wanted
        if (dataDir == null) {
            val button: Pair<Int, () -> Unit>? = when (pack) {
                is PackState.Downloading -> R.string.ui_cancel to { packs.cancel(context, model) }
                PackState.NeedsConfirmation -> R.string.ui_pack_allow to { packs.confirm(context, confirm) }
                is PackState.Failed -> R.string.ui_retry to { allowed { packs.download(context, model) } }
                else -> R.string.ui_scan_download to { allowed { packs.download(context, model) } }
            }
            button?.let { (label, onClick) -> ScanButton(stringResource(label), onClick, Modifier.fillMaxWidth()) }
            val about = when (pack) {
                is PackState.Downloading -> stringResource(R.string.ui_pack_downloading, pack.percent)
                PackState.NeedsConfirmation -> stringResource(R.string.ui_pack_confirm)
                is PackState.Failed ->
                    stringResource(if (pack.noSpace) R.string.ui_pack_no_space else R.string.ui_pack_failed)
                PackState.Unavailable -> stringResource(R.string.ui_scan_unavailable)
                else -> stringResource(
                    if (!Premium.isPlus && Premium.freeScanUsed) R.string.ui_plus_part else R.string.ui_scan_download_note
                )
            }
            Text(about, color = BoliTextSecondaryLight, fontSize = 14.sp)
        } else Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ScanButton(
                label = stringResource(R.string.ui_scan_camera),
                onClick = {
                    allowed {
                        photo.parentFile?.mkdirs()
                        camera.launch(FileProvider.getUriForFile(context, "${context.packageName}.files", photo))
                    }
                },
                enabled = !busy,
                modifier = Modifier.weight(1f)
            )
            ScanButton(
                label = stringResource(R.string.ui_scan_gallery),
                onClick = {
                    allowed { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                },
                enabled = !busy,
                modifier = Modifier.weight(1f)
            )
        }
        val note = when {
            dataDir == null -> null
            busy -> R.string.ui_scan_busy
            message != null -> message
            Premium.isPlus -> null
            Premium.freeScanUsed -> R.string.ui_plus_part
            else -> R.string.ui_scan_free
        }
        note?.let { Text(stringResource(it), color = BoliTextSecondaryLight, fontSize = 14.sp) }
    }

    if (selling) PlusGate { selling = false }
}

@Composable
private fun ScanButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    KidsButton(
        label = label,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        container = Color.White,
        lip = StageLip,
        contentColor = BoliPurple
    )
}
