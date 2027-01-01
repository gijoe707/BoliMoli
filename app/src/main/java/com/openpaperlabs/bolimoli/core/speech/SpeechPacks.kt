package com.openpaperlabs.bolimoli.core.speech

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.runtime.mutableStateMapOf
import com.google.android.play.core.assetpacks.AssetPackException
import com.google.android.play.core.assetpacks.AssetPackManager
import com.google.android.play.core.assetpacks.AssetPackManagerFactory
import com.google.android.play.core.assetpacks.AssetPackState
import com.google.android.play.core.assetpacks.AssetPackStateUpdateListener
import com.google.android.play.core.assetpacks.model.AssetPackErrorCode
import com.google.android.play.core.assetpacks.model.AssetPackStatus
import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import java.io.File

/**
 * The offline speech of each language: an on-demand asset pack that Google Play downloads, so the app needs no
 * internet permission. Without it a language is heard by the phone's recognizer, which may go online.
 */
object SpeechPacks {
    private const val TAG = "SpeechPacks"

    /**
     * Every language taught, as listed in curriculum/index.json. Sindhi, Manipuri and Kashmiri did badly in
     * tests, and many are unmeasured.
     */
    val LANGUAGES: List<String> get() = LanguageRegistry.installed.keys.toList()

    /** The model takes over 500 MB while it runs. */
    private const val MB = 1_000_000L
    private const val MIN_MEMORY = 2_800_000_000L

    private val states = mutableStateMapOf<String, PackState>()
    private var manager: AssetPackManager? = null

    /**
     * When Play was asked about each language. It throttles an app that asks often, so an answer is kept, and a
     * request that got none is repeated only after [RETRY_AFTER_MS].
     */
    private val asked = mutableMapOf<String, Long>()
    private const val RETRY_AFTER_MS = 60_000L

    private fun name(language: String) = "speech_$language"

    private fun manager(context: Context): AssetPackManager = manager
        ?: AssetPackManagerFactory.getInstance(context.applicationContext).also {
            it.registerListener(AssetPackStateUpdateListener(::update))
            manager = it
        }

    /** Compose state: a screen that reads it is redrawn when it changes. */
    fun state(language: String): PackState = states[language] ?: PackState.Checking

    fun canRun(context: Context): Boolean {
        val memory = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(memory)
        return Build.SUPPORTED_64_BIT_ABIS.isNotEmpty() && memory.totalMem >= MIN_MEMORY
    }

    /** Where the model of [language] is, or null if it is not downloaded. */
    fun modelDir(context: Context, language: String): File? {
        if (language !in LANGUAGES) return null
        val assets = try {
            manager(context).getPackLocation(name(language))?.assetsPath()
        } catch (e: Exception) {
            Log.w(TAG, "no pack location for $language", e)
            null
        } ?: return null
        return File(assets, "indic/$language").takeIf {
            File(it, "model.int8.onnx").isFile && File(it, "tokens.txt").isFile
        }
    }

    /**
     * Finds out about the download of [language]. Play is asked only the first time, and only for the language on
     * screen: never loop over [LANGUAGES] with this.
     */
    fun refresh(context: Context, language: String) {
        if (modelDir(context, language) != null) {
            states[language] = PackState.Installed
            return
        }
        val now = SystemClock.elapsedRealtime()
        val before = asked[language]
        if (before != null && (state(language) != PackState.Unavailable || now - before < RETRY_AFTER_MS)) return
        asked[language] = now
        val pack = name(language)
        manager(context).getPackStates(listOf(pack))
            .addOnSuccessListener { result ->
                val answer = result.packStates()[pack]
                if (answer != null) update(answer) else states[language] = afterNoAnswer(states[language])
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "no pack state for $language, error ${(e as? AssetPackException)?.errorCode}", e)
                states[language] = afterNoAnswer(states[language])
            }
    }

    /** The languages whose download is on the phone. Asks only the phone, not Play. */
    fun installed(context: Context): List<String> = LANGUAGES.filter { language ->
        // Reading the state makes the screen redraw after a download or a delete
        states[language]
        modelDir(context, language) != null
    }

    fun download(context: Context, language: String) {
        states[language] = PackState.Downloading(0)
        manager(context).fetch(listOf(name(language))).addOnFailureListener { e ->
            val code = (e as? AssetPackException)?.errorCode
            Log.w(TAG, "download of $language failed, error $code", e)
            states[language] = failure(code)
        }
    }

    private fun failure(code: Int?): PackState = when (code) {
        AssetPackErrorCode.PACK_UNAVAILABLE, AssetPackErrorCode.APP_UNAVAILABLE -> PackState.Unavailable
        // Everything else, a throttled or offline phone included, can pass: the parent can press again
        else -> PackState.Failed(noSpace = code == AssetPackErrorCode.INSUFFICIENT_STORAGE)
    }

    /** Stops a download. Play then reports the pack as canceled, which offers it again. */
    fun cancel(context: Context, language: String) {
        manager(context).cancel(listOf(name(language)))
    }

    /** Asks the parent to agree to the download Play is holding back. */
    fun confirm(context: Context, launcher: ActivityResultLauncher<IntentSenderRequest>) {
        try {
            manager(context).showConfirmationDialog(launcher)
        } catch (e: Exception) {
            Log.w(TAG, "could not ask for the download to be allowed", e)
            states.keys.filter { states[it] == PackState.NeedsConfirmation }
                .forEach { states[it] = PackState.Failed(false) }
        }
    }

    fun delete(context: Context, language: String) {
        IndicModel.unload(language)
        manager(context).removePack(name(language))
            .addOnSuccessListener { states[language] = PackState.NotDownloaded(null) }
            .addOnFailureListener { e -> Log.w(TAG, "could not delete $language", e) }
    }

    private fun update(pack: AssetPackState) {
        val language = pack.name().removePrefix("speech_")
        val total = pack.totalBytesToDownload()
        states[language] = when (pack.status()) {
            AssetPackStatus.COMPLETED -> PackState.Installed
            AssetPackStatus.PENDING,
            AssetPackStatus.DOWNLOADING,
            AssetPackStatus.TRANSFERRING ->
                if (total > 0) {
                    val done = pack.bytesDownloaded()
                    PackState.Downloading((done * 100 / total).toInt(), (done / MB).toInt(), (total / MB).toInt())
                } else {
                    PackState.Downloading(0)
                }
            AssetPackStatus.WAITING_FOR_WIFI,
            AssetPackStatus.REQUIRES_USER_CONFIRMATION -> PackState.NeedsConfirmation
            AssetPackStatus.FAILED -> failure(pack.errorCode())
            AssetPackStatus.NOT_INSTALLED,
            AssetPackStatus.CANCELED -> PackState.NotDownloaded(total.takeIf { it > 0 })
            else -> afterNoAnswer(states[language])
        }
    }
}
