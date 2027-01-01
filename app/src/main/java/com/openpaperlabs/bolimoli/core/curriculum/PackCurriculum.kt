package com.openpaperlabs.bolimoli.core.curriculum

import com.openpaperlabs.bolimoli.core.language.LoadedPack
import com.openpaperlabs.bolimoli.core.language.PackLessonWord
import com.openpaperlabs.bolimoli.core.language.PackWord
import com.openpaperlabs.bolimoli.core.text.LetterSplitter
import com.openpaperlabs.bolimoli.core.text.TamilTextSegmenter
import com.openpaperlabs.bolimoli.core.text.TamilTransliteration
import java.text.Normalizer

/** The letters and lessons of a language pack. */
class PackCurriculum(private val pack: LoadedPack) : Curriculum {
    /** A Tamil letter is a whole grapheme: "காகம்" starts with கா, not with க. */
    private val tamil = pack.pack.script == "Tamil"
    private val letters = PackLetterMatcher(pack.units.filter { it.kind != "SYLLABLE" }.map { it.text })
    private val matcher: LetterMatcher = if (tamil) GraphemeLetterMatcher else letters
    private val words: List<StartingSoundWord> =
        pack.words.sortedWith(compareBy({ it.grade }, { it.difficulty })).map(::toWord)
    private val lessonWords: Map<String, StartingSoundWord> = pack.lessonWords.associate { it.text to toWord(it) }

    override val units: List<PhonicsUnit> = PackCurriculumSource.toPhonicsUnits(pack).mapIndexed { index, unit ->
        val source = pack.units[index]
        val examples = source.words?.map(lessonWords::getValue) ?: if (source.containsOnly) {
            words.filter { matcher.contains(it.text, unit) }.take(EXAMPLE_WORDS)
        } else {
            words.filter { matcher.startsWith(it.text, unit) }.take(EXAMPLE_WORDS)
        }
        unit.copy(
            id = source.savedId ?: source.id,
            startingWords = examples,
            keyword = examples.firstOrNull()?.text.orEmpty(),
            keywordEnglish = examples.firstOrNull()?.wordEnglish.orEmpty(),
            singleLetterWord = source.meaning?.let {
                SingleLetterWord(source.text, it.text, it.english, it.transliteration, it.concept)
            }
        )
    }

    private val byId = units.associateBy { it.id }

    /** The kind of each unit as units.json names it, and its id there, by the unit's own id. */
    private val sourceOf = pack.units.indices.associate { units[it].id to pack.units[it] }

    /** By the id in the pack, which [PackUnit.base] and the stroke guides use. */
    private val byPackId = pack.units.indices.associate { pack.units[it].id to units[it] }
    private val apart: Set<String> =
        pack.units.indices.filter { pack.units[it].apart }.map { units[it].id }.toSet()
    private val strokes: Map<String, List<List<NormalizedPoint>>> = pack.strokes.entries.associate { (id, guide) ->
        byPackId.getValue(id).id to guide.map { stroke -> stroke.map { (x, y) -> NormalizedPoint(x, y) } }
    }

    override val vowelsPage = units.filter { it.kind == UnitKind.VOWEL || it.kind == UnitKind.SPECIAL }

    override val families: List<ConsonantFamily> = run {
        val forms = pack.units.filter { it.base != null }.groupBy({ it.base }, { byPackId.getValue(it.id) })
        val consonants = pack.units.filter { it.kind == "CONSONANT" }
        consonants.mapIndexed { index, consonant ->
            ConsonantFamily(index + 1, byPackId.getValue(consonant.id), forms[consonant.id].orEmpty())
        }
    }

    private val familyOf: Map<String, ConsonantFamily> =
        families.flatMap { family -> family.units.map { it.id to family } }.toMap()

    override fun unit(unitId: String): PhonicsUnit? = byId[unitId]

    override fun poolFor(unit: PhonicsUnit): List<PhonicsUnit> {
        val near = when (unit.kind) {
            UnitKind.VOWEL, UnitKind.SPECIAL -> vowelsPage.filterNot { it.id in apart }
            UnitKind.CONSONANT -> families.map { it.mei }
            UnitKind.SYLLABLE -> familyOf[unit.id]?.uyirmei.orEmpty()
        }
        // A family with only one or two forms borrows from the others
        return if (near.size > 2) near else near + units.filter { it.kind == unit.kind && it !in near }
    }

    override fun exercisesFor(unitId: String, hasVoice: Boolean): List<LessonExercise> {
        val unit = byId[unitId] ?: return emptyList()
        val pool = poolFor(unit)
        val candidates = if (lessonWords.isNotEmpty()) {
            // Words of the sibling letters first, then any other word
            pool.filter { it.id != unit.id }.mapNotNull { it.startingWords.firstOrNull() } + lessonWords.values
        } else {
            // Start at another word for every letter, so the wrong answers are not always the same three
            val start = units.indexOf(unit) % words.size.coerceAtLeast(1)
            words.drop(start) + words.take(start)
        }
        return LessonBuilder.build(
            unit = unit,
            pool = pool,
            words = candidates,
            matcher = matcher,
            strokes = strokes[unit.id].orEmpty(),
            hasVoice = hasVoice,
            flow = pack.lessonPlan.flowFor(sourceOf.getValue(unit.id).kind),
            custom = pack.lessonPlan.custom.filter { it.unitId == sourceOf.getValue(unit.id).id }
        )
    }

    /** Tamil's table also knows the letters that have no lesson, such as ஜ. */
    override fun transliterationOf(letter: String): String =
        if (tamil) TamilTransliteration.transliterateGrapheme(letter)
        else unitIdForLetter(letter)?.let(byId::get)
            ?.takeIf { Normalizer.normalize(it.text, Normalizer.Form.NFC) == Normalizer.normalize(letter, Normalizer.Form.NFC) }
            ?.transliteration.orEmpty()

    override fun unitIdForLetter(letter: String): String? {
        val wanted = Normalizer.normalize(letter.trim(), Normalizer.Form.NFC)
        if (wanted.isEmpty()) return null
        if (tamil) {
            // The letter itself, or else the consonant it is built on
            return units.firstOrNull { it.text == wanted }?.id
                ?: TamilTextSegmenter.classifyGrapheme(wanted).baseConsonant
                    ?.let { base -> units.firstOrNull { it.text == base }?.id }
        }
        return units.firstOrNull { letters.key(it.text) == wanted }?.id
            ?: letters.letterAt(wanted, 0)?.let { found -> units.firstOrNull { letters.key(it.text) == found }?.id }
    }

    private fun toWord(word: PackLessonWord) = StartingSoundWord(
        text = word.text,
        wordEnglish = word.englishMeaning,
        startingLetter = letterStarting(word.text),
        transliteration = word.transliteration,
        syllables = word.syllables,
        illustration = word.imageKey,
        concept = word.concept
    )

    private fun letterStarting(word: String): String =
        letters.letterAt(Normalizer.normalize(word, Normalizer.Form.NFC), 0).orEmpty()

    private fun toWord(word: PackWord) = StartingSoundWord(
        text = word.text,
        wordEnglish = word.englishMeaning,
        startingLetter = letterStarting(word.text),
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

private object GraphemeLetterMatcher : LetterMatcher {
    private fun letters(word: String) = TamilTextSegmenter.segmentGraphemes(word).map { it.text }
    override fun startsWith(word: String, unit: PhonicsUnit) = letters(word).firstOrNull() == unit.text
    override fun contains(word: String, unit: PhonicsUnit) = unit.text in letters(word)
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
        return if (unit.kind == UnitKind.SYLLABLE) {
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
