package com.openpaperlabs.bolimoli.core.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.util.Log
import com.openpaperlabs.bolimoli.core.settings.AppSettings
import java.io.File

/** Short cheers recorded by the family. They are kept on this phone only, and one plays after a lesson. */
object FamilyVoice {
    const val SLOTS = 3
    private const val FOLDER = "family_voice"
    private const val KEEPSAKES = "keepsakes"
    private const val MAX_MILLIS = 8_000
    private const val TAG = "FamilyVoice"

    private var player: MediaPlayer? = null

    fun clip(context: Context, slot: Int): File = File(File(context.filesDir, FOLDER), "cheer$slot.m4a")

    /** A child's reading, kept to be sent to someone in the family. */
    fun keepsake(context: Context, profileId: String): File =
        File(File(context.filesDir, KEEPSAKES), "$profileId.m4a")

    fun deleteKeepsake(context: Context, profileId: String) {
        stopPlaying()
        keepsake(context, profileId).delete()
        // The copy made for sharing
        File(context.cacheDir, "printables/reading.m4a").delete()
        File(context.cacheDir, "printables/reading.png").delete()
    }

    /** Every recording the app holds, for "delete all data". */
    fun deleteAll(context: Context) {
        stopPlaying()
        listOf(FOLDER, KEEPSAKES, "speech_test").forEach { File(context.filesDir, it).deleteRecursively() }
        listOf("printables", "scans").forEach { File(context.cacheDir, it).deleteRecursively() }
    }

    /** A recording under way. The old clip of the slot is replaced only when this one is kept. */
    class Recording internal constructor(private val recorder: MediaRecorder, private val part: File, private val done: File) {
        private var open = true

        /** False when nothing usable was recorded, as after a tap too short. */
        fun stop(): Boolean {
            if (!open) return false
            open = false
            return try {
                recorder.stop()
                part.renameTo(done)
            } catch (e: RuntimeException) {
                Log.w(TAG, "Nothing was recorded", e)
                part.delete()
                false
            } finally {
                recorder.release()
            }
        }
    }

    /** Null when the microphone cannot be opened. The RECORD_AUDIO permission must already be granted. */
    fun record(context: Context, slot: Int, onFull: () -> Unit): Recording? =
        recordTo(context, clip(context, slot), MAX_MILLIS, onFull)

    fun recordTo(context: Context, done: File, maxMillis: Int, onFull: () -> Unit): Recording? {
        stopPlaying()
        val part = File(done.path + ".tmp")
        part.parentFile?.mkdirs()
        val recorder = MediaRecorder(context)
        return try {
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            recorder.setAudioSamplingRate(44_100)
            recorder.setAudioEncodingBitRate(96_000)
            recorder.setMaxDuration(maxMillis)
            recorder.setOnInfoListener { _, what, _ ->
                if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) onFull()
            }
            recorder.setOutputFile(part)
            recorder.prepare()
            recorder.start()
            Recording(recorder, part, done)
        } catch (e: Exception) {
            Log.w(TAG, "Could not record", e)
            recorder.release()
            part.delete()
            null
        }
    }

    fun delete(context: Context, slot: Int) {
        stopPlaying()
        clip(context, slot).delete()
    }

    fun play(file: File) {
        stopPlaying()
        if (!file.exists()) return
        val next = MediaPlayer()
        try {
            next.setDataSource(file.path)
            next.setOnCompletionListener { stopPlaying() }
            next.prepare()
            next.start()
            player = next
        } catch (e: Exception) {
            Log.w(TAG, "Could not play", e)
            next.release()
        }
    }

    /** One of the recorded cheers, unless the child has muted the app. */
    fun cheer(context: Context) {
        if (BoliSoundFx.muted || !AppSettings.soundEffects) return
        (1..SLOTS).map { clip(context, it) }.filter { it.exists() }.randomOrNull()?.let(::play)
    }

    fun stopPlaying() {
        player?.release()
        player = null
    }
}
