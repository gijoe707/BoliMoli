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
import androidx.compose.ui.Alignment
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

/** Where a grown-up records the cheers a child hears after a lesson. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilyVoiceCard() {
    val context = LocalContext.current
    var recording by remember { mutableStateOf<Pair<Int, FamilyVoice.Recording>?>(null) }
    var asked by remember { mutableIntStateOf(0) }
    // Counts the changes to the files, so the buttons are looked up again
    var changes by remember { mutableIntStateOf(0) }

    fun finish() {
        recording?.second?.stop()
        recording = null
        changes++
    }

    fun begin(slot: Int) {
        finish()
        FamilyVoice.record(context, slot) { finish() }?.let { recording = slot to it }
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) begin(asked)
    }
    DisposableEffect(Unit) {
        onDispose {
            recording?.second?.stop()
            FamilyVoice.stopPlaying()
        }
    }

    BoliCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.ui_voice), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight)
            Text(stringResource(R.string.ui_voice_hint), fontSize = 14.sp, color = BoliTextSecondaryLight)
            for (slot in 1..FamilyVoice.SLOTS) {
                val saved = remember(slot, changes) { FamilyVoice.clip(context, slot).exists() }
                val busy = recording?.first == slot
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        stringResource(R.string.ui_voice_clip, slot),
                        modifier = Modifier.align(Alignment.CenterVertically),
                        fontSize = 14.sp,
                        color = BoliTextPrimaryLight
                    )
                    if (Premium.isPlus) OutlinedButton(onClick = {
                        if (busy) {
                            finish()
                        } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                            PackageManager.PERMISSION_GRANTED
                        ) {
                            begin(slot)
                        } else {
                            asked = slot
                            permission.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }) {
                        Text(stringResource(if (busy) R.string.ui_voice_stop else R.string.ui_voice_record))
                    }
                    if (saved && !busy) {
                        TextButton(onClick = { FamilyVoice.play(FamilyVoice.clip(context, slot)) }) {
                            Text(stringResource(R.string.ui_voice_play))
                        }
                        TextButton(onClick = {
                            FamilyVoice.delete(context, slot)
                            changes++
                        }) {
                            Text(stringResource(R.string.ui_voice_delete))
                        }
                    }
                }
            }
        }
    }
}
