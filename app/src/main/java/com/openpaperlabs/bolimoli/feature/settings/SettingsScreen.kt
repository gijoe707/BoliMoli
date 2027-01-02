package com.openpaperlabs.bolimoli.feature.settings

import com.openpaperlabs.bolimoli.core.premium.Premium
import com.openpaperlabs.bolimoli.ui.theme.BoliDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.settings.AppSettings
import com.openpaperlabs.bolimoli.core.settings.SpeechSpeed
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsCard
import com.openpaperlabs.bolimoli.ui.theme.kidsSky

/** Settings for the whole phone, and what the app keeps about its children. */
@Composable
fun SettingsScreen(
    musicEnabled: Boolean,
    onMusicEnabledChange: (Boolean) -> Unit,
    onDeleteAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    var asking by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .kidsSky()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Section {
            Title(R.string.ui_speech_speed)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SpeechSpeed.entries.forEach { speed ->
                    FilterChip(
                        selected = AppSettings.speed == speed,
                        onClick = { AppSettings.chooseSpeed(speed) },
                        label = {
                            Text(
                                stringResource(
                                    when (speed) {
                                        SpeechSpeed.SLOW -> R.string.ui_speed_slow
                                        SpeechSpeed.NORMAL -> R.string.ui_speed_normal
                                        SpeechSpeed.FAST -> R.string.ui_speed_fast
                                    }
                                )
                            )
                        }
                    )
                }
            }
        }

        Section {
            Toggle(R.string.ui_background_music, musicEnabled, onMusicEnabledChange)
            Toggle(R.string.ui_sound_effects, AppSettings.soundEffects, AppSettings::chooseSoundEffects)
            Toggle(R.string.ui_animations, AppSettings.animations, AppSettings::chooseAnimations)
            Toggle(R.string.ui_haptics, AppSettings.haptics, AppSettings::chooseHaptics)
            Toggle(R.string.ui_listen_first, AppSettings.listenFirst, AppSettings::chooseListenFirst)
            if (Premium.isPlus) Toggle(R.string.ui_sound_hints, AppSettings.soundHints, AppSettings::chooseSoundHints)
        }

        Section {
            Title(R.string.ui_privacy_title)
            Text(
                text = stringResource(R.string.ui_privacy_body),
                style = MaterialTheme.typography.bodyMedium,
                color = BoliTextSecondaryLight
            )
            TextButton(onClick = { asking = true }) {
                Text(stringResource(R.string.ui_delete_data), color = MaterialTheme.colorScheme.error)
            }
        }
    }

    if (asking) {
        BoliDialog(
            onDismissRequest = { asking = false },
            title = { Text(stringResource(R.string.ui_delete_data)) },
            text = { Text(stringResource(R.string.ui_delete_data_ask)) },
            confirmButton = {
                TextButton(onClick = {
                    asking = false
                    onDeleteAllData()
                }) { Text(stringResource(R.string.ui_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { asking = false }) { Text(stringResource(R.string.ui_cancel)) }
            }
        )
    }
}

@Composable
private fun Section(content: @Composable () -> Unit) {
    KidsCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) { content() }
    }
}

@Composable
private fun Title(textRes: Int) {
    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = BoliTextPrimaryLight
    )
}

@Composable
private fun Toggle(textRes: Int, on: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(textRes),
            style = MaterialTheme.typography.bodyLarge,
            color = BoliTextPrimaryLight,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = on, onCheckedChange = onChange)
    }
}
