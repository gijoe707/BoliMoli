package com.openpaperlabs.bolimoli.core.shelf

import android.content.Context
import android.util.Log
import java.io.File
import java.io.IOException

/** One child's shelf, a small file that goes with their progress into a backup. */
class ShelfStore(context: Context, profileId: String) {
    private val file = File(File(context.filesDir, FOLDER), "$profileId.json")

    fun load(): List<ShelfPage> = try {
        if (file.exists()) Shelf.decode(file.readText()) else emptyList()
    } catch (e: IOException) {
        Log.w(TAG, "Could not read the shelf", e)
        emptyList()
    }

    fun save(pages: List<ShelfPage>) {
        try {
            file.parentFile?.mkdirs()
            val part = File(file.path + ".tmp")
            part.writeText(Shelf.encode(pages))
            part.renameTo(file)
        } catch (e: IOException) {
            Log.w(TAG, "Could not save the shelf", e)
        }
    }

    companion object {
        private const val TAG = "ShelfStore"
        private const val FOLDER = "shelf"

        fun delete(context: Context, profileId: String) {
            File(File(context.filesDir, FOLDER), "$profileId.json").delete()
        }

        /** Every shelf, for "delete all data". */
        fun deleteAll(context: Context) {
            File(context.filesDir, FOLDER).deleteRecursively()
        }
    }
}
