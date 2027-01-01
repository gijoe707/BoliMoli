package com.openpaperlabs.bolimoli.feature.parent

import com.openpaperlabs.bolimoli.ui.nav.LocalCurriculum
import com.openpaperlabs.bolimoli.ui.nav.LocalLearningLanguageId
import com.openpaperlabs.bolimoli.ui.nav.LanguagePickerDialog
import com.openpaperlabs.bolimoli.ui.nav.learningLanguageOptions
import com.openpaperlabs.bolimoli.ui.nav.languageName
import com.openpaperlabs.bolimoli.ui.nav.needsInterfaceLine
import com.openpaperlabs.bolimoli.ui.theme.BoliDanger
import com.openpaperlabs.bolimoli.ui.theme.BoliDangerDark
import com.openpaperlabs.bolimoli.ui.theme.BoliError
import com.openpaperlabs.bolimoli.ui.theme.BoliErrorContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliInkSoft
import com.openpaperlabs.bolimoli.ui.theme.BoliMastered
import com.openpaperlabs.bolimoli.ui.theme.BoliMutedBar
import com.openpaperlabs.bolimoli.ui.theme.BoliNeedsPractice
import com.openpaperlabs.bolimoli.ui.theme.BoliNotStarted
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliParentCanvas
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleDark
import com.openpaperlabs.bolimoli.ui.theme.BoliStreakContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessInk
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessTrack
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliTrack
import com.openpaperlabs.bolimoli.ui.theme.BoliUyirmeiText
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import com.openpaperlabs.bolimoli.feature.speech.OtherDownloads
import com.openpaperlabs.bolimoli.feature.speech.SpeechSetting
import com.openpaperlabs.bolimoli.ui.nav.MenuLabel
import com.openpaperlabs.bolimoli.ui.nav.learningLine
import com.openpaperlabs.bolimoli.core.profile.ChildProfile
import com.openpaperlabs.bolimoli.feature.mascot.KILI_ASPECT
import com.openpaperlabs.bolimoli.feature.mascot.KiliMascot
import com.openpaperlabs.bolimoli.feature.mascot.KiliMood
import com.openpaperlabs.bolimoli.ui.nav.InterfaceLanguageOption
import com.openpaperlabs.bolimoli.ui.nav.interfaceLanguageOptions
import com.openpaperlabs.bolimoli.ui.theme.BoliChipIdle
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil

@Composable
fun ParentDashboardScreen(
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    completedUnitIds: Set<String>,
    starsByUnit: Map<String, Int> = emptyMap(),
    attemptsByUnit: Map<String, Int> = emptyMap(),
    correctByUnit: Map<String, Int> = emptyMap(),
    minutesLearnedToday: Int,
    dailyGoalMinutes: Int,
    onDailyGoalChange: (Int) -> Unit,
    currentStreak: Int,
    weeklyMinutes: List<Int> = List(7) { 0 },
    musicEnabled: Boolean = true,
    onMusicEnabledChange: (Boolean) -> Unit = {},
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

    val units = LocalCurriculum.current.units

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

    var heatMapFilter by remember { mutableStateOf(MasteryFilter.NEEDS_PRACTICE) }
    var showReportExportDialog by remember { mutableStateOf(false) }
    val streakLabel = if (currentStreak == 1) {
        stringResource(R.string.ui_one_day)
    } else {
        stringResource(R.string.ui_day_count, currentStreak)
    }
    val dayNames = listOf(
        stringResource(R.string.ui_day_mon),
        stringResource(R.string.ui_day_tue),
        stringResource(R.string.ui_day_wed),
        stringResource(R.string.ui_day_thu),
        stringResource(R.string.ui_day_fri),
        stringResource(R.string.ui_day_sat),
        stringResource(R.string.ui_day_sun)
    )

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
                // Child Profile Card & Streak Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(52.dp),
                                shape = CircleShape,
                                color = BoliPurpleContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(activeProfile?.avatar ?: "👶", fontSize = 28.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = profileName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BoliTextPrimaryLight
                                )
                                ParentLines(
                                    ParentLabel.ACTIVE_PROFILE,
                                    titleColor = BoliTextSecondaryLight,
                                    titleSize = 13.sp,
                                    subtitleColor = BoliTextSecondaryLight
                                )
                            }
                        }

                        // Streak Badge
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = BoliStreakContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("🔥", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = streakLabel,
                                    fontWeight = FontWeight.Bold,
                                    color = BoliTextPrimaryLight,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ParentLanguageChoice(
                            title = stringResource(R.string.ui_learning_language),
                            selectedTag = LocalLearningLanguageId.current,
                            options = remember { learningLanguageOptions() },
                            onSelect = onLearningLanguageChange
                        )
                        val speechLocale = LanguageRegistry.get(LocalLearningLanguageId.current).speech.sttLocale
                        SpeechSetting(speechLocale)
                        val languageOptions = remember { learningLanguageOptions() }
                        OtherDownloads(
                            currentLocaleTag = speechLocale,
                            languageName = { code -> languageOptions.firstOrNull { it.tag == code }?.name ?: code }
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ParentLanguageChoice(
                            title = stringResource(R.string.ui_interface_language),
                            selectedTag = interfaceLanguageTag.ifBlank { "en" },
                            options = interfaceLanguageOptions,
                            onSelect = onInterfaceLanguageChange
                        )
                    }
                }

                // Create / edit / delete / switch child profiles
                ProfilesCard(
                    profiles = profiles,
                    activeProfileId = activeProfileId,
                    onCreate = onCreateProfile,
                    onEdit = onEditProfile,
                    onDelete = onDeleteProfile,
                    onSwitch = onSwitchProfile
                )

                // Metric Summary Grid Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Letters Mastered Card
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = BoliSuccessContainer),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ParentLines(
                                    ParentLabel.LETTERS_LEARNED,
                                    titleColor = BoliSuccessInk,
                                    titleSize = 13.sp,
                                    subtitleColor = BoliSuccessInk
                                )
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = stringResource(R.string.ui_filter_mastered),
                                    tint = BoliSuccessInk,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "$totalMastered / $totalUnits",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = BoliUyirmeiText
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { if (totalUnits == 0) 0f else totalMastered.toFloat() / totalUnits.toFloat() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = BoliSuccessInk,
                                trackColor = BoliSuccessTrack
                            )
                        }
                    }

                    // Weak Sounds Card
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = BoliErrorContainer),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ParentLines(
                                    ParentLabel.NEEDS_ATTENTION,
                                    titleColor = BoliError,
                                    titleSize = 13.sp,
                                    subtitleColor = BoliError
                                )
                                Icon(
                                    Icons.Filled.Warning,
                                    contentDescription = stringResource(R.string.ui_status_needs_practice),
                                    tint = BoliError,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.ui_sound_count, weakSounds.size),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = BoliDangerDark
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.ui_needs_focus),
                                fontSize = 12.sp,
                                color = BoliError,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Daily Learning Time Line Chart (Weekly Practice Stats)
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
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BoliPurpleContainer
                            ) {
                                Text(
                                    text = stringResource(R.string.ui_percent_complete, completionPercent),
                                    fontSize = 12.sp,
                                    fontFamily = KidsTamil,
                                    fontWeight = FontWeight.Bold,
                                    color = BoliPurpleDark,
                                    modifier = Modifier.padding(
                                        horizontal = 10.dp,
                                        vertical = 6.dp
                                    )
                                )
                            }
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

                // Priority Weak Sounds Focus Section ("Needs Practice / கவனிக்க வேண்டிய ஒலிகள்")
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

                // Mastery map of every letter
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

                // Daily Goal Settings Card (Updates Main Activity goal in real-time)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ParentLines(ParentLabel.DAILY_GOAL)
                        Text(
                            text = stringResource(R.string.ui_daily_goal_hint),
                            fontSize = 12.sp,
                            fontFamily = KidsTamil,
                            color = BoliTextSecondaryLight
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            com.openpaperlabs.bolimoli.core.progress.ProgressState.GOAL_CHOICES.forEach { mins ->
                                val isSelected = (dailyGoalMinutes == mins)
                                Button(
                                    onClick = { onDailyGoalChange(mins) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSelected) BoliPurple else BoliChipIdle,
                                        contentColor = if (isSelected) Color.White else BoliTextPrimaryLight
                                    )
                                ) {
                                    Text(
                                        "${mins}m",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Background music: a parent setting that stays as last set
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            ParentLines(ParentLabel.MUSIC)
                            Text(
                                text = stringResource(R.string.ui_background_music_hint),
                                fontSize = 12.sp,
                                fontFamily = KidsTamil,
                                color = BoliTextSecondaryLight
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = musicEnabled,
                            onCheckedChange = onMusicEnabledChange
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Export Progress Report Dialog
    if (showReportExportDialog) {
        val shareChooser = stringResource(R.string.ui_share_chooser)
        val shareFailed = stringResource(R.string.ui_share_failed)
        val reportText = """
            ${stringResource(R.string.ui_report_title)}
            ${languageName(LocalLearningLanguageId.current)}
            ${stringResource(R.string.ui_report_student)}: $profileName
            ${stringResource(R.string.ui_report_streak)}: $streakLabel
            ${stringResource(R.string.ui_report_letters)}: $totalMastered / $totalUnits
            ${stringResource(R.string.ui_report_completion)}: $completionPercent%
            ${stringResource(R.string.ui_report_minutes)}: $minutesLearnedToday / $dailyGoalMinutes
        """.trimIndent()

        AlertDialog(
            onDismissRequest = { showReportExportDialog = false },
            title = { ParentLines(ParentLabel.EXPORT) },
            text = {
                Text(reportText, fontSize = 13.sp, fontFamily = KidsTamil)
            },
            confirmButton = {
                Button(onClick = {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, reportText)
                        type = "text/plain"
                    }
                    runCatching { context.startActivity(Intent.createChooser(sendIntent, shareChooser)) }
                        .onFailure { Toast.makeText(context, shareFailed, Toast.LENGTH_LONG).show() }
                    showReportExportDialog = false
                }) {
                    ParentLines(
                        ParentLabel.SHARE,
                        titleColor = Color.White,
                        subtitleColor = Color.White,
                        titleSize = 14.sp,
                        centered = true
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportExportDialog = false }) {
                    ParentLines(ParentLabel.CLOSE, titleSize = 14.sp, centered = true)
                }
            }
        )
    }
}

private enum class MasteryFilter {
    NEEDS_PRACTICE, MASTERED, NOT_STARTED, ALL
}

@Composable
private fun masteryFilterLabel(filter: MasteryFilter): String = when (filter) {
    MasteryFilter.NEEDS_PRACTICE -> stringResource(R.string.ui_filter_needs_practice)
    MasteryFilter.MASTERED -> stringResource(R.string.ui_filter_mastered)
    MasteryFilter.NOT_STARTED -> stringResource(R.string.ui_filter_not_started)
    MasteryFilter.ALL -> stringResource(R.string.ui_filter_all)
}

@Composable
private fun ParentLanguageChoice(
    title: String,
    selectedTag: String,
    options: List<InterfaceLanguageOption>,
    onSelect: (String) -> Unit
) {
    var choosing by remember { mutableStateOf(false) }
    val selected = options.firstOrNull { it.tag == selectedTag } ?: options.firstOrNull() ?: return

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = KidsTamil
        )
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { choosing = true }
        ) {
            Text(
                listOf(selected.name, languageName(selected.tag)).distinct().joinToString(" / "),
                modifier = Modifier.weight(1f),
                fontFamily = KidsTamil
            )
            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null)
        }
    }
    if (choosing) {
        LanguagePickerDialog(
            title = title,
            options = options,
            selectedTag = selected.tag,
            onDismiss = { choosing = false },
            onSelect = {
                choosing = false
                onSelect(it)
            }
        )
    }
}
