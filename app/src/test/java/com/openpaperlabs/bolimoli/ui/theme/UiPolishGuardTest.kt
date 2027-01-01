package com.openpaperlabs.bolimoli.ui.theme

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.pow

class UiPolishGuardTest {
    private fun projectRoot(): File {
        val dir = File(System.getProperty("user.dir"))
        return if (dir.name == "app") dir.parentFile else dir
    }

    @Test
    fun colorLiteralsStayInTheThemeOrTheAllowList() {
        val root = projectRoot()
        val source = File(root, "app/src/main/java")
        val allow = File(source, "com/openpaperlabs/bolimoli/ui/theme/color-allowlist.txt")
            .readLines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .toSet()
        val offenders = ArrayList<String>()
        source.walkTopDown().filter { it.extension == "kt" }.forEach { file ->
            val relative = file.relativeTo(source).path.replace('\\', '/')
            if (relative.contains("/ui/theme/") || relative in allow) return@forEach
            if (file.readText().contains("Color(0x")) offenders += relative
        }
        assertTrue("Color(0x outside ui/theme: $offenders", offenders.isEmpty())
    }

    @Test
    fun declaredPairsMeetContrast() {
        val color = File(projectRoot(), "app/src/main/java/com/openpaperlabs/bolimoli/ui/theme/Color.kt").readText()
        fun hex(name: String): Long {
            val match = Regex("val $name = Color\\(0x([0-9A-Fa-f]+)\\)").find(color)
            check(match != null) { "missing $name" }
            return match.groupValues[1].toLong(16)
        }
        val pairs = listOf(
            Triple("ink on sky", hex("BoliTextPrimaryLight"), hex("SkyTop")),
            Triple("secondary on sky", hex("BoliTextSecondaryLight"), hex("SkyBottom")),
            Triple("white on brand", 0xFFFFFFFF, hex("BoliPurple")),
            Triple("ink on card", hex("BoliTextPrimaryLight"), hex("BoliSurfaceLight")),
            Triple("disabled ink", hex("DisabledInk"), hex("DisabledFace")),
            Triple("try again ink", hex("TryAgainInk"), hex("TryAgainContainer")),
            Triple("correct ink", hex("BoliTextPrimaryLight"), hex("BoliSuccessContainer")),
            Triple("white on glossy brand", 0xFFFFFFFF, glossy(hex("BoliPurple"))),
            Triple("white on glossy green", 0xFFFFFFFF, glossy(hex("BoliSuccessInk"))),
            Triple("green text on card", hex("BoliSuccessInk"), 0xFFFFFFFF),
            Triple("green text on its container", hex("BoliSuccessInk"), hex("BoliSuccessContainer")),
            Triple("green text on a read word", hex("BoliSuccessInk"), 0xFFE3F5E5),
            Triple("green text on sky", hex("BoliSuccessInk"), hex("SkyTop")),
            Triple("secondary on the top of the sky", hex("BoliTextSecondaryLight"), hex("SkyTop")),
            Triple("secondary on ribbon", hex("BoliTextSecondaryLight"), hex("BoliChipIdle")),
            Triple("brand on card", hex("BoliPurple"), 0xFFFFFFFF),
            Triple("brand on its container", hex("BoliPurple"), hex("BoliPurpleContainer")),
            Triple("ink on finished stop", hex("BoliTextPrimaryLight"), hex("BoliSuccess")),
            Triple("ink on star gold", hex("BoliStarInk"), hex("BoliStarGold")),
            Triple("try again ink on amber", hex("TryAgainInk"), hex("TryAgainAmber")),
            Triple("white on listening", 0xFFFFFFFF, hex("BoliError")),
            Triple("secondary on the rainy sky", hex("BoliTextSecondaryLight"), hex("SkyMonsoonTop")),
            Triple("secondary on the lantern sky", hex("BoliTextSecondaryLight"), hex("SkyLanternTop")),
            Triple("secondary on the harvest sky", hex("BoliTextSecondaryLight"), hex("SkyHarvestTop")),
            Triple("green text on the rainy sky", hex("BoliSuccessInk"), hex("SkyMonsoonTop"))
        )
        pairs.forEach { (name, fg, bg) ->
            val ratio = contrast(fg, bg)
            assertTrue("$name contrast $ratio", ratio >= 4.5)
        }
        // Icons and edges that carry meaning
        val shapes = listOf(
            Triple("text box edge on white", hex("BoliFieldBorder"), 0xFFFFFFFF),
            Triple("text box edge on sky", hex("BoliFieldBorder"), hex("SkyTop")),
            Triple("star rim on white", hex("StarEdge"), 0xFFFFFFFF),
            Triple("star on finished stop", hex("BoliStarGold"), hex("BoliSuccessInk")),
            Triple("empty star on finished stop", hex("BoliSuccessContainer"), hex("BoliSuccessInk")),
            Triple("flame on white", hex("StreakLip"), 0xFFFFFFFF)
        )
        shapes.forEach { (name, fg, bg) ->
            val ratio = contrast(fg, bg)
            assertTrue("$name contrast $ratio", ratio >= 3.0)
        }
    }

    /** Two fonts with the same axis value: the second one is drawn in its thinnest weight. See Type.kt. */
    @Test
    fun everyFontWeightHasItsOwnAxisValue() {
        val type = File(projectRoot(), "app/src/main/java/com/openpaperlabs/bolimoli/ui/theme/Type.kt").readText()
        val axes = Regex("(?:nunito|notoTamil|baloo)\\(FontWeight\\.\\w+, (\\d+)\\)")
            .findAll(type).map { it.groupValues[1] }.toList()
        assertTrue("No fonts found", axes.isNotEmpty())
        assertTrue("Repeated axis value: $axes", axes.size == axes.toSet().size)
    }

    @Test
    fun childScreensHaveNoTinyText() {
        val source = File(projectRoot(), "app/src/main/java/com/openpaperlabs/bolimoli")
        val offenders = source.walkTopDown()
            .filter { it.extension == "kt" }
            .map { it.relativeTo(source).path.replace('\\', '/') to it.readText() }
            .filter { (path, _) -> !path.startsWith("feature/parent/") && !path.startsWith("feature/licenses/") }
            .filter { (_, text) -> Regex("(?<![\\d.])(\\d|1[0-3])\\.sp\\b").containsMatchIn(text) }
            .map { it.first }
            .toList()
        assertTrue("Text under 14sp on a child screen: $offenders", offenders.isEmpty())
    }

    /** One scale, so screens cannot drift apart again. The large sizes are for single letters. */
    @Test
    fun textSizesStayOnTheScale() {
        val scale = setOf("12", "14", "16", "18", "20", "24", "28", "32", "40", "48", "64", "72", "80", "96")
        val source = File(projectRoot(), "app/src/main/java/com/openpaperlabs/bolimoli")
        val offenders = source.walkTopDown()
            .filter { it.extension == "kt" }
            .flatMap { file ->
                Regex("fontSize = ([0-9.]+)\\.sp").findAll(file.readText())
                    .map { it.groupValues[1] }
                    .filterNot { it in scale }
                    .map { "${file.name}: $it" }
            }
            .toList()
        assertTrue("Text sizes off the scale: $offenders", offenders.isEmpty())
    }

    /** [face] under the brightest part of the gloss that every raised control has. */
    private fun glossy(face: Long): Long = listOf(16, 8, 0).fold(0xFFL) { color, shift ->
        val channel = ((face shr shift) and 0xFF).toDouble()
        (color shl 8) or (channel + (255 - channel) * GLOSS_ALPHA).toLong()
    }

    private fun contrast(foreground: Long, background: Long): Double {
        val lighter = maxOf(luminance(foreground), luminance(background))
        val darker = minOf(luminance(foreground), luminance(background))
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun luminance(argb: Long): Double {
        fun channel(shift: Int): Double {
            val value = ((argb shr shift) and 0xFF).toDouble() / 255.0
            return if (value <= 0.03928) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }
}
