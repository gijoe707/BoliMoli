package com.openpaperlabs.bolimoli.ui.nav

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageSearchTest {
    @Test
    fun matchesAnyNameAndIgnoresCaseAndSpaces() {
        assertTrue(matchesLanguage("", "தமிழ்"))
        assertTrue(matchesLanguage(" tam ", "தமிழ்", "Tamil"))
        assertTrue(matchesLanguage("தமி", "தமிழ்", "Tamil"))
        assertFalse(matchesLanguage("hin", "தமிழ்", "Tamil"))
    }
}
