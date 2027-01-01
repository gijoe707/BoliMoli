package com.openpaperlabs.bolimoli.core.curriculum

import com.openpaperlabs.bolimoli.core.text.TamilLetterType
import com.openpaperlabs.bolimoli.core.text.TamilTextSegmenter
import org.junit.Assert.assertEquals
import org.junit.Test

class TamilGranthaTest {
    @Test
    fun `ksha is one Grantha letter with every sign`() {
        mapOf("க்ஷ" to "அ", "க்ஷா" to "ஆ", "க்ஷி" to "இ", "க்ஷ்" to null).forEach { (text, vowel) ->
            val letters = TamilTextSegmenter.segmentGraphemes(text)
            assertEquals(text, 1, letters.size)
            assertEquals(text, TamilLetterType.GRANTHA, letters[0].type)
            if (vowel != null) assertEquals(text, vowel, letters[0].vowelSign)
        }
    }

    @Test
    fun `a pulli k before another letter stays apart`() {
        assertEquals(listOf("ப", "க்", "க", "ம்"), TamilTextSegmenter.segmentGraphemes("பக்கம்").map { it.text })
    }
}
