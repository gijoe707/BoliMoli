package com.openpaperlabs.bolimoli.core.speech

import com.openpaperlabs.bolimoli.core.speech.AcousticSoundMatcher.Verdict
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.random.Random
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Made-up voices: pulses through formant filters. They check the logic, not how well real children are understood. */
class AcousticSoundMatcherTest {
    private val rate = SoundFingerprint.SAMPLE_RATE
    private val formants = mapOf(
        "a" to listOf(750.0, 1250.0, 2600.0),
        "i" to listOf(300.0, 2300.0, 3000.0),
        "u" to listOf(320.0, 800.0, 2400.0),
        "e" to listOf(500.0, 1900.0, 2600.0),
        "o" to listOf(500.0, 900.0, 2500.0)
    )

    /** [tract] above 1 is a shorter vocal tract, like a child's. */
    private fun vowel(name: String, pitch: Double = 120.0, tract: Double = 1.0, seconds: Double = 0.4): FloatArray {
        var signal = DoubleArray((rate * seconds).toInt())
        var phase = 0.0
        for (i in signal.indices) {
            phase += pitch / rate
            if (phase >= 1.0) { phase -= 1.0; signal[i] = 1.0 }
        }
        for (formant in formants.getValue(name)) {
            val r = exp(-PI * 90.0 / rate)
            val a1 = 2 * r * cos(2 * PI * formant * tract / rate)
            val out = DoubleArray(signal.size)
            for (i in signal.indices) {
                out[i] = signal[i] + a1 * (if (i > 0) out[i - 1] else 0.0) - r * r * (if (i > 1) out[i - 2] else 0.0)
            }
            signal = out
        }
        val peak = signal.maxOf { kotlin.math.abs(it) }
        return FloatArray(signal.size) { (signal[it] / peak * 0.5).toFloat() }
    }

    private fun noise(seconds: Double = 0.4, level: Float = 0.3f) =
        Random(7).let { random -> FloatArray((rate * seconds).toInt()) { (random.nextFloat() * 2 - 1) * level } }

    private val references = formants.keys.associateWith { AcousticSoundMatcher.fingerprintOf(vowel(it), rate)!! }

    private fun check(recording: FloatArray, target: String, voicing: Boolean = true) = AcousticSoundMatcher.evaluate(
        recording, references.getValue(target), (references - target).values, requireVoicing = voicing
    )

    @Test
    fun theRightVowelIsAcceptedInAdultAndChildVoices() {
        for (name in formants.keys) {
            for ((pitch, tract) in listOf(120.0 to 1.0, 210.0 to 1.1, 290.0 to 1.2)) {
                val result = check(vowel(name, pitch, tract), name)
                assertEquals("$name at $pitch Hz, tract $tract: ${result.detail}", Verdict.MATCH, result.verdict)
            }
        }
    }

    @Test
    fun clearlyDifferentVowelsAreNotAccepted() {
        for ((said, target) in listOf("i" to "a", "a" to "i", "u" to "a", "a" to "u", "i" to "u", "u" to "i")) {
            val result = check(vowel(said), target)
            assertEquals("said $said for $target: ${result.detail}", Verdict.NO_MATCH, result.verdict)
        }
    }

    @Test
    fun silenceClicksAndHissesAreNotLetters() {
        assertEquals(Verdict.TOO_QUIET, check(FloatArray(rate), "a").verdict)
        val click = FloatArray(rate / 2).also { vowel("a", seconds = 0.03).copyInto(it, 4000) }
        assertEquals(Verdict.TOO_SHORT, check(click, "a").verdict)
        assertEquals(Verdict.NOT_VOICED, check(noise(), "i").verdict)
        assertNotEquals("consonants may be unvoiced", Verdict.NOT_VOICED, check(noise(), "i", voicing = false).verdict)
    }

    @Test
    fun tooFewReferencesAreNotTrusted() {
        val result = AcousticSoundMatcher.evaluate(vowel("a"), references.getValue("a"), references.values.take(2))
        assertEquals(Verdict.NOT_ENOUGH_REFERENCES, result.verdict)
    }

    @Test
    fun loudnessDoesNotMatter() {
        val quiet = vowel("o").map { it * 0.2f }.toFloatArray()
        assertEquals(Verdict.MATCH, check(quiet, "o").verdict)
    }

    @Test
    fun silenceAroundASoundIsCutOff() {
        val sound = vowel("a")
        val padded = FloatArray(rate) + sound + FloatArray(rate)
        assertTrue(SoundFingerprint.trimSilence(padded).size < sound.size + rate / 10)
        assertNull(AcousticSoundMatcher.fingerprintOf(FloatArray(rate), rate))
    }

    @Test
    fun resamplingKeepsTheLengthInSeconds() {
        assertEquals(rate, SoundFingerprint.resample(FloatArray(22_050), 22_050).size)
        assertArrayEquals(floatArrayOf(0f, 0.5f, 1f), SoundFingerprint.resample(floatArrayOf(0f, 1f), 8_000).copyOf(3), 1e-6f)
    }
}
