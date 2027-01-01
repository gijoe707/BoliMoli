package com.openpaperlabs.bolimoli.core.speech

import com.openpaperlabs.bolimoli.content.TestPacks
import com.openpaperlabs.bolimoli.core.curriculum.PackCurriculum
import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IsolatedSoundMatchTest {
    private fun units(language: String) = run {
        TestPacks.installApp()
        PackCurriculum(LanguageRegistry.loadPack(language)).units
    }

    @Test
    fun `the bare letter passes in Hindi, Urdu and Tamil`() {
        listOf("hi", "ur", "ta").forEach { language ->
            val unit = units(language).first()
            assertTrue(language, SpeechRecognizerEngine.isIsolatedSoundMatch(listOf(unit.text), unit))
        }
    }

    @Test
    fun `English words do not pass as a bare sound`() {
        listOf("hi", "ur", "ta").forEach { language ->
            val unit = units(language).first()
            assertFalse(language, SpeechRecognizerEngine.isIsolatedSoundMatch(listOf("am", "and", "car"), unit))
        }
    }

    @Test
    fun `a Hindi word does not pass as a bare sound but counts as a word`() {
        val unit = units("hi").first()
        val word = unit.text + "म"
        assertFalse(SpeechRecognizerEngine.isIsolatedSoundMatch(listOf(word), unit))
        assertTrue(SpeechRecognizerEngine.evaluateIsolatedSound(listOf(word), unit) == SoundMatch.WORD_FALLBACK)
    }
}
