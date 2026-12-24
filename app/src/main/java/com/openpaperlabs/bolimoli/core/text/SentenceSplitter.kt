package com.openpaperlabs.bolimoli.core.text

/** Finds the end of a sentence in every script the app teaches. */
object SentenceSplitter {
    /** Latin marks, danda (। ॥), Urdu (۔ ؟), Ol Chiki (᱾ ᱿) and Meetei Mayek (꯫). */
    const val END_MARKS = ".!?।॥…۔؟᱾᱿꯫"

    // whitespace after an end mark, optionally with a closing quote or bracket between them
    private val SENTENCE_END = Regex("(?<=[$END_MARKS][\"'”’)]{0,2})\\s+")

    fun split(text: String): List<String> = text.trim().split(SENTENCE_END).filter { it.isNotBlank() }
}
