package com.openpaperlabs.bolimoli.core.language

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class PackJsonParserTest {
    @Test
    fun parsesHindiDraftMetadataAndUnit() {
        val pack = PackJsonParser.parsePackJson(
            """{"schemaVersion":1,"id":"hi","nativeName":"हिन्दी","englishName":"Hindi","script":"Devanagari","direction":"ltr","ttsLocale":"hi-IN","sttLocale":"hi-IN","reviewStatus":"draft","speechRules":{"virama":"्"},"unitCount":49}"""
        )
        assertEquals("hi", pack.id)
        assertEquals("hi-IN", pack.speech.ttsLocale)
        assertEquals("्", pack.speech.virama)
        assertEquals(49, pack.unitCount)
    }

    @Test
    fun parsesNamespacedUnitsInOrder() {
        val units = PackJsonParser.parseUnitsJson(
            """{"schemaVersion":1,"units":[{"id":"hi:unit_v_1","text":"अ","kind":"VOWEL","transliteration":"","difficulty":1},{"id":"hi:unit_v_2","text":"आ","kind":"VOWEL","transliteration":"","difficulty":1}]}"""
        )
        assertEquals(listOf("hi:unit_v_1", "hi:unit_v_2"), units.map { it.id })
        assertEquals(listOf("अ", "आ"), units.map { it.text })
    }

    @Test
    fun allListedPacksContainFiveExerciseActivities() {
        val projectRoot = File(System.getProperty("user.dir") ?: ".").let {
            if (it.name == "app") it.parentFile else it
        }
        val assets = File(projectRoot, "app/src/main/assets/curriculum")
        listOf("ta", "hi", "te", "kn", "ml").forEach { id ->
            val exercises = File(assets, "$id/exercises.json").readText(Charsets.UTF_8)
            val words = File(assets, "$id/words.json").readText(Charsets.UTF_8)
            val stories = File(assets, "$id/stories.json").readText(Charsets.UTF_8)
            val activities = PackJsonParser.parseActivitiesJson(exercises)
            assertEquals(5, activities.size)
            assertEquals(true, PackJsonParser.parseWordsJson(words).isNotEmpty())
            assertEquals(true, PackJsonParser.parseStoriesJson(stories).isNotEmpty())
        }
    }

    @Test
    fun bundledTamilAndHindiUnitsMatchPackMetadataCounts() {
        val projectRoot = File(System.getProperty("user.dir") ?: ".").let {
            if (it.name == "app") it.parentFile else it
        }
        val assets = File(projectRoot, "app/src/main/assets/curriculum")
        listOf("ta" to 247, "hi" to 331, "te" to 403, "kn" to 403, "ml" to 430).forEach { (id, expectedCount) ->
            val packJson = File(assets, "$id/pack.json").readText(Charsets.UTF_8)
            val unitsJson = File(assets, "$id/units.json").readText(Charsets.UTF_8)
            val pack = PackJsonParser.parsePackJson(packJson)
            val units = PackJsonParser.parseUnitsJson(unitsJson)
            assertEquals(expectedCount, pack.unitCount)
            assertEquals(expectedCount, units.size)
            assertEquals(true, units.all { it.id.startsWith("$id:") })
        }
    }
}
