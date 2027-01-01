package com.openpaperlabs.bolimoli.core.games

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PartyRulesTest {
    @Test
    fun aChainGoesOnFromTheLastLetterThatHasWords() {
        val words = listOf("பால்", "லட்டு", "படம்", "மரம்")
        assertEquals("ல", PartyRules.chainLetter("பால்", words))
        // Nothing starts with the last letter of படம் but ம, which மரம் does
        assertEquals("ம", PartyRules.chainLetter("படம்", words))
        assertNull(PartyRules.chainLetter("ஊ", words))
        assertEquals(listOf("லட்டு"), PartyRules.chainHints("ல", words, setOf("பால்")))
    }

    @Test
    fun ticketsDifferAndHaveNoRepeats() {
        val tickets = PartyRules.tickets(('a'..'p').map { it.toString() }, 6, 9, 1)
        assertEquals(6, tickets.map { it.toSet() }.toSet().size)
        tickets.forEach { assertEquals(9, it.toSet().size) }
    }

    @Test
    fun aTiltCountsOnceUntilThePhoneIsUprightAgain() {
        val reader = TiltReader()
        assertEquals(Tilt.NONE, reader.read(-9f))
        assertEquals(Tilt.NONE, reader.read(0f))
        assertEquals(Tilt.GUESSED, reader.read(-9f))
        assertEquals(Tilt.NONE, reader.read(-9f))
        assertEquals(Tilt.NONE, reader.read(1f))
        assertEquals(Tilt.PASS, reader.read(8f))
    }
}
