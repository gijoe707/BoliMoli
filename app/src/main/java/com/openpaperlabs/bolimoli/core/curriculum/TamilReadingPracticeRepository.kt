package com.openpaperlabs.bolimoli.core.curriculum

import android.content.Context
import java.text.Normalizer
import org.json.JSONArray
import org.json.JSONObject

data class TamilReadingPracticePack(
    val reviewStatus: String,
    val sections: List<TamilReadingPracticeSection>
)

data class TamilReadingPracticeSection(
    val id: String,
    val titleTamil: String,
    val titleEnglish: String,
    val groups: List<TamilReadingPracticeGroup>
)

data class TamilReadingPracticeGroup(
    val id: String,
    val titleTamil: String,
    val titleEnglish: String,
    val letters: List<String>,
    val words: List<String>,
    val showHandwrittenReference: Boolean
)

object TamilReadingPracticeRepository {
    private const val ASSET_PATH = "curriculum/ta/reading-practice.json"
    private const val SUPPORTED_SCHEMA_VERSION = 1

    fun load(context: Context): TamilReadingPracticePack {
        val source = context.assets.open(ASSET_PATH).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(source)
        val schemaVersion = root.getInt("schemaVersion")
        require(schemaVersion == SUPPORTED_SCHEMA_VERSION) {
            "Unsupported Tamil reading practice schema version: $schemaVersion"
        }

        val reviewStatus = root.requiredText("reviewStatus")
        val sections = root.getJSONArray("sections").toObjects().map { section ->
            TamilReadingPracticeSection(
                id = section.requiredText("id"),
                titleTamil = section.requiredText("titleTamil"),
                titleEnglish = section.requiredText("titleEnglish"),
                groups = section.getJSONArray("groups").toObjects().map { group ->
                    val letters = group.requiredTokens("letters")
                    val words = group.requiredTokens("words")
                    require(letters.isNotEmpty() && words.isNotEmpty()) {
                        "Reading practice group '${group.optString("id")}' needs letters and words"
                    }
                    TamilReadingPracticeGroup(
                        id = group.requiredText("id"),
                        titleTamil = group.requiredText("titleTamil"),
                        titleEnglish = group.requiredText("titleEnglish"),
                        letters = letters,
                        words = words,
                        showHandwrittenReference = group.getBoolean("showHandwrittenReference")
                    )
                }
            )
        }
        require(sections.isNotEmpty()) { "Tamil reading practice pack has no sections" }
        val groupIds = sections.flatMap { it.groups }.map { it.id }
        require(groupIds.size == groupIds.distinct().size) { "Tamil reading practice group IDs must be unique" }
        return TamilReadingPracticePack(reviewStatus, sections)
    }

    private fun JSONObject.requiredText(key: String): String =
        getString(key).trim().also { require(it.isNotEmpty()) { "Reading practice field '$key' is empty" } }

    private fun JSONObject.requiredTokens(key: String): List<String> =
        requiredText(key).split(WHITESPACE).filter(String::isNotBlank)

    private fun JSONArray.toObjects(): List<JSONObject> =
        List(length()) { index -> getJSONObject(index) }

    private val WHITESPACE = Regex("\\s+")
}

object TamilReadingPracticeLogic {
    fun isTargetComplete(target: String, enteredGraphemes: List<String>): Boolean =
        Normalizer.normalize(enteredGraphemes.joinToString(""), Normalizer.Form.NFC) ==
            Normalizer.normalize(target, Normalizer.Form.NFC)
}
