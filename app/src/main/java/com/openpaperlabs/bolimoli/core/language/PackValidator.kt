package com.openpaperlabs.bolimoli.core.language

object PackValidator {
    private val UNIT_KINDS = setOf("VOWEL", "CONSONANT", "SYLLABLE", "SPECIAL")

    fun validate(pack: LanguagePack): List<String> {
        val errors = mutableListOf<String>()
        if (pack.schemaVersion != 1) errors += "Unsupported schemaVersion ${pack.schemaVersion}"
        if (pack.id.isBlank()) errors += "Pack id is required"
        if (pack.nativeName.isBlank()) errors += "Native name is required"
        if (pack.englishName.isBlank()) errors += "English name is required"
        if (pack.speech.ttsLocale.isBlank()) errors += "TTS locale is required"
        if (pack.speech.sttLocale.isBlank()) errors += "STT locale is required"
        if (pack.reviewStatus !in setOf("draft", "reviewed")) errors += "Invalid reviewStatus ${pack.reviewStatus}"
        if (pack.direction !in setOf("ltr", "rtl")) errors += "Invalid direction ${pack.direction}"
        return errors
    }

    /** Checks the letters, words and stories against each other. */
    fun validate(loaded: LoadedPack): List<String> {
        val errors = validate(loaded.pack).toMutableList()
        val id = loaded.pack.id
        if (loaded.pack.unitCount != loaded.units.size) {
            errors += "unitCount ${loaded.pack.unitCount} != units ${loaded.units.size}"
        }
        val ids = loaded.units.map { it.id } + loaded.words.map { it.id } + loaded.stories.map { it.id }
        ids.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.forEach { errors += "Id used twice: $it" }
        ids.filterNot { it.startsWith("$id:") }.forEach { errors += "Id does not start with $id: $it" }

        val consonants = loaded.units.filter { it.kind == "CONSONANT" }.map { it.id }.toSet()
        val vowels = loaded.units.filter { it.kind == "VOWEL" || it.kind == "SPECIAL" }.map { it.id }.toSet()
        loaded.units.forEach { unit ->
            if (unit.kind !in UNIT_KINDS) errors += "Unknown kind ${unit.kind} of ${unit.id}"
            if (unit.base != null && unit.base !in consonants) errors += "Unknown base ${unit.base} of ${unit.id}"
            if (unit.vowel != null && unit.vowel !in vowels) errors += "Unknown vowel ${unit.vowel} of ${unit.id}"
            if (unit.vowel != null && unit.base == null) errors += "Vowel without a base: ${unit.id}"
        }
        loaded.words.forEach { word ->
            if (word.category != null && word.category !in VocabularyCategoryIds.ALL) {
                errors += "Unknown category ${word.category} of ${word.id}"
            }
            if (word.grade !in 1..3) errors += "Grade ${word.grade} of ${word.id}"
            if (word.difficulty !in 1..7) errors += "Difficulty ${word.difficulty} of ${word.id}"
        }
        loaded.stories.forEach { story ->
            if (story.grade !in setOf("1", "2", "3")) errors += "Grade ${story.grade} of ${story.id}"
        }
        return errors
    }
}
