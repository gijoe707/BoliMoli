package com.openpaperlabs.bolimoli.ui

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The interface language can only reach text that is in the resources, in every language that promises it. */
class InterfaceLanguageTest {
    private val main = listOf(File("src/main"), File("app/src/main")).first { it.exists() }
    private val entry = Regex("<string name=\"(\\w+)\"([^>]*)>(.*?)</string>", RegexOption.DOT_MATCHES_ALL)
    /** Every resource folder with texts; each one is offered in the menu. */
    private val languages = File(main, "res").listFiles { f -> File(f, "strings.xml").exists() }.orEmpty()
        .map { it.name.removePrefix("values").removePrefix("-") }.filter { it.isNotEmpty() }
    private val placeholder = Regex("%(?:\\d\\$)?[ds]")

    /**
     * Languages that show the newest texts (strings_added.xml) in English until someone who writes them has
     * translated those. Listed rather than guessed at; see docs/review/interface-pending.md.
     */
    private val awaitingTranslation = setOf("sa", "b+kok", "b+mai", "b+sat", "b+brx", "b+doi", "ks", "b+mni", "sd")

    private fun newStrings() = File(main, "res/values/strings_added.xml").takeIf { it.exists() }
        ?.let { file -> entry.findAll(file.readText()).map { it.groupValues[1] }.toSet() }.orEmpty()

    private fun strings(folder: String): Map<String, String> =
        File(main, "res/$folder").listFiles { f -> f.name.startsWith("strings") }.orEmpty()
            .flatMap { entry.findAll(it.readText()).toList() }
            .filterNot { "translatable=\"false\"" in it.groupValues[2] }
            .associate { it.groupValues[1] to it.groupValues[3] }

    @Test
    fun everyOfferedLanguageTranslatesEveryText() {
        val english = strings("values")
        val offered = Regex("android:name=\"([\\w-]+)\"").findAll(File(main, "res/xml/locales_config.xml").readText())
            .map { it.groupValues[1] }.filter { it != "en" }.toSet()
        assertEquals(offered, languages.map { it.removePrefix("b+") }.toSet())
        for (language in languages) {
            val excused = if (language in awaitingTranslation) newStrings() else emptySet()
            assertEquals(language, emptySet<String>(), english.keys - strings("values-$language").keys - excused)
        }
    }

    @Test
    fun translationsKeepThePlaceholdersAndAreNotEnglishCopies() {
        val english = strings("values")
        for (language in languages) {
            strings("values-$language").forEach { (key, text) ->
                val base = english.getValue(key)
                assertEquals("$language $key", placeholders(base), placeholders(text))
                if (Regex("[A-Za-z]{3,}").containsMatchIn(base)) assertTrue("$language $key is still English", text != base)
            }
        }
    }

    @Test
    fun screensHaveNoTextOfTheirOwn() {
        val shown = Regex("""(?:text|label|contentDescription|stateDescription|speechStatusText) = "([^"]*)"|\bText\(\s*"([^"]*)"""")
        val found = listOf("feature", "ui").flatMap { File(main, "java/com/openpaperlabs/bolimoli/$it").walkTopDown() }
            .filter { it.extension == "kt" }
            .flatMap { file ->
                shown.findAll(file.readText())
                    .map { it.groupValues[1] + it.groupValues[2] }
                    .filter { Regex("[A-Za-z]{3,}").containsMatchIn(it.replace(Regex("\\$\\{[^}]*\\}|\\$\\w+"), "")) }
                    .map { "${file.name}: $it" }
            }
        // Animation names are for the tooling, never on screen
        assertEquals(emptyList<String>(), found.filterNot { Regex(": [a-z]\\S*$").containsMatchIn(it) })
    }

    private fun placeholders(text: String) = placeholder.findAll(text).map { it.value }.sorted().toList()
}
