package com.openpaperlabs.bolimoli.content

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The optional files of a pack, checked the same way in every language. A pack without a file simply does not
 * have that feature; a file that is there must be complete and must point only at things the pack has.
 */
class PremiumPackValidatorTest {
    /** File name to the array it holds. */
    private val files = mapOf(
        "sound-pairs.json" to "pairs",
        "story-templates.json" to "templates",
        "tongue-twisters.json" to "items",
        "riddles.json" to "items"
    )

    @Test
    fun everyOptionalFileOfEveryPackIsSound() {
        val errors = ArrayList<String>()
        TestPacks.folders(TestPacks.appFolder).forEach { language ->
            val folder = File(TestPacks.appFolder, language)
            val unitIds = ids(read(folder, "units.json").getJSONArray("units"))
            files.forEach { (name, key) ->
                if (!File(folder, name).exists()) return@forEach
                val root = read(folder, name)
                val where = "$language/$name"
                if (root.optInt("schemaVersion") != 1) errors += "$where: schemaVersion is not 1"
                if (root.optString("languageId") != language) errors += "$where: languageId is not $language"
                if (root.optString("reviewStatus") !in setOf("draft", "reviewed")) errors += "$where: no reviewStatus"
                val items = root.optJSONArray(key) ?: JSONArray()
                if (items.length() == 0) errors += "$where: nothing in $key"
                val seen = HashSet<String>()
                for (i in 0 until items.length()) {
                    val item = items.getJSONObject(i)
                    val id = item.optString("id")
                    if (!id.startsWith("$language:")) errors += "$where: id $id does not start with $language:"
                    if (!seen.add(id)) errors += "$where: id $id twice"
                    item.optJSONArray("unitIds")?.let { units ->
                        if (units.length() < 2) errors += "$where: $id needs two letters to compare"
                        for (u in 0 until units.length()) {
                            if (units.getString(u) !in unitIds) errors += "$where: $id names an unknown letter"
                        }
                    }
                }
            }
        }
        assertTrue(errors.joinToString("\n"), errors.isEmpty())
    }

    private fun read(folder: File, name: String) = JSONObject(File(folder, name).readText(Charsets.UTF_8))

    private fun ids(array: JSONArray) = List(array.length()) { array.getJSONObject(it).getString("id") }.toSet()
}
