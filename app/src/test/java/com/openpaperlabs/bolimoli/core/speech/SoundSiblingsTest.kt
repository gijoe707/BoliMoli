package com.openpaperlabs.bolimoli.core.speech

import com.openpaperlabs.bolimoli.core.curriculum.CurriculumRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundSiblingsTest {
    private val units = CurriculumRepository.ALL_UNITS

    private fun peersOf(text: String): List<String> {
        val unit = units.first { it.text == text }
        return SoundSiblings.comparisonPeers(unit, CurriculumRepository.poolFor(unit)).map { it.text }
    }

    @Test
    fun theLetterAndItsLengthTwinAreLeftOut() {
        for ((short, long) in listOf("அ" to "ஆ", "இ" to "ஈ", "உ" to "ஊ", "எ" to "ஏ", "ஒ" to "ஓ", "க" to "கா", "கி" to "கீ")) {
            for ((letter, twin) in listOf(short to long, long to short)) {
                val peers = peersOf(letter)
                assertFalse("$letter against itself", letter in peers)
                assertFalse("$letter against $twin", twin in peers)
                assertTrue("$letter has too few to compare", peers.size >= AcousticSoundMatcher.MIN_PEERS)
            }
        }
    }

    @Test
    fun otherVowelsStay() {
        assertTrue(peersOf("அ").containsAll(listOf("இ", "உ", "எ", "ஐ", "ஒ", "ஔ")))
    }

    @Test
    fun diphthongsHaveNoTwinInThePool() {
        val vowels = CurriculumRepository.poolFor(units.first { it.text == "ஐ" })
        for (letter in listOf("ஐ", "ஔ")) assertEquals(letter, vowels.size - 1, peersOf(letter).size)
    }
}
