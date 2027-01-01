package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition

@Composable
fun boliMotionEnabled(): Boolean = LocalMotionEnabled.current

@Composable
fun Modifier.kidsSky(): Modifier {
    if (LocalSceneHosted.current) return this
    return background(Brush.verticalGradient(listOf(SkyTop, SkyMid, SkyBottom)))
}

@Composable
fun KidsEnter(content: @Composable () -> Unit) {
    val motion = boliMotionEnabled()
    var visible by remember { mutableStateOf(!motion) }
    LaunchedEffect(Unit) { visible = true }
    val density = LocalDensity.current
    val slidePx = with(density) { 12.dp.roundToPx() }
    AnimatedVisibility(
        visible = visible,
        enter = if (motion) {
            fadeIn(tween(280)) + slideInVertically(tween(280)) { slidePx }
        } else {
            EnterTransition.None
        }
    ) {
        content()
    }
}

@Composable
fun Modifier.kidsBob(enabled: Boolean, reach: Dp = 4.dp): Modifier {
    if (!enabled || !boliMotionEnabled()) return this
    val transition = rememberInfiniteTransition(label = "bob")
    val y by transition.animateFloat(
        initialValue = -reach.value,
        targetValue = reach.value,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bobY"
    )
    return this.offset { IntOffset(0, y.dp.roundToPx()) }
}

@Composable
fun Modifier.kidsShake(trigger: Int): Modifier {
    val shift = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger == 0) return@LaunchedEffect
        listOf(6f, -6f, 5f, -3f, 0f).forEach { target ->
            shift.animateTo(target, tween(45))
        }
    }
    val density = LocalDensity.current.density
    return graphicsLayer { translationX = shift.value * density }
}
