package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import com.openpaperlabs.bolimoli.R

private val Ink = Color(0xFF2B2140)
private val White = Color(0xFFFFFFFF)
private val Pink = Color(0xFFF7A8B8)

/** One drawn animal on a 100 x 100 field, over a pastel disc. */
private class Badge(val name: Int, val disc: Color, val draw: DrawScope.() -> Unit)

/**
 * A profile's picture. A profile saves the emoji it was made with, and that stays its id, so older profiles keep
 * their animal. An id with no drawing is shown as it is.
 */
@Composable
fun AvatarBadge(avatar: String, size: Dp, modifier: Modifier = Modifier, item: String = "") {
    val badge = badges[avatar]
    if (badge == null) {
        Text(avatar, fontSize = with(LocalDensity.current) { (size * 0.6f).toSp() }, modifier = modifier)
        return
    }
    val name = stringResource(badge.name)
    Canvas(modifier.size(size).clearAndSetSemantics { contentDescription = name }) {
        scale(this.size.width / 100f, this.size.height / 100f, pivot = Offset.Zero) {
            drawCircle(badge.disc, 50f, Offset(50f, 50f))
            badge.draw(this)
            drawItem(item)
        }
    }
}

private fun DrawScope.dot(color: Color, x: Float, y: Float, r: Float) = drawCircle(color, r, Offset(x, y))

private fun DrawScope.oval(color: Color, x: Float, y: Float, w: Float, h: Float) =
    drawOval(color, Offset(x - w / 2, y - h / 2), Size(w, h))

private fun DrawScope.triangle(color: Color, ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float) =
    drawPath(Path().apply { moveTo(ax, ay); lineTo(bx, by); lineTo(cx, cy); close() }, color)

private fun DrawScope.line(color: Color, ax: Float, ay: Float, bx: Float, by: Float, width: Float) =
    drawLine(color, Offset(ax, ay), Offset(bx, by), width, StrokeCap.Round)

private fun DrawScope.drawItem(item: String) {
    val gold = Color(0xFFFFC531)
    val red = Color(0xFFE4506A)
    val blue = Color(0xFF3B6FE0)
    when (item) {
        "bow" -> {
            triangle(red, 50f, 86f, 32f, 76f, 32f, 96f)
            triangle(red, 50f, 86f, 68f, 76f, 68f, 96f)
            dot(gold, 50f, 86f, 6f)
        }
        "flower" -> {
            for (i in 0 until 5) {
                val a = i * 2 * Math.PI / 5
                dot(Pink, 75f + 9f * kotlin.math.cos(a).toFloat(), 27f + 9f * kotlin.math.sin(a).toFloat(), 7f)
            }
            dot(gold, 75f, 27f, 6f)
        }
        "cap" -> {
            drawArc(blue, 180f, 180f, useCenter = true, topLeft = Offset(28f, 10f), size = Size(44f, 40f))
            line(blue, 40f, 30f, 82f, 30f, 7f)
            dot(gold, 50f, 11f, 4f)
        }
        "glasses" -> {
            for (x in listOf(36f, 64f)) drawCircle(Ink, 11f, Offset(x, 52f), style = Stroke(3f))
            line(Ink, 47f, 51f, 53f, 51f, 3f)
        }
        "crown" -> {
            drawPath(
                Path().apply {
                    moveTo(29f, 31f); lineTo(26f, 8f); lineTo(39f, 19f); lineTo(50f, 4f)
                    lineTo(61f, 19f); lineTo(74f, 8f); lineTo(71f, 31f); close()
                },
                gold
            )
            dot(red, 50f, 22f, 4f)
        }
    }
}

private fun DrawScope.eyes(y: Float = 52f, apart: Float = 13f) {
    for (x in listOf(50f - apart, 50f + apart)) {
        dot(Ink, x, y, 4.5f)
        dot(White, x + 1.5f, y - 1.5f, 1.5f)
    }
}

private fun DrawScope.muzzle(nose: Color = Ink) {
    oval(White, 50f, 69f, 28f, 20f)
    oval(nose, 50f, 64f, 11f, 8f)
    line(Ink, 50f, 68f, 50f, 73f, 1.8f)
    line(Ink, 50f, 73f, 45f, 76f, 1.8f)
    line(Ink, 50f, 73f, 55f, 76f, 1.8f)
}

private val badges: Map<String, Badge> = mapOf(
    "🦁" to Badge(R.string.ui_avatar_lion, Color(0xFFFFF1CF)) {
        for (i in 0 until 12) {
            val a = i * Math.PI / 6
            dot(Color(0xFFC4650A), 50f + 30f * kotlin.math.cos(a).toFloat(), 55f + 30f * kotlin.math.sin(a).toFloat(), 11f)
        }
        dot(Color(0xFFC4650A), 50f, 55f, 32f)
        dot(Color(0xFFFFC85C), 31f, 34f, 8f)
        dot(Color(0xFFFFC85C), 69f, 34f, 8f)
        dot(Color(0xFFFFC85C), 50f, 56f, 27f)
        eyes()
        muzzle()
    },
    "🐯" to Badge(R.string.ui_avatar_tiger, Color(0xFFFFE4D6)) {
        val fur = Color(0xFFFF9B3D)
        dot(fur, 27f, 31f, 12f)
        dot(fur, 73f, 31f, 12f)
        dot(Pink, 27f, 31f, 6f)
        dot(Pink, 73f, 31f, 6f)
        oval(fur, 50f, 56f, 68f, 62f)
        line(Ink, 50f, 27f, 50f, 38f, 4f)
        line(Ink, 39f, 29f, 42f, 38f, 4f)
        line(Ink, 61f, 29f, 58f, 38f, 4f)
        line(Ink, 18f, 54f, 27f, 56f, 4f)
        line(Ink, 20f, 67f, 29f, 65f, 4f)
        line(Ink, 82f, 54f, 73f, 56f, 4f)
        line(Ink, 80f, 67f, 71f, 65f, 4f)
        eyes()
        muzzle(Color(0xFFD4532A))
    },
    "🐼" to Badge(R.string.ui_avatar_panda, Color(0xFFD7F1FF)) {
        dot(Ink, 25f, 31f, 13f)
        dot(Ink, 75f, 31f, 13f)
        oval(White, 50f, 57f, 68f, 62f)
        oval(Ink, 36f, 53f, 19f, 23f)
        oval(Ink, 64f, 53f, 19f, 23f)
        dot(White, 37f, 52f, 4.5f)
        dot(White, 63f, 52f, 4.5f)
        dot(Ink, 38f, 53f, 2.5f)
        dot(Ink, 62f, 53f, 2.5f)
        muzzle()
    },
    "🦊" to Badge(R.string.ui_avatar_fox, Color(0xFFE4DBFF)) {
        val fur = Color(0xFFE8631E)
        triangle(fur, 16f, 14f, 44f, 36f, 18f, 52f)
        triangle(fur, 84f, 14f, 56f, 36f, 82f, 52f)
        triangle(Ink, 21f, 22f, 33f, 34f, 22f, 40f)
        triangle(Ink, 79f, 22f, 67f, 34f, 78f, 40f)
        triangle(fur, 14f, 46f, 86f, 46f, 50f, 88f)
        oval(fur, 50f, 48f, 66f, 38f)
        triangle(White, 16f, 51f, 48f, 65f, 47f, 84f)
        triangle(White, 84f, 51f, 52f, 65f, 53f, 84f)
        eyes(y = 50f, apart = 15f)
        oval(Ink, 50f, 82f, 13f, 10f)
    },
    "🐰" to Badge(R.string.ui_avatar_rabbit, Color(0xFFDDF6E8)) {
        val fur = Color(0xFFF1ECF6)
        oval(fur, 37f, 28f, 17f, 44f)
        oval(fur, 63f, 28f, 17f, 44f)
        oval(Pink, 37f, 28f, 8f, 32f)
        oval(Pink, 63f, 28f, 8f, 32f)
        oval(fur, 50f, 63f, 62f, 54f)
        eyes(y = 58f)
        oval(Pink, 50f, 69f, 10f, 7f)
        line(Ink, 50f, 72f, 45f, 77f, 1.8f)
        line(Ink, 50f, 72f, 55f, 77f, 1.8f)
        dot(Pink, 30f, 70f, 5f)
        dot(Pink, 70f, 70f, 5f)
    },
    "🐘" to Badge(R.string.ui_avatar_elephant, Color(0xFFFFE7B8)) {
        val skin = Color(0xFF93A3C4)
        oval(skin, 22f, 48f, 34f, 46f)
        oval(skin, 78f, 48f, 34f, 46f)
        oval(Pink, 22f, 48f, 19f, 30f)
        oval(Pink, 78f, 48f, 19f, 30f)
        oval(skin, 50f, 49f, 48f, 52f)
        val trunk = Path().apply {
            moveTo(50f, 60f)
            quadraticTo(50f, 86f, 64f, 83f)
        }
        drawPath(trunk, skin, style = Stroke(width = 14f, cap = StrokeCap.Round))
        line(White, 39f, 68f, 36f, 77f, 5f)
        line(White, 61f, 68f, 65f, 74f, 5f)
        eyes(y = 46f, apart = 11f)
    },
    "🦜" to Badge(R.string.ui_avatar_parrot, Color(0xFFFFEBEE)) {
        oval(KiliCrest, 50f, 22f, 12f, 22f)
        oval(KiliCrest, 39f, 26f, 10f, 18f)
        oval(KiliFeather, 50f, 58f, 62f, 66f)
        oval(KiliBelly, 50f, 76f, 36f, 26f)
        dot(White, 36f, 47f, 10f)
        dot(White, 64f, 47f, 10f)
        eyes(y = 47f, apart = 13f)
        triangle(KiliBeakLight, 39f, 58f, 61f, 58f, 50f, 78f)
        triangle(KiliBeakDark, 44f, 68f, 56f, 68f, 50f, 78f)
    },
    "🐬" to Badge(R.string.ui_avatar_dolphin, Color(0xFFBFE8FF)) {
        val skin = Color(0xFF4A90D9)
        triangle(skin, 44f, 28f, 66f, 10f, 64f, 34f)
        triangle(skin, 74f, 70f, 95f, 58f, 88f, 86f)
        oval(skin, 52f, 54f, 62f, 52f)
        oval(skin, 22f, 63f, 30f, 14f)
        oval(White, 48f, 69f, 46f, 20f)
        dot(Ink, 40f, 48f, 5f)
        dot(White, 41.5f, 46.5f, 1.6f)
        line(Ink, 11f, 64f, 31f, 66f, 2f)
    }
)
