package com.openpaperlabs.bolimoli.feature.parent

import com.openpaperlabs.bolimoli.ui.nav.needsInterfaceLine
import com.openpaperlabs.bolimoli.ui.theme.BoliDanger
import com.openpaperlabs.bolimoli.ui.theme.BoliDangerDark
import com.openpaperlabs.bolimoli.ui.theme.BoliErrorContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliInkSoft
import com.openpaperlabs.bolimoli.ui.theme.BoliMastered
import com.openpaperlabs.bolimoli.ui.theme.BoliMutedBar
import com.openpaperlabs.bolimoli.ui.theme.BoliNeedsPractice
import com.openpaperlabs.bolimoli.ui.theme.BoliNotStarted
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleDark
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessInk
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTrack
import com.openpaperlabs.bolimoli.ui.theme.BoliUyirmeiText
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.openpaperlabs.bolimoli.ui.theme.BoliTeal
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.nav.MenuLabel
import com.openpaperlabs.bolimoli.ui.nav.learningLine
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil

/** Digits of one width, so a number that changes does not shift its neighbours. */
@Composable
internal fun tabularNumbers() = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")

/** Daily Learning Time Line Chart (Weekly Practice Stats) */
@Composable
fun WeeklyPracticeCard(
    minutesLearnedToday: Int,
    dailyGoalMinutes: Int,
    completionPercent: Int,
    weeklyMinutes: List<Int>
) {
    val dayNames = listOf(
        stringResource(R.string.ui_day_mon),
        stringResource(R.string.ui_day_tue),
        stringResource(R.string.ui_day_wed),
        stringResource(R.string.ui_day_thu),
        stringResource(R.string.ui_day_fri),
        stringResource(R.string.ui_day_sat),
        stringResource(R.string.ui_day_sun)
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    ParentLines(ParentLabel.TODAY_PRACTICE)
                    Text(
                        text = stringResource(
                            R.string.ui_minutes_today,
                            minutesLearnedToday,
                            dailyGoalMinutes
                        ),
                        fontSize = 13.sp,
                        fontFamily = KidsTamil,
                        color = BoliPurple,
                        fontWeight = FontWeight.Medium
                    )
                }
                GoalRing(completionPercent)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weekly Bar Chart Graphic
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                val todayIndex = java.time.LocalDate.now().dayOfWeek.value - 1
                val weeklyDays = dayNames.mapIndexed { index, name ->
                    Triple(name, weeklyMinutes.getOrElse(index) { 0 }, index == todayIndex)
                }
                val maxMin = (weeklyDays.maxOfOrNull { it.second } ?: 15).coerceAtLeast(15)

                weeklyDays.forEach { (day, mins, isToday) ->
                    val barHeightFraction = mins.toFloat() / maxMin.toFloat()
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (mins > 0) {
                            Text(
                                text = "${mins}m",
                                style = tabularNumbers(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BoliTextSecondaryLight
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height((70 * barHeightFraction).dp.coerceAtLeast(6.dp))
                                .background(
                                    if (isToday) BoliPurple
                                    else if (mins > 0) BoliMutedBar
                                    else BoliTrack,
                                    RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                                )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = day,
                            fontSize = 12.sp,
                            fontFamily = KidsTamil,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                            color = if (isToday) BoliPurple else BoliTextSecondaryLight
                        )
                    }
                }
            }
        }
    }
}

/** How much of today's goal is done. A screen reader hears the sentence instead of the bare number. */
@Composable
private fun GoalRing(percent: Int) {
    val label = stringResource(R.string.ui_percent_complete, percent)
    Box(
        modifier = Modifier.size(64.dp).clearAndSetSemantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            progress = { percent / 100f },
            modifier = Modifier.fillMaxSize(),
            color = BoliTeal,
            trackColor = BoliTrack,
            strokeWidth = 6.dp,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp
        )
        Text("$percent%", style = tabularNumbers(), fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

/** Priority Weak Sounds Focus Section ("Needs Practice / கவனிக்க வேண்டிய ஒலிகள்") */
@Composable
fun WeakSoundsCard(
    weakSounds: List<LetterMasteryItem>, onOpenLesson: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            ParentLines(ParentLabel.WEAK_SOUNDS)
            Text(
                text = stringResource(R.string.ui_weak_sounds_hint),
                fontSize = 12.sp,
                fontFamily = KidsTamil,
                color = BoliTextSecondaryLight
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (weakSounds.isEmpty()) {
                Text(
                    stringResource(R.string.ui_all_mastered),
                    fontSize = 14.sp,
                    fontFamily = KidsTamil,
                    color = BoliSuccessInk,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    weakSounds.forEach { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = BoliErrorContainer,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                BoliNeedsPractice
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        modifier = Modifier.size(44.dp),
                                        shape = CircleShape,
                                        color = BoliDanger
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = item.letter,
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = stringResource(
                                                R.string.ui_sound_label,
                                                item.transliteration
                                            ),
                                            fontSize = 16.sp,
                                            fontFamily = KidsTamil,
                                            fontWeight = FontWeight.Bold,
                                            color = BoliTextPrimaryLight
                                        )
                                        Text(
                                            text = stringResource(R.string.ui_status_needs_practice),
                                            fontSize = 12.sp,
                                            fontFamily = KidsTamil,
                                            color = BoliDanger,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }

                                Button(
                                    onClick = { onOpenLesson(item.unitId) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BoliPurple),
                                    modifier = Modifier.heightIn(min = 56.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            learningLine(MenuLabel.PRACTICE),
                                            fontSize = 13.sp,
                                            fontFamily = KidsTamil,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (needsInterfaceLine()) {
                                            Text(
                                                stringResource(R.string.ui_practice),
                                                fontSize = 12.sp,
                                                fontFamily = KidsTamil,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Mastery map of every letter */
@Composable
fun MasteryMapCard(
    allMasteryGrid: List<LetterMasteryItem>, onOpenLesson: (String) -> Unit
) {
    var heatMapFilter by remember { mutableStateOf(MasteryFilter.NEEDS_PRACTICE) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            ParentLines(ParentLabel.MASTERY_MAP)
            Spacer(modifier = Modifier.height(8.dp))

            // Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val options = MasteryFilter.entries
                items(options) { filter ->
                    FilterChip(
                        selected = heatMapFilter == filter,
                        onClick = { heatMapFilter = filter },
                        label = {
                            Text(
                                masteryFilterLabel(filter),
                                fontSize = 12.sp,
                                fontFamily = KidsTamil
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filtered Heat Map Items
            val filteredList = remember(heatMapFilter, allMasteryGrid) {
                when (heatMapFilter) {
                    MasteryFilter.NEEDS_PRACTICE -> allMasteryGrid.filter { it.status == MasteryStatus.NEEDS_PRACTICE }
                    MasteryFilter.MASTERED -> allMasteryGrid.filter { it.status == MasteryStatus.MASTERED }
                    MasteryFilter.NOT_STARTED -> allMasteryGrid.filter { it.status == MasteryStatus.NOT_STARTED }
                    MasteryFilter.ALL -> allMasteryGrid
                }
            }

            // Compact Heat Map Grid
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                filteredList.take(48).chunked(6).forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        row.forEach { item ->
                            val bg = when (item.status) {
                                MasteryStatus.MASTERED -> BoliMastered
                                MasteryStatus.NEEDS_PRACTICE -> BoliNeedsPractice
                                MasteryStatus.NOT_STARTED -> BoliNotStarted
                            }
                            val textClr = when (item.status) {
                                MasteryStatus.MASTERED -> BoliUyirmeiText
                                MasteryStatus.NEEDS_PRACTICE -> BoliDangerDark
                                MasteryStatus.NOT_STARTED -> BoliInkSoft
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clickable { onOpenLesson(item.unitId) },
                                shape = RoundedCornerShape(10.dp),
                                color = bg
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = item.letter,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textClr
                                    )
                                    item.accuracyPercentage?.let {
                                        Text(text = "$it%", fontSize = 10.sp, color = textClr)
                                    }
                                }
                            }
                        }
                        repeat(6 - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
