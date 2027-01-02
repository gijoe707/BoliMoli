package com.openpaperlabs.bolimoli.feature.curriculum

import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.Icons
import com.openpaperlabs.bolimoli.ui.theme.KidsMenuCard
import com.openpaperlabs.bolimoli.feature.parent.GoalStatus
import com.openpaperlabs.bolimoli.feature.parent.goalLines
import com.openpaperlabs.bolimoli.core.language.PackLabels
import com.openpaperlabs.bolimoli.ui.nav.LocalPackLabels
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.progress.ItemProgress
import com.openpaperlabs.bolimoli.core.progress.PathProgress
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.FlameIcon
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccess
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliText
import com.openpaperlabs.bolimoli.ui.theme.KidsCard
import com.openpaperlabs.bolimoli.ui.theme.KidsEnter
import com.openpaperlabs.bolimoli.ui.theme.KidsPathIconInset
import com.openpaperlabs.bolimoli.ui.theme.KidsPathIconSize
import com.openpaperlabs.bolimoli.ui.theme.KidsPathNode
import com.openpaperlabs.bolimoli.ui.theme.KidsProgressTrack
import com.openpaperlabs.bolimoli.ui.theme.RoadCream
import com.openpaperlabs.bolimoli.ui.theme.RoadEdge
import com.openpaperlabs.bolimoli.ui.theme.SuccessLip
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessInk
import com.openpaperlabs.bolimoli.ui.theme.StopIcon
import com.openpaperlabs.bolimoli.ui.theme.StreakLip

private data class PathStop(
    val icon: StopIcon,
    val scriptName: String,
    val subtitle: String,
    val progress: ItemProgress,
    val onClick: () -> Unit,
    val scriptFont: FontFamily
)

private data class MapLand(
    val title: String,
    val stops: List<PathStop>
)

/**
 * Home map. All activities stay one tap away (free jumping).
 * Lands, from [strings_lands.xml]: vowels, consonants, joining (reading + words),
 * letter porch (stories), playground (quiz + own text).
 */
@Composable
fun LearningPathScreen(
    currentStreak: Int,
    minutesLearnedToday: Int = 0,
    dailyGoalMinutes: Int = 15,
    /** From [PathProgress.stops]. */
    stopProgress: List<ItemProgress>,
    /** The other scripts use the fonts of the phone. */
    usesTamilFont: Boolean,
    learningLanguageTitle: String,
    vowelCountLabel: String,
    consonantCountLabel: String,
    onOpenVowels: () -> Unit,
    onOpenConsonants: () -> Unit,
    onStartReadAloud: () -> Unit,
    onStartCustomReader: () -> Unit,
    onStartVocabularySpeech: () -> Unit,
    onStartTestKnowledge: () -> Unit,
    onStartReadingPractice: () -> Unit,
    /** Null when the language has no songs or phrases: the stop is left out. */
    onOpenSongs: (() -> Unit)? = null,
    onOpenTalk: (() -> Unit)? = null,
    onOpenGames: () -> Unit = {},
    avatar: String? = null,
    wornItem: String = "",
    onWearItem: (String) -> Unit = {},
    goals: GoalStatus = GoalStatus(),
    /** Missed letters that are due again; [onReview] opens the first of them. */
    reviewCount: Int = 0,
    onReview: () -> Unit = {},
    stickers: List<String> = emptyList(),
    chestReady: Boolean = false,
    chestOpened: Boolean = false,
    onOpenChest: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val marks = pathMarks(LocalPackLabels.current)
    val scriptFont = if (usesTamilFont) {
        com.openpaperlabs.bolimoli.ui.theme.KidsTamil
    } else {
        androidx.compose.ui.text.font.FontFamily.Default
    }
    val lands = listOf(
        MapLand(
            title = stringResource(R.string.land_vowels_name),
            stops = listOfNotNull(
                PathStop(StopIcon.Letter(marks.vowelIcon), marks.vowelTitle, vowelCountLabel, stopProgress[0], onOpenVowels, scriptFont),
                onOpenSongs?.let {
                    PathStop(StopIcon.Songs, marks.songTitle, stringResource(R.string.ui_menu_songs), stopProgress[7], it, scriptFont)
                }
            )
        ),
        MapLand(
            title = stringResource(R.string.land_consonants_name),
            stops = listOf(
                PathStop(StopIcon.Letter(marks.consonantIcon), marks.consonantTitle, consonantCountLabel, stopProgress[1], onOpenConsonants, scriptFont)
            )
        ),
        MapLand(
            title = stringResource(R.string.land_blending_name),
            stops = listOf(
                PathStop(StopIcon.Reading, marks.readingTitle, stringResource(R.string.ui_stop_reading), stopProgress[2], onStartReadingPractice, scriptFont),
                PathStop(StopIcon.Vocabulary, marks.wordTitle, stringResource(R.string.ui_stop_vocabulary), stopProgress[3], onStartVocabularySpeech, scriptFont)
            )
        ),
        MapLand(
            title = stringResource(R.string.land_script_name),
            stops = listOfNotNull(
                PathStop(StopIcon.Stories, marks.storyTitle, stringResource(R.string.ui_stop_stories), stopProgress[4], onStartReadAloud, scriptFont),
                onOpenTalk?.let {
                    PathStop(StopIcon.Talk, marks.talkTitle, stringResource(R.string.ui_menu_talk), stopProgress[8], it, scriptFont)
                }
            )
        ),
        MapLand(
            title = stringResource(R.string.land_home_name),
            stops = listOf(
                PathStop(StopIcon.Quiz, marks.quizTitle, stringResource(R.string.ui_stop_quiz), stopProgress[5], onStartTestKnowledge, scriptFont),
                PathStop(StopIcon.OwnText, marks.customTitle, stringResource(R.string.ui_stop_custom), stopProgress[6], onStartCustomReader, scriptFont)
            )
        )
    )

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
                modifier = Modifier.fillMaxWidth().testTag("map_title")
            )
            Spacer(Modifier.height(12.dp))
            TodayCard(
                currentStreak = currentStreak,
                minutesLearnedToday = minutesLearnedToday,
                dailyGoalMinutes = dailyGoalMinutes,
                modifier = Modifier.testTag("map_today")
            )
            if (reviewCount > 0) {
                Spacer(Modifier.height(12.dp))
                KidsMenuCard(
                    icon = Icons.Rounded.Replay,
                    title = stringResource(R.string.ui_review_due, reviewCount),
                    onClick = onReview,
                    modifier = Modifier.fillMaxWidth().testTag("map_review")
                )
            }
            Spacer(Modifier.height(12.dp))
            var showStickers by rememberSaveable { mutableStateOf(false) }
            KidsMenuCard(
                icon = Icons.Rounded.EmojiEvents,
                title = stringResource(if (chestReady) R.string.ui_chest_open else R.string.ui_stickers, stickers.size),
                onClick = { showStickers = true },
                modifier = Modifier.fillMaxWidth().testTag("map_stickers")
            )
            if (showStickers) {
                StickerDialog(stickers, chestReady, chestOpened, onOpenChest, onDismiss = { showStickers = false }, avatar, wornItem, onWearItem, goalLines(goals))
            }
            Spacer(Modifier.height(12.dp))
            KidsMenuCard(
                icon = Icons.Rounded.SportsEsports,
                title = stringResource(R.string.ui_menu_games),
                onClick = onOpenGames,
                modifier = Modifier.fillMaxWidth().testTag("map_games")
            )
            Spacer(Modifier.height(8.dp))
            WindingMap(lands)
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun WindingMap(lands: List<MapLand>) {
    val stops = lands.flatMap { it.stops }
    val nextUp = PathProgress.nextUp(stops.map { it.progress })
    val centers = remember { mutableStateMapOf<Int, Offset>() }
    // Icon centres are measured against the map itself, so scrolling or an entrance slide cannot shift the road
    val map = remember { mutableStateOf<LayoutCoordinates?>(null) }
    Box(
        Modifier
            .fillMaxWidth()
            .onGloballyPositioned { map.value = it }
    ) {
        Canvas(Modifier.matchParentSize()) {
            // One piece of road per stop, so the piece leading into a done stop can be green.
            val pieces = (1..stops.lastIndex).mapNotNull { index ->
                val a = centers[index - 1] ?: return@mapNotNull null
                val b = centers[index] ?: return@mapNotNull null
                val midY = (a.y + b.y) / 2f
                val road = Path().apply {
                    moveTo(a.x, a.y)
                    cubicTo(a.x, midY, b.x, midY, b.x, b.y)
                }
                road to stops[index].progress.done
            }
            // Open pieces first, so a done piece is never covered at the joint.
            pieces.sortedBy { (_, done) -> done }.forEach { (road, done) ->
                val edge = if (done) SuccessLip else RoadEdge
                drawPath(road, edge, style = Stroke(width = 36.dp.toPx(), cap = StrokeCap.Round))
                drawPath(
                    road,
                    if (done) BoliSuccess else RoadCream,
                    style = Stroke(width = 28.dp.toPx(), cap = StrokeCap.Round)
                )
                // Round stepping dots, sized in dp so they look the same on every screen.
                drawPath(
                    road,
                    edge,
                    style = Stroke(
                        width = 7.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(1f, 18.dp.toPx()))
                    )
                )
            }
        }
        Column(Modifier.fillMaxWidth().padding(bottom = 48.dp)) {
            var seen = 0
            lands.forEach { land ->
                land.stops.forEachIndexed { stopInLand, stop ->
                    val index = seen
                    seen += 1
                    MapStop(
                        stop = stop,
                        // Two stops in one land are numbered, so no two bubbles share a title
                        title = if (land.stops.size > 1) "${land.title} ${stopInLand + 1}" else land.title,
                        index = index,
                        bouncing = index == nextUp,
                        onIconPlaced = { icon, inIcon ->
                            map.value?.takeIf { it.isAttached }?.let { centers[index] = it.localPositionOf(icon, inIcon) }
                        }
                    )
                }
            }
        }
    }
}

/** The bubbles alternate left and right, with the icon on the outer side, so the road winds between them. */
@Composable
private fun MapStop(
    stop: PathStop,
    title: String,
    index: Int,
    bouncing: Boolean,
    /** The bubble's layout and the centre of the icon within it. */
    onIconPlaced: (LayoutCoordinates, Offset) -> Unit
) {
    val iconAtEnd = index % 2 == 1
    val doneText = stringResource(R.string.ui_done)
    // Urdu, Kashmiri and Sindhi mirror the bubbles, so the road has to mirror too
    val iconOnRight = iconAtEnd != (LocalLayoutDirection.current == LayoutDirection.Rtl)
    val iconFromEdge = with(LocalDensity.current) { (KidsPathIconInset + KidsPathIconSize / 2).toPx() }
    Box(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        contentAlignment = if (iconAtEnd) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        // Measured outside the bouncing bubble, so the road stays still.
        Box(
            Modifier
                .fillMaxWidth(0.86f)
                .onGloballyPositioned { coords ->
                    val x = if (iconOnRight) coords.size.width - iconFromEdge else iconFromEdge
                    onIconPlaced(coords, Offset(x, coords.size.height / 2f))
                }
        ) {
            KidsPathNode(
                icon = stop.icon,
                title = title,
                scriptName = stop.scriptName,
                subtitle = stop.subtitle,
                done = stop.progress.done,
                stars = stop.progress.stars,
                bouncing = bouncing,
                onClick = stop.onClick,
                scriptFont = stop.scriptFont,
                iconAtEnd = iconAtEnd,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { if (stop.progress.done) stateDescription = doneText }
                    .testTag("map_stop_$index")
            )
        }
    }
}

private data class PathMarks(
    val vowelIcon: String,
    val vowelTitle: String,
    val consonantIcon: String,
    val consonantTitle: String,
    val readingTitle: String,
    val wordTitle: String,
    val storyTitle: String,
    val quizTitle: String,
    val customTitle: String,
    val songTitle: String,
    val talkTitle: String
)

private fun pathMarks(labels: PackLabels) = PathMarks(
    vowelIcon = labels.letter("vowel"),
    vowelTitle = labels.stop("vowels"),
    consonantIcon = labels.letter("consonant"),
    consonantTitle = labels.stop("consonants"),
    readingTitle = labels.stop("reading"),
    wordTitle = labels.stop("vocabulary"),
    storyTitle = labels.stop("stories"),
    quizTitle = labels.stop("quiz"),
    customTitle = labels.stop("own_text"),
    songTitle = labels.menu("songs"),
    talkTitle = labels.menu("talk")
)
