package com.openpaperlabs.bolimoli.core.language

import android.content.Context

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
            unitCount = 49
        )
    )

    fun get(languageId: String): LanguagePack = installed[languageId] ?: installed.getValue("ta")

    fun loadPack(context: Context, languageId: String): LoadedPack {
        val safeId = if (languageId in installed) languageId else "ta"
        val assets = context.applicationContext.assets
        fun read(file: String): String =
            assets.open("curriculum/$safeId/$file").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val pack = PackJsonParser.parsePackJson(read("pack.json"))
        val units = PackJsonParser.parseUnitsJson(read("units.json"))
        val validationErrors = PackValidator.validate(pack)
        if (validationErrors.isNotEmpty()) {
            throw IllegalArgumentException("Invalid $safeId pack: ${validationErrors.joinToString()}")
        }
        if (pack.unitCount != units.size) {
            throw IllegalArgumentException("Invalid $safeId pack: unitCount ${pack.unitCount} != units ${units.size}")
        }
        return LoadedPack(pack, units)
    }
}

data class LoadedPack(
    val pack: LanguagePack,
    val units: List<PackUnit>
)
