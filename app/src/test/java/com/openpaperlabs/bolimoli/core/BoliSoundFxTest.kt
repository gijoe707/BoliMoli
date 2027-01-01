package com.openpaperlabs.bolimoli.core

import com.openpaperlabs.bolimoli.core.audio.BoliSoundFx
import kotlin.math.abs
import org.junit.Assert.assertTrue
import org.junit.Test

class BoliSoundFxTest {
    @Test
    fun everySoundIsShortAndQuiet() {
        BoliSoundFx.Sound.entries.forEach { sound ->
            val data = BoliSoundFx.render(sound)
            val peak = data.maxOf { abs(it.toInt()) }
            assertTrue("$sound is silent or loud: $peak", peak in 1000..Short.MAX_VALUE / 3)
            assertTrue("$sound lasts too long", data.size < 22_050)
        }
    }
}
