package com.openpaperlabs.bolimoli.ui.theme

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Best-effort source check. It counts `Text(` calls that are direct children of a
 * `KidsDepth`, `KidsCardBox`, or `KidsStageBox` lambda. It does not understand comments,
 * strings, or `Text` hidden behind a depth-1 `if`. `KidsCard` and `KidsStage` are columns,
 * so two texts there stack instead of overlapping.
 */
class StackedTextGuardTest {
    @Test
    fun boxCardsDoNotHoldTwoDirectTexts() {
        val dir = File(checkNotNull(System.getProperty("user.dir")))
        val root = if (dir.name == "app") checkNotNull(dir.parentFile) else dir
        val source = File(root, "app/src/main/java")
        val offenders = ArrayList<String>()
        source.walkTopDown().filter { it.extension == "kt" }.forEach { file ->
            val text = file.readText()
            val relative = file.relativeTo(source).path.replace('\\', '/')
            for (name in listOf("KidsDepth(", "KidsCardBox(", "KidsStageBox(")) {
                var from = 0
                while (true) {
                    val at = text.indexOf(name, from)
                    if (at < 0) break
                    val count = directTextCount(text, at)
                    if (count != null && count >= 2) {
                        val line = text.substring(0, at).count { it == '\n' } + 1
                        offenders += "$relative:$line ($count Text)"
                    }
                    from = at + name.length
                }
            }
        }
        assertTrue("Box content stacks two texts: $offenders", offenders.isEmpty())
    }

    private fun directTextCount(source: String, callStart: Int): Int? {
        var i = callStart
        var paren = 0
        var started = false
        while (i < source.length) {
            when (source[i]) {
                '(' -> {
                    paren++
                    started = true
                }
                ')' -> {
                    paren--
                    if (started && paren == 0) {
                        var j = i + 1
                        while (j < source.length && source[j].isWhitespace()) j++
                        if (j >= source.length || source[j] != '{') return null
                        return textsAtDepthOne(source, j)
                    }
                }
            }
            i++
        }
        return null
    }

    private fun textsAtDepthOne(source: String, openBrace: Int): Int {
        var depth = 0
        var count = 0
        var i = openBrace
        while (i < source.length) {
            when (source[i]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return count
                }
                else -> if (depth == 1 && source.startsWith("Text(", i)) count++
            }
            i++
        }
        return count
    }
}
