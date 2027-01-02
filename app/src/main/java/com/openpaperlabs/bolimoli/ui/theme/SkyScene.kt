package com.openpaperlabs.bolimoli.ui.theme

import com.openpaperlabs.bolimoli.core.premium.Premium
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.openpaperlabs.bolimoli.core.settings.AppSettings

/** True when [SkyScene] is already painted behind this content, so screens do not stack a second sky. */
val LocalSceneHosted = staticCompositionLocalOf { false }

enum class SkyVariant { Day, Sunrise, Dusk, Quiz, Plain, Parent }

/**
 * Full-screen scene: sun, clouds, two ranges of hills, meadow and coconut palms. Only the clouds move, slowly, and
 * they stay still when motion is off.
 * [SkyVariant.Plain] and [SkyVariant.Parent] skip scenery.
 */
@Composable
fun SkyScene(variant: SkyVariant, modifier: Modifier = Modifier) {
    // The chosen sky changes only the everyday one; the others say where the child is
    val theme = if (variant == SkyVariant.Day && Premium.isPlus) SkyTheme.of(AppSettings.sky) else SkyTheme.CLEAR
    val top = when (variant) {
        SkyVariant.Sunrise -> SkySunriseTop
        SkyVariant.Dusk -> SkyDuskTop
        SkyVariant.Quiz -> SkyQuizTop
        SkyVariant.Parent -> BoliParentCanvas
        SkyVariant.Plain -> SkyMid
        SkyVariant.Day -> when (theme) {
            SkyTheme.CLEAR -> SkyTop
            SkyTheme.MONSOON -> SkyMonsoonTop
            SkyTheme.LANTERNS -> SkyLanternTop
            SkyTheme.HARVEST -> SkyHarvestTop
        }
    }
    val mid = when (variant) {
        SkyVariant.Sunrise -> SkySunriseMid
        SkyVariant.Dusk -> SkyDuskMid
        SkyVariant.Quiz -> SkyMid
        SkyVariant.Parent -> BoliParentCanvas
        else -> when (theme) {
            SkyTheme.CLEAR -> SkyMid
            SkyTheme.MONSOON -> SkyMonsoonMid
            SkyTheme.LANTERNS -> SkyLanternMid
            SkyTheme.HARVEST -> SkyHarvestMid
        }
    }
    val bottom = when (variant) {
        SkyVariant.Parent -> BoliParentCanvas
        else -> SkyBottom
    }
    val showScenery = variant != SkyVariant.Plain && variant != SkyVariant.Parent
    // Read only while drawing, so a moving cloud redraws the sky without recomposing anything
    val drift = if (showScenery && boliMotionEnabled()) cloudDrift() else remember { mutableFloatStateOf(0f) }
    Box(
        modifier
            .fillMaxSize()
            .drawWithCache {
                val gradient = Brush.verticalGradient(listOf(top, mid, bottom))
                val sun = when (variant) {
                    SkyVariant.Sunrise -> SunSunrise
                    SkyVariant.Dusk -> SunDusk
                    else -> SunDay
                }
                val w = size.width
                val h = size.height
                val sunCenter = Offset(w * 0.82f, h * 0.11f)
                val glow = Brush.radialGradient(
                    listOf(sun.copy(alpha = 0.85f), sun.copy(alpha = 0f)),
                    center = sunCenter,
                    radius = 110.dp.toPx()
                )
                val hazeRidge = ridge(w, h, h * 0.79f, -26.dp.toPx())
                val farRidge = ridge(w, h, h * 0.83f, 34.dp.toPx())
                val nearMeadow = ridge(w, h, h * 0.91f, -22.dp.toPx())
                // Joining the puffs is costly, so the clouds are shaped once per size
                val unit = 1.dp.toPx()
                val clouds = listOf(
                    cloud(Offset(w * 0.06f, h * 0.09f), unit),
                    cloud(Offset(w * 0.66f, h * 0.34f), unit * 0.75f),
                    cloud(Offset(w * -0.04f, h * 0.55f), unit * 0.85f),
                    cloud(Offset(w * 0.58f, h * 0.70f), unit * 1.1f)
                )
                onDrawBehind {
                    drawRect(gradient)
                    if (!showScenery) return@onDrawBehind
                    drawCircle(glow, radius = 110.dp.toPx(), center = sunCenter)
                    drawCircle(lerp(sun, Color.White, 0.35f), radius = 30.dp.toPx(), center = sunCenter)

                    // Each cloud leaves on the right and comes back on the left
                    val span = w + 110.dp.toPx()
                    clouds.forEach { cloud ->
                        val left = cloud.getBounds().left
                        val moved = (left + 100.dp.toPx() + drift.value * span).mod(span) - 100.dp.toPx()
                        translate(left = moved - left) { drawPath(cloud, CloudWhite) }
                    }

                    drawPath(hazeRidge, lerp(HillDark, bottom, 0.65f))
                    drawPath(farRidge, lerp(HillDark, bottom, 0.35f))
                    palm(Offset(w * 0.07f, h * 0.90f), 108.dp.toPx(), lean = 16.dp.toPx())
                    palm(Offset(w * 0.93f, h * 0.89f), 84.dp.toPx(), lean = -14.dp.toPx())
                    drawPath(nearMeadow, Grass)
                    if (theme == SkyTheme.MONSOON) rain(drift.value)
                    if (theme == SkyTheme.LANTERNS) lanterns()
                }
            }
    )
}

/** Slanting drops, which fall while the clouds move. */
private fun DrawScope.rain(time: Float) {
    val fall = (time * 160f) % 1f
    val length = 10.dp.toPx()
    for (i in 0 until 60) {
        val x = size.width * ((i * 0.618f) % 1f)
        val y = size.height * (((i * 0.377f) + fall) % 1f)
        drawLine(RainDrop, Offset(x, y), Offset(x - length * 0.3f, y + length), 2.dp.toPx(), StrokeCap.Round)
    }
}

/** A string of paper lanterns along the top. */
private fun DrawScope.lanterns() {
    val r = 11.dp.toPx()
    for (i in 0 until 6) {
        val x = size.width * (i + 0.5f) / 6f
        val y = (if (i % 2 == 0) 34 else 52).dp.toPx()
        drawLine(LanternCap, Offset(x, 0f), Offset(x, y - r), 1.5.dp.toPx())
        drawCircle(LanternGlow, r, Offset(x, y))
        drawLine(LanternCap, Offset(x - r / 2, y - r), Offset(x + r / 2, y - r), 3.dp.toPx(), StrokeCap.Round)
        drawLine(LanternCap, Offset(x - r / 2, y + r), Offset(x + r / 2, y + r), 3.dp.toPx(), StrokeCap.Round)
    }
}

/** How far the clouds have crossed the sky, from 0 to 1, over four minutes. */
@Composable
private fun cloudDrift(): State<Float> = rememberInfiniteTransition(label = "sky").animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(240_000, easing = LinearEasing), RepeatMode.Restart),
    label = "clouds"
)

/** A rolling hill line that closes along the bottom edge. */
private fun ridge(w: Float, h: Float, baseline: Float, swell: Float): Path = Path().apply {
    moveTo(0f, baseline)
    cubicTo(w * 0.2f, baseline - swell, w * 0.35f, baseline - swell, w * 0.52f, baseline)
    cubicTo(w * 0.7f, baseline + swell, w * 0.86f, baseline - swell, w, baseline - swell * 0.4f)
    lineTo(w, h)
    lineTo(0f, h)
    close()
}

/** One path, so the translucent puffs do not show darker overlaps. */
private fun cloud(at: Offset, u: Float): Path {
    val base = Path().apply {
        addRoundRect(RoundRect(at.x, at.y + 14 * u, at.x + 92 * u, at.y + 40 * u, CornerRadius(13 * u)))
    }
    val small = Path().apply { addOval(Rect(at + Offset(32 * u, 16 * u), 18 * u)) }
    val big = Path().apply { addOval(Rect(at + Offset(56 * u, 14 * u), 14 * u)) }
    val puffs = Path().apply { op(small, big, androidx.compose.ui.graphics.PathOperation.Union) }
    val shape = Path().apply { op(base, puffs, androidx.compose.ui.graphics.PathOperation.Union) }
    return shape
}

private fun DrawScope.palm(foot: Offset, height: Float, lean: Float) {
    val crown = Offset(foot.x + lean, foot.y - height)
    val trunk = Path().apply {
        moveTo(foot.x, foot.y)
        quadraticTo(foot.x, foot.y - height * 0.55f, crown.x, crown.y)
    }
    drawPath(trunk, RoadEdge, style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round))
    val reach = height * 0.42f
    listOf(-1f to -0.35f, -0.9f to 0.25f, -0.25f to -0.75f, 0.45f to -0.7f, 1f to -0.25f, 0.85f to 0.35f)
        .forEach { (dx, dy) ->
            val tip = crown + Offset(dx * reach, dy * reach)
            val leaf = Path().apply {
                moveTo(crown.x, crown.y)
                quadraticTo(crown.x + dx * reach * 0.5f, crown.y + dy * reach - reach * 0.4f, tip.x, tip.y)
                quadraticTo(crown.x + dx * reach * 0.5f, crown.y + dy * reach * 0.4f, crown.x, crown.y)
                close()
            }
            drawPath(leaf, HillDark)
        }
    drawCircle(StreakLip, 5.dp.toPx(), crown + Offset(-4.dp.toPx(), 5.dp.toPx()))
    drawCircle(StreakLip, 5.dp.toPx(), crown + Offset(5.dp.toPx(), 5.dp.toPx()))
}
