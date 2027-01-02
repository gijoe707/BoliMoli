package com.openpaperlabs.bolimoli.feature.parent

import com.openpaperlabs.bolimoli.core.premium.Premium
import com.openpaperlabs.bolimoli.core.audio.FamilyVoice
import com.openpaperlabs.bolimoli.feature.premium.PlusCard
import com.openpaperlabs.bolimoli.ui.theme.KidsButton
import com.openpaperlabs.bolimoli.ui.nav.LocalCurriculum
import com.openpaperlabs.bolimoli.ui.nav.needsInterfaceLine
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliParentCanvas
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.core.language.SpeechMetadata
import com.openpaperlabs.bolimoli.core.progress.LessonGoal
import com.openpaperlabs.bolimoli.core.progress.ReadingPace
import com.openpaperlabs.bolimoli.ui.nav.languageName
import com.openpaperlabs.bolimoli.ui.nav.LocalLearningLanguageId
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.ui.nav.MenuLabel
import com.openpaperlabs.bolimoli.ui.nav.learningLine
import com.openpaperlabs.bolimoli.core.profile.ChildProfile
import com.openpaperlabs.bolimoli.feature.mascot.KILI_ASPECT
import com.openpaperlabs.bolimoli.feature.mascot.KiliMascot
import com.openpaperlabs.bolimoli.feature.mascot.KiliMood
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil

@Composable
fun ParentDashboardScreen(
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    speech: SpeechMetadata,
    completedUnitIds: Set<String>,
    starsByUnit: Map<String, Int> = emptyMap(),
    attemptsByUnit: Map<String, Int> = emptyMap(),
    correctByUnit: Map<String, Int> = emptyMap(),
    minutesLearnedToday: Int,
    dailyGoalMinutes: Int,
    onDailyGoalChange: (Int) -> Unit,
    goals: GoalStatus = GoalStatus(),
    onLessonGoal: (LessonGoal?) -> Unit = {},
    onTogetherGoal: (Int) -> Unit = {},
    currentStreak: Int,
    weeklyMinutes: List<Int> = List(7) { 0 },
    readingPace: Map<Long, ReadingPace.Day> = emptyMap(),
    missedWords: List<String> = emptyList(),
    onOpenSettings: () -> Unit = {},
    profiles: List<ChildProfile> = emptyList(),
    activeProfileId: String? = null,
    onCreateProfile: (name: String, avatar: String) -> Unit = { _, _ -> },
    onEditProfile: (id: String, name: String, avatar: String) -> Unit = { _, _, _ -> },
    onDeleteProfile: (id: String) -> Unit = {},
    onSwitchProfile: () -> Unit = {},
    onLearningLanguageChange: (String) -> Unit = {},
    interfaceLanguageTag: String = "",
    onInterfaceLanguageChange: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeProfile = profiles.firstOrNull { it.id == activeProfileId }
    val profileName = activeProfile?.name ?: "—"

    val curriculum = LocalCurriculum.current
    val units = curriculum.units
    // Plain vowels and consonants: what a placement question can ask by ear
    val placementLetters = remember(curriculum) { curriculum.vowelsPage + curriculum.families.map { it.mei } }

    // Generate mastery grid dynamically based on actual completedUnitIds and starsByUnit
    val allMasteryGrid = remember(units, completedUnitIds, starsByUnit, attemptsByUnit, correctByUnit) {
        buildMasteryGrid(units, completedUnitIds, starsByUnit, attemptsByUnit, correctByUnit)
    }

    val weakSounds = remember(allMasteryGrid) {
        allMasteryGrid.filter { it.status == MasteryStatus.NEEDS_PRACTICE }.take(8)
    }

    val totalMastered = units.count { it.id in completedUnitIds }
    val totalUnits = units.size
    // Real completion of the course
    val completionPercent = if (totalUnits == 0) 0 else (totalMastered * 100) / totalUnits

    var showReportExportDialog by remember { mutableStateOf(false) }
    val streakLabel = if (currentStreak == 1) {
        stringResource(R.string.ui_one_day)
    } else {
        stringResource(R.string.ui_day_count, currentStreak)
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = BoliParentCanvas
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header: Back, Title & Export
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = learningLine(MenuLabel.PARENT_DASHBOARD),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            fontFamily = KidsTamil,
                            color = BoliPurple
                        )
                        if (needsInterfaceLine()) {
                            Text(
                                text = stringResource(R.string.ui_parent_dashboard),
                                fontSize = 12.sp,
                                fontFamily = KidsTamil,
                                color = BoliTextSecondaryLight
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    KiliMascot(
                        mood = KiliMood.IDLE,
                        modifier = Modifier
                            .height(72.dp)
                            .aspectRatio(KILI_ASPECT)
                    )
                }

                IconButton(onClick = { showReportExportDialog = true }) {
                    Icon(
                        Icons.Filled.Share,
                        contentDescription = stringResource(R.string.ui_export_report),
                        tint = BoliPurple
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Dashboard Scrollable Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ProfileBanner(activeProfile, profileName, streakLabel)

                ParentLanguageCards(onLearningLanguageChange, interfaceLanguageTag, onInterfaceLanguageChange)

                // Create / edit / delete / switch child profiles
                ProfilesCard(
                    profiles = profiles,
                    activeProfileId = activeProfileId,
                    onCreate = onCreateProfile,
                    onEdit = onEditProfile,
                    onDelete = onDeleteProfile,
                    onSwitch = onSwitchProfile
                )

                SummaryCards(totalMastered, totalUnits, weakSounds.size)

                val goalPercent = (minutesLearnedToday * 100 / dailyGoalMinutes.coerceAtLeast(1)).coerceAtMost(100)
                WeeklyPracticeCard(minutesLearnedToday, dailyGoalMinutes, goalPercent, weeklyMinutes)

                PlusCard()

                if (Premium.isPlus) InsightsCard(readingPace, weakSounds, missedWords, onOpenLesson)

                WeakSoundsCard(weakSounds, onOpenLesson)

                MasteryMapCard(allMasteryGrid, onOpenLesson)

                if (Premium.isPlus) PlacementCard(placementLetters, completedUnitIds, speech, onOpenLesson)

                PrintablesCard(
                    grid = allMasteryGrid,
                    learned = totalMastered,
                    childName = profileName,
                    languageName = languageName(LocalLearningLanguageId.current)
                )

                DailyGoalCard(dailyGoalMinutes, onDailyGoalChange)

                if (Premium.isPlus || goals.lesson != null || goals.togetherTarget > 0) {
                    GoalsCard(goals, profiles.size > 1, onLessonGoal, onTogetherGoal)
                }

                if (Premium.isPlus || (1..FamilyVoice.SLOTS).any { FamilyVoice.clip(context, it).exists() }) {
                    FamilyVoiceCard()
                }

                activeProfileId?.let {
                    if (Premium.isPlus || FamilyVoice.keepsake(context, it).exists()) KeepsakeCard(it, profileName)
                }

                if (Premium.isPlus) BedtimeCard()

                KidsButton(
                    label = stringResource(R.string.ui_settings),
                    onClick = onOpenSettings,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showReportExportDialog) {
        ReportDialog(
            profileName = profileName,
            streakLabel = streakLabel,
            totalMastered = totalMastered,
            totalUnits = totalUnits,
            completionPercent = completionPercent,
            minutesLearnedToday = minutesLearnedToday,
            dailyGoalMinutes = dailyGoalMinutes,
            onDismiss = { showReportExportDialog = false }
        )
    }
}
