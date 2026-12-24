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
    val unitCount: Int = 0,
    /** The pack claims the full Grade 3 content, so the tests enforce the minimum counts. */
    val complete: Boolean = false,
    /** Minimums honestly not reached, with the real count, e.g. "vocabulary.3" to 62. */
    val shortfalls: Map<String, Int> = emptyMap()
)

data class PackUnit(
    val id: String,
    val text: String,
    val kind: String,
    val transliteration: String,
    val difficulty: Int,
    /** For a SYLLABLE: the id of its consonant. */
    val base: String? = null,
    /** For a SYLLABLE: the id of its vowel. A final form, such as a Manipuri lonsum letter, has none. */
    val vowel: String? = null,
    /** The shapes of a letter that changes with its place in a word (Perso-Arabic scripts). */
    val sampleForms: List<String> = emptyList(),
    /** No word starts with this letter, so the lesson asks which word contains it. */
    val containsOnly: Boolean = false
)

data class PackWord(
    val id: String,
    val text: String,
    val transliteration: String,
    val englishMeaning: String,
    val difficulty: Int,
    val imageKey: String,
    val audioAssetKey: String,
    val grade: Int = 1,
    /** One of [VocabularyCategoryIds.ALL]; null for old words, which stay in one common category. */
    val category: String? = null,
    /** Shared English key, e.g. "water". Finds the same word in the pack of another language. */
    val concept: String? = null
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

    /** The languages a child can learn, in the order of curriculum/index.json. */
    val learningOrder: List<String> get() = LanguageRegistry.installed.keys.toList()
}

object VocabularyCategoryIds {
    /** Where words without a category go. */
    const val COMMON = "pack-vocabulary"

    /** Every category a pack may use, in the order they are shown. */
    val ALL = listOf(
        "numbers", "days", "months", "body_parts", "family", "animals", "colors", "flowers", "greetings", "phrases",
        "food", "fruits_vegetables", "home", "school", "nature", "vehicles", "actions", "describing", "opposites"
    )
}
