package com.openpaperlabs.bolimoli.core.profile

/** Things a child's animal can wear. Each opens up after so many stickers; nothing is bought. */
object AvatarItems {
    const val NONE = ""

    /** Item id to the stickers needed, in the order they open. The ids are saved in profiles and never change. */
    val ALL = listOf("bow" to 2, "flower" to 4, "cap" to 6, "glasses" to 9, "crown" to 12)

    fun unlocked(item: String, stickers: Int): Boolean =
        item == NONE || ALL.any { it.first == item && stickers >= it.second }
}
