package com.openpaperlabs.bolimoli.core.language

/**
 * The texts a pack shows or speaks in the learning language (labels.json).
 * [PackJsonParser.parseLabelsJson] refuses a file with a missing key, so nothing ever falls back to another language.
 */
class PackLabels(private val groups: Map<String, Map<String, String>>) {
    fun letter(key: String) = text("letters", key)
    fun stop(key: String) = text("stops", key)
    fun menu(key: String) = text("menu", key)
    fun parent(key: String) = text("parent", key)
    fun category(id: String) = text("categories", id)
    fun section(key: String) = text("sections", key)
    fun spoken(key: String) = text("spoken", key)

    fun allTexts(): List<String> = groups.values.flatMap { it.values }

    private fun text(group: String, key: String): String =
        groups[group]?.get(key) ?: error("labels.json has no text for $group.$key")

    companion object {
        /** Every key a labels.json must have. Listed in docs/language-pack-contract.md too. */
        val REQUIRED: Map<String, List<String>> = mapOf(
            "letters" to listOf("vowel", "consonant"),
            "stops" to listOf("vowels", "consonants", "reading", "vocabulary", "stories", "quiz", "own_text"),
            "menu" to listOf(
                "home", "letters", "vowels", "consonants", "practice", "vocabulary", "grouped_reading", "quiz",
                "reading", "stories", "custom", "parents", "parent_dashboard", "switch_profile", "licenses", "lesson",
                "continue", "said_it", "practise_words", "songs", "talk"
            ),
            "parent" to listOf(
                "profiles", "add", "switch", "delete", "cancel", "letters_learned", "needs_attention",
                "today_practice", "weak_sounds", "mastery_map", "daily_goal", "music", "export", "share", "close",
                "active_profile", "new_profile", "edit_profile", "save"
            ),
            "categories" to VocabularyCategoryIds.ALL,
            "sections" to listOf("consonant", "syllables", "special"),
            "spoken" to listOf("praise", "said_right", "correct", "accepted", "try_again", "test_done")
        )
    }
}
