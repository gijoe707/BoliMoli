package com.openpaperlabs.bolimoli.core.language

data class SpeechMetadata(
    val ttsLocale: String,
    val sttLocale: String,
    val loneConsonantCarrier: String? = null,
    val virama: String? = null,
    val direction: String = "ltr"
)

data class LanguagePack(
    val id: String,
    val schemaVersion: Int,
    val nativeName: String,
    val englishName: String,
    val script: String,
    val direction: String,
    val reviewStatus: String,
    val speech: SpeechMetadata,
    val unitCount: Int = 0,
    /** The pack claims the full Grade 3 content, so the tests enforce the minimum counts. */
    val complete: Boolean = false,
    /** Minimums honestly not reached, with the real count, e.g. "vocabulary.3" to 62. */
    val shortfalls: Map<String, Int> = emptyMap()
)

data class PackUnit(
    val id: String,
    val text: String,
    val kind: String,
    val transliteration: String,
    val difficulty: Int,
    /** For a SYLLABLE: the id of its consonant. */
    val base: String? = null,
    /** For a SYLLABLE: the id of its vowel. A final form, such as a Manipuri lonsum letter, has none. */
    val vowel: String? = null,
    /** The shapes of a letter that changes with its place in a word (Perso-Arabic scripts). */
    val sampleForms: List<String> = emptyList(),
    /** No word starts with this letter, so the lesson asks which word contains it. */
    val containsOnly: Boolean = false,
    /** The id progress is saved under, where it is not [id]: Tamil's letters were once written in Kotlin. */
    val savedId: String? = null,
    /** Texts of the lesson words of this letter, in order. Null: the words of the pack that start with it. */
    val words: List<String>? = null,
    /** What the letter means, where it is a word on its own. */
    val meaning: PackLetterMeaning? = null,
    /** On the vowels page, but never a wrong answer for the vowels. */
    val apart: Boolean = false
)

/** Letters that are easy to hear as one another, from sound-pairs.json. */
data class PackSoundPair(val id: String, val unitIds: List<String>)

/** [text] says the meaning in the pack's own language. */
data class PackLetterMeaning(val text: String, val english: String, val transliteration: String, val concept: String?)

/** A word shown inside lessons only, not in the vocabulary. */
data class PackLessonWord(
    val text: String,
    val englishMeaning: String,
    val transliteration: String,
    val syllables: List<String>,
    val imageKey: String,
    val concept: String?
)

/** A word of "test your knowledge", with its meaning in the pack's own language. */
data class PackQuizWord(
    val text: String,
    val meaning: String,
    val englishMeaning: String,
    val transliteration: String,
    val imageKey: String,
    val audioAssetKey: String,
    val concept: String?
)

data class PackWord(
    val id: String,
    val text: String,
    val transliteration: String,
    val englishMeaning: String,
    val difficulty: Int,
    val imageKey: String,
    val audioAssetKey: String,
    val grade: Int = 1,
    /** One of [VocabularyCategoryIds.ALL]; null for old words, which stay in one common category. */
    val category: String? = null,
    /** Shared English key, e.g. "water". Finds the same word in the pack of another language. */
    val concept: String? = null,
    /** An emoji of its own; without one the category's is shown. */
    val icon: String? = null
)

data class PackStory(
    val id: String,
    val title: String,
    val grade: String,
    /** Split into sentences by the app, unless [sentences] gives them. */
    val text: String,
    /** The id reading places are saved under, where it is not [id]. */
    val savedId: String? = null,
    val englishTitle: String = "",
    val icon: String? = null,
    val description: String = "",
    val reviewStatus: String = "draft",
    val sentences: List<PackSentence> = emptyList(),
    /** Asked after the story has been read. */
    val questions: List<PackQuestion> = emptyList()
)

/** [answer] is the index of the right one among [options]. */
data class PackQuestion(val question: String, val options: List<String>, val answer: Int)

data class PackSentence(val id: String, val text: String, val words: List<String>, val english: String)

/** The lesson steps of a pack, from exercises.json. Empty lists mean the app's usual lesson. */
data class PackLessonPlan(
    /** Step names in order; a step left out is not shown. */
    val flow: List<String> = emptyList(),
    /** A different order for one kind of letter, e.g. "VOWEL". */
    val flowByKind: Map<String, List<String>> = emptyMap(),
    val custom: List<PackCustomExercise> = emptyList()
) {
    fun flowFor(kind: String): List<String> = flowByKind[kind] ?: flow.ifEmpty { STEPS }

    companion object {
        /** "custom" is where the pack's own exercises of that letter go. */
        val STEPS = listOf(
            "precursor", "listening", "reading", "writing_guided", "writing_freehand", "speech",
            "puzzle", "custom", "single_letter_meaning"
        )

        /** Steps a pack may name in a flow that are not there otherwise: \"puzzle\" picks one of them. */
        val PUZZLES = listOf(
            "missing_letter", "find_sound", "match_picture", "blend", "build_word", "recall", "say_act"
        )
    }
}

/** A choose-the-answer step written by the pack, in the pack's own language. */
data class PackCustomExercise(
    val id: String,
    val unitId: String,
    val prompt: String,
    /** Read aloud by the play button; the letter itself when left out. */
    val say: String?,
    val options: List<String>,
    val correctIndex: Int,
    val reviewStatus: String
)

data class PackActivity(
    val id: String,
    val title: String,
    val template: String
)

/** songs.json: short songs for the letters. Optional in a pack. */
data class PackSongs(
    val reviewStatus: String,
    val songs: List<PackSong>,
    /** Everyday spellings in the lyrics, and how a speech recognizer may write the same word. */
    val writtenForms: Map<String, List<String>> = emptyMap()
)

data class PackSong(
    val id: String,
    /** One letter, or all the letters of a recap song. */
    val letters: List<String>,
    val title: String,
    /** File name in the pack's audio folder; empty when nobody has sung it yet. */
    val audioAssetKey: String,
    val lines: List<String>
) {
    companion object {
        /** A line that only says "once more". It is shown as a sign, never sung or read. */
        const val REPEAT = "{repeat}"
    }
}

/** phrases.json: what people really say at home. Optional in a pack. */
data class PackTalk(val reviewStatus: String, val groups: List<PackPhraseGroup>)

data class PackPhraseGroup(val id: String, val key: String, val title: String, val phrases: List<PackPhrase>) {
    companion object {
        val KEYS = listOf("home", "play", "school", "greetings", "feelings")
    }
}

data class PackPhrase(
    val id: String,
    /** Shared English key: finds the same phrase in the pack of another language. */
    val concept: String,
    val spoken: String,
    /** The form used in books, when it is a different one. */
    val written: String?,
    val englishMeaning: String,
    /** Given to the voice in place of [spoken], when it would say that wrongly. */
    val say: String? = null
)

object LanguageIds {
    const val TAMIL = "ta"
    const val HINDI = "hi"

    /** The languages a child can learn, in the order of curriculum/index.json. */
    val learningOrder: List<String> get() = LanguageRegistry.installed.keys.toList()
}

object VocabularyCategoryIds {
    /** Where words without a category go. */
    const val COMMON = "pack-vocabulary"

    /** Every category a pack may use, in the order they are shown. */
    val ALL = listOf(
        "numbers", "days", "months", "body_parts", "family", "animals", "colors", "flowers", "greetings", "phrases",
        "food", "fruits_vegetables", "home", "school", "nature", "vehicles", "actions", "describing", "opposites"
    )
}
