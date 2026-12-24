package com.openpaperlabs.bolimoli.feature.songs

import com.openpaperlabs.bolimoli.core.language.PackSong
import com.openpaperlabs.bolimoli.core.speech.WordMatching
import com.openpaperlabs.bolimoli.feature.readaloud.LyricGrading
import com.openpaperlabs.bolimoli.feature.readaloud.ReadAloudSentence
import com.openpaperlabs.bolimoli.feature.readaloud.WordGrading

/** A song made ready for reading and for singing. Pure Kotlin. */
class SongSheet(val song: PackSong) {
    /** Indices of the lines that have words; the others only say "once more". */
    val singable: List<Int> = song.lines.indices.filter { song.lines[it] != PackSong.REPEAT }

    val sentences: List<ReadAloudSentence> = singable.map { index ->
        val line = song.lines[index]
        ReadAloudSentence("${song.id}:line:$index", line, words(line), "")
    }

    val grading: List<WordGrading> = LyricGrading.of(sentences.map { it.words })

    /** What the voice is given for a line. It might read a lone dash as a word, so that becomes a pause. */
    fun spoken(line: Int): String =
        words(song.lines[line]).joinToString(" ") { if (WordMatching.key(it).isEmpty()) "," else it }

    private fun words(line: String) = line.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
}

/** The tune of a chanted song: the pitch goes up and comes back down every four lines. */
object ChantTune {
    const val RATE = 0.75f
    private val PITCHES = floatArrayOf(1.15f, 1.30f, 1.15f, 1.00f)
    private const val LINE_PAUSE_MS = 250L
    private const val VERSE_PAUSE_MS = 800L

    fun pitch(line: Int): Float = PITCHES[line % PITCHES.size]

    /** Silence after [line]. */
    fun pauseAfter(line: Int): Long = if (line % PITCHES.size == PITCHES.size - 1) VERSE_PAUSE_MS else LINE_PAUSE_MS
}
