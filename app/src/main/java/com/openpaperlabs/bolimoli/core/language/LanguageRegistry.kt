package com.openpaperlabs.bolimoli.core.language

/** Reads a file of the curriculum folder, e.g. "index.json" or "hi/words.json". The app reads its assets. */
fun interface PackSource {
    fun read(path: String): String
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
        installed = loaded
    }

    fun get(languageId: String): LanguagePack = installed.getValue(languageId)

    fun read(path: String): String = checkNotNull(source) { "No language packs installed" }.read(path)

    fun loadPack(languageId: String): LoadedPack {
        val loaded = LoadedPack(
            pack = get(languageId),
            units = PackJsonParser.parseUnitsJson(read("$languageId/units.json")),
            words = loadWords(languageId),
            stories = PackJsonParser.parseStoriesJson(read("$languageId/stories.json")),
            activities = PackJsonParser.parseActivitiesJson(read("$languageId/exercises.json")),
            labels = PackJsonParser.parseLabelsJson(read("$languageId/labels.json"))
        )
        val errors = PackValidator.validate(loaded)
        require(errors.isEmpty()) { "Invalid $languageId pack: ${errors.joinToString()}" }
        return loaded
    }

    /** Only the word list, for showing meanings in another language. */
    fun loadWords(languageId: String): List<PackWord> =
        PackJsonParser.parseWordsJson(read("$languageId/words.json"))
}

data class LoadedPack(
    val pack: LanguagePack,
    val units: List<PackUnit>,
    val words: List<PackWord> = emptyList(),
    val stories: List<PackStory> = emptyList(),
    val activities: List<PackActivity> = emptyList(),
    val labels: PackLabels = PackLabels(emptyMap())
)
