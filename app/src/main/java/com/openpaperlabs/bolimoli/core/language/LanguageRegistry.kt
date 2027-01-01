package com.openpaperlabs.bolimoli.core.language

import com.openpaperlabs.bolimoli.BuildConfig

/** Reads a file of the curriculum folder, e.g. "index.json" or "hi/words.json". The app reads its assets. */
fun interface PackSource {
    fun read(path: String): String

    /** Null when the pack does not have this optional file. */
    fun readOrNull(path: String): String? = try {
        read(path)
    } catch (_: java.io.IOException) {
        null
    }
}

/**
 * The languages a child can learn. curriculum/index.json lists them; nothing about a language is written in Kotlin.
 * Every function here reads files, so none of them may run on the main thread.
 */
object LanguageRegistry {
    @Volatile
    private var source: PackSource? = null

    /** The pack.json of every listed language, in picker order. Empty until [install] has run. */
    @Volatile
    var installed: Map<String, LanguagePack> = emptyMap()
        private set

    val isReady: Boolean get() = installed.isNotEmpty()

    fun install(packs: PackSource) {
        val languages = PackJsonParser.parseIndexJson(packs.read("index.json"))
        require(languages.isNotEmpty()) { "index.json lists no language" }
        val loaded = languages.associateWith { id ->
            PackJsonParser.parsePackJson(packs.read("$id/pack.json"))
                .also { require(it.id == id) { "The pack in folder $id has the id ${it.id}" } }
        }
        source = packs
        words.clear()
        talk.clear()
        installed = loaded
    }

    fun get(languageId: String): LanguagePack = installed.getValue(languageId)

    fun read(path: String): String = checkNotNull(source) { "No language packs installed" }.read(path)

    private fun readOrNull(path: String): String? =
        checkNotNull(source) { "No language packs installed" }.readOrNull(path)

    fun loadPack(languageId: String): LoadedPack {
        val unitsJson = read("$languageId/units.json")
        val loaded = LoadedPack(
            pack = get(languageId),
            units = PackJsonParser.parseUnitsJson(unitsJson),
            lessonWords = PackJsonParser.parseLessonWordsJson(unitsJson),
            quizWords = PackJsonParser.parseQuizWordsJson(read("$languageId/words.json")),
            strokes = readOrNull("$languageId/stroke-guides.json")
                ?.let(PackJsonParser::parseStrokeGuidesJson).orEmpty(),
            words = loadWords(languageId),
            stories = PackJsonParser.parseStoriesJson(read("$languageId/stories.json")),
            activities = PackJsonParser.parseActivitiesJson(read("$languageId/exercises.json")),
            lessonPlan = PackJsonParser.parseLessonPlanJson(read("$languageId/exercises.json")),
            labels = PackJsonParser.parseLabelsJson(read("$languageId/labels.json")),
            songs = readOrNull("$languageId/songs.json")?.let(PackJsonParser::parseSongsJson),
            talk = loadTalk(languageId),
            soundPairs = readOrNull("$languageId/sound-pairs.json")?.let(PackJsonParser::parseSoundPairsJson).orEmpty()
        )
        // The packs are part of the app and the unit tests check every one, so a release does not check them again
        if (BuildConfig.DEBUG) {
            val errors = PackValidator.validate(loaded)
            require(errors.isEmpty()) { "Invalid $languageId pack: ${errors.joinToString()}" }
        }
        return loaded
    }

    /** Only the word list, for showing meanings in another language. */
    fun loadWords(languageId: String): List<PackWord> = words.get(languageId) {
        PackJsonParser.parseWordsJson(read("$languageId/words.json"))
    }

    /** Null when the pack has no phrases. */
    fun loadTalk(languageId: String): PackTalk? = talk.get(languageId) {
        Optional(readOrNull("$languageId/phrases.json")?.let(PackJsonParser::parsePhrasesJson))
    }.value

    private val words = RecentCache<List<PackWord>>()
    private val talk = RecentCache<Optional<PackTalk>>()

    private class Optional<T>(val value: T?)

    /** The last few languages asked for, so that going back and forth does not read their files again. */
    private class RecentCache<V : Any> {
        private val entries = object : LinkedHashMap<String, V>(4, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, V>?) = size > 3
        }

        @Synchronized
        fun get(key: String, load: () -> V): V = entries[key] ?: load().also { entries[key] = it }

        @Synchronized
        fun clear() = entries.clear()
    }
}

data class LoadedPack(
    val pack: LanguagePack,
    val units: List<PackUnit>,
    val words: List<PackWord> = emptyList(),
    val stories: List<PackStory> = emptyList(),
    val activities: List<PackActivity> = emptyList(),
    val labels: PackLabels = PackLabels(emptyMap()),
    /** Null when the pack has no songs.json; the section is hidden then. */
    val songs: PackSongs? = null,
    /** Null when the pack has no phrases.json; the section is hidden then. */
    val talk: PackTalk? = null,
    val lessonPlan: PackLessonPlan = PackLessonPlan(),
    val lessonWords: List<PackLessonWord> = emptyList(),
    val quizWords: List<PackQuizWord> = emptyList(),
    /** Tracing shapes by unit id. */
    val strokes: Map<String, List<List<Pair<Float, Float>>>> = emptyMap(),
    /** Empty when the pack has no sound-pairs.json; the game is hidden then. */
    val soundPairs: List<PackSoundPair> = emptyList()
)
