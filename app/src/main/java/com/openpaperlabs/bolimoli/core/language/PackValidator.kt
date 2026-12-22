package com.openpaperlabs.bolimoli.core.language

object PackValidator {
    fun validate(pack: LanguagePack): List<String> {
        val errors = mutableListOf<String>()
        if (pack.schemaVersion != 1) errors += "Unsupported schemaVersion ${pack.schemaVersion}"
        if (pack.id.isBlank()) errors += "Pack id is required"
        if (pack.nativeName.isBlank()) errors += "Native name is required"
        if (pack.englishName.isBlank()) errors += "English name is required"
        if (pack.speech.ttsLocale.isBlank()) errors += "TTS locale is required"
        if (pack.speech.sttLocale.isBlank()) errors += "STT locale is required"
        if (pack.reviewStatus !in setOf("draft", "reviewed")) errors += "Invalid reviewStatus ${pack.reviewStatus}"
        return errors
    }
}
