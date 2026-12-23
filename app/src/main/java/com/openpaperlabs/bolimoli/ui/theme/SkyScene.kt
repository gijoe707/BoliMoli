package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** True when [SkyScene] is already painted behind this content, so screens do not stack a second sky. */
val LocalSceneHosted = staticCompositionLocalOf { false }

enum class SkyVariant { Day, Sunrise, Dusk, Quiz, Plain, Parent }

/**
 * Static full-screen scene. Drawing is cached; nothing animates.
 * Hills sit along the bottom. [SkyVariant.Plain] and [SkyVariant.Parent] skip scenery.
 */
@Composable
fun SkyScene(variant: SkyVariant, modifier: Modifier = Modifier) {
    val top = when (variant) {
        SkyVariant.Sunrise -> Color(0xFFFFD7A8)
        SkyVariant.Dusk -> Color(0xFFD9C8FF)
        SkyVariant.Quiz -> Color(0xFFB7E6E2)
        SkyVariant.Parent -> BoliParentCanvas
        SkyVariant.Plain -> SkyMid
        SkyVariant.Day -> SkyTop
    }
    val mid = when (variant) {
        SkyVariant.Sunrise -> Color(0xFFFFE8C6)
        SkyVariant.Dusk -> Color(0xFFE4D4FF)
        SkyVariant.Quiz -> SkyMid
        SkyVariant.Parent -> BoliParentCanvas
        else -> SkyMid
    }
    val bottom = when (variant) {
        SkyVariant.Parent -> BoliParentCanvas
        else -> SkyBottom
    }
    val showScenery = variant != SkyVariant.Plain && variant != SkyVariant.Parent
    Box(
        modifier
            .fillMaxSize()
            .drawWithCache {
                val gradient = Brush.verticalGradient(listOf(top, mid, bottom))
                val sun = when (variant) {
                    SkyVariant.Sunrise -> Color(0xFFFFC83D)
                    SkyVariant.Dusk -> Color(0xFFFFB7D5)
                    else -> Color(0xFFFFF4C4)
                }
                onDrawBehind {
                    drawRect(gradient)
                    if (!showScenery) return@onDrawBehind
                    val sunCenter = Offset(size.width * 0.78f, size.height * 0.16f)
                    drawCircle(sun.copy(alpha = 0.55f), radius = 78.dp.toPx(), center = sunCenter)
                    drawCircle(Color.White.copy(alpha = 0.9f), radius = 36.dp.toPx(), center = sunCenter)
                    val clouds = listOf(0.12f to 0.58f, 0.7f to 0.66f, 0.28f to 0.74f, 0.55f to 0.84f)
                    clouds.forEach { (x, y) ->
                        val c = Offset(size.width * x, size.height * y)
                        drawRoundRect(
                            color = CloudWhite,
                            topLeft = c,
                            size = Size(86.dp.toPx(), 28.dp.toPx()),
                            cornerRadius = CornerRadius(20.dp.toPx())
                        )
                        drawCircle(CloudWhite, 18.dp.toPx(), c + Offset(22.dp.toPx(), 4.dp.toPx()))
                        drawCircle(CloudWhite, 14.dp.toPx(), c + Offset(48.dp.toPx(), 8.dp.toPx()))
                    }
                    val hillY = size.height * 0.82f
                    drawOval(
                        color = HillDark,
                        topLeft = Offset(-size.width * 0.15f, hillY),
                        size = Size(size.width * 0.85f, size.height * 0.32f)
                    )
                    drawOval(
                        color = Grass,
                        topLeft = Offset(size.width * 0.25f, hillY + 18.dp.toPx()),
                        size = Size(size.width * 0.95f, size.height * 0.3f)
                    )
                }
            }
    )
}
