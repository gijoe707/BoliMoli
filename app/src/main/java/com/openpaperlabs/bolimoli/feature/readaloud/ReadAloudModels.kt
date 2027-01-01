package com.openpaperlabs.bolimoli.feature.readaloud

data class ReadAloudSentence(
    val id: String,
    val text: String,
    val words: List<String>,
    val englishTranslation: String
)

data class ReadAloudStory(
    val id: String,
    val title: String,
    val titleEnglish: String,
    val gradeLevel: String,
    val iconEmoji: String,
    val description: String,
    val sentences: List<ReadAloudSentence>,
    /** Not yet checked by a native speaker. */
    val isDraft: Boolean = false,
    val questions: List<com.openpaperlabs.bolimoli.core.language.PackQuestion> = emptyList()
)

enum class BreakdownMode {
    LETTERS,
    SYLLABLES,
    FULL_WORD
}

data class BreakdownWordState(
    val wordIndex: Int,
    val word: String,
    val mode: BreakdownMode,
    val misses: Int
)
