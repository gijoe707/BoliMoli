package com.openpaperlabs.bolimoli.feature.curriculum

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.feature.mascot.KiliMascot
import com.openpaperlabs.bolimoli.feature.mascot.KiliMood
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleLip
import com.openpaperlabs.bolimoli.ui.theme.BoliStarGold
import com.openpaperlabs.bolimoli.ui.theme.BoliStarInk
import com.openpaperlabs.bolimoli.ui.theme.BoliStreakOrange
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccess
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliText
import com.openpaperlabs.bolimoli.ui.theme.Grass
import com.openpaperlabs.bolimoli.ui.theme.GrassLip
import com.openpaperlabs.bolimoli.ui.theme.KidsCard
import com.openpaperlabs.bolimoli.ui.theme.KidsEnter
import com.openpaperlabs.bolimoli.ui.theme.KidsPathNode
import com.openpaperlabs.bolimoli.ui.theme.KidsProgressTrack
import com.openpaperlabs.bolimoli.ui.theme.KidsRibbon
import com.openpaperlabs.bolimoli.ui.theme.RoadCream
import com.openpaperlabs.bolimoli.ui.theme.RoadEdge
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.StarLip
import com.openpaperlabs.bolimoli.ui.theme.StreakLip
import com.openpaperlabs.bolimoli.ui.theme.WorldBlue
import com.openpaperlabs.bolimoli.ui.theme.WorldBlueLip
import com.openpaperlabs.bolimoli.ui.theme.WorldGreen
import com.openpaperlabs.bolimoli.ui.theme.WorldTeal
import com.openpaperlabs.bolimoli.ui.theme.WorldTealLip
import kotlin.math.sin

private data class PathStop(
    val icon: String,
    val tamil: String,
    val english: String,
    val container: Color,
    val lip: Color,
    val contentColor: Color,
    val completed: Boolean,
    val onClick: () -> Unit
)

private data class MapLand(
    val title: String,
    val tint: Color,
    val stops: List<PathStop>
)

/**
 * Home map. The seven activities stay one tap away (free jumping).
 * Lands, from [strings_lands.xml]: vowels, consonants, joining (reading + words),
 * letter porch (stories), playground (quiz + own text).
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun LearningPathScreen(
    currentStars: Int,
    currentStreak: Int,
    minutesLearnedToday: Int = 0,
    dailyGoalMinutes: Int = 15,
    vowelsCompleted: Boolean = false,
    consonantsCompleted: Boolean = false,
    learningLanguageTitle: String = "தமிழ் கற்போம்",
    vowelCountLabel: String = "Vowels - 12 sounds + ஃ",
    consonantCountLabel: String = "Consonants - 18 letters x 13 sounds each",
    onOpenVowels: () -> Unit,
    onOpenConsonants: () -> Unit,
    onStartReadAloud: () -> Unit,
    onStartCustomReader: () -> Unit,
    onStartVocabularySpeech: () -> Unit,
    onStartTestKnowledge: () -> Unit,
    onStartTamilReadingPractice: () -> Unit,
    onOpenParentDashboard: () -> Unit,
    onOpenLicenses: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val goalProgress = if (dailyGoalMinutes > 0) {
        (minutesLearnedToday.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val isGoalHit = minutesLearnedToday >= dailyGoalMinutes
    val lands = listOf(
        MapLand(
            title = stringResource(R.string.land_vowels_name),
            tint = BoliPurple,
            stops = listOf(
                PathStop("அ", "உயிர்", vowelCountLabel, BoliPurple, BoliPurpleLip, Color.White, vowelsCompleted, onOpenVowels)
            )
        ),
        MapLand(
            title = stringResource(R.string.land_consonants_name),
            tint = WorldBlue,
            stops = listOf(
                PathStop("க", "மெய்", consonantCountLabel, WorldBlue, WorldBlueLip, Color.White, consonantsCompleted, onOpenConsonants)
            )
        ),
        MapLand(
            title = stringResource(R.string.land_blending_name),
            tint = WorldGreen,
            stops = listOf(
                PathStop("வா", "வாசிப்பு", "Grouped letters, then words", WorldGreen, GrassLip, Color.White, false, onStartTamilReadingPractice),
                PathStop("சொல்", "சொற்கள்", "Vocabulary and speech", BoliStarGold, StarLip, BoliStarInk, false, onStartVocabularySpeech)
            )
        ),
        MapLand(
            title = stringResource(R.string.land_script_name),
            tint = BoliStreakOrange,
            stops = listOf(
                PathStop("கதை", "கதைகள்", "Stories to read along", BoliStreakOrange, StreakLip, Color.White, false, onStartReadAloud)
            )
        ),
        MapLand(
            title = stringResource(R.string.land_home_name),
            tint = WorldTeal,
            stops = listOf(
                PathStop("?", "சோதனை", "Speech and meaning quiz", WorldTeal, WorldTealLip, Color.White, false, onStartTestKnowledge),
                PathStop("உரை", "என் உரை", "Paste your own text", Color.White, StageLip, BoliPurple, false, onStartCustomReader)
            )
        )
    )
    val stops = lands.flatMap { it.stops }
    val currentIndex = stops.indexOfFirst { !it.completed }.coerceAtLeast(0)

    KidsEnter {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = learningLanguageTitle,
                style = BoliText.tamilDisplay,
                color = BoliTextPrimaryLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            KidsCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(if (isGoalHit) R.string.ui_daily_goal_met else R.string.ui_daily_goal),
                        style = BoliText.heading,
                        color = if (isGoalHit) BoliSuccess else BoliTextPrimaryLight
                    )
                    Text(
                        text = stringResource(R.string.ui_minutes_of_goal, minutesLearnedToday, dailyGoalMinutes),
                        style = BoliText.caption
                    )
                    Text(
                        text = pluralStringResource(R.plurals.ui_streak_days, currentStreak, currentStreak),
                        style = BoliText.caption
                    )
                    Spacer(Modifier.height(8.dp))
                    KidsProgressTrack(
                        progress = goalProgress,
                        fill = if (isGoalHit) BoliSuccess else Grass
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            WindingMap(
                lands = lands,
                currentIndex = currentIndex,
                streakDays = currentStreak
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun WindingMap(
    lands: List<MapLand>,
    currentIndex: Int,
    streakDays: Int
) {
    val step = 176.dp
    val banner = 56.dp
    val topPad = 28.dp
    var cursor = topPad
    val nodeCenters = ArrayList<Dp>(8)
    val bannerYs = ArrayList<Pair<Dp, MapLand>>(lands.size)
    lands.forEach { land ->
        bannerYs += cursor to land
        cursor += banner
        land.stops.forEach { _ ->
            nodeCenters += cursor + 48.dp
            cursor += step
        }
    }
    val mapHeight = cursor + 24.dp
    val density = LocalDensity.current

    BoxWithConstraints(Modifier.fillMaxWidth().height(mapHeight)) {
        val widthPx = with(density) { maxWidth.toPx() }
        val points = nodeCenters.mapIndexed { index, y ->
            val fraction = 0.5f + 0.18f * sin(index * 1.15f)
            Offset(widthPx * fraction, with(density) { y.toPx() })
        }
        Canvas(Modifier.fillMaxSize()) {
            points.forEachIndexed { index, point ->
                val side = if (index % 2 == 0) -1f else 1f
                drawCircle(
                    color = Grass.copy(alpha = 0.9f),
                    radius = 16.dp.toPx(),
                    center = Offset(point.x + side * 108.dp.toPx(), point.y + 36.dp.toPx())
                )
            }
            if (points.size >= 2) {
                val road = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    for (i in 0 until points.lastIndex) {
                        val a = points[i]
                        val b = points[i + 1]
                        val midY = (a.y + b.y) / 2f
                        cubicTo(a.x, midY, b.x, midY, b.x, b.y)
                    }
                }
                drawPath(road, RoadEdge, style = Stroke(width = 40.dp.toPx(), cap = StrokeCap.Round))
                drawPath(road, RoadCream, style = Stroke(width = 32.dp.toPx(), cap = StrokeCap.Round))
                drawPath(
                    road,
                    Color.White.copy(alpha = 0.85f),
                    style = Stroke(
                        width = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 18f))
                    )
                )
            }
        }

        bannerYs.forEach { (y, land) ->
            KidsRibbon(
                title = land.title,
                tint = land.tint,
                modifier = Modifier
                    .offset(y = y)
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
            )
        }

        var seen = 0
        lands.forEach { land ->
            land.stops.forEach { stop ->
                val index = seen
                seen += 1
                val point = points[index]
                val x = with(density) { point.x.toDp() }
                val y = nodeCenters[index]
                val nodeSize = if (index == currentIndex) 104.dp else 88.dp
                KidsPathNode(
                    icon = stop.icon,
                    tamil = stop.tamil,
                    english = stop.english,
                    container = stop.container,
                    lip = stop.lip,
                    contentColor = stop.contentColor,
                    completed = stop.completed,
                    current = index == currentIndex,
                    onClick = stop.onClick,
                    showCaptions = false,
                    modifier = Modifier.offset(x = x - nodeSize / 2, y = y - nodeSize / 2)
                )
                val labelX = (x - 150.dp).coerceIn(0.dp, maxWidth - 156.dp)
                KidsCard(
                    modifier = Modifier
                        .offset(x = labelX, y = y + nodeSize / 2 - 8.dp)
                        .width(148.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = stop.tamil,
                        style = BoliText.tamilTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stop.english,
                        style = BoliText.caption,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (index == currentIndex) {
                    KiliMascot(
                        mood = KiliMood.IDLE,
                        modifier = Modifier
                            .offset(x = (x + nodeSize / 2 - 8.dp).coerceAtMost(maxWidth - 72.dp), y = y - 78.dp)
                            .height(72.dp),
                        description = pluralStringResource(R.plurals.ui_streak_days, streakDays, streakDays)
                    )
                }
            }
        }
    }
}
