package com.openpaperlabs.bolimoli.core.speech

/**
 * Experimental (not wired into any screen): [AcousticSoundMatcher]'s comparison with a TTS reference, for whole words.
 *
 * The recording is compared with the reference of the target word and of other words (peers). It passes when the
 * target is practically the closest and clearly closer than the typical peer. It can only say "closer to this word
 * than to those words"; it does not recognise speech. Measured scores: docs/offline-speech/acoustic.md.
 *
 * Needs an offline TTS voice for the language; without one there is no reference and nothing can be checked.
 * Subtracting the per-word cepstral mean was tried and scored worse, so the features are the letter matcher's.
 */
object WordAcousticMatcher {

    data class Config(
        val tieMargin: Float = 1.03f,
        val standOutRatio: Float = 0.90f,
        val warps: List<Float> = listOf(0.92f, 1.0f, 1.08f, 1.16f, 1.24f)
    )

    /** Features of a TTS reference, or null when the audio is silent or too short. */
    fun fingerprintOf(samples: FloatArray, sampleRate: Int, config: Config = Config()): Array<FloatArray>? {
        val prepared = AcousticSoundMatcher.prepare(samples, sampleRate) ?: return null
        return SoundFingerprint.mfcc(prepared)
    }

    /** Features of the child's recording, one set per frequency warp. Null when it is silent or too short. */
    fun recordingFeatures(samples: FloatArray, sampleRate: Int, config: Config = Config()): List<Array<FloatArray>>? {
        val prepared = AcousticSoundMatcher.prepare(samples, sampleRate, AcousticSoundMatcher.MIN_ACTIVE_SAMPLES)
            ?: return null
        return config.warps.map { SoundFingerprint.mfcc(prepared, it) }
    }

    fun distance(recording: List<Array<FloatArray>>, reference: Array<FloatArray>): Float =
        recording.minOf { SoundFingerprint.distance(it, reference) }

    /** The decision, from the distance to the target and the distances to the peers. */
    fun accepts(target: Float, peers: List<Float>, config: Config = Config()): Boolean {
        if (peers.size < AcousticSoundMatcher.MIN_PEERS) return false
        val sorted = peers.sorted()
        val n = sorted.size
        val median = (sorted[(n - 1) / 2] + sorted[n / 2]) / 2f
        return target <= sorted[0] * config.tieMargin && target <= median * config.standOutRatio
    }
}
