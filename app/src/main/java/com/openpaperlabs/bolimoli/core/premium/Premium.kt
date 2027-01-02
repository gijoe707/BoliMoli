package com.openpaperlabs.bolimoli.core.premium

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.openpaperlabs.bolimoli.BuildConfig

/** Whether BoliMoli Plus is open on this phone. Everything that was free before Plus never asks. */
object Premium {
    private const val PREFS = "premium"
    private const val OWNED = "owned"
    private const val CHECKED_AT = "checkedAt"
    private const val SHEET_USED = "freeSheetUsed"

    private const val SCAN_USED = "freeScanUsed"

    private var prefs: SharedPreferences? = null
    private var open by mutableStateOf(false)

    var freeSheetUsed by mutableStateOf(false)
        private set

    var freeScanUsed by mutableStateOf(false)
        private set

    /** True in a build made with -PunlockPlus, which is only for trying the features. */
    val isPlus: Boolean get() = BuildConfig.UNLOCK_PLUS || open

    fun load(context: Context) {
        val stored = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = stored
        freeSheetUsed = stored.getBoolean(SHEET_USED, false)
        freeScanUsed = stored.getBoolean(SCAN_USED, false)
        val owned = Entitlement.Owned.entries.firstOrNull { it.name == stored.getString(OWNED, null) }
            ?: Entitlement.Owned.NOTHING
        open = Entitlement.unlocked(owned, stored.getLong(CHECKED_AT, 0), System.currentTimeMillis())
    }

    /** What Google Play says is owned. */
    fun confirm(owned: Entitlement.Owned) {
        val now = System.currentTimeMillis()
        prefs?.edit()?.putString(OWNED, owned.name)?.putLong(CHECKED_AT, now)?.apply()
        open = Entitlement.unlocked(owned, now, now)
    }

    fun useFreeScan() {
        prefs?.edit()?.putBoolean(SCAN_USED, true)?.apply()
        freeScanUsed = true
    }

    fun useFreeSheet() {
        prefs?.edit()?.putBoolean(SHEET_USED, true)?.apply()
        freeSheetUsed = true
    }
}
