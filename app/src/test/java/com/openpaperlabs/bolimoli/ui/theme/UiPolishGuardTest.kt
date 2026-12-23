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
            Triple("correct ink", hex("BoliTextPrimaryLight"), hex("BoliSuccessContainer"))
        )
        pairs.forEach { (name, fg, bg) ->
            val ratio = contrast(fg, bg)
            assertTrue("$name contrast $ratio", ratio >= 4.5)
        }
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
