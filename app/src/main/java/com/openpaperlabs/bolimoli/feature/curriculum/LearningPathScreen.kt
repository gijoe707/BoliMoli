package com.openpaperlabs.bolimoli.feature.curriculum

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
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
import com.openpaperlabs.bolimoli.ui.theme.KidsRibbon
import com.openpaperlabs.bolimoli.ui.theme.RoadCream
import com.openpaperlabs.bolimoli.ui.theme.RoadEdge
import com.openpaperlabs.bolimoli.ui.theme.SuccessLip
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessInk
import com.openpaperlabs.bolimoli.ui.theme.StopIcon
import com.openpaperlabs.bolimoli.ui.theme.StreakLip

private data class PathStop(
    val icon: StopIcon,
    val title: String,
    val subtitle: String,
    val progress: ItemProgress,
    val onClick: () -> Unit,
    val titleFont: FontFamily
)

private data class MapLand(
    val title: String,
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
    /** The seven stops in drawing order, from [PathProgress.stops]. */
    stopProgress: List<ItemProgress>,
    learningLanguageId: String = "ta",
    pathUnits: List<com.openpaperlabs.bolimoli.core.curriculum.PhonicsUnit>? = null,
    sampleWord: String? = null,
    sampleStory: String? = null,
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
    val marks = pathMarks(learningLanguageId, pathUnits, sampleWord, sampleStory)
    val scriptFont = if (learningLanguageId == "ta") {
        com.openpaperlabs.bolimoli.ui.theme.KidsTamil
    } else {
        androidx.compose.ui.text.font.FontFamily.Default
    }
    val lands = listOf(
        MapLand(
            title = stringResource(R.string.land_vowels_name),
            stops = listOf(
                PathStop(StopIcon.Letter(marks.vowelIcon), marks.vowelTitle, vowelCountLabel, stopProgress[0], onOpenVowels, scriptFont)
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
                PathStop(StopIcon.Reading, marks.readingTitle, stringResource(R.string.ui_stop_reading), stopProgress[2], onStartTamilReadingPractice, scriptFont),
                PathStop(StopIcon.Vocabulary, marks.wordTitle, stringResource(R.string.ui_stop_vocabulary), stopProgress[3], onStartVocabularySpeech, scriptFont)
            )
        ),
        MapLand(
            title = stringResource(R.string.land_script_name),
            stops = listOf(
                PathStop(StopIcon.Stories, marks.storyTitle, stringResource(R.string.ui_stop_stories), stopProgress[4], onStartReadAloud, scriptFont)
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
            KidsCard(modifier = Modifier.fillMaxWidth().testTag("map_today")) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(if (isGoalHit) R.string.ui_daily_goal_met else R.string.ui_daily_goal),
                            style = BoliText.heading,
                            color = if (isGoalHit) BoliSuccessInk else BoliTextPrimaryLight,
                            modifier = Modifier.weight(1f)
                        )
                    }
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
    val mapOrigin = remember { mutableStateOf(Offset.Zero) }
    Box(
        Modifier
            .fillMaxWidth()
            .onGloballyPositioned { mapOrigin.value = it.positionInRoot() }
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
            lands.forEachIndexed { landIndex, land ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    KidsRibbon(
                        title = land.title,
                        modifier = Modifier
                            .widthIn(max = 320.dp)
                            .testTag("map_ribbon_$landIndex")
                    )
                }
                land.stops.forEach { stop ->
                    val index = seen
                    seen += 1
                    MapStop(
                        stop = stop,
                        index = index,
                        bouncing = index == nextUp,
                        onIconPlaced = { center -> centers[index] = center - mapOrigin.value }
                    )
                }
            }
        }
    }
}

/** The bubbles alternate left and right, with the icon on the outer side, so the road winds between them. */
@Composable
private fun MapStop(stop: PathStop, index: Int, bouncing: Boolean, onIconPlaced: (Offset) -> Unit) {
    val iconAtEnd = index % 2 == 1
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
                    val x = if (iconAtEnd) coords.size.width - iconFromEdge else iconFromEdge
                    onIconPlaced(coords.positionInRoot() + Offset(x, coords.size.height / 2f))
                }
        ) {
            KidsPathNode(
                icon = stop.icon,
                title = stop.title,
                subtitle = stop.subtitle,
                done = stop.progress.done,
                stars = stop.progress.stars,
                bouncing = bouncing,
                onClick = stop.onClick,
                titleFont = stop.titleFont,
                iconAtEnd = iconAtEnd,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { if (stop.progress.done) stateDescription = "Done" }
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
    val customTitle: String
)

private data class ScriptStops(
    val vowelTitle: String,
    val consonantTitle: String,
    val readingTitle: String,
    val wordTitle: String,
    val storyTitle: String,
    val quizTitle: String,
    val customTitle: String
)

private val SCRIPT_STOPS = mapOf(
    "hi" to ScriptStops("स्वर", "व्यंजन", "पठन", "शब्द", "कहानी", "परीक्षा", "मेरा लेख"),
    "te" to ScriptStops("అచ్చు", "హల్లు", "చదువు", "పదాలు", "కథలు", "పరీక్ష", "నా రాత"),
    "kn" to ScriptStops("ಅಚ್ಚು", "ವ್ಯಂಜನ", "ಓದು", "ಪದಗಳು", "ಕಥೆಗಳು", "ಪರೀಕ್ಷೆ", "ನನ್ನ ಬರಹ"),
    "ml" to ScriptStops("സ്വരം", "വ്യഞ്ജനം", "വായന", "പദങ്ങൾ", "കഥകൾ", "പരീക്ഷ", "എന്റെ എഴുത്ത്")
)

private fun pathMarks(
    languageId: String,
    pathUnits: List<com.openpaperlabs.bolimoli.core.curriculum.PhonicsUnit>?,
    sampleWord: String?,
    sampleStory: String?
): PathMarks {
    if (languageId == "ta" || pathUnits.isNullOrEmpty()) {
        return PathMarks(
            vowelIcon = "அ", vowelTitle = "உயிர்",
            consonantIcon = "க", consonantTitle = "மெய்",
            readingTitle = "வாசிப்பு",
            wordTitle = "சொற்கள்",
            storyTitle = "கதைகள்",
            quizTitle = "சோதனை",
            customTitle = "என் உரை"
        )
    }
    val vowelIcon = pathUnits.firstOrNull {
        it.kind == com.openpaperlabs.bolimoli.core.curriculum.UnitKind.UYIR
    }?.text ?: "அ"
    val consonantIcon = pathUnits.firstOrNull {
        it.kind == com.openpaperlabs.bolimoli.core.curriculum.UnitKind.MEI
    }?.text ?: vowelIcon
    val script = SCRIPT_STOPS[languageId]
    return PathMarks(
        vowelIcon = vowelIcon,
        vowelTitle = script?.vowelTitle ?: vowelIcon,
        consonantIcon = consonantIcon,
        consonantTitle = script?.consonantTitle ?: consonantIcon,
        readingTitle = script?.readingTitle ?: sampleWord ?: vowelIcon,
        wordTitle = script?.wordTitle ?: sampleWord ?: consonantIcon,
        storyTitle = script?.storyTitle ?: sampleStory ?: vowelIcon,
        quizTitle = script?.quizTitle ?: "?",
        customTitle = script?.customTitle ?: sampleWord ?: consonantIcon
    )
}
