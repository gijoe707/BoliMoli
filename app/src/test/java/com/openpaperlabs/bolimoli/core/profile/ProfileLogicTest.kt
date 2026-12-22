package com.openpaperlabs.bolimoli.core.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProfileLogicTest {
    @Test
    fun legacyThreeFieldProfileDefaultsToTamil() {
        val profile = ProfileLogic.decode("id%3A:name:lion").singleOrNull()
        assertEquals("ta", profile?.learningLanguageId)
    }

    @Test
    fun fourFieldProfilePreservesLearningLanguage() {
        val profile = ProfileLogic.decode("id:name:lion:hi").singleOrNull()
        assertEquals("hi", profile?.learningLanguageId)
    }

    @Test
    fun invalidNameStillFails() {
        assertEquals(ProfileLogic.NameError.EMPTY, ProfileLogic.validateName("  ", emptyList()))
    }
}
