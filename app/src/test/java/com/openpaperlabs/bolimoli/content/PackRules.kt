package com.openpaperlabs.bolimoli.content

import com.openpaperlabs.bolimoli.core.curriculum.PhonicsUnit
import com.openpaperlabs.bolimoli.core.curriculum.LessonExercise
import com.openpaperlabs.bolimoli.core.curriculum.ExerciseType
import com.openpaperlabs.bolimoli.core.language.PackSong
import com.openpaperlabs.bolimoli.feature.curriculum.LanguageContent
import java.lang.Character.UnicodeScript

/** The rules every pack must keep. Each function returns what is wrong, so a test can show all of it at once. */
object PackRules {
    /** Names of a script in pack.json that differ from the Unicode name. */
    private val scriptNames = mapOf("Assamese" to "BENGALI", "Odia" to "ORIYA", "Perso-Arabic" to "ARABIC")
    private val shared = setOf(UnicodeScript.COMMON, UnicodeScript.INHERITED)

    fun script(name: String): UnicodeScript =
        UnicodeScript.forName(scriptNames[name] ?: name.uppercase().replace(' ', '_'))

    /** The characters of [text] that belong to another script. */
    fun foreign(text: String, script: UnicodeScript): String =
        text.codePoints().toArray()
            .filter { UnicodeScript.of(it) != script && UnicodeScript.of(it) !in shared }
            .joinToString("") { String(Character.toChars(it)) }

    fun foreignLetters(content: LanguageContent): List<String> {
        val loaded = content.loaded
        val script = script(loaded.pack.script)
        val texts = loaded.units.flatMap { u -> (listOf(u.text) + u.sampleForms).map { u.id to it } } +
            loaded.words.map { it.id to it.text } +
            loaded.stories.flatMap { listOf(it.id to it.title, it.id to it.text) } +
            content.curriculum.units.map { it.id to it.text } +
            content.categories.flatMap { c -> c.items.map { c.id to it.tamil } } +
            content.stories.flatMap { s -> s.sentences.map { s.id to it.text } } +
            content.reading.sections.flatMap { it.groups }.flatMap { g -> (g.letters + g.words + g.titleTamil).map { g.id to it } } +
            loaded.labels.allTexts().map { "labels.json" to it } +
            loaded.songs?.songs.orEmpty().flatMap { s ->
                (s.letters + s.title + s.lines.filter { it != PackSong.REPEAT }).map { s.id to it }
            } +
            loaded.talk?.groups.orEmpty().flatMap { g ->
                g.phrases.flatMap { p -> listOfNotNull(p.spoken, p.written, p.say).map { p.id to it } } + (g.id to g.title)
            }
        return texts.mapNotNull { (id, text) ->
            foreign(text, script).takeIf { it.isNotEmpty() }?.let { "$id: $it in $text" }
        }
    }

    fun ids(content: LanguageContent): List<String> =
        content.loaded.run {
            units.map { it.id } + words.map { it.id } + stories.map { it.id } + songs?.songs.orEmpty().map { it.id } +
                talk?.groups.orEmpty().flatMap { g -> g.phrases.map { it.id } + g.id }
        }

    fun repeatedWords(content: LanguageContent): List<String> {
        val inFile = content.loaded.words.groupBy { it.category }.flatMap { (category, words) -> repeats("$category", words.map { it.text }) }
        return inFile + content.categories.flatMap { c -> repeats(c.id, c.items.map { it.tamil }) }
    }

    private fun repeats(where: String, texts: List<String>) =
        texts.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.map { "$where: $it" }

    private val choiceSteps = setOf(ExerciseType.LISTENING_SKILL_TEST, ExerciseType.READING_SKILL_TEST)

    fun choiceSteps(content: LanguageContent): List<LessonExercise> =
        content.curriculum.units.flatMap { content.curriculum.exercisesFor(it.id) }.filter { it.type in choiceSteps }

    fun badChoices(content: LanguageContent): List<String> = choiceSteps(content).mapNotNull { step ->
        val right = step.options.count { it.isCorrect }
        val texts = step.options.map { it.text }
        when {
            right != 1 -> "${step.id}: $right right answers"
            texts.size < 2 -> "${step.id}: ${texts.size} options"
            texts.any { it.isBlank() } -> "${step.id}: empty option"
            texts.toSet().size != texts.size -> "${step.id}: repeated option in $texts"
            else -> null
        }
    }

    fun missingLessons(content: LanguageContent): List<PhonicsUnit> =
        content.curriculum.units.filter { content.curriculum.exercisesFor(it.id).size < 4 }
}
