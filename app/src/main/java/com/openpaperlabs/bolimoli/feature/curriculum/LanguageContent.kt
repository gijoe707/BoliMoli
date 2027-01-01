package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.core.curriculum.Curriculum
import com.openpaperlabs.bolimoli.core.curriculum.DictionaryWord
import com.openpaperlabs.bolimoli.core.curriculum.MeaningLookup
import com.openpaperlabs.bolimoli.core.curriculum.PhonicsUnit
import com.openpaperlabs.bolimoli.core.curriculum.PackCurriculum
import com.openpaperlabs.bolimoli.core.curriculum.WordLookup
import com.openpaperlabs.bolimoli.core.curriculum.ReadingPracticePack
import com.openpaperlabs.bolimoli.core.curriculum.ReadingPracticeRepository
import com.openpaperlabs.bolimoli.core.language.LanguageIds
import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import com.openpaperlabs.bolimoli.core.language.LoadedPack
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAloudStory

/** Everything the screens show for one learning language, all of it read from its pack. */
class LanguageContent(
    val loaded: LoadedPack,
    val curriculum: Curriculum,
    val reading: ReadingPracticePack,
    val categories: List<VocabularyCategory>,
    val stories: List<ReadAloudStory>
) {
    val id: String get() = loaded.pack.id
    val pack get() = loaded.pack
    val labels get() = loaded.labels
    val isTamil: Boolean get() = id == LanguageIds.TAMIL

    val dictionary: WordLookup by lazy { WordLookup.of(loaded) }

    /** The letters of each sound pair. The curriculum knows a letter by its saved id, which Tamil's differ from. */
    val soundPairs: List<List<PhonicsUnit>> by lazy {
        val saved = loaded.units.associate { it.id to (it.savedId ?: it.id) }
        loaded.soundPairs
            .map { pair -> pair.unitIds.mapNotNull { id -> saved[id]?.let(curriculum::unit) } }
            .filter { it.size > 1 }
    }

    private val allQuizWords: List<DictionaryWord> by lazy { PackExerciseContent.quizWords(loaded) }
    val hasQuiz: Boolean get() = loaded.words.isNotEmpty() || loaded.quizWords.isNotEmpty()

    /** A few words of every level, after up to five the child missed before. */
    fun quizWords(toReview: List<String> = emptyList()): List<DictionaryWord> {
        val again = toReview.mapNotNull { text -> allQuizWords.firstOrNull { it.text == text } }.take(REVIEW_WORDS)
        return again + PackExerciseContent.testWords(allQuizWords).filterNot { it in again }
    }

    /** [target] and up to three other words, no two with the same [meaning]. */
    fun quizChoices(target: DictionaryWord, meaning: (DictionaryWord) -> String): List<DictionaryWord> =
        quizChoices(target, allQuizWords.shuffled(), meaning).shuffled()

    /** The categories each word is in, for moving old progress. */
    fun categoriesByWord(): Map<String, List<String>> =
        categories.flatMap { category -> category.items.map { it.text to category.id } }
            .groupBy({ it.first }, { it.second })

    companion object {
        private const val QUIZ_CHOICES = 4
        private const val REVIEW_WORDS = 5

        /** The last one loaded, so that turning the phone does not load it again. */
        @Volatile
        var last: LanguageContent? = null
            private set

        /** Reads files. Not on the main thread. */
        fun load(languageId: String): LanguageContent {
            last?.takeIf { it.id == languageId }?.let { return it }
            return of(LanguageRegistry.loadPack(languageId), LanguageRegistry.read("$languageId/reading-practice.json"))
                .also { last = it }
        }

        fun of(loaded: LoadedPack, readingPracticeJson: String): LanguageContent = LanguageContent(
            loaded = loaded,
            curriculum = PackCurriculum(loaded),
            reading = ReadingPracticeRepository.parse(
                source = readingPracticeJson,
                languageId = loaded.pack.id,
                sectionTitle = loaded.labels.menu("grouped_reading"),
                availableUnits = loaded.units.map { it.text },
                availableWords = loaded.words.map { it.text }
            ),
            categories = PackExerciseContent.vocabularyCategories(loaded.words, loaded.labels),
            stories = PackExerciseContent.stories(loaded.stories)
        )

        /** Word meanings for [interfaceLanguageId]. Reads files. Not on the main thread. */
        fun loadMeanings(interfaceLanguageId: String, learningLanguageId: String): MeaningLookup = when {
            // The word itself is no explanation of the word
            interfaceLanguageId == learningLanguageId -> MeaningLookup.ENGLISH
            interfaceLanguageId !in LanguageRegistry.installed -> MeaningLookup.ENGLISH
            else -> meaningsIn(LanguageRegistry.loadPack(interfaceLanguageId))
        }

        /** The words a child meets first are preferred: vocabulary, then lesson words, then quiz words. */
        fun meaningsIn(loaded: LoadedPack): MeaningLookup = MeaningLookup.of(
            loaded.words.sortedBy { it.grade }.map { it.concept to it.text } +
                loaded.lessonWords.map { it.concept to it.text } +
                loaded.quizWords.map { it.concept to it.text }
        ).withPhrases(loaded.talk)

        /** The target first. A word that means the same as one already there would be a second right answer. */
        fun quizChoices(
            target: DictionaryWord,
            others: List<DictionaryWord>,
            meaning: (DictionaryWord) -> String
        ): List<DictionaryWord> =
            (listOf(target) + others.filter { it.text != target.text })
                .distinctBy { meaning(it).trim().lowercase() }
                .take(QUIZ_CHOICES)
    }
}
