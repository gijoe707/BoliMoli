package com.openpaperlabs.bolimoli.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Lets a screen pop an inner level (a story, a word list, a pasted text) through the
 * single top-bar back and the system back, instead of drawing a second back button.
 */
@Stable
class ChromeBackController {
    var override: (() -> Unit)? by mutableStateOf(null)
}

val LocalChromeBack = staticCompositionLocalOf { ChromeBackController() }

/**
 * While [enabled], the top bar and the system back run [onBack] instead of leaving the screen.
 */
@Composable
fun NestedBackHandler(enabled: Boolean = true, onBack: () -> Unit) {
    val controller = LocalChromeBack.current
    val current by rememberUpdatedState(onBack)
    DisposableEffect(controller, enabled) {
        if (!enabled) return@DisposableEffect onDispose { }
        val action: () -> Unit = { current() }
        controller.override = action
        onDispose {
            if (controller.override === action) controller.override = null
        }
    }
}
