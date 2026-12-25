package probe

import android.app.Activity
import android.os.Debug
import android.os.SystemClock
import android.util.Log
import com.openpaperlabs.bolimoli.core.speech.WavDecoder
import com.openpaperlabs.bolimoli.core.speech.WordAcousticMatcher as M
import java.io.File

/** Times one word check on the phone, single thread, with the WAVs the synth run left behind. Log tag "probe". */
object Timing {
    fun run(a: Activity) {
        val out = File(a.getExternalFilesDir(null), "out")
        val report = StringBuilder()
        for (lang in listOf("hi", "ta", "ml")) {
            fun wav(v: String, i: Int) = WavDecoder.decode(File(out, "$v/$lang/%02d.wav".format(i)).readBytes())!!
            for (peers in listOf(29, 9)) {
                var build = 0L
                var check = 0L
                val words = 10
                for (w in 0 until words) {
                    var t = SystemClock.elapsedRealtime()
                    val refs = (0..peers).map { k -> wav("ref", (w + k) % 30).let { M.fingerprintOf(it.samples, it.sampleRate)!! } }
                    build += SystemClock.elapsedRealtime() - t
                    val said = wav("var", w)
                    t = SystemClock.elapsedRealtime()
                    val q = M.recordingFeatures(said.samples, said.sampleRate)!!
                    val d = refs.map { M.distance(q, it) }
                    M.accepts(d[0], d.drop(1))
                    check += SystemClock.elapsedRealtime() - t
                }
                val mem = Debug.MemoryInfo().also { Debug.getMemoryInfo(it) }
                val line = "$lang peers=$peers check=${check / words}ms refFeatures=${build / words}ms " +
                        "javaHeapUsed=${(Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) shr 20}MB " +
                        "pss=${mem.totalPss / 1024}MB"
                Log.i("probe", line)
                report.appendLine(line)
            }
        }
        File(out, "timing.txt").writeText(report.toString())
        Log.i("probe", "TIMING DONE")
    }
}
