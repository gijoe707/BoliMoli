package com.openpaperlabs.bolimoli.core.speech

/** Says whether a short stretch of sound is someone's voice, judged against the noise of the room. */
class VoiceMeter {
    private var floor = START_FLOOR

    /** [level] is the loudness of one frame, 0 to 1. */
    fun isVoice(level: Float): Boolean {
        val voice = level > maxOf(floor * ABOVE_ROOM, QUIETEST_VOICE)
        // The floor follows the room down at once and up slowly, and hardly at all during a long note
        floor = if (level < floor) level else floor + (level - floor) * if (voice) 0.002f else 0.1f
        return voice
    }

    private companion object {
        const val START_FLOOR = 0.01f
        const val QUIETEST_VOICE = 0.02f
        const val ABOVE_ROOM = 3f
    }
}

/** What a voice game asks for. Frames are 100 ms long. Nothing here judges what was said. */
enum class VoiceGame {
    /** Any sounds, added up. */
    WAKE,

    /** One long sound. */
    HOLD,

    /** Something said, followed by quiet. */
    ECHO,

    /** The same as [ECHO], for a word joined from its parts. */
    JOIN
}

/** How far the child has got in one go at a [VoiceGame]. */
class VoiceGameProgress(private val game: VoiceGame) {
    private var voiced = 0
    private var quiet = 0

    var done = false
        private set

    val progress: Float get() = if (done) 1f else (voiced.toFloat() / goal).coerceAtMost(1f)

    private val goal = when (game) {
        VoiceGame.WAKE -> 20
        VoiceGame.HOLD -> 30
        VoiceGame.ECHO, VoiceGame.JOIN -> 3
    }

    fun frame(voice: Boolean) {
        if (done) return
        if (voice) {
            voiced++
            quiet = 0
        } else {
            quiet++
            // A held note slips back when it stops, but a catch of breath does not lose it
            if (game == VoiceGame.HOLD && quiet > 2) voiced = (voiced - 3).coerceAtLeast(0)
        }
        done = when (game) {
            VoiceGame.WAKE, VoiceGame.HOLD -> voiced >= goal
            VoiceGame.ECHO, VoiceGame.JOIN -> voiced >= goal && quiet >= 5
        }
    }
}
