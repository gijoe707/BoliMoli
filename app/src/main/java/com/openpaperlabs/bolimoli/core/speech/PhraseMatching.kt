package com.openpaperlabs.bolimoli.core.speech

/**
 * Whether the child said an everyday phrase. The recognizer often writes everyday speech the way books do, so a
 * phrase has several right forms. Pure Kotlin.
 */
object PhraseMatching {
    /**
     * @param forms the right ways to write the phrase
     * @param others the forms of the other phrases. Short phrases differ in one letter ("புரியல", "தெரியல"), so
     *               something closer to another phrase is not accepted.
     */
    fun isMatch(candidates: List<String>, forms: List<String>, others: List<String> = emptyList()): Boolean =
        candidates.any { heard ->
            val score = best(heard, forms)
            score >= WordMatching.DEFAULT_TOLERANCE && score >= best(heard, others)
        }

    private fun best(heard: String, forms: List<String>): Float {
        val tokens = WordMatching.tokenize(heard)
        if (tokens.isEmpty()) return 0f
        val whole = tokens.joinToString("")
        return forms.maxOfOrNull { WordMatching.similarity(whole, WordMatching.key(it)) } ?: 0f
    }
}
