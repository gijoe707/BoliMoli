package com.openpaperlabs.bolimoli.core.language

import org.json.JSONObject

object PackJsonParser {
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
                loneConsonantCarrier = speech.optString("loneConsonantCarrier").ifBlank { null },
                virama = speech.optString("virama").ifBlank { null },
                direction = direction
            ),
            unitCount = root.optInt("unitCount")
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
                difficulty = unit.optInt("difficulty", 1)
            )
        }
    }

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
                audioAssetKey = word.optString("audioAssetKey")
            )
        }
    }

    fun parseStoriesJson(json: String): List<PackStory> {
        val root = JSONObject(json)
        val stories = root.optJSONArray("stories") ?: return emptyList()
        return (0 until stories.length()).map { index ->
            val story = stories.getJSONObject(index)
            PackStory(
                id = story.getString("id"),
                title = story.optString("title"),
                grade = story.optString("grade", "1"),
                text = story.optString("text")
            )
        }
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
