package com.openpaperlabs.bolimoli.core.curriculum

/**
 * The shared key of a word that is written in Kotlin with an English meaning: "Tree" -> "tree",
 * "Elder Brother" -> "elder_brother", "Cow / Bull" -> "cow". Packs write the same key in words.json.
 */
fun conceptKey(english: String): String =
    english.substringBefore('/').substringBefore('(').trim().lowercase()
        .replace(Regex("[^a-z0-9]+"), "_").trim('_')
