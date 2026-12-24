package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.core.curriculum.Curriculum
import com.openpaperlabs.bolimoli.core.curriculum.CurriculumRepository
import com.openpaperlabs.bolimoli.core.curriculum.DictionaryWord
import com.openpaperlabs.bolimoli.core.curriculum.MeaningLookup
import com.openpaperlabs.bolimoli.core.curriculum.PackCurriculum
import com.openpaperlabs.bolimoli.core.curriculum.TamilDictionaryRepository
import com.openpaperlabs.bolimoli.core.curriculum.TamilReadingPracticePack
import com.openpaperlabs.bolimoli.core.curriculum.TamilReadingPracticeRepository
import com.openpaperlabs.bolimoli.core.language.LanguageIds
import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import com.openpaperlabs.bolimoli.core.language.LoadedPack
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAloudStory
import com.openpaperlabs.bolimoli.feature.readaloud.STORIES_LIBRARY

/**
 * Everything the screens show for one learning language. The letters, vocabulary, quiz words and stories of Tamil are
 * in Kotlin; every other language has all of them in its pack.
 */
class LanguageContent(
    val loaded: LoadedPack,
    val curriculum: Curriculum,
    val reading: TamilReadingPracticePack,
    val categories: List<VocabularyCategory>,
    val stories: List<ReadAloudStory>
) {
    val id: String get() = loaded.pack.id
    val pack get() = loaded.pack
    val labels get() = loaded.labels
    val isTamil: Boolean get() = id == LanguageIds.TAMIL

    /** Tamil's Kotlin content is reviewed; its pack file still says "draft" for the parts made from it. */
    val storyReviewStatus: String get() = if (isTamil) "approved" else pack.reviewStatus
    val hasQuiz: Boolean get() = isTamil || loaded.words.isNotEmpty()

    fun quizWords(): List<DictionaryWord> =
        if (isTamil) TamilDictionaryRepository.generateRandomTestSet(wordsPerLevel = 2)
        else PackExerciseContent.testWords(loaded.words)

    /** [target] and up to three other words, no two with the same [meaning]. */
    fun quizChoices(target: DictionaryWord, meaning: (DictionaryWord) -> String): List<DictionaryWord> {
        val others = if (isTamil) TamilDictionaryRepository.ALL_WORDS else PackExerciseContent.dictionaryWords(loaded.words)
        return quizChoices(target, others.shuffled(), meaning).shuffled()
    }

    /** The categories each word is in, for moving old progress. */
    fun categoriesByWord(): Map<String, List<String>> =
        categories.flatMap { category -> category.items.map { it.tamil to category.id } }
            .groupBy({ it.first }, { it.second })

    companion object {
        private const val QUIZ_CHOICES = 4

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

        fun of(loaded: LoadedPack, readingPracticeJson: String): LanguageContent {
            val tamil = loaded.pack.id == LanguageIds.TAMIL
            return LanguageContent(
                loaded = loaded,
                curriculum = if (tamil) CurriculumRepository else PackCurriculum(loaded),
                reading = TamilReadingPracticeRepository.parse(
                    source = readingPracticeJson,
                    languageId = loaded.pack.id,
                    sectionTitle = loaded.labels.menu("grouped_reading"),
                    availableUnits = loaded.units.map { it.text },
                    availableWords = loaded.words.map { it.text }
                ),
                categories = if (tamil) VOCABULARY_CATEGORIES.map { c -> c.copy(items = c.items.sortedBy { it.grade }) }
                else PackExerciseContent.vocabularyCategories(loaded.words, loaded.labels),
                stories = if (tamil) STORIES_LIBRARY else PackExerciseContent.stories(loaded.stories)
            )
        }

        /** Word meanings for [interfaceLanguageId]. Reads files. Not on the main thread. */
        fun loadMeanings(interfaceLanguageId: String, learningLanguageId: String): MeaningLookup = when {
            // The word itself is no explanation of the word
            interfaceLanguageId == learningLanguageId -> MeaningLookup.ENGLISH
            interfaceLanguageId !in LanguageRegistry.installed -> MeaningLookup.ENGLISH
            interfaceLanguageId == LanguageIds.TAMIL ->
                tamilMeanings().withPhrases(LanguageRegistry.loadTalk(interfaceLanguageId))
            else -> MeaningLookup.from(LanguageRegistry.loadWords(interfaceLanguageId))
                .withPhrases(LanguageRegistry.loadTalk(interfaceLanguageId))
        }

        fun tamilMeanings(): MeaningLookup = MeaningLookup.of(
            VOCABULARY_CATEGORIES.flatMap { it.items }.map { it.concept to it.tamil } +
                CurriculumRepository.ALL_UNITS.flatMap { it.startingWords }.map { it.concept to it.wordTamil } +
                TamilDictionaryRepository.ALL_WORDS.map { it.concept to it.wordTamil }
        )

        /** The target first. A word that means the same as one already there would be a second right answer. */
        fun quizChoices(
            target: DictionaryWord,
            others: List<DictionaryWord>,
            meaning: (DictionaryWord) -> String
        ): List<DictionaryWord> =
            (listOf(target) + others.filter { it.wordTamil != target.wordTamil })
                .distinctBy { meaning(it).trim().lowercase() }
                .take(QUIZ_CHOICES)
    }
}
