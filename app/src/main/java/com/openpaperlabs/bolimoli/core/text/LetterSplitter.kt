package com.openpaperlabs.bolimoli.core.text

import java.text.Normalizer

/**
 * Splits text of every script except Tamil into the letters a child sees, and into syllables.
 *
 *  - Abugidas (Devanagari, Bengali, ...): a letter with its signs; consonants joined by a virama are one letter
 *    (क्ष, ക്ക). A zero-width non-joiner after the virama keeps them apart, as it does on screen.
 *  - Perso-Arabic: a letter with its vowel marks; the aspirated pairs (بھ) are one letter.
 *  - Ol Chiki and Meetei Mayek: a letter with the signs that belong to it.
 *
 * Written out here and not left to the phone, because its rules for joined letters change with the Android version.
 */
object LetterSplitter {
    private const val ZWNJ = '\u200C'
    private const val ZWJ = '\u200D'

    /** Signs that take the vowel away, for the scripts of India. */
    const val VIRAMAS = "\u094D\u09CD\u0A4D\u0ACD\u0B4D\u0BCD\u0C4D\u0CCD\u0D4D\uABED"

    private const val MALAYALAM_VIRAMA = '\u0D4D'
    private const val URDU_ASPIRATE = '\u06BE' // ھ
    private const val ASPIRATED = "بپتٹجچدڈرڑکگلمن"

    /** Ol Chiki signs that change or follow the letter before them. Unicode calls them letters. */
    private val OL_CHIKI_SIGNS = '\u1C78'..'\u1C7D'
    private const val OL_CHIKI_VOWELS = "ᱚᱟᱤᱩᱮᱳ"
    private val OL_CHIKI = '\u1C50'..'\u1C7F'

    /** Consonants that only close a syllable: Meetei Mayek lonsum letters and Malayalam chillu letters. */
    private val LONSUM = '\uABDB'..'\uABE2'
    private val CHILLU = ('\u0D7A'..'\u0D7F') + ('\u0D54'..'\u0D56')

    fun split(text: String): List<String> {
        val source = Normalizer.normalize(text, Normalizer.Form.NFC)
        val letters = ArrayList<String>()
        val current = StringBuilder()
        var i = 0
        while (i < source.length) {
            val code = source.codePointAt(i)
            val char = source[i]
            if (current.isNotEmpty() && !belongsTo(current, code, char)) {
                letters += current.toString()
                current.setLength(0)
            }
            if (!Character.isWhitespace(code)) current.appendCodePoint(code)
            i += Character.charCount(code)
        }
        if (current.isNotEmpty()) letters += current.toString()
        return letters
    }

    private fun belongsTo(letter: CharSequence, code: Int, char: Char): Boolean {
        val last = letter[letter.length - 1]
        val first = letter[0]
        return when {
            isMark(code) || char == ZWJ || char == ZWNJ || char in OL_CHIKI_SIGNS -> first.isLetter()
            !Character.isLetter(code) -> false
            last in VIRAMAS -> true
            // Old spelling of the chillu letters: consonant, virama, joiner. The next consonant is a new letter.
            last == ZWJ -> letter.length > 1 && letter[letter.length - 2].let { it in VIRAMAS && it != MALAYALAM_VIRAMA }
            char == URDU_ASPIRATE -> letter.length == 1 && first in ASPIRATED
            else -> false
        }
    }

    /**
     * Syllables, where the script shows them: a letter that has lost its vowel closes the syllable before it.
     * Perso-Arabic writing leaves most short vowels out, so its letters are returned one by one.
     */
    fun syllables(text: String): List<String> {
        val letters = split(text)
        val out = ArrayList<String>()
        letters.forEachIndexed { index, letter ->
            if (out.isNotEmpty() && closesSyllable(letters, index)) out[out.lastIndex] += letter else out += letter
        }
        return out
    }

    private fun closesSyllable(letters: List<String>, index: Int): Boolean {
        val letter = letters[index]
        if (letter[0] in OL_CHIKI) {
            // A consonant and the vowel after it make a syllable; a consonant without one closes the syllable before
            val previous = letters[index - 1]
            return if (isOlChikiVowel(letter)) !isOlChikiVowel(previous)
            else letters.take(index).any(::isOlChikiVowel) && letters.getOrNull(index + 1)?.let(::isOlChikiVowel) != true
        }
        val bare = letter.trimEnd(ZWJ, ZWNJ)
        return bare.last() in VIRAMAS || letter[0] in LONSUM || letter[0] in CHILLU
    }

    private fun isOlChikiVowel(letter: String) = letter[0] in OL_CHIKI_VOWELS

    internal fun isMark(code: Int): Boolean = when (Character.getType(code).toByte()) {
        Character.NON_SPACING_MARK, Character.COMBINING_SPACING_MARK, Character.ENCLOSING_MARK -> true
        else -> false
    }
}
