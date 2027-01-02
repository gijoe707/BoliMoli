package com.openpaperlabs.bolimoli.feature.parent

import com.openpaperlabs.bolimoli.core.premium.Premium
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.audio.FamilyVoice
import com.openpaperlabs.bolimoli.ui.theme.BoliCard
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private const val LONGEST_MILLIS = 90_000

/** Records the child reading or singing, to send to a grandparent. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KeepsakeCard(profileId: String, childName: String) {
    val context = LocalContext.current
    val file = remember(profileId) { FamilyVoice.keepsake(context, profileId) }
    var recording by remember { mutableStateOf<FamilyVoice.Recording?>(null) }
    var changes by remember { mutableIntStateOf(0) }
    val saved = remember(file, changes) { file.exists() }
    var checking by remember { mutableStateOf(false) }

    fun finish() {
        recording?.stop()
        recording = null
        changes++
    }

    fun begin() {
        recording = FamilyVoice.recordTo(context, file, LONGEST_MILLIS) { finish() }
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) begin()
    }
    DisposableEffect(Unit) {
        onDispose {
            recording?.stop()
            FamilyVoice.stopPlaying()
        }
    }

    BoliCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.ui_keep), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight)
            Text(stringResource(R.string.ui_keep_hint), fontSize = 14.sp, color = BoliTextSecondaryLight)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (Premium.isPlus) OutlinedButton(onClick = {
                    if (recording != null) {
                        finish()
                    } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                        PackageManager.PERMISSION_GRANTED
                    ) {
                        begin()
                    } else {
                        permission.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }) {
                    Text(stringResource(if (recording != null) R.string.ui_voice_stop else R.string.ui_voice_record))
                }
                if (saved && recording == null) {
                    TextButton(onClick = { FamilyVoice.play(file) }) { Text(stringResource(R.string.ui_voice_play)) }
                    TextButton(onClick = { checking = true }) {
                        Text(stringResource(R.string.ui_share))
                    }
                    TextButton(onClick = {
                        FamilyVoice.stopPlaying()
                        file.delete()
                        changes++
                    }) {
                        Text(stringResource(R.string.ui_voice_delete))
                    }
                }
            }
        }
    }

    if (checking) {
        GrownUpCheck(
            onPassed = {
                checking = false
                val date = LocalDate.now().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG))
                Keepsake.share(context, file, childName, date)
            },
            onDismiss = { checking = false }
        )
    }
}
