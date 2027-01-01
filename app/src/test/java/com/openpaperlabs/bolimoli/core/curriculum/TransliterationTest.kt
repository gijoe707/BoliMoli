package com.openpaperlabs.bolimoli.core.curriculum

import com.openpaperlabs.bolimoli.content.TestPacks
import org.junit.Assert.assertEquals
import org.junit.Test

class TransliterationTest {
    @Test
    fun comesFromTheLettersOfThePack() {
        val hindi = TestPacks.app("hi").curriculum
        val ka = hindi.units.first { it.text == "क" }
        assertEquals(ka.transliteration, hindi.transliterationOf("क"))
        // A letter the pack does not teach has none, and neither has a word with one in it
        assertEquals("", hindi.transliterationOf("க"))
        assertEquals("", hindi.transliterationOf(listOf("क", "க")))
    }

    @Test
    fun tamilKeepsTheSoundsOfLettersWithoutALesson() {
        assertEquals("ka", TestPacks.app("ta").curriculum.transliterationOf("க"))
    }
}
