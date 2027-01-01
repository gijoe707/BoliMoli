package com.openpaperlabs.bolimoli.content

import com.openpaperlabs.bolimoli.feature.curriculum.LanguageContent
import com.openpaperlabs.bolimoli.feature.curriculum.PackExerciseContent
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAloudStory

/** What a pack that says "complete" must hold. The numbers are those of docs/language-pack-contract.md. */
object PackMinimums {
    private const val WORDS_PER_GRADE = 80
    private const val WORDS_PER_LEVEL = 10
    private const val READING_WORDS = 700
    private const val SONGS = 13
    private const val PHRASES = 24
    private const val STORIES = 19
    private const val STORIES_PER_GRADE = 5
    private val readingGroups = mapOf(1 to 8, 2 to 8, 3 to 6)
    private val sentences = mapOf(1 to 4..6, 2 to 6..10, 3 to 10..15)
    private val sentenceWords = mapOf(1 to 3..5, 2 to 5..8, 3 to 7..12)

    fun problems(content: LanguageContent): List<String> {
        val found = mutableListOf<String>()
        content.curriculum.units.filter { it.transliteration.isBlank() }.forEach { found += "No transliteration: ${it.id}" }

        val words = content.categories.flatMap { it.items }
        // A pack with its own quiz list is counted by that: how hard a word is goes by its length
        val levels = if (content.loaded.quizWords.isNotEmpty()) {
            PackExerciseContent.quizWords(content.loaded).map { it.difficultyLevel }
        } else {
            content.loaded.words.map { it.difficulty }
        }
        val counts = buildMap {
            for (grade in 1..3) {
                put("reading.$grade", content.reading.sections.flatMap { it.groups }.count { it.grade == grade } to readingGroups.getValue(grade))
                put("vocabulary.$grade", words.count { it.grade == grade } to WORDS_PER_GRADE)
                put("stories.$grade", content.stories.count { it.gradeLevel == "Grade $grade" && rightLength(it, grade) } to STORIES_PER_GRADE)
            }
            for (level in 1..7) put("difficulty.$level", levels.count { it == level } to WORDS_PER_LEVEL)
            val readingWords = content.reading.sections.flatMap { it.groups }.sumOf { it.words.size }
            put("reading.words", readingWords to READING_WORDS)
            put("stories", content.stories.size to STORIES)
            put("songs", content.loaded.songs?.songs.orEmpty().size to SONGS)
            put("phrases", content.loaded.talk?.groups.orEmpty().sumOf { it.phrases.size } to PHRASES)
        }
        val shortfalls = content.pack.shortfalls
        counts.forEach { (key, count) ->
            val (actual, minimum) = count
            val admitted = shortfalls[key]
            when {
                actual < minimum && admitted != actual -> found += "$key is $actual of $minimum, shortfalls says $admitted"
                actual >= minimum && admitted != null -> found += "$key is reached, but is listed in shortfalls"
            }
        }
        (shortfalls.keys - counts.keys).forEach { found += "Unknown shortfall $it" }
        return found
    }

    fun rightLength(story: ReadAloudStory, grade: Int): Boolean =
        story.sentences.size in sentences.getValue(grade) &&
            story.sentences.all { it.words.size in sentenceWords.getValue(grade) }
}
