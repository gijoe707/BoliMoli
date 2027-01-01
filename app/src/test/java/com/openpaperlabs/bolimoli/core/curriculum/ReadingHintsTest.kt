package com.openpaperlabs.bolimoli.core.curriculum

import com.openpaperlabs.bolimoli.content.TestPacks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReadingHintsTest {
    private val units = TestPacks.app("ta").curriculum.units
    private fun id(text: String) = units.first { it.text == text }.id

    @Test
    fun aLearnedLetterFadesAndAWholeLearnedWordHasNoHint() {
        val fresh = ReadingHints(units, emptySet())
        assertEquals(2, fresh.of("ஆடு")!!.split(" ").size)
        assertEquals("·", ReadingHints(units, setOf(id("ஆ"))).of("ஆடு")!!.split(" ").first())
        assertNull(ReadingHints(units, setOf(id("ஆ"), id("டு"))).of("ஆடு"))
        assertNull(fresh.of("abc"))
    }
}
