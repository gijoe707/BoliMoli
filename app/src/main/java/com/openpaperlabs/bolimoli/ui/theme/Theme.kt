package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val LightColorScheme = lightColorScheme(
    primary = BoliPurple,
    onPrimary = BoliSurfaceLight,
    primaryContainer = BoliPurpleContainer,
    onPrimaryContainer = BoliPurpleDark,
    secondary = BoliPurple,
    onSecondary = BoliSurfaceLight,
    secondaryContainer = BoliPurpleContainer,
    onSecondaryContainer = BoliPurpleDark,
    tertiary = BoliPurple,
    onTertiary = BoliSurfaceLight,
    tertiaryContainer = BoliPurpleContainer,
    onTertiaryContainer = BoliPurpleDark,
    background = SkyBottom,
    onBackground = BoliTextPrimaryLight,
    surface = BoliSurfaceLight,
    onSurface = BoliTextPrimaryLight,
    surfaceVariant = BoliChipIdle,
    // The drawer, menus and dialogs: Material's own greys would not match the app
    surfaceContainerLowest = BoliSurfaceLight,
    surfaceContainerLow = SkyBottom,
    surfaceContainer = BoliSurfaceLight,
    surfaceContainerHigh = BoliSurfaceLight,
    surfaceContainerHighest = BoliChipIdle,
    onSurfaceVariant = BoliTextSecondaryLight,
    outline = BoliFieldBorder,
    error = BoliError,
    errorContainer = BoliErrorContainer,
    onError = BoliSurfaceLight,
    onErrorContainer = BoliDangerDark
)

private val DarkColorScheme = darkColorScheme(
    primary = BoliPurpleContainer,
    onPrimary = BoliPurpleDark,
    primaryContainer = BoliPurpleContainerDark,
    onPrimaryContainer = BoliPurpleContainer,
    secondary = BoliConsonantContainer,
    secondaryContainer = BoliConsonantText,
    background = BoliBackgroundDark,
    onBackground = BoliTextPrimaryDark,
    surface = BoliSurfaceDark,
    onSurface = BoliTextPrimaryDark,
    surfaceVariant = BoliSurfaceDark,
    onSurfaceVariant = BoliTextSecondaryDark,
    error = BoliError,
    errorContainer = BoliErrorContainer,
    onError = BoliSurfaceLight,
    onErrorContainer = BoliErrorContainer
)

@Composable
fun BoliMoliTheme(
    // Child screens stay light even if the phone is in dark mode.
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // Dynamic color stays off (one kids palette). The parameter remains so call sites compile.
    if (dynamicColor) Unit
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography
    ) {
        CompositionLocalProvider(LocalContentColor provides colorScheme.onBackground) {
            ProvideMotionSetting(content)
        }
    }
}
