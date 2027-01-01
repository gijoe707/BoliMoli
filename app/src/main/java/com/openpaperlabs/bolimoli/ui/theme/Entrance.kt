package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay

/** 0 to 1 with a little bounce, each time [key] changes. Stays at 1 when motion is off. */
@Composable
private fun entrance(key: Any?, delayMillis: Long): Animatable<Float, *> {
    val moving = boliMotionEnabled()
    val value = remember(key) { Animatable(if (moving) 0f else 1f) }
    LaunchedEffect(key) {
        delay(delayMillis)
        value.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow))
    }
    return value
}

/** Slides new content in from the side. */
@Composable
fun Modifier.slideInOn(key: Any?): Modifier {
    val value = entrance(key, 0)
    return graphicsLayer {
        alpha = value.value.coerceIn(0f, 1f)
        translationX = (1f - value.value) * size.width * 0.12f
    }
}

/** Grows from nothing, after [delayMillis]. */
@Composable
fun Modifier.popIn(delayMillis: Long): Modifier {
    val value = entrance(Unit, delayMillis)
    return graphicsLayer {
        scaleX = value.value
        scaleY = value.value
    }
}
