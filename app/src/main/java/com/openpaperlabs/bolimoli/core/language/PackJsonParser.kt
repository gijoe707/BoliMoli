package com.openpaperlabs.bolimoli.core.language

import org.json.JSONObject

object PackJsonParser {
    /** Language ids of curriculum/index.json, in picker order. */
    fun parseIndexJson(json: String): List<String> {
        val languages = JSONObject(json).getJSONArray("languages")
        return List(languages.length()) { languages.getString(it) }
    }

    fun parseLabelsJson(json: String): PackLabels {
        val root = JSONObject(json)
        val missing = ArrayList<String>()
        val groups = PackLabels.REQUIRED.mapValues { (group, keys) ->
            val texts = root.optJSONObject(group) ?: JSONObject()
            keys.associateWith { key ->
                (texts.text(key) ?: "").also { if (it.isBlank()) missing += "$group.$key" }
            }
        }
        require(missing.isEmpty()) { "labels.json has no text for ${missing.joinToString()}" }
        return PackLabels(groups)
    }

    /** The text under [key], or null when it is missing, null or blank. optString turns null into the text "null". */
    private fun JSONObject.text(key: String): String? =
        if (isNull(key)) null else optString(key).ifBlank { null }

    fun parsePackJson(json: String): LanguagePack {
        val root = JSONObject(json)
        val speech = root.optJSONObject("speechRules") ?: JSONObject()
        val direction = root.optString("direction", "ltr")
        return LanguagePack(
            id = root.getString("id"),
            schemaVersion = root.getInt("schemaVersion"),
            nativeName = root.getString("nativeName"),
            englishName = root.getString("englishName"),
            script = root.getString("script"),
            direction = direction,
            reviewStatus = root.getString("reviewStatus"),
            speech = SpeechMetadata(
                ttsLocale = root.getString("ttsLocale"),
                sttLocale = root.getString("sttLocale"),
                loneConsonantCarrier = speech.text("loneConsonantCarrier"),
                virama = speech.text("virama"),
                direction = direction
            ),
            unitCount = root.optInt("unitCount"),
            complete = root.optBoolean("complete"),
            shortfalls = root.optJSONObject("shortfalls")?.let { counts ->
                counts.keys().asSequence().associateWith { counts.getInt(it) }
            }.orEmpty()
        )
    }

    fun parseUnitsJson(json: String): List<PackUnit> {
        val root = JSONObject(json)
        val units = root.getJSONArray("units")
        return (0 until units.length()).map { index ->
            val unit = units.getJSONObject(index)
            PackUnit(
                id = unit.getString("id"),
                text = unit.getString("text"),
                kind = unit.getString("kind"),
                transliteration = unit.optString("transliteration"),
                difficulty = unit.optInt("difficulty", 1),
                base = unit.text("base"),
                vowel = unit.text("vowel"),
                sampleForms = unit.optJSONArray("sampleForms")?.let { forms ->
                    List(forms.length()) { forms.getString(it) }
                }.orEmpty(),
                containsOnly = unit.optBoolean("containsOnly"),
                savedId = unit.text("savedId"),
                words = if (unit.has("words")) unit.texts("words") else null,
                meaning = unit.optJSONObject("meaning")?.let {
                    PackLetterMeaning(it.getString("text"), it.getString("english"), it.optString("transliteration"), it.text("concept"))
                },
                apart = unit.optBoolean("apart")
            )
        }
    }

    /** The "lessonWords" of units.json; most packs have none. */
    fun parseLessonWordsJson(json: String): List<PackLessonWord> = JSONObject(json).objects("lessonWords") {
        PackLessonWord(
            text = it.getString("text"),
            englishMeaning = it.getString("englishMeaning"),
            transliteration = it.optString("transliteration"),
            syllables = it.texts("syllables"),
            imageKey = it.optString("imageKey"),
            concept = it.text("concept")
        )
    }

    /** The "quizWords" of words.json. Without them the quiz asks the vocabulary. */
    fun parseQuizWordsJson(json: String): List<PackQuizWord> = JSONObject(json).objects("quizWords") {
        PackQuizWord(
            text = it.getString("text"),
            meaning = it.getString("meaning"),
            englishMeaning = it.getString("englishMeaning"),
            transliteration = it.optString("transliteration"),
            imageKey = it.optString("imageKey"),
            audioAssetKey = it.optString("audioAssetKey"),
            concept = it.text("concept")
        )
    }

    /** stroke-guides.json: tracing shapes by unit id, each a list of strokes of [x, y] points from 0 to 1. */
    fun parseStrokeGuidesJson(json: String): Map<String, List<List<Pair<Float, Float>>>> {
        val guides = JSONObject(json).getJSONObject("guides")
        return guides.keys().asSequence().associateWith { id ->
            val strokes = guides.getJSONArray(id)
            List(strokes.length()) { s ->
                val points = strokes.getJSONArray(s)
                List(points.length()) { p ->
                    val point = points.getJSONArray(p)
                    point.getDouble(0).toFloat() to point.getDouble(1).toFloat()
                }
            }
        }
    }

    private fun <T> JSONObject.objects(key: String, read: (JSONObject) -> T): List<T> {
        val array = optJSONArray(key) ?: return emptyList()
        return List(array.length()) { read(array.getJSONObject(it)) }
    }

    fun parseSoundPairsJson(json: String): List<PackSoundPair> =
        JSONObject(json).objects("pairs") { PackSoundPair(it.getString("id"), it.texts("unitIds")) }

    fun parseWordsJson(json: String): List<PackWord> {
        val root = JSONObject(json)
        val words = root.optJSONArray("words") ?: return emptyList()
        return (0 until words.length()).map { index ->
            val word = words.getJSONObject(index)
            PackWord(
                id = word.getString("id"),
                text = word.getString("text"),
                transliteration = word.optString("transliteration"),
                englishMeaning = word.optString("englishMeaning"),
                difficulty = word.optInt("difficulty", 1),
                imageKey = word.optString("imageKey"),
                audioAssetKey = word.optString("audioAssetKey"),
                grade = word.optInt("grade", 1),
                category = word.text("category"),
                concept = word.text("concept"),
                icon = word.text("icon")
            )
        }
    }

    fun parseStoriesJson(json: String): List<PackStory> {
        val root = JSONObject(json)
        val stories = root.optJSONArray("stories") ?: return emptyList()
        val fileStatus = root.optString("reviewStatus", "draft")
        return (0 until stories.length()).map { index ->
            val story = stories.getJSONObject(index)
            val sentences = story.objects("sentences") {
                val text = it.getString("text")
                PackSentence(
                    id = it.getString("id"),
                    text = text,
                    words = if (it.has("words")) it.texts("words") else text.split(" "),
                    english = it.optString("english")
                )
            }
            PackStory(
                id = story.getString("id"),
                title = story.optString("title"),
                grade = story.optString("grade", "1"),
                text = story.optString("text"),
                savedId = story.text("savedId"),
                englishTitle = story.optString("englishTitle"),
                icon = story.text("icon"),
                description = story.optString("description"),
                reviewStatus = story.text("reviewStatus") ?: fileStatus,
                sentences = sentences,
                questions = story.objects("questions") {
                    PackQuestion(it.getString("question"), it.texts("options"), it.getInt("answer"))
                }
            )
        }
    }

    fun parseSongsJson(json: String): PackSongs {
        val root = JSONObject(json)
        val songs = root.getJSONArray("songs")
        val forms = root.optJSONObject("writtenForms")
        return PackSongs(
            reviewStatus = root.getString("reviewStatus"),
            songs = List(songs.length()) { index ->
                val song = songs.getJSONObject(index)
                PackSong(
                    id = song.getString("id"),
                    letters = song.texts("letters"),
                    title = song.getString("title"),
                    audioAssetKey = song.optString("audioAssetKey"),
                    lines = song.texts("lines")
                )
            },
            writtenForms = forms?.keys()?.asSequence()?.associateWith { forms.texts(it) }.orEmpty()
        )
    }

    fun parsePhrasesJson(json: String): PackTalk {
        val root = JSONObject(json)
        val groups = root.getJSONArray("groups")
        return PackTalk(
            reviewStatus = root.getString("reviewStatus"),
            groups = List(groups.length()) { index ->
                val group = groups.getJSONObject(index)
                val phrases = group.getJSONArray("phrases")
                PackPhraseGroup(
                    id = group.getString("id"),
                    key = group.getString("key"),
                    title = group.getString("title"),
                    phrases = List(phrases.length()) {
                        val phrase = phrases.getJSONObject(it)
                        PackPhrase(
                            id = phrase.getString("id"),
                            concept = phrase.getString("concept"),
                            spoken = phrase.getString("spoken"),
                            written = phrase.text("written"),
                            englishMeaning = phrase.getString("englishMeaning"),
                            say = phrase.text("say")
                        )
                    }
                )
            }
        )
    }

    private fun JSONObject.texts(key: String): List<String> =
        getJSONArray(key).let { array -> List(array.length()) { array.getString(it) } }

    fun parseLessonPlanJson(json: String): PackLessonPlan {
        val root = JSONObject(json)
        val byKind = root.optJSONObject("lessonFlowByKind")
        return PackLessonPlan(
            flow = if (root.has("lessonFlow")) root.texts("lessonFlow") else emptyList(),
            flowByKind = byKind?.keys()?.asSequence()?.associateWith { byKind.texts(it) }.orEmpty(),
            custom = root.objects("customExercises") {
                PackCustomExercise(
                    id = it.getString("id"),
                    unitId = it.getString("unitId"),
                    prompt = it.getString("prompt"),
                    say = it.text("say"),
                    options = it.texts("options"),
                    correctIndex = it.getInt("correctIndex"),
                    reviewStatus = it.optString("reviewStatus", "draft")
                )
            }
        )
    }

    fun parseActivitiesJson(json: String): List<PackActivity> {
        val root = JSONObject(json)
        val activities = root.optJSONArray("activities") ?: return emptyList()
        return (0 until activities.length()).map { index ->
            val activity = activities.getJSONObject(index)
            PackActivity(
                id = activity.getString("id"),
                title = activity.optString("title"),
                template = activity.getString("template")
            )
        }
    }
}
