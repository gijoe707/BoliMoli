package com.openpaperlabs.bolimoli.feature.parent

import com.openpaperlabs.bolimoli.ui.theme.AvatarBadge
import com.openpaperlabs.bolimoli.ui.theme.StreakLip
import com.openpaperlabs.bolimoli.ui.theme.FlameIcon
import com.openpaperlabs.bolimoli.ui.nav.LocalLearningLanguageId
import com.openpaperlabs.bolimoli.ui.nav.learningLanguageOptions
import com.openpaperlabs.bolimoli.ui.nav.languageName
import com.openpaperlabs.bolimoli.ui.theme.BoliDangerDark
import com.openpaperlabs.bolimoli.ui.theme.BoliError
import com.openpaperlabs.bolimoli.ui.theme.BoliErrorContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliTextSecondaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliStreakContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessInk
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliSuccessTrack
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.BoliUyirmeiText
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.openpaperlabs.bolimoli.R
import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import com.openpaperlabs.bolimoli.feature.speech.OtherDownloads
import com.openpaperlabs.bolimoli.feature.speech.SpeechSetting
import com.openpaperlabs.bolimoli.core.profile.ChildProfile
import com.openpaperlabs.bolimoli.ui.nav.interfaceLanguageOptions

/** Child Profile Card & Streak Banner */
@Composable
fun ProfileBanner(
    activeProfile: ChildProfile?, profileName: String, streakLabel: String
) {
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
                        AvatarBadge(activeProfile?.avatar ?: "👶", 48.dp)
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
                    FlameIcon(tint = StreakLip, modifier = Modifier.size(16.dp))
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
}

@Composable
fun ParentLanguageCards(
    onLearningLanguageChange: (String) -> Unit,
    interfaceLanguageTag: String,
    onInterfaceLanguageChange: (String) -> Unit
) {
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
                onSelect = onLearningLanguageChange,
                showOffline = true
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
}

/** Metric Summary Grid Cards */
@Composable
fun SummaryCards(
    totalMastered: Int, totalUnits: Int, weakCount: Int
) {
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
                    style = tabularNumbers(),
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
                    text = stringResource(R.string.ui_sound_count, weakCount),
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
}
