package com.openpaperlabs.bolimoli.feature.songs

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.openpaperlabs.bolimoli.core.audio.AppAudioEngine
import java.io.IOException

/**
 * Kili singing a song: the recording when the pack has one, or else the phone's voice chanting line by line.
 * Call everything on the main thread.
 */
class SongSinger(
    private val context: Context,
    private val audio: AppAudioEngine,
    private val languageId: String,
    private val sheet: SongSheet
) {
    var isSinging: Boolean by mutableStateOf(false)
        private set

    /** Index in the song's lines of the one being sung, or -1. A recording does not tell which line it is at. */
    var currentLine: Int by mutableIntStateOf(-1)
        private set

    /** True after singing failed because the phone has no voice for the language. */
    var noVoice: Boolean by mutableStateOf(false)
        private set

    private val handler = Handler(Looper.getMainLooper())
    private var player: MediaPlayer? = null

    /** Goes up whenever the singing is cut off, so late answers of the voice are ignored. */
    private var session = 0

    fun singAll() {
        stop()
        noVoice = false
        if (playRecording()) return
        chant(sheet.singable)
    }

    fun singLine(line: Int) {
        stop()
        noVoice = false
        if (line in sheet.singable) chant(listOf(line))
    }

    fun stop() {
        session++
        handler.removeCallbacksAndMessages(null)
        player?.release()
        player = null
        if (isSinging) audio.stop()
        isSinging = false
        currentLine = -1
    }

    private fun chant(lines: List<Int>) {
        isSinging = true
        chantFrom(session, lines, 0)
    }

    private fun chantFrom(mine: Int, lines: List<Int>, at: Int) {
        if (mine != session) return
        if (at >= lines.size) {
            stop()
            return
        }
        val line = lines[at]
        val beat = sheet.singable.indexOf(line)
        currentLine = line
        val startedAt = SystemClock.elapsedRealtime()
        audio.chantThen(sheet.spoken(line), ChantTune.pitch(beat), ChantTune.RATE) { completed ->
            if (mine != session) return@chantThen
            val took = SystemClock.elapsedRealtime() - startedAt
            Log.d(TAG, "line $line completed=$completed after $took ms")
            // A slow phone may run over the time limit of a line; that must not end the song. A voice that is
            // missing or broken answers at once.
            if (completed || took > BROKEN_VOICE_MS) {
                handler.postDelayed({ chantFrom(mine, lines, at + 1) }, ChantTune.pauseAfter(beat))
            } else {
                stop()
                noVoice = true
            }
        }
    }

    private fun playRecording(): Boolean {
        val key = sheet.song.audioAssetKey
        if (key.isBlank()) return false
        val created = MediaPlayer()
        return try {
            context.assets.openFd("curriculum/$languageId/audio/$key").use {
                created.setDataSource(it.fileDescriptor, it.startOffset, it.length)
            }
            created.setOnCompletionListener { stop() }
            created.setOnErrorListener { _, what, extra ->
                Log.w(TAG, "playing $key failed ($what, $extra), chanting instead")
                stop()
                chant(sheet.singable)
                true
            }
            val mine = session
            created.setOnPreparedListener { if (mine == session) it.start() }
            // Not prepare(): it would hold up the main thread
            created.prepareAsync()
            player = created
            isSinging = true
            true
        } catch (e: IOException) {
            Log.w(TAG, "Cannot play $key, chanting instead", e)
            created.release()
            false
        }
    }

    private companion object {
        const val TAG = "SongSinger"
        const val BROKEN_VOICE_MS = 1500L
    }
}
