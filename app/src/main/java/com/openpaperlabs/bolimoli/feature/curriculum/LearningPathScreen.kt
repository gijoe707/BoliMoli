package com.openpaperlabs.bolimoli.feature.curriculum

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.openpaperlabs.bolimoli.feature.mascot.KiliMascot
import com.openpaperlabs.bolimoli.feature.mascot.KiliMood
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleLip
import com.openpaperlabs.bolimoli.ui.theme.BoliStarGold
import com.openpaperlabs.bolimoli.ui.theme.BoliStarInk
import com.openpaperlabs.bolimoli.ui.theme.BoliStreakOrange
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccess
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.Grass
import com.openpaperlabs.bolimoli.ui.theme.GrassLip
import com.openpaperlabs.bolimoli.ui.theme.KidsCard
import com.openpaperlabs.bolimoli.ui.theme.KidsEnter
import com.openpaperlabs.bolimoli.ui.theme.KidsLatin
import com.openpaperlabs.bolimoli.ui.theme.KidsPathNode
import com.openpaperlabs.bolimoli.ui.theme.KidsProgressTrack
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.StarLip
import com.openpaperlabs.bolimoli.ui.theme.StreakLip
import com.openpaperlabs.bolimoli.ui.theme.WorldBlue
import com.openpaperlabs.bolimoli.ui.theme.WorldBlueLip
import com.openpaperlabs.bolimoli.ui.theme.WorldGreen
import com.openpaperlabs.bolimoli.ui.theme.WorldTeal
import com.openpaperlabs.bolimoli.ui.theme.WorldTealLip
import com.openpaperlabs.bolimoli.ui.theme.kidsSky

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
    val stops = listOf(
        PathStop("அ", "உயிர்", vowelCountLabel, BoliPurple, BoliPurpleLip, Color.White, vowelsCompleted, onOpenVowels),
        PathStop("க", "மெய்", consonantCountLabel, WorldBlue, WorldBlueLip, Color.White, consonantsCompleted, onOpenConsonants),
        PathStop("வா", "வாசிப்பு", "Grouped letters, then words", WorldGreen, GrassLip, Color.White, false, onStartTamilReadingPractice),
        PathStop("சொல்", "சொற்கள்", "Vocabulary and speech", BoliStarGold, StarLip, BoliStarInk, false, onStartVocabularySpeech),
        PathStop("கதை", "கதைகள்", "Stories to read along", BoliStreakOrange, StreakLip, Color.White, false, onStartReadAloud),
        PathStop("?", "சோதனை", "Speech and meaning quiz", WorldTeal, WorldTealLip, Color.White, false, onStartTestKnowledge),
        PathStop("உரை", "என் உரை", "Paste your own text", Color.White, StageLip, BoliPurple, false, onStartCustomReader)
    )
    val currentIndex = stops.indexOfFirst { !it.completed }.coerceAtLeast(0)

    KidsEnter {
        Column(
            modifier = modifier
                .fillMaxSize()
                .kidsSky()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = learningLanguageTitle,
                fontFamily = KidsTamil,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = BoliTextPrimaryLight,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                KiliMascot(
                    mood = if (isGoalHit) KiliMood.CHEER else KiliMood.IDLE,
                    modifier = Modifier.height(120.dp),
                    description = "Kili. $currentStars stars. $currentStreak day streak."
                )
                Spacer(modifier = Modifier.width(8.dp))
                KidsCard(modifier = Modifier.weight(1f)) {
                    Column {
                        Text(
                            text = if (isGoalHit) "Daily goal met" else "Today",
                            fontFamily = KidsLatin,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = if (isGoalHit) BoliSuccess else BoliTextPrimaryLight
                        )
                        Text(
                            text = "$minutesLearnedToday / $dailyGoalMinutes min",
                            fontFamily = KidsLatin,
                            fontSize = 16.sp,
                            color = BoliTextSecondaryLight
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        KidsProgressTrack(
                            progress = goalProgress,
                            fill = if (isGoalHit) BoliSuccess else Grass,
                            track = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            stops.forEachIndexed { index, stop ->
                if (index > 0) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier
                                .width(22.dp)
                                .height(28.dp)
                                .background(Grass, RoundedCornerShape(11.dp))
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = when (index % 3) {
                        0 -> Arrangement.Start
                        1 -> Arrangement.Center
                        else -> Arrangement.End
                    }
                ) {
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
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
