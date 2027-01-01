package com.openpaperlabs.bolimoli.ui.nav

import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import com.openpaperlabs.bolimoli.ui.theme.AvatarBadge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import com.openpaperlabs.bolimoli.ui.theme.TryAgainInk
import com.openpaperlabs.bolimoli.ui.theme.TryAgainContainer
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import android.view.View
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
import com.openpaperlabs.bolimoli.AppScreen
import com.openpaperlabs.bolimoli.ui.theme.BoliPurple
import com.openpaperlabs.bolimoli.ui.theme.BoliPurpleContainer
import com.openpaperlabs.bolimoli.ui.theme.BoliStarGold
import com.openpaperlabs.bolimoli.ui.theme.BoliStarInk
import com.openpaperlabs.bolimoli.ui.theme.BoliTextPrimaryLight
import com.openpaperlabs.bolimoli.ui.theme.KidsChip
import com.openpaperlabs.bolimoli.ui.theme.KidsIconButton
import com.openpaperlabs.bolimoli.ui.theme.StageLip
import com.openpaperlabs.bolimoli.ui.theme.StarLip
import com.openpaperlabs.bolimoli.ui.theme.StreakLip
import java.util.Locale
import com.openpaperlabs.bolimoli.ui.theme.BoliText
import com.openpaperlabs.bolimoli.ui.theme.KidsTamil
import com.openpaperlabs.bolimoli.ui.theme.KidsTamilDisplay
import com.openpaperlabs.bolimoli.ui.theme.StopGlyph
import com.openpaperlabs.bolimoli.ui.theme.StopIcon

/**
 * Labels are shown twice: in the learning language and in the interface language.
 * When both are the same language, the second line would only repeat the first.
 */
@Composable
fun needsInterfaceLine(): Boolean =
    LocalConfiguration.current.locales[0].language != LocalLearningLanguageId.current

@Composable
fun learningLine(label: MenuLabel): String =
    LocalPackLabels.current.menu(label.key)

/**
 * Strings follow [languageTag] even when the activity has not recreated yet.
 * The activity stays the base context, so speech and permissions still find it.
 *
 * With android:localeConfig set, createConfigurationContext keeps the current
 * app locale, so the interface line stayed English. updateConfiguration writes
 * the selected locale onto the resources stringResource actually reads.
 */
@Composable
fun InterfaceLanguageProvider(
    languageTag: String,
    content: @Composable () -> Unit
) {
    val base = LocalContext.current
    val incoming = LocalConfiguration.current
    val tag = languageTag.ifBlank { "en" }
    val localized = remember(
        base,
        tag,
        incoming.screenWidthDp,
        incoming.screenHeightDp,
        incoming.densityDpi,
        incoming.orientation,
        incoming.fontScale,
        incoming.uiMode
    ) {
        InterfaceLocaleContext(base, Locale.forLanguageTag(tag))
    }
    val layoutDirection =
        if (localized.overrideConfiguration.layoutDirection == View.LAYOUT_DIRECTION_RTL) {
            LayoutDirection.Rtl
        } else {
            LayoutDirection.Ltr
        }
    CompositionLocalProvider(
        LocalContext provides localized,
        LocalConfiguration provides localized.overrideConfiguration,
        LocalLayoutDirection provides layoutDirection,
        content = content
    )
}

private class InterfaceLocaleContext(
    base: Context,
    locale: Locale
) : ContextWrapper(base) {
    val overrideConfiguration: Configuration
    private val localeResources: Resources

    init {
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        overrideConfiguration = Configuration(config)
        @Suppress("DEPRECATION")
        base.resources.updateConfiguration(config, base.resources.displayMetrics)
        val applied = base.resources.configuration.locales.get(0).language
        localeResources = if (applied == locale.language) {
            base.resources
        } else {
            @Suppress("DEPRECATION")
            Resources(base.resources.assets, base.resources.displayMetrics, config)
        }
    }

    override fun getResources(): Resources = localeResources
}

private val interfaceLanguageTags = listOf(
    "en", "as", "bn", "brx", "doi", "gu", "hi", "kn", "ks", "kok", "mai",
    "ml", "mni", "mr", "ne", "or", "pa", "sa", "sat", "sd", "ta", "te", "ur"
)

/** The interface is written in Meetei Mayek, but Android names Manipuri in Bengali letters. */
private val ownNames = mapOf("mni" to "ꯃꯩꯇꯩꯂꯣꯟ")

val interfaceLanguageOptions = interfaceLanguageTags.map { tag ->
    val locale = Locale.forLanguageTag(tag)
    InterfaceLanguageOption(tag, ownNames[tag] ?: locale.getDisplayLanguage(locale))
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
    subtitle: String? = null,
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = BoliText.heading.copy(fontFamily = KidsTamilDisplay),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null && needsInterfaceLine()) {
                    Text(
                        text = subtitle,
                        style = BoliText.caption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }

        if (streakDays != null) {
            KidsChip(
                emoji = "",
                label = "$streakDays",
                container = Color.White,
                lip = StageLip,
                contentColor = BoliTextPrimaryLight,
                leading = {
                    com.openpaperlabs.bolimoli.ui.theme.FlameIcon(
                        tint = StreakLip,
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

        if (title == null) Spacer(modifier = Modifier.weight(1f))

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
    profileItem: String = "",
    learningLanguageName: String,
    learningLanguageId: String,
    onLearningLanguageChange: (String) -> Unit = {},
    interfaceLanguageTag: String = "",
    onInterfaceLanguageChange: (String) -> Unit = {},
    /** Sections the pack of this language does not have. */
    hiddenScreens: Set<AppScreen> = emptySet(),
    onNavigate: (AppScreen) -> Unit
) {
    val highlighted = AppMenu.highlightFor(currentScreen)
    var expandedId by remember { mutableStateOf(AppMenu.sectionIdFor(currentScreen)) }
    var showInterfaceLanguageDialog by remember { mutableStateOf(false) }
    var showLearningLanguageDialog by remember { mutableStateOf(false) }
    val labels = LocalPackLabels.current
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
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = KidsTamil,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp)
            )

            if (profileName != null) {
                Row(
                    modifier = Modifier.padding(start = 28.dp, end = 28.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    profileAvatar?.let { AvatarBadge(it, 32.dp, item = profileItem) }
                    Text(profileName, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                MenuRow(
                    icon = StopIcon.LearningLanguage,
                    title = stringResource(R.string.ui_learning_language),
                    detail = learningLanguageName,
                    onClick = { showLearningLanguageDialog = true }
                )
                MenuRow(
                    icon = StopIcon.InterfaceLanguage,
                    title = stringResource(R.string.ui_interface_language),
                    detail = interfaceLanguageName(interfaceLanguageTag),
                    onClick = { showInterfaceLanguageDialog = true }
                )
            }

            val showInterfaceLine = needsInterfaceLine()
            MenuRow(
                icon = AppMenu.iconFor(AppMenu.home.screen, labels),
                title = labels.menu(AppMenu.home.label.key),
                detail = stringResource(AppMenu.home.titleRes).takeIf { showInterfaceLine },
                selected = highlighted == AppMenu.home.screen,
                onClick = { onNavigate(AppMenu.home.screen) }
            )

            AppMenu.sections.forEach { section ->
                val expanded = expandedId == section.id
                val sectionTitle = stringResource(section.titleRes)
                MenuRow(
                    icon = section.icon,
                    title = labels.menu(section.label.key),
                    detail = sectionTitle.takeIf { showInterfaceLine },
                    onClick = { expandedId = if (expanded) null else section.id },
                    trailing = {
                        val action = stringResource(if (expanded) R.string.ui_collapse else R.string.ui_expand)
                        Icon(
                            imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            contentDescription = "$action $sectionTitle",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                )
                AnimatedVisibility(visible = expanded) {
                    Column {
                        section.items.filterNot { it.screen in hiddenScreens }.forEach { item ->
                            MenuRow(
                                icon = AppMenu.iconFor(item.screen, labels),
                                title = labels.menu(item.label.key),
                                detail = stringResource(item.titleRes).takeIf { showInterfaceLine },
                                selected = highlighted == item.screen,
                                nested = true,
                                onClick = { onNavigate(item.screen) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showLearningLanguageDialog) {
        LanguagePickerDialog(
            title = stringResource(R.string.ui_learning_language),
            options = learningLanguageOptions(),
            selectedTag = learningLanguageId,
            onDismiss = { showLearningLanguageDialog = false },
            onSelect = {
                showLearningLanguageDialog = false
                onLearningLanguageChange(it)
            },
            showOffline = true
        )
    }

    if (showInterfaceLanguageDialog) {
        LanguagePickerDialog(
            title = stringResource(R.string.ui_interface_language),
            options = interfaceLanguageOptions,
            selectedTag = interfaceLanguageTag.ifBlank { "en" },
            onDismiss = { showInterfaceLanguageDialog = false },
            onSelect = {
                showInterfaceLanguageDialog = false
                onInterfaceLanguageChange(it)
            }
        )
    }
}

/**
 * Every row of the menu, so icons, text and heights line up whatever the row does.
 * [nested] rows belong to the open section above them and sit a step further in.
 */
@Composable
private fun MenuRow(
    icon: StopIcon,
    title: String,
    detail: String?,
    onClick: () -> Unit,
    selected: Boolean = false,
    nested: Boolean = false,
    trailing: (@Composable () -> Unit)? = null
) {
    NavigationDrawerItem(
        icon = {
            Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                StopGlyph(icon, tint = BoliPurple, size = 26.dp)
            }
        },
        label = {
            Column {
                Text(
                    title,
                    fontSize = 16.sp,
                    fontWeight = if (nested) FontWeight.Medium else FontWeight.Bold,
                    fontFamily = KidsTamil,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (detail != null) {
                    Text(
                        detail,
                        fontSize = 14.sp,
                        fontFamily = KidsTamil,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        badge = trailing,
        selected = selected,
        onClick = onClick,
        modifier = Modifier
            .padding(start = if (nested) 32.dp else 12.dp, end = 12.dp)
            .heightIn(min = 56.dp)
    )
}

/** Shown when the phone has no voice for the learning language. Tapping it opens the phone's voice download. */
@Composable
fun NoVoiceNote(languageName: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .background(TryAgainContainer, RoundedCornerShape(12.dp))
            .clickable(role = Role.Button) { openVoiceInstall(context) }
            .heightIn(min = 56.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.ui_no_voice, languageName), style = BoliText.caption, color = TryAgainInk)
        Text(
            stringResource(R.string.ui_add_voice),
            style = BoliText.caption,
            fontWeight = FontWeight.Bold,
            textDecoration = TextDecoration.Underline,
            color = TryAgainInk
        )
    }
}

/** The speech engine's own download screen, or the phone's speech settings where it has none. */
private fun openVoiceInstall(context: Context) {
    listOf(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA, "com.android.settings.TTS_SETTINGS").any { action ->
        runCatching { context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
    }
}
