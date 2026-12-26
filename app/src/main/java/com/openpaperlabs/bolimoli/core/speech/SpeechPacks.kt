package com.openpaperlabs.bolimoli.core.speech

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.runtime.mutableStateMapOf
import com.google.android.play.core.assetpacks.AssetPackManager
import com.google.android.play.core.assetpacks.AssetPackManagerFactory
import com.google.android.play.core.assetpacks.AssetPackState
import com.google.android.play.core.assetpacks.AssetPackStateUpdateListener
import com.google.android.play.core.assetpacks.model.AssetPackErrorCode
import com.google.android.play.core.assetpacks.model.AssetPackStatus
import java.io.File

/** The offline speech download of one language. */
sealed interface PackState {
    data object Checking : PackState

    /** Play cannot deliver it: the app was not installed from Play, or this build has no such pack. */
    data object Unavailable : PackState

    /** [bytes] is null when Play has not said how large it is. */
    data class NotDownloaded(val bytes: Long?) : PackState
    data class Downloading(val percent: Int) : PackState

    /** Play wants a yes before it downloads over mobile data. */
    data object NeedsConfirmation : PackState
    data object Installed : PackState
    data class Failed(val noSpace: Boolean) : PackState
}

/**
 * The offline speech of each language: an on-demand asset pack that Google Play downloads, so the app needs no
 * internet permission. Without it a language is heard by the phone's recognizer, which may go online.
 */
object SpeechPacks {
    private const val TAG = "SpeechPacks"

    /** Every language taught. Sindhi, Manipuri and Kashmiri did badly in tests, and many are unmeasured. */
    val LANGUAGES = listOf(
        "ta", "hi", "te", "kn", "ml", "bn", "mr", "gu", "pa", "or", "as", "ne", "ur", "sa", "kok", "mai", "sat", "brx", "doi", "ks", "mni", "sd"
    )

    /** The model takes over 500 MB while it runs. */
    private const val MIN_MEMORY = 2_800_000_000L

    private val states = mutableStateMapOf<String, PackState>()
    private var manager: AssetPackManager? = null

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

    fun refresh(context: Context, language: String) {
        if (modelDir(context, language) != null) {
            states[language] = PackState.Installed
            return
        }
        val pack = name(language)
        manager(context).getPackStates(listOf(pack))
            .addOnSuccessListener { result -> result.packStates()[pack]?.let(::update) }
            .addOnFailureListener { e ->
                Log.w(TAG, "no pack state for $language", e)
                states[language] = PackState.Unavailable
            }
    }

    fun download(context: Context, language: String) {
        states[language] = PackState.Downloading(0)
        manager(context).fetch(listOf(name(language))).addOnFailureListener { e ->
            Log.w(TAG, "download of $language failed", e)
            states[language] = PackState.Failed(noSpace = false)
        }
    }

    /** Asks the parent to agree to the download Play is holding back. */
    fun confirm(context: Context, launcher: ActivityResultLauncher<IntentSenderRequest>) {
        manager(context).showConfirmationDialog(launcher)
    }

    fun delete(context: Context, language: String) {
        IndicModel.unload(language)
        manager(context).removePack(name(language))
            .addOnSuccessListener {
                states[language] = PackState.NotDownloaded(null)
                refresh(context, language)
            }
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
                PackState.Downloading(if (total > 0) (pack.bytesDownloaded() * 100 / total).toInt() else 0)
            AssetPackStatus.WAITING_FOR_WIFI,
            AssetPackStatus.REQUIRES_USER_CONFIRMATION -> PackState.NeedsConfirmation
            AssetPackStatus.FAILED ->
                if (pack.errorCode() == AssetPackErrorCode.PACK_UNAVAILABLE) PackState.Unavailable
                else PackState.Failed(noSpace = pack.errorCode() == AssetPackErrorCode.INSUFFICIENT_STORAGE)
            AssetPackStatus.NOT_INSTALLED,
            AssetPackStatus.CANCELED -> PackState.NotDownloaded(total.takeIf { it > 0 })
            else -> PackState.Unavailable
        }
    }
}
