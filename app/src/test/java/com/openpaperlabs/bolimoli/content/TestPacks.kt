package com.openpaperlabs.bolimoli.content

import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import com.openpaperlabs.bolimoli.core.language.PackSource
import com.openpaperlabs.bolimoli.feature.curriculum.LanguageContent
import java.io.File

/** The packs on disk: those of the app, and the small samples that only the tests use. */
object TestPacks {
    private val module = listOf(File("."), File("app")).first { File(it, "src/main/assets").exists() }
    val appFolder = File(module, "src/main/assets/curriculum")
    val sampleFolder = File(module, "src/test/resources/sample-packs")

    fun resource(name: String): String = File(module, "src/test/resources/$name").readText(Charsets.UTF_8)

    /** Every language folder, whether index.json lists it or not. */
    fun folders(root: File): List<String> =
        root.listFiles { f -> f.isDirectory }.orEmpty().map { it.name }.sorted()

    fun source(root: File) = PackSource { path -> File(root, path).readText(Charsets.UTF_8) }

    fun installApp() = LanguageRegistry.install(source(appFolder))

    /** One language of the app. */
    fun app(id: String): LanguageContent {
        installApp()
        return LanguageContent.of(LanguageRegistry.loadPack(id), source(appFolder).read("$id/reading-practice.json"))
    }

    /** The content of every folder of [root]. The registry lists the languages of [root] afterwards. */
    fun contents(root: File): List<LanguageContent> {
        val files = source(root)
        val index = folders(root).joinToString(",") { "\"$it\"" }
        LanguageRegistry.install { path -> if (path == "index.json") """{"languages":[$index]}""" else files.read(path) }
        return folders(root).map { id ->
            LanguageContent.of(LanguageRegistry.loadPack(id), files.read("$id/reading-practice.json"))
        }
    }
}
