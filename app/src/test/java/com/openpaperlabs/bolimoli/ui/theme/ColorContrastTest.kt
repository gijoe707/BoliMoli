package com.openpaperlabs.bolimoli.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

/** WCAG AA for the pairs that carry text. */
class ColorContrastTest {
    private fun ratio(a: Color, b: Color): Float {
        val (low, high) = listOf(a.luminance(), b.luminance()).sorted()
        return (high + 0.05f) / (low + 0.05f)
    }

    @Test
    fun textPairsReachFourAndAHalf() {
        val white = BoliSurfaceLight
        val pairs = mapOf(
            "primary" to (white to BoliPurple),
            "secondary" to (white to BoliTeal),
            "secondary container" to (BoliTealInk to BoliTealContainer),
            "tertiary" to (white to BoliMarigold),
            "tertiary container" to (BoliMarigoldInk to BoliMarigoldContainer),
            "mastered" to (BoliSuccessInk to BoliMastered),
            "needs practice" to (BoliTextPrimaryLight to BoliNeedsPractice),
            "not started" to (BoliInkSoft to BoliNotStarted),
            "neutral tile" to (BoliInkSoft to BoliNeutralTile)
        )
        pairs.forEach { (name, pair) ->
            val ratio = ratio(pair.first, pair.second)
            assertTrue("$name is $ratio", ratio >= 4.5f)
        }
    }
}
