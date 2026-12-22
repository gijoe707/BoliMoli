package com.openpaperlabs.bolimoli.core.language

object LanguageRegistry {
    val installed = mapOf(
        "ta" to LanguagePack(
            id = "ta",
            schemaVersion = 1,
            nativeName = "தமிழ்",
            englishName = "Tamil",
            script = "Tamil",
            direction = "ltr",
            reviewStatus = "draft",
            speech = SpeechMetadata("ta-IN", "ta-IN", loneConsonantCarrier = "இ"),
            unitCount = 247
        ),
        "hi" to LanguagePack(
            id = "hi",
            schemaVersion = 1,
            nativeName = "हिन्दी",
            englishName = "Hindi",
            script = "Devanagari",
            direction = "ltr",
            reviewStatus = "draft",
            speech = SpeechMetadata("hi-IN", "hi-IN", loneConsonantCarrier = null, virama = "\u094D"),
            unitCount = 0
        )
    )

    fun get(languageId: String): LanguagePack = installed[languageId] ?: installed.getValue("ta")
}
