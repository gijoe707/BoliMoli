package com.openpaperlabs.bolimoli.core.curriculum

import com.openpaperlabs.bolimoli.core.language.LoadedPack
import com.openpaperlabs.bolimoli.core.language.PackWord
import com.openpaperlabs.bolimoli.core.text.LetterSplitter
import java.text.Normalizer

/** The letters and lessons of a language pack. */
class PackCurriculum(pack: LoadedPack) : Curriculum {
    private val matcher = PackLetterMatcher(pack.units.filter { it.kind != "SYLLABLE" }.map { it.text })
    private val words: List<StartingSoundWord> =
        pack.words.sortedWith(compareBy({ it.grade }, { it.difficulty })).map(::toWord)

    override val units: List<PhonicsUnit> = PackCurriculumSource.toPhonicsUnits(pack).mapIndexed { index, unit ->
        val examples = if (pack.units[index].containsOnly) {
            words.filter { matcher.contains(it.wordTamil, unit) }
        } else {
            words.filter { matcher.startsWith(it.wordTamil, unit) }
        }.take(EXAMPLE_WORDS)
        unit.copy(
            startingWords = examples,
            keywordTamil = examples.firstOrNull()?.wordTamil.orEmpty(),
            keywordEnglish = examples.firstOrNull()?.wordEnglish.orEmpty()
        )
    }

    private val byId = units.associateBy { it.id }

    override val vowelsPage = units.filter { it.kind == UnitKind.UYIR || it.kind == UnitKind.AYTHAM }

    override val families: List<ConsonantFamily> = run {
        val forms = pack.units.filter { it.base != null }.groupBy({ it.base }, { byId.getValue(it.id) })
        units.filter { it.kind == UnitKind.MEI }.mapIndexed { index, consonant ->
            ConsonantFamily(index + 1, consonant, forms[consonant.id].orEmpty())
        }
    }

    private val familyOf: Map<String, ConsonantFamily> =
        families.flatMap { family -> family.units.map { it.id to family } }.toMap()

    override fun unit(unitId: String): PhonicsUnit? = byId[unitId]

    override fun poolFor(unit: PhonicsUnit): List<PhonicsUnit> {
        val near = when (unit.kind) {
            UnitKind.UYIR, UnitKind.AYTHAM -> vowelsPage
            UnitKind.MEI -> families.map { it.mei }
            UnitKind.UYIRMEI -> familyOf[unit.id]?.uyirmei.orEmpty()
        }
        // A family with only one or two forms borrows from the others
        return if (near.size > 2) near else near + units.filter { it.kind == unit.kind && it !in near }
    }

    override fun exercisesFor(unitId: String, hasVoice: Boolean): List<LessonExercise> {
        val unit = byId[unitId] ?: return emptyList()
        // Start at another word for every letter, so the wrong answers are not always the same three
        val start = units.indexOf(unit) % words.size.coerceAtLeast(1)
        return LessonBuilder.build(
            unit = unit,
            pool = poolFor(unit),
            words = words.drop(start) + words.take(start),
            matcher = matcher,
            hasVoice = hasVoice
        )
    }

    override fun unitIdForLetter(letter: String): String? {
        val wanted = Normalizer.normalize(letter.trim(), Normalizer.Form.NFC)
        if (wanted.isEmpty()) return null
        return units.firstOrNull { matcher.key(it.text) == wanted }?.id
            ?: matcher.letterAt(wanted, 0)?.let { found -> units.firstOrNull { matcher.key(it.text) == found }?.id }
    }

    private fun toWord(word: PackWord) = StartingSoundWord(
        wordTamil = word.text,
        wordEnglish = word.englishMeaning,
        startingLetter = matcher.letterAt(Normalizer.normalize(word.text, Normalizer.Form.NFC), 0).orEmpty(),
        transliteration = word.transliteration,
        syllables = LetterSplitter.syllables(word.text),
        illustration = word.imageKey,
        concept = word.concept
    )

    private companion object {
        /** As many as the richest Tamil letters have. */
        const val EXAMPLE_WORDS = 4
    }
}

/**
 * Finds the letters of a pack in its words. "किताब" starts with क, but "क्षमा" starts with क्ष when the pack teaches
 * क्ष as a letter of its own: the longest letter that fits wins.
 *
 * @param letters the vowels, consonants and special letters of the pack, without the syllables made of them
 */
class PackLetterMatcher(letters: List<String>) : LetterMatcher {
    private val known = letters.map(::key).filter { it.isNotEmpty() }.distinct().sortedByDescending { it.length }

    /** The letter without a virama at its end, so क् and क are found the same way. */
    fun key(letter: String): String {
        val text = nfc(letter)
        return if (text.length > 1) text.trimEnd { it in LetterSplitter.VIRAMAS } else text
    }

    override fun startsWith(word: String, unit: PhonicsUnit): Boolean = matchesAt(nfc(word), 0, unit)

    override fun contains(word: String, unit: PhonicsUnit): Boolean {
        val text = nfc(word)
        return text.indices.any { matchesAt(text, it, unit) }
    }

    /** Stricter than needed on purpose: "क्षमा" is no wrong answer for क, although it does not count as a right one. */
    override fun couldBeAnswer(word: String, unit: PhonicsUnit, containsLetter: Boolean): Boolean =
        if (containsLetter) key(unit.text) in nfc(word) else nfc(word).startsWith(key(unit.text))

    /** The longest known letter that stands at [index] of [text], which must be NFC. */
    fun letterAt(text: String, index: Int): String? =
        known.firstOrNull { text.startsWith(it, index) && !changedByNext(text, index + it.length) }

    private fun matchesAt(text: String, index: Int, unit: PhonicsUnit): Boolean {
        val letter = key(unit.text)
        if (!text.startsWith(letter, index)) return false
        val next = text.getOrNull(index + letter.length)
        return if (unit.kind == UnitKind.UYIRMEI) {
            // A consonant with its vowel: another vowel sign or a virama would make it another syllable
            next == null || !isVowelSign(next)
        } else {
            // The letter itself, and not a longer letter of the pack (क्ष, بھ) that begins the same way
            letterAt(text, index) == letter
        }
    }

    private fun changedByNext(text: String, index: Int): Boolean = text.getOrNull(index)?.let { it in CHANGING } ?: false

    private fun isVowelSign(char: Char): Boolean =
        char in CHANGING || (LetterSplitter.isMark(char.code) && char !in NASAL_AND_BREATH)

    private fun nfc(text: String) = Normalizer.normalize(text.trim(), Normalizer.Form.NFC)

    private companion object {
        /** Signs that turn a letter into another one: the nukta of each script and the Ol Chiki dots. */
        const val CHANGING = "\u093C\u09BC\u0A3C\u0ABC\u0B3C\u0C3C\u0CBC\u1C79\u1C7A"

        /** Candrabindu, anusvara and visarga colour a vowel but do not replace it. */
        const val NASAL_AND_BREATH =
            "\u0901\u0902\u0903\u0981\u0982\u0983\u0A01\u0A02\u0A03\u0A70\u0A71\u0A81\u0A82\u0A83" +
                "\u0B01\u0B02\u0B03\u0C01\u0C02\u0C03\u0C81\u0C82\u0C83\u0D01\u0D02\u0D03\uABEA\u06BA\u064B\u0651"
    }
}
