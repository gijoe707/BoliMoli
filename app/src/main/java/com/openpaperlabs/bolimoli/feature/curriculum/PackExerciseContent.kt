package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.core.curriculum.DictionaryWord
import com.openpaperlabs.bolimoli.core.language.PackLabels
import com.openpaperlabs.bolimoli.core.language.PackStory
import com.openpaperlabs.bolimoli.core.language.PackWord
import com.openpaperlabs.bolimoli.core.language.VocabularyCategoryIds
import com.openpaperlabs.bolimoli.core.text.SentenceSplitter
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAloudSentence
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAloudStory

object PackExerciseContent {
    /**
     * The words by category, in the order of [VocabularyCategoryIds.ALL] and, inside a category, by grade. Words without
     * a category stay together in one of their own, at the end. [labels] names the categories in the learning language.
     */
    fun vocabularyCategories(words: List<PackWord>, labels: PackLabels? = null): List<VocabularyCategory> {
        val byCategory = words.groupBy { it.category ?: VocabularyCategoryIds.COMMON }
        return (VocabularyCategoryIds.ALL + VocabularyCategoryIds.COMMON).mapNotNull { id ->
            byCategory[id]?.let { found ->
                val common = id == VocabularyCategoryIds.COMMON
                VocabularyCategory(
                    id = id,
                    titleTamil = labels?.let { if (common) it.menu("vocabulary") else it.category(id) }.orEmpty(),
                    titleEnglish = "",
                    iconEmoji = CATEGORY_EMOJI[id] ?: "📚",
                    description = "",
                    items = found.sortedBy { it.grade }.map { word ->
                        VocabularyItem(
                            tamil = word.text,
                            english = word.englishMeaning,
                            transliteration = word.transliteration,
                            emoji = CATEGORY_EMOJI[id] ?: "🔤",
                            concept = word.concept,
                            grade = word.grade
                        )
                    }
                )
            }
        }
    }

    private val CATEGORY_EMOJI: Map<String, String> = VOCABULARY_CATEGORIES.associate { it.id to it.iconEmoji } + mapOf(
        "food" to "🍚", "fruits_vegetables" to "🥭", "home" to "🏠", "school" to "🏫", "nature" to "🌳",
        "vehicles" to "🚌", "actions" to "🏃", "describing" to "✨", "opposites" to "↔️"
    )

    fun dictionaryWords(words: List<PackWord>): List<DictionaryWord> =
        words.map { word ->
            DictionaryWord(
                wordTamil = word.text,
                meaningTamil = "",
                meaningEnglish = word.englishMeaning,
                transliteration = word.transliteration,
                illustration = word.imageKey,
                audioKey = word.audioAssetKey,
                difficultyLevelOverride = word.difficulty.coerceIn(1, 7),
                concept = word.concept
            )
        }

    fun testWords(words: List<PackWord>, wordsPerLevel: Int = 2): List<DictionaryWord> {
        val dictionaryWords = dictionaryWords(words)
        val selected = (1..7).flatMap { level ->
            dictionaryWords.filter { it.difficultyLevel == level }.shuffled().take(wordsPerLevel)
        }
        return selected.ifEmpty { dictionaryWords }
    }

    fun stories(stories: List<PackStory>): List<ReadAloudStory> =
        stories.map { story ->
            val sentences = SentenceSplitter.split(story.text)
                .mapIndexed { index, text ->
                    ReadAloudSentence(
                        id = "${story.id}:sentence:$index",
                        text = text,
                        words = text.trim().split(Regex("\\s+")).filter(String::isNotBlank),
                        englishTranslation = ""
                    )
                }
            ReadAloudStory(
                id = story.id,
                titleTamil = story.title,
                titleEnglish = "Grade ${story.grade}",
                gradeLevel = "Grade ${story.grade}",
                iconEmoji = "📖",
                description = "",
                sentences = sentences
            )
        }.filter { it.sentences.isNotEmpty() }
}
