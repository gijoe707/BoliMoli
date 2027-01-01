package com.openpaperlabs.bolimoli.ui.theme

import com.openpaperlabs.bolimoli.R
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.delay

/** The done mark away from the home path: a white check on a green circle. */
@Composable
fun KidsDoneTick(modifier: Modifier = Modifier, size: Dp = 24.dp) {
    val doneText = stringResource(R.string.ui_done)
    Box(
        modifier = modifier
            .size(size)
            .background(BoliSuccessInk, CircleShape)
            .semantics { contentDescription = doneText },
        contentAlignment = Alignment.Center
    ) {
        CheckIcon(tint = Color.White, modifier = Modifier.size(size * 0.66f))
    }
}

/** How well it went, as three small stars. */
@Composable
fun KidsStarRow(
    stars: Int,
    modifier: Modifier = Modifier,
    starSize: Dp = 18.dp,
    onDark: Boolean = false
) {
    val starsText = stringResource(R.string.ui_stars_of_3, stars)
    Row(
        modifier = modifier.semantics { contentDescription = starsText },
        horizontalArrangement = Arrangement.spacedBy(starSize / 6)
    ) {
        repeat(3) { ScoreStar(filled = it < stars, onDark = onDark, modifier = Modifier.size(starSize)) }
    }
}

/** An earned star is solid gold, a missing one is only an outline, so they differ without colour too. */
@Composable
private fun ScoreStar(filled: Boolean, onDark: Boolean, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val line = size.minDimension * 0.09f
        inset(line / 2f) {
            val star = starPath(size.minDimension)
            if (filled) drawPath(star, BoliStarGold)
            if (!filled || !onDark) {
                val edge = when {
                    filled -> StarEdge
                    onDark -> BoliSuccessContainer
                    else -> BoliFieldBorder
                }
                drawPath(star, edge, style = Stroke(width = line, join = StrokeJoin.Round))
            }
        }
    }
}

/** Dots that fall once from the top of the space to the bottom and are gone at the end. Lay it behind the content. */
@Composable
fun KidsConfetti(modifier: Modifier = Modifier) {
    if (!boliMotionEnabled()) return
    val drops = remember { List(12) { it } }
    BoxWithConstraints(modifier) {
        val width = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val height = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        drops.forEach { index ->
            val fall = remember { Animatable(0f) }
            LaunchedEffect(index) {
                delay(index * 90L)
                fall.animateTo(1f, tween(2400))
            }
            androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
                val x = width * (0.08f + (index * 0.075f) % 0.84f)
                val radius = if (index % 3 == 0) 10.dp.toPx() else 7.dp.toPx()
                // Starts just above the space, ends just below it, and fades over the last quarter
                val y = -radius + fall.value * (height + 2 * radius)
                drawCircle(
                    color = if (index % 2 == 0) BoliStarGold else BoliStreakOrange,
                    radius = radius,
                    center = Offset(x, y),
                    alpha = ((1f - fall.value) * 4f).coerceIn(0f, 1f)
                )
            }
        }
    }
}

@Composable
fun KidsStarCoin(filled: Boolean, modifier: Modifier = Modifier) {
    KidsDepth(
        container = if (filled) BoliStarGold else BoliChipIdle,
        lip = if (filled) StarLip else StageLip,
        circleSize = 64.dp,
        modifier = modifier,
        contentPadding = PaddingValues(0.dp)
    ) {
        StarIcon(
            tint = if (filled) BoliStarInk else BoliTextSecondaryLight,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
fun StarIcon(tint: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        drawPath(starPath(size.minDimension), tint)
    }
}

@Composable
fun FlameIcon(tint: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width
        val h = size.height
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.5f, h * 0.02f)
            cubicTo(w * 0.78f, h * 0.28f, w * 0.92f, h * 0.48f, w * 0.78f, h * 0.72f)
            cubicTo(w * 0.7f, h * 0.9f, w * 0.58f, h * 0.98f, w * 0.5f, h * 0.98f)
            cubicTo(w * 0.28f, h * 0.98f, w * 0.12f, h * 0.78f, w * 0.18f, h * 0.52f)
            cubicTo(w * 0.24f, h * 0.36f, w * 0.32f, h * 0.42f, w * 0.36f, h * 0.28f)
            cubicTo(w * 0.4f, h * 0.16f, w * 0.44f, h * 0.1f, w * 0.5f, h * 0.02f)
            close()
        }
        drawPath(path, tint)
    }
}

@Composable
fun CheckIcon(tint: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.16f, size.height * 0.52f)
            lineTo(size.width * 0.4f, size.height * 0.76f)
            lineTo(size.width * 0.84f, size.height * 0.24f)
        }
        drawPath(path, tint, style = Stroke(width = size.minDimension * 0.16f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
    }
}

@Composable
fun RetryIcon(tint: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val stroke = Stroke(width = size.minDimension * 0.14f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawArc(
            color = tint,
            startAngle = 40f,
            sweepAngle = 280f,
            useCenter = false,
            topLeft = Offset(size.width * 0.18f, size.height * 0.18f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.64f, size.height * 0.64f),
            style = stroke
        )
    }
}

private fun starPath(diameter: Float): androidx.compose.ui.graphics.Path {
    val path = androidx.compose.ui.graphics.Path()
    val cx = diameter / 2f
    val cy = diameter / 2f
    val outer = diameter / 2f
    val inner = outer * 0.42f
    for (i in 0 until 10) {
        val angle = Math.toRadians((-90.0 + i * 36.0))
        val radius = if (i % 2 == 0) outer else inner
        val x = cx + (radius * kotlin.math.cos(angle)).toFloat()
        val y = cy + (radius * kotlin.math.sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
