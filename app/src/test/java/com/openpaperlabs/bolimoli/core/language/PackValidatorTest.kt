package com.openpaperlabs.bolimoli.core.language

import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import com.openpaperlabs.bolimoli.content.TestPacks
import org.junit.Before
import org.junit.Test

class PackValidatorTest {
    @Before
    fun readThePacks() = TestPacks.installApp()

    @Test
    fun allBundledLanguagePacksAreAvailableByDefault() {
        assertEquals(LanguageRegistry.installed.keys.toList(), LanguageIds.learningOrder)
        assertEquals(
            listOf("ta", "hi", "te", "kn", "ml", "bn", "mr", "gu", "pa", "or", "as", "ne", "ur", "sa", "kok", "mai",
                "sd", "sat", "mni", "ks", "brx", "doi"),
            LanguageIds.learningOrder
        )
    }

    @Test
    fun validDraftPackPasses() {
        val pack = LanguageRegistry.get("hi")
        assertTrue(PackValidator.validate(pack).isEmpty())
    }

    @Test
    fun missingLocaleFailsClearly() {
        val pack = LanguageRegistry.get("hi").copy(
            speech = SpeechMetadata(ttsLocale = "", sttLocale = "")
        )
        val errors = PackValidator.validate(pack)
        assertTrue(errors.any { it.contains("TTS locale") })
        assertTrue(errors.any { it.contains("STT locale") })
    }
}
