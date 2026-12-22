package com.openpaperlabs.bolimoli.feature.curriculum

import com.openpaperlabs.bolimoli.core.curriculum.DictionaryWord
import com.openpaperlabs.bolimoli.core.language.PackStory
import com.openpaperlabs.bolimoli.core.language.PackWord
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAloudSentence
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAloudStory

object PackExerciseContent {
    fun vocabularyCategories(words: List<PackWord>): List<VocabularyCategory> =
        if (words.isEmpty()) emptyList() else listOf(
            VocabularyCategory(
                id = "pack-vocabulary",
                titleTamil = "Vocabulary",
                titleEnglish = "Words in this language",
                iconEmoji = "📚",
                description = "Practice words in the selected learning language",
                items = words.map { word ->
                    VocabularyItem(
                        tamil = word.text,
                        english = word.englishMeaning,
                        transliteration = word.transliteration,
                        emoji = "🔤"
                    )
                }
            )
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
                difficultyLevelOverride = word.difficulty.coerceIn(1, 7)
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
            val sentences = story.text
                .split(Regex("(?<=[.!?।॥])\\s+"))
                .filter(String::isNotBlank)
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
