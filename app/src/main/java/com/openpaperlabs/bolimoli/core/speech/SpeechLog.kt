package com.openpaperlabs.bolimoli.core.speech

import android.util.Log
import com.openpaperlabs.bolimoli.BuildConfig

/**
 * Logs what was heard from the child, in debug builds only. Use it for anything that comes from the microphone:
 * a release build must not write it to the device log.
 */
internal inline fun speechLog(tag: String, message: () -> String) {
    if (BuildConfig.DEBUG) Log.d(tag, message())
}
