package com.openpaperlabs.bolimoli.core.games

import com.openpaperlabs.bolimoli.core.curriculum.LessonBuilder
import kotlin.random.Random

/** The rules of the pass-and-play games. They work from the words and letters of any language. */
object PartyRules {

    /** The letter a word starts with, without its vowel sign. */
    fun startLetter(word: String): String =
        if (word.isEmpty()) "" else String(Character.toChars(word.codePointAt(0)))

    /**
     * The letter the next word of a chain starts with: the last one of [word], or the one before it
     * when no word of [words] starts with that. Null when there is none at all.
     */
    fun chainLetter(word: String, words: List<String>): String? =
        LessonBuilder.graphemes(word.trim())
            .asReversed()
            .map(::startLetter)
            .firstOrNull { letter -> words.any { it != word && startLetter(it) == letter } }

    /** Words that may come next, none of them used yet. */
    fun chainHints(letter: String, words: List<String>, used: Set<String>): List<String> =
        words.filter { it !in used && startLetter(it) == letter }

    /** [count] tickets of [size] different letters each, no two tickets with the same set. */
    fun tickets(letters: List<String>, count: Int, size: Int, seed: Int): List<List<String>> {
        val all = letters.distinct()
        if (all.size <= size) return List(count) { all }
        val random = Random(seed)
        val made = LinkedHashMap<Set<String>, List<String>>()
        var tries = 0
        while (made.size < count && tries++ < count * 50) {
            val ticket = all.shuffled(random).take(size)
            made.putIfAbsent(ticket.toSet(), ticket)
        }
        return made.values.toList()
    }
}

enum class Tilt { NONE, GUESSED, PASS }

/**
 * Reads a phone held to the forehead. [z] is the pull of gravity through the screen: near zero when upright,
 * negative with the screen tipped to the floor. The phone has to come upright again between two answers.
 */
class TiltReader {
    private var ready = false

    fun read(z: Float): Tilt {
        if (z > -UPRIGHT && z < UPRIGHT) {
            ready = true
            return Tilt.NONE
        }
        if (!ready || (z > -TIPPED && z < TIPPED)) return Tilt.NONE
        ready = false
        return if (z < 0) Tilt.GUESSED else Tilt.PASS
    }

    private companion object {
        const val UPRIGHT = 4f
        const val TIPPED = 7f
    }
}
