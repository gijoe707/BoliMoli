package com.openpaperlabs.bolimoli.core.speech

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceMeterTest {
    @Test
    fun aVoiceStandsOutFromTheRoomAndALongNoteStaysAVoice() {
        val meter = VoiceMeter()
        repeat(20) { assertFalse(meter.isVoice(0.008f)) }
        repeat(50) { assertTrue("frame $it", meter.isVoice(0.1f)) }
        assertFalse(meter.isVoice(0.008f))
    }

    @Test
    fun aHeldSoundFillsUpAndSlipsBackWhenItStops() {
        val hold = VoiceGameProgress(VoiceGame.HOLD)
        repeat(20) { hold.frame(true) }
        val reached = hold.progress
        repeat(6) { hold.frame(false) }
        assertTrue(hold.progress < reached)
        repeat(30) { hold.frame(true) }
        assertTrue(hold.done)
    }

    @Test
    fun anEchoIsDoneOnlyAfterTheChildStops() {
        val echo = VoiceGameProgress(VoiceGame.ECHO)
        repeat(10) { echo.frame(false) }
        assertFalse(echo.done)
        repeat(5) { echo.frame(true) }
        assertFalse(echo.done)
        repeat(5) { echo.frame(false) }
        assertTrue(echo.done)
    }

    @Test
    fun soundsAddUpToWakeTheAnimal() {
        val wake = VoiceGameProgress(VoiceGame.WAKE)
        repeat(4) {
            repeat(5) { wake.frame(true) }
            repeat(10) { wake.frame(false) }
        }
        assertTrue(wake.done)
    }
}
