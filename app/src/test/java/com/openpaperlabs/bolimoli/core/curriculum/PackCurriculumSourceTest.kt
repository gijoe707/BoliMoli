package com.openpaperlabs.bolimoli.core.curriculum

import com.openpaperlabs.bolimoli.core.language.LanguagePack
import com.openpaperlabs.bolimoli.core.language.LoadedPack
import com.openpaperlabs.bolimoli.core.language.PackUnit
import com.openpaperlabs.bolimoli.core.language.SpeechMetadata
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PackCurriculumSourceTest {
    @Test
    fun genericKindsConvertToSharedPhonicsKinds() {
        val pack = LanguagePack(
            id = "hi", schemaVersion = 1, nativeName = "हिन्दी", englishName = "Hindi",
            script = "Devanagari", direction = "ltr", reviewStatus = "draft",
            speech = SpeechMetadata("hi-IN", "hi-IN", virama = "्"), unitCount = 3
        )
        val loaded = LoadedPack(
            pack,
            listOf(
                PackUnit("hi:unit_v_1", "अ", "VOWEL", "", 1),
                PackUnit("hi:unit_c_1", "क", "CONSONANT", "", 2),
                PackUnit("hi:unit_s_1", "क्", "SYLLABLE", "k", 2)
            )
        )
        val units = PackCurriculumSource.toPhonicsUnits(loaded)
        assertEquals(listOf(UnitKind.VOWEL, UnitKind.CONSONANT, UnitKind.SYLLABLE), units.map { it.kind })
        assertTrue(units.all { it.id.startsWith("hi:") })
    }
}
