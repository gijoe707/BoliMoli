package com.openpaperlabs.bolimoli.feature.curriculum

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.theme.FlameIcon
import com.openpaperlabs.bolimoli.ui.theme.KidsCard
import com.openpaperlabs.bolimoli.ui.theme.KidsProgressTrack
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccess
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessInk
import com.openpaperlabs.bolimoli.ui.theme.BoliText
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.StreakLip

/** Today's practice against the daily goal, and the streak. Shown on the home page and when a lesson ends. */
@Composable
fun TodayCard(
    currentStreak: Int,
    minutesLearnedToday: Int,
    dailyGoalMinutes: Int,
    modifier: Modifier = Modifier
) {
    val goalProgress = if (dailyGoalMinutes > 0) {
        (minutesLearnedToday.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)
    } else {
        1f
    }
    val isGoalHit = minutesLearnedToday >= dailyGoalMinutes
    KidsCard(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(if (isGoalHit) R.string.ui_daily_goal_met else R.string.ui_daily_goal),
                style = BoliText.heading,
                color = if (isGoalHit) BoliSuccessInk else BoliTextPrimaryLight
            )
            Text(
                text = stringResource(R.string.ui_minutes_of_goal, minutesLearnedToday, dailyGoalMinutes),
                style = BoliText.caption
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                FlameIcon(tint = StreakLip, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = pluralStringResource(R.plurals.ui_streak_days, currentStreak, currentStreak),
                    style = BoliText.caption
                )
            }
            Spacer(Modifier.height(8.dp))
            KidsProgressTrack(
                progress = goalProgress,
                fill = if (isGoalHit) BoliSuccess else BoliPurple
            )
        }
    }
}
