package com.openpaperlabs.bolimoli.core.speech

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import java.io.File

/**
 * The offline speech of each language: an on-demand asset pack that Google Play downloads, so the app needs no
 * internet permission. Without it a language is heard by the phone's recognizer, which may go online.
 */
object SpeechPacks {
    /**
     * Every language taught, as listed in curriculum/index.json. Sindhi, Manipuri and Kashmiri did badly in
     * tests, and many are unmeasured.
     */
    val LANGUAGES: List<String> get() = LanguageRegistry.installed.keys.toList()

    /** The model takes over 500 MB while it runs. */
    private const val MB = 1_000_000L
    private const val MIN_MEMORY = 2_800_000_000L

    private val packs = PackDownloads("speech_") { context, language -> modelDir(context, language) != null }

    /** Compose state: a screen that reads it is redrawn when it changes. */
    fun state(language: String): PackState = packs.state(language)

    fun canRun(context: Context): Boolean {
        val memory = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(memory)
        return Build.SUPPORTED_64_BIT_ABIS.isNotEmpty() && memory.totalMem >= MIN_MEMORY
    }

    /** Where the model of [language] is, or null if it is not downloaded. */
    fun modelDir(context: Context, language: String): File? {
        if (language !in LANGUAGES) return null
        val assets = packs.assetsPath(context, language) ?: return null
        return File(assets, "indic/$language").takeIf {
            File(it, "model.int8.onnx").isFile && File(it, "tokens.txt").isFile
        }
    }

    /** Finds out about the download of [language]: only for the language on screen, never in a loop. */
    fun refresh(context: Context, language: String) = packs.refresh(context, language)

    /** The languages whose download is on the phone. Asks only the phone, not Play. */
    fun installed(context: Context): List<String> = LANGUAGES.filter { language ->
        // Reading the state makes the screen redraw after a download or a delete
        packs.state(language)
        modelDir(context, language) != null
    }

    fun download(context: Context, language: String) = packs.download(context, language)

    fun cancel(context: Context, language: String) = packs.cancel(context, language)

    fun confirm(context: Context, launcher: ActivityResultLauncher<IntentSenderRequest>) =
        packs.confirm(context, launcher)

    fun delete(context: Context, language: String) {
        IndicModel.unload(language)
        packs.delete(context, language)
    }
}
