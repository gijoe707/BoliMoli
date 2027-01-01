package com.openpaperlabs.bolimoli.core.language

import java.text.Normalizer

object PackValidator {
    private val UNIT_KINDS = setOf("VOWEL", "CONSONANT", "SYLLABLE", "SPECIAL")

    fun validate(pack: LanguagePack): List<String> {
        val errors = mutableListOf<String>()
        if (pack.schemaVersion != 1) errors += "Unsupported schemaVersion ${pack.schemaVersion}"
        if (pack.id.isBlank()) errors += "Pack id is required"
        if (pack.nativeName.isBlank()) errors += "Native name is required"
        if (pack.englishName.isBlank()) errors += "English name is required"
        if (pack.speech.ttsLocale.isBlank()) errors += "TTS locale is required"
        if (pack.speech.sttLocale.isBlank()) errors += "STT locale is required"
        if (pack.reviewStatus !in setOf("draft", "reviewed")) errors += "Invalid reviewStatus ${pack.reviewStatus}"
        if (pack.direction !in setOf("ltr", "rtl")) errors += "Invalid direction ${pack.direction}"
        return errors
    }

    /** Checks the letters, words and stories against each other. */
    fun validate(loaded: LoadedPack): List<String> {
        val errors = validate(loaded.pack).toMutableList()
        val id = loaded.pack.id
        if (loaded.pack.unitCount != loaded.units.size) {
            errors += "unitCount ${loaded.pack.unitCount} != units ${loaded.units.size}"
        }
        val ids = loaded.units.map { it.id } + loaded.words.map { it.id } + loaded.stories.map { it.id } +
            loaded.songs?.songs.orEmpty().map { it.id } +
            loaded.talk?.groups.orEmpty().flatMap { group -> listOf(group.id) + group.phrases.map { it.id } }
        ids.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.forEach { errors += "Id used twice: $it" }
        ids.filterNot { it.startsWith("$id:") }.forEach { errors += "Id does not start with $id: $it" }

        val consonants = loaded.units.filter { it.kind == "CONSONANT" }.map { it.id }.toSet()
        val vowels = loaded.units.filter { it.kind == "VOWEL" || it.kind == "SPECIAL" }.map { it.id }.toSet()
        loaded.units.forEach { unit ->
            if (unit.kind !in UNIT_KINDS) errors += "Unknown kind ${unit.kind} of ${unit.id}"
            if (unit.base != null && unit.base !in consonants) errors += "Unknown base ${unit.base} of ${unit.id}"
            if (unit.vowel != null && unit.vowel !in vowels) errors += "Unknown vowel ${unit.vowel} of ${unit.id}"
            if (unit.vowel != null && unit.base == null) errors += "Vowel without a base: ${unit.id}"
        }
        loaded.words.forEach { word ->
            if (word.category != null && word.category !in VocabularyCategoryIds.ALL) {
                errors += "Unknown category ${word.category} of ${word.id}"
            }
            if (word.grade !in 1..3) errors += "Grade ${word.grade} of ${word.id}"
            if (word.difficulty !in 1..7) errors += "Difficulty ${word.difficulty} of ${word.id}"
        }
        loaded.stories.forEach { story ->
            if (story.grade !in setOf("1", "2", "3")) errors += "Grade ${story.grade} of ${story.id}"
            story.questions.forEach {
                if (it.question.isBlank() || it.options.size < 2 || it.answer !in it.options.indices) {
                    errors += "Question of ${story.id}"
                }
            }
        }
        val lessonWords = loaded.lessonWords.map { it.text }.toSet()
        loaded.units.forEach { unit ->
            unit.words.orEmpty().filterNot { it in lessonWords }
                .forEach { errors += "Unknown lesson word $it of ${unit.id}" }
        }
        val unitIds = loaded.units.map { it.id }.toSet()
        loaded.strokes.keys.filterNot { it in unitIds }.forEach { errors += "Stroke guide for unknown unit $it" }
        loaded.strokes.values.flatten().flatten()
            .filter { (x, y) -> x !in 0f..1f || y !in 0f..1f }
            .forEach { errors += "Stroke point outside the square: $it" }
        loaded.units.mapNotNull { it.savedId }.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
            .forEach { errors += "savedId used twice: $it" }
        errors += planErrors(loaded)
        loaded.songs?.let { errors += songErrors(it) }
        loaded.talk?.let { errors += talkErrors(it) }
        return errors
    }

    private fun planErrors(loaded: LoadedPack): List<String> = buildList {
        val plan = loaded.lessonPlan
        (plan.flow + plan.flowByKind.values.flatten()).distinct().filterNot { it in PackLessonPlan.STEPS || it in PackLessonPlan.PUZZLES }
            .forEach { add("Unknown lesson step $it") }
        plan.flowByKind.keys.filterNot { it in UNIT_KINDS }.forEach { add("Unknown kind $it in lessonFlowByKind") }
        val unitIds = loaded.units.map { it.id }.toSet()
        plan.custom.groupingBy { it.id }.eachCount().filterValues { it > 1 }.keys.forEach { add("Id used twice: $it") }
        plan.custom.forEach { exercise ->
            if (!exercise.id.startsWith("${loaded.pack.id}:")) add("Id does not start with ${loaded.pack.id}: ${exercise.id}")
            if (exercise.unitId !in unitIds) add("Unknown unit ${exercise.unitId} of ${exercise.id}")
            if (exercise.options.size !in 2..4 || exercise.options.toSet().size != exercise.options.size) {
                add("${exercise.id} needs 2 to 4 different options")
            }
            if (exercise.correctIndex !in exercise.options.indices) add("No right answer in ${exercise.id}")
            if (exercise.reviewStatus !in REVIEW) add("Invalid reviewStatus ${exercise.reviewStatus} of ${exercise.id}")
            (listOfNotNull(exercise.prompt, exercise.say) + exercise.options)
                .forEach { textError(exercise.id, it)?.let(::add) }
        }
    }

    private fun songErrors(book: PackSongs): List<String> = buildList {
        if (book.reviewStatus !in REVIEW) add("Invalid reviewStatus ${book.reviewStatus} in songs.json")
        if (book.songs.isEmpty()) add("songs.json has no songs")
        book.songs.forEach { song ->
            if (song.letters.isEmpty()) add("No letters in ${song.id}")
            if (song.lines.none { it != PackSong.REPEAT }) add("No lines in ${song.id}")
            (song.letters + song.title + song.lines).forEach { textError(song.id, it)?.let(::add) }
        }
        book.writtenForms.forEach { (word, forms) ->
            (forms + word).forEach { textError("writtenForms", it)?.let(::add) }
        }
    }

    private fun talkErrors(talk: PackTalk): List<String> = buildList {
        if (talk.reviewStatus !in REVIEW) add("Invalid reviewStatus ${talk.reviewStatus} in phrases.json")
        if (talk.groups.isEmpty()) add("phrases.json has no groups")
        talk.groups.forEach { group ->
            if (group.key !in PackPhraseGroup.KEYS) add("Unknown key ${group.key} of ${group.id}")
            if (group.phrases.isEmpty()) add("No phrases in ${group.id}")
            textError(group.id, group.title)?.let(::add)
            group.phrases.forEach { phrase ->
                listOfNotNull(phrase.spoken, phrase.written, phrase.say, phrase.englishMeaning, phrase.concept)
                    .forEach { textError(phrase.id, it)?.let(::add) }
            }
        }
        talk.groups.flatMap { it.phrases }.groupingBy { it.concept }.eachCount().filterValues { it > 1 }.keys
            .forEach { add("Concept used twice in phrases.json: $it") }
    }

    private fun textError(id: String, text: String): String? = when {
        text.isBlank() -> "Empty text in $id"
        !Normalizer.isNormalized(text, Normalizer.Form.NFC) -> "Not NFC in $id: $text"
        else -> null
    }

    private val REVIEW = setOf("draft", "reviewed")
}
