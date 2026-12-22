package com.openpaperlabs.bolimoli.core.language

data class SpeechMetadata(
    val ttsLocale: String,
    val sttLocale: String,
    val loneConsonantCarrier: String? = null,
    val virama: String? = null,
    val direction: String = "ltr"
)

data class LanguagePack(
    val id: String,
    val schemaVersion: Int,
    val nativeName: String,
    val englishName: String,
    val script: String,
    val direction: String,
    val reviewStatus: String,
    val speech: SpeechMetadata,
    val unitCount: Int = 0
)

data class PackUnit(
    val id: String,
    val text: String,
    val kind: String,
    val transliteration: String,
    val difficulty: Int
)

data class PackWord(
    val id: String,
    val text: String,
    val transliteration: String,
    val englishMeaning: String,
    val difficulty: Int,
    val imageKey: String,
    val audioAssetKey: String
)

data class PackStory(
    val id: String,
    val title: String,
    val grade: String,
    val text: String
)

data class PackActivity(
    val id: String,
    val title: String,
    val template: String
)

object LanguageIds {
    const val TAMIL = "ta"
    const val HINDI = "hi"
    val learningOrder = listOf("ta", "hi", "mr", "te", "kn", "ml", "bn", "gu", "pa", "or")
}
