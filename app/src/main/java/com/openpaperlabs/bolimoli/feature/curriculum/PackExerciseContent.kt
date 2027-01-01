package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.core.curriculum.DictionaryWord
import com.openpaperlabs.bolimoli.core.language.LoadedPack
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
                    title = labels?.let { if (common) it.menu("vocabulary") else it.category(id) }.orEmpty(),
                    titleEnglish = "",
                    iconEmoji = CATEGORY_EMOJI[id] ?: "📚",
                    description = "",
                    items = found.sortedBy { it.grade }.map { word ->
                        VocabularyItem(
                            text = word.text,
                            english = word.englishMeaning,
                            transliteration = word.transliteration,
                            emoji = word.icon ?: CATEGORY_EMOJI[id] ?: "🔤",
                            concept = word.concept,
                            grade = word.grade
                        )
                    }
                )
            }
        }
    }

    private val CATEGORY_EMOJI: Map<String, String> = mapOf(
        "numbers" to "🔢", "days" to "📅", "months" to "🗓️", "body_parts" to "👤", "family" to "👨‍👩‍👧‍👦",
        "animals" to "🐅", "colors" to "🎨", "flowers" to "🌺", "greetings" to "🤝", "phrases" to "💡",
        "food" to "🍚", "fruits_vegetables" to "🥭", "home" to "🏠", "school" to "🏫", "nature" to "🌳",
        "vehicles" to "🚌", "actions" to "🏃", "describing" to "✨", "opposites" to "↔️"
    )

    fun dictionaryWords(words: List<PackWord>): List<DictionaryWord> =
        words.map { word ->
            DictionaryWord(
                text = word.text,
                meaning = "",
                meaningEnglish = word.englishMeaning,
                transliteration = word.transliteration,
                illustration = word.imageKey,
                audioKey = word.audioAssetKey,
                difficultyLevelOverride = word.difficulty.coerceIn(1, 7),
                concept = word.concept
            )
        }

    /** The quiz words of a pack that has its own list, or else its vocabulary. */
    fun quizWords(loaded: LoadedPack): List<DictionaryWord> =
        if (loaded.quizWords.isEmpty()) dictionaryWords(loaded.words)
        else loaded.quizWords.map { word ->
            // How hard it is goes by its length
            DictionaryWord(
                text = word.text,
                meaning = word.meaning,
                meaningEnglish = word.englishMeaning,
                transliteration = word.transliteration,
                illustration = word.imageKey,
                audioKey = word.audioAssetKey,
                concept = word.concept
            )
        }

    /** A few words of every level, easiest first. */
    fun testWords(dictionaryWords: List<DictionaryWord>, wordsPerLevel: Int = 2): List<DictionaryWord> {
        val selected = (1..7).flatMap { level ->
            dictionaryWords.filter { it.difficultyLevel == level }.shuffled().take(wordsPerLevel)
        }
        return selected.ifEmpty { dictionaryWords }
    }

    fun stories(stories: List<PackStory>): List<ReadAloudStory> =
        stories.map { story ->
            val id = story.savedId ?: story.id
            val sentences = if (story.sentences.isNotEmpty()) {
                story.sentences.map { ReadAloudSentence(it.id, it.text, it.words, it.english) }
            } else {
                SentenceSplitter.split(story.text).mapIndexed { index, text ->
                    ReadAloudSentence(
                        id = "$id:sentence:$index",
                        text = text,
                        words = text.trim().split(Regex("\\s+")).filter(String::isNotBlank),
                        englishTranslation = ""
                    )
                }
            }
            ReadAloudStory(
                id = id,
                title = story.title,
                titleEnglish = story.englishTitle.ifBlank { "Grade ${story.grade}" },
                gradeLevel = "Grade ${story.grade}",
                iconEmoji = story.icon ?: "📖",
                description = story.description,
                sentences = sentences,
                isDraft = story.reviewStatus != "reviewed",
                questions = story.questions
            )
        }.filter { it.sentences.isNotEmpty() }
}
