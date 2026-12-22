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
        ),
        "te" to LanguagePack(
            id = "te", schemaVersion = 1, nativeName = "తెలుగు", englishName = "Telugu",
            script = "Telugu", direction = "ltr", reviewStatus = "draft",
            speech = SpeechMetadata("te-IN", "te-IN", virama = "\u0C4D"), unitCount = 46
        ),
        "kn" to LanguagePack(
            id = "kn", schemaVersion = 1, nativeName = "ಕನ್ನಡ", englishName = "Kannada",
            script = "Kannada", direction = "ltr", reviewStatus = "draft",
            speech = SpeechMetadata("kn-IN", "kn-IN", virama = "\u0CCD"), unitCount = 46
        ),
        "ml" to LanguagePack(
            id = "ml", schemaVersion = 1, nativeName = "മലയാളം", englishName = "Malayalam",
            script = "Malayalam", direction = "ltr", reviewStatus = "draft",
            speech = SpeechMetadata("ml-IN", "ml-IN", virama = "\u0D4D"), unitCount = 49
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
        val words = runCatching { PackJsonParser.parseWordsJson(read("words.json")) }.getOrDefault(emptyList())
        val stories = runCatching { PackJsonParser.parseStoriesJson(read("stories.json")) }.getOrDefault(emptyList())
        val activities = runCatching { PackJsonParser.parseActivitiesJson(read("exercises.json")) }.getOrDefault(emptyList())
        val validationErrors = PackValidator.validate(pack)
        if (validationErrors.isNotEmpty()) {
            throw IllegalArgumentException("Invalid $safeId pack: ${validationErrors.joinToString()}")
        }
        if (pack.unitCount != units.size) {
            throw IllegalArgumentException("Invalid $safeId pack: unitCount ${pack.unitCount} != units ${units.size}")
        }
        return LoadedPack(pack, units, words, stories, activities)
    }
}

data class LoadedPack(
    val pack: LanguagePack,
    val units: List<PackUnit>,
    val words: List<PackWord> = emptyList(),
    val stories: List<PackStory> = emptyList(),
    val activities: List<PackActivity> = emptyList()
)
