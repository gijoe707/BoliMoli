package com.openpaperlabs.bolimoli.feature.parent

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.settings.Bedtime
import com.openpaperlabs.bolimoli.feature.mascot.KILI_ASPECT
import com.openpaperlabs.bolimoli.feature.mascot.KiliMascot
import com.openpaperlabs.bolimoli.feature.mascot.KiliMood
import com.openpaperlabs.bolimoli.ui.theme.BedtimeShade
import com.openpaperlabs.bolimoli.ui.theme.NightSky
import com.openpaperlabs.bolimoli.ui.theme.NightText
import kotlinx.coroutines.delay

/** Laid over the whole app while bedtime is on. The shade takes no touches. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BedtimeLayer() {
    if (!Bedtime.isOn) return
    LaunchedEffect(Bedtime.endsAt) {
        delay((Bedtime.endsAt - SystemClock.elapsedRealtime()).coerceAtLeast(0))
        Bedtime.timeUp()
    }
    if (!Bedtime.asleep) {
        Box(Modifier.fillMaxSize().background(BedtimeShade))
        return
    }
    BackHandler {}
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NightSky)
            // A long press, so that a child does not tap straight back in
            .combinedClickable(onClick = {}, onLongClick = { Bedtime.stop() })
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        KiliMascot(mood = KiliMood.IDLE, modifier = Modifier.height(180.dp).aspectRatio(KILI_ASPECT))
        Text(stringResource(R.string.ui_bed_night), fontSize = 32.sp, fontWeight = FontWeight.Bold, color = NightText, textAlign = TextAlign.Center)
        Text(stringResource(R.string.ui_bed_wake), fontSize = 14.sp, color = NightText, textAlign = TextAlign.Center)
    }
}
