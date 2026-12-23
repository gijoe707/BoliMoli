package com.openpaperlabs.bolimoli.ui.nav

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.openpaperlabs.bolimoli.AppScreen
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliStarGold
import com.openpaperlabs.bolimoli.ui.theme.BoliStarInk
import com.openpaperlabs.bolimoli.ui.theme.BoliStreakOrange
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsChip
import com.openpaperlabs.bolimoli.ui.theme.KidsIconButton
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.StarLip
import com.openpaperlabs.bolimoli.ui.theme.StreakLip
import java.util.Locale

data class InterfaceLanguageOption(val tag: String, val name: String)

private val interfaceLanguageTags = listOf(
    "en", "as", "bn", "brx", "doi", "gu", "hi", "kn", "ks", "kok", "mai",
    "ml", "mni", "mr", "ne", "or", "pa", "sa", "sat", "sd", "ta", "te", "ur"
)

val interfaceLanguageOptions = interfaceLanguageTags.map { tag ->
    val locale = Locale.forLanguageTag(tag)
    InterfaceLanguageOption(tag, locale.getDisplayLanguage(locale))
}

fun interfaceLanguageName(languageTag: String): String =
    interfaceLanguageOptions.firstOrNull { it.tag == languageTag }?.name ?: "English"

/**
 * Slim bar shown on every screen: the hamburger button on the left and, on the main page,
 * the music mute button on the right.
 */
@Composable
fun AppTopBar(
    onMenuClick: () -> Unit,
    showMenu: Boolean = true,
    title: String? = null,
    onBackClick: (() -> Unit)? = null,
    showMute: Boolean,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    stars: Int? = null,
    streakDays: Int? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBackClick != null) {
            KidsIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.ui_back),
                onClick = onBackClick,
                size = 56.dp
            )
        } else if (showMenu) {
            KidsIconButton(
                icon = Icons.Filled.Menu,
                contentDescription = stringResource(R.string.ui_open_menu),
                onClick = onMenuClick,
                size = 56.dp
            )
        }

        if (title != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = com.openpaperlabs.bolimoli.ui.theme.BoliText.heading,
                color = BoliTextPrimaryLight,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }

        if (streakDays != null) {
            KidsChip(
                emoji = "",
                label = "$streakDays",
                container = BoliStreakOrange,
                lip = StreakLip,
                contentColor = Color.White,
                leading = {
                    com.openpaperlabs.bolimoli.ui.theme.FlameIcon(
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        if (stars != null) {
            KidsChip(
                emoji = "",
                label = "$stars",
                container = BoliStarGold,
                lip = StarLip,
                contentColor = BoliStarInk,
                leading = {
                    com.openpaperlabs.bolimoli.ui.theme.StarIcon(
                        tint = BoliStarInk,
                        modifier = Modifier.size(16.dp)
                    )
                }
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        if (showMute) {
            KidsIconButton(
                icon = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = stringResource(if (isMuted) R.string.ui_unmute_music else R.string.ui_mute_music),
                onClick = onToggleMute,
                size = 56.dp,
                container = if (isMuted) BoliPurpleContainer else Color.White,
                lip = StageLip,
                iconTint = BoliPurple
            )
        }
    }
}

/**
 * The slide-out menu. Sections are an accordion (one open at a time); tapping an entry
 * jumps straight to that screen.
 */
@Composable
fun AppDrawerContent(
    currentScreen: AppScreen,
    profileName: String? = null,
    profileAvatar: String? = null,
    learningLanguageName: String = "Tamil",
    onLearningLanguageChange: () -> Unit = {},
    interfaceLanguageTag: String = "",
    onInterfaceLanguageChange: (String) -> Unit = {},
    onNavigate: (AppScreen) -> Unit
) {
    val highlighted = AppMenu.highlightFor(currentScreen)
    var expandedId by remember { mutableStateOf(AppMenu.sectionIdFor(currentScreen)) }
    var showInterfaceLanguageDialog by remember { mutableStateOf(false) }
    // Open the section that holds the page the child is on
    LaunchedEffect(currentScreen) { expandedId = AppMenu.sectionIdFor(currentScreen) }

    ModalDrawerSheet {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp)
        ) {
            Text(
                text = stringResource(R.string.ui_learn_title),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
            )

            if (profileName != null) {
                Text(
                    text = "${profileAvatar.orEmpty()} $profileName".trim(),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 8.dp)
                )
                NavigationDrawerItem(
                    label = {
                        Column {
                            Text(stringResource(R.string.ui_learning_language))
                            Text(learningLanguageName, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    selected = false,
                    onClick = onLearningLanguageChange,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = {
                        Column {
                            Text(stringResource(R.string.ui_interface_language))
                            Text(
                                interfaceLanguageName(interfaceLanguageTag),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    selected = false,
                    onClick = { showInterfaceLanguageDialog = true },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }

            NavigationDrawerItem(
                label = { DestinationLabel(AppMenu.home.titleTamil, AppMenu.home.titleEnglish) },
                selected = highlighted == AppMenu.home.screen,
                onClick = { onNavigate(AppMenu.home.screen) },
                modifier = Modifier.padding(horizontal = 12.dp).heightIn(min = 56.dp)
            )

            AppMenu.sections.forEach { section ->
                val expanded = expandedId == section.id
                SectionHeader(
                    icon = section.icon,
                    titleTamil = section.titleTamil,
                    titleEnglish = section.titleEnglish,
                    expanded = expanded,
                    onClick = { expandedId = if (expanded) null else section.id }
                )
                AnimatedVisibility(visible = expanded) {
                    Column {
                        section.items.forEach { item ->
                            NavigationDrawerItem(
                                label = { DestinationLabel(item.titleTamil, item.titleEnglish) },
                                selected = highlighted == item.screen,
                                onClick = { onNavigate(item.screen) },
                                modifier = Modifier
                                    .padding(start = 32.dp, end = 12.dp)
                                    .heightIn(min = 56.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showInterfaceLanguageDialog) {
        InterfaceLanguageDialog(
            selectedTag = interfaceLanguageTag,
            onDismiss = { showInterfaceLanguageDialog = false },
            onSelect = {
                showInterfaceLanguageDialog = false
                onInterfaceLanguageChange(it)
            }
        )
    }
}

@Composable
fun InterfaceLanguageDialog(
    selectedTag: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.ui_interface_language)) },
        text = {
            Column {
                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    interfaceLanguageOptions.forEach { option ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = selectedTag == option.tag,
                                onClick = { onSelect(option.tag) }
                            )
                            Text(
                                text = option.name,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSelect(option.tag) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        }
    )
}

@Composable
private fun SectionHeader(
    icon: String,
    titleTamil: String,
    titleEnglish: String,
    expanded: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, fontSize = 20.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(titleTamil, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(titleEnglish, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
            contentDescription = if (expanded)
                "${stringResource(R.string.ui_collapse)} $titleEnglish"
            else
                "${stringResource(R.string.ui_expand)} $titleEnglish",
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun DestinationLabel(titleTamil: String, titleEnglish: String) {
    Column {
        Text(titleTamil, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Text(titleEnglish, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
