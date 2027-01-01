package com.openpaperlabs.bolimoli.ui.theme

import com.openpaperlabs.bolimoli.core.settings.AppSettings
import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/** False when the phone's "remove animations" setting is on, or animations are off in the app. Read it with [boliMotionEnabled]. */
val LocalMotionEnabled = staticCompositionLocalOf { true }

private fun animationsOn(context: Context): Boolean =
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f

/** Reads the setting once and again only when it changes. */
@Composable
fun ProvideMotionSetting(content: @Composable () -> Unit) {
    val context = LocalContext.current
    var enabled by remember(context) { mutableStateOf(animationsOn(context)) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                enabled = animationsOn(context)
            }
        }
        context.contentResolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), false, observer
        )
        enabled = animationsOn(context)
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }
    CompositionLocalProvider(LocalMotionEnabled provides (enabled && AppSettings.animations), content = content)
}
