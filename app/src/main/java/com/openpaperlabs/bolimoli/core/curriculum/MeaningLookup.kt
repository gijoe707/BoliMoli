package com.openpaperlabs.bolimoli.core.curriculum

import com.openpaperlabs.bolimoli.core.language.PackWord

/** What a word means, in the interface language: the word with the same concept there, or else the English meaning. */
class MeaningLookup(private val byConcept: Map<String, String>) {
    fun of(concept: String?, english: String): String = concept?.let(byConcept::get) ?: english

    companion object {
        /** For an interface language without a pack. */
        val ENGLISH = MeaningLookup(emptyMap())

        fun from(words: List<PackWord>): MeaningLookup =
            of(words.sortedBy { it.grade }.map { it.concept to it.text })

        /** The first word given for a concept wins. */
        fun of(words: List<Pair<String?, String>>): MeaningLookup {
            val found = LinkedHashMap<String, String>()
            words.forEach { (concept, text) -> if (!concept.isNullOrBlank()) found.putIfAbsent(concept, text) }
            return MeaningLookup(found)
        }
    }
}
