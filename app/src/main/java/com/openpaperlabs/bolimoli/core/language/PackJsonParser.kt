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
}
