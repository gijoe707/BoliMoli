package com.openpaperlabs.bolimoli.ui.theme

/** A look for the sky of the home page and lessons. Each opens after so many stickers. [id] is what is saved. */
enum class SkyTheme(val id: String, val stickers: Int) {
    CLEAR("", 0),
    MONSOON("monsoon", 3),
    LANTERNS("lanterns", 6),
    HARVEST("harvest", 9);

    companion object {
        fun of(id: String): SkyTheme = entries.firstOrNull { it.id == id } ?: CLEAR
    }
}
