package com.openpaperlabs.bolimoli.core.curriculum

import com.openpaperlabs.bolimoli.core.language.LoadedPack
import com.openpaperlabs.bolimoli.core.language.PackUnit

object PackCurriculumSource {
    fun toPhonicsUnits(pack: LoadedPack): List<PhonicsUnit> =
        pack.units.map { unit ->
            val kind = when (unit.kind.uppercase()) {
                "VOWEL" -> UnitKind.VOWEL
                "CONSONANT" -> UnitKind.CONSONANT
                "SYLLABLE" -> UnitKind.SYLLABLE
                "SPECIAL" -> UnitKind.SPECIAL
                else -> UnitKind.VOWEL
            }
            val localId = unit.id.substringAfter(':', unit.id)
            PhonicsUnit(
                id = unit.id,
                text = unit.text,
                kind = kind,
                transliteration = unit.transliteration,
                phonicsSound = if (unit.transliteration.isBlank()) "" else "/${unit.transliteration}/",
                keyword = "",
                keywordEnglish = "",
                audioKey = "pack_${pack.pack.id}_$localId",
                description = "${pack.pack.englishName} ${unit.kind.lowercase()} unit"
            )
        }

    fun stableIdPrefix(packId: String, unit: PackUnit): String =
        if (unit.id.startsWith("$packId:")) unit.id else "$packId:${unit.id}"
}
