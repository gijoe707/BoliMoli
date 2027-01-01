package com.openpaperlabs.bolimoli.feature.parent

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.settings.Bedtime
import com.openpaperlabs.bolimoli.ui.theme.BoliCard
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BedtimeCard() {
    BoliCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.ui_bed), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BoliTextPrimaryLight)
            Text(stringResource(R.string.ui_bed_hint), fontSize = 14.sp, color = BoliTextSecondaryLight)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (Bedtime.isOn) {
                    OutlinedButton(onClick = { Bedtime.stop() }) { Text(stringResource(R.string.ui_bed_stop)) }
                } else {
                    Bedtime.MINUTES.forEach {
                        OutlinedButton(onClick = { Bedtime.start(it, SystemClock.elapsedRealtime()) }) {
                            Text(stringResource(R.string.ui_together_minutes, it))
                        }
                    }
                }
            }
        }
    }
}
