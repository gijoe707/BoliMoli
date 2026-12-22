package com.openpaperlabs.bolimoli.core.language

import org.junit.Assert.assertTrue
import org.junit.Test

class PackValidatorTest {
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
