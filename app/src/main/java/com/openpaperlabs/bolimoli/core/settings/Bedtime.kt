package com.openpaperlabs.bolimoli.core.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * The evening wind-down: a warm dim screen and slower speech until the timer ends, then good night.
 * It is not saved, so closing the app ends it.
 */
object Bedtime {
    val MINUTES = listOf(10, 20, 30)
    private const val SLOWER = 0.8f

    /** When the timer ends, on the clock of [android.os.SystemClock.elapsedRealtime]; 0 when off. */
    var endsAt by mutableLongStateOf(0L)
        private set
    /** The timer ran out, and the good night page is up. */
    var asleep by mutableStateOf(false)
        private set

    val isOn: Boolean get() = endsAt != 0L
    val speechRate: Float get() = if (isOn) SLOWER else 1f

    fun start(minutes: Int, now: Long) {
        endsAt = now + minutes * 60_000L
        asleep = false
    }

    fun timeUp() {
        if (isOn) asleep = true
    }

    fun stop() {
        endsAt = 0L
        asleep = false
    }
}
