package com.openpaperlabs.bolimoli.core.speech

import android.content.Context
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

/**
 * The on-demand asset packs of one kind, named [prefix] plus an id. Google Play downloads them, so the app needs no
 * internet permission. [ready] says whether the files of an id are on the phone.
 */
class PackDownloads(private val prefix: String, private val ready: (Context, String) -> Boolean) {
    private val states = mutableStateMapOf<String, PackState>()
    private var manager: AssetPackManager? = null

    /**
     * When Play was asked about each pack. It throttles an app that asks often, so an answer is kept, and a
     * request that got none is repeated only after [RETRY_AFTER_MS].
     */
    private val asked = mutableMapOf<String, Long>()

    private fun name(id: String) = prefix + id

    private fun manager(context: Context): AssetPackManager = manager
        ?: AssetPackManagerFactory.getInstance(context.applicationContext).also {
            it.registerListener(AssetPackStateUpdateListener(::update))
            manager = it
        }

    /** Compose state: a screen that reads it is redrawn when it changes. */
    fun state(id: String): PackState = states[id] ?: PackState.Checking

    /** The assets folder of a downloaded pack, or null. */
    fun assetsPath(context: Context, id: String): String? = try {
        manager(context).getPackLocation(name(id))?.assetsPath()
    } catch (e: Exception) {
        Log.w(TAG, "no pack location for ${name(id)}", e)
        null
    }

    /**
     * Finds out about the download of [id]. Play is asked only the first time, and only for what is on screen:
     * never call this in a loop.
     */
    fun refresh(context: Context, id: String) {
        if (ready(context, id)) {
            states[id] = PackState.Installed
            return
        }
        val now = SystemClock.elapsedRealtime()
        val before = asked[id]
        if (before != null && (state(id) != PackState.Unavailable || now - before < RETRY_AFTER_MS)) return
        asked[id] = now
        val pack = name(id)
        manager(context).getPackStates(listOf(pack))
            .addOnSuccessListener { result ->
                val answer = result.packStates()[pack]
                if (answer != null) update(answer) else states[id] = afterNoAnswer(states[id])
            }
            .addOnFailureListener { e ->
                Log.w(TAG, "no pack state for $pack, error ${(e as? AssetPackException)?.errorCode}", e)
                states[id] = afterNoAnswer(states[id])
            }
    }

    fun download(context: Context, id: String) {
        states[id] = PackState.Downloading(0)
        manager(context).fetch(listOf(name(id))).addOnFailureListener { e ->
            val code = (e as? AssetPackException)?.errorCode
            Log.w(TAG, "download of ${name(id)} failed, error $code", e)
            states[id] = failure(code)
        }
    }

    private fun failure(code: Int?): PackState = when (code) {
        AssetPackErrorCode.PACK_UNAVAILABLE, AssetPackErrorCode.APP_UNAVAILABLE -> PackState.Unavailable
        // Everything else, a throttled or offline phone included, can pass: the parent can press again
        else -> PackState.Failed(noSpace = code == AssetPackErrorCode.INSUFFICIENT_STORAGE)
    }

    /** Stops a download. Play then reports the pack as canceled, which offers it again. */
    fun cancel(context: Context, id: String) {
        manager(context).cancel(listOf(name(id)))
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

    fun delete(context: Context, id: String) {
        manager(context).removePack(name(id))
            .addOnSuccessListener { states[id] = PackState.NotDownloaded(null) }
            .addOnFailureListener { e -> Log.w(TAG, "could not delete ${name(id)}", e) }
    }

    private fun update(pack: AssetPackState) {
        // Play reports every pack to every listener
        if (!pack.name().startsWith(prefix)) return
        val id = pack.name().removePrefix(prefix)
        val total = pack.totalBytesToDownload()
        states[id] = when (pack.status()) {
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
            else -> afterNoAnswer(states[id])
        }
    }

    private companion object {
        const val TAG = "PackDownloads"
        const val MB = 1_000_000L
        const val RETRY_AFTER_MS = 60_000L
    }
}
