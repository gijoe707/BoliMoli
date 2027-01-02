package com.openpaperlabs.bolimoli.core.shelf

import org.json.JSONArray
import org.json.JSONObject

/** A page kept to be read again. Only its words are kept, never the photo. */
data class ShelfPage(
    val id: String,
    /** The learning language it was kept under; the shelf shows one language at a time. */
    val language: String,
    val title: String,
    /** The class or chapter, as the family writes it. Empty when not given. */
    val label: String,
    val text: String,
    val savedAt: Long
)

object Shelf {
    private const val TITLE_WORDS = 4
    const val MAX_NAME_CHARS = 40

    fun defaultTitle(text: String): String = text.trim().split(Regex("\\s+")).take(TITLE_WORDS)
        .joinToString(" ").take(MAX_NAME_CHARS).trim()

    fun holds(pages: List<ShelfPage>, language: String, text: String): Boolean =
        pages.any { it.language == language && it.text == text.trim() }

    /** [pages] with [text] added; unchanged when there is nothing to add or it is there already. */
    fun add(pages: List<ShelfPage>, language: String, text: String, now: Long): List<ShelfPage> {
        val kept = text.trim()
        if (kept.isEmpty() || holds(pages, language, kept)) return pages
        var id = now
        while (pages.any { it.id == id.toString() }) id++
        return pages + ShelfPage(id.toString(), language, defaultTitle(kept), "", kept, now)
    }

    fun rename(pages: List<ShelfPage>, id: String, title: String, label: String): List<ShelfPage> = pages.map {
        if (it.id != id) {
            it
        } else {
            it.copy(
                // A blank name would leave a row with nothing to read
                title = title.trim().take(MAX_NAME_CHARS).ifEmpty { defaultTitle(it.text) },
                label = label.trim().take(MAX_NAME_CHARS)
            )
        }
    }

    fun remove(pages: List<ShelfPage>, id: String): List<ShelfPage> = pages.filterNot { it.id == id }

    /** The pages of [language] under their labels, newest first; pages without a label come last. */
    fun grouped(pages: List<ShelfPage>, language: String): List<Pair<String, List<ShelfPage>>> = pages
        .filter { it.language == language }
        .sortedByDescending { it.savedAt }
        .groupBy { it.label }
        .toList()
        .sortedBy { it.first.isEmpty() }

    fun encode(pages: List<ShelfPage>): String = JSONArray().apply {
        pages.forEach {
            put(
                JSONObject().put("id", it.id).put("language", it.language).put("title", it.title)
                    .put("label", it.label).put("text", it.text).put("savedAt", it.savedAt)
            )
        }
    }.toString()

    /** An unreadable file gives an empty shelf. */
    fun decode(json: String): List<ShelfPage> = try {
        val array = JSONArray(json)
        (0 until array.length()).map { i ->
            val page = array.getJSONObject(i)
            ShelfPage(
                page.getString("id"), page.getString("language"), page.getString("title"),
                page.optString("label"), page.getString("text"), page.optLong("savedAt")
            )
        }
    } catch (e: org.json.JSONException) {
        emptyList()
    }
}
