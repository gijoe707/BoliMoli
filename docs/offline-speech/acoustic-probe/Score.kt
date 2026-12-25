import com.openpaperlabs.bolimoli.core.speech.WavDecoder
import com.openpaperlabs.bolimoli.core.speech.WordAcousticMatcher as M
import java.io.File
import java.util.Random
import kotlin.math.sqrt

/**
 * PC scoring. Args: testset-dir synth-out-dir [tune|extra]. "extra" scores the languages that have no testset audio,
 * with the probe's `ref` variant as references (pass the out dir of a PROBE_LANGS run).
 * References are the testset WAVs (the probe's `ref` variant is byte-identical). Recordings are the probe's variants plus white noise at 20 dB SNR.
 */
fun load(f: File): WavDecoder.Pcm? = if (f.exists()) WavDecoder.decode(f.readBytes()) else null

fun noisy(x: FloatArray, rate: Int, seed: Long): FloatArray {
    val rms = sqrt(x.fold(0.0) { s, v -> s + v * v } / x.size).toFloat()
    val r = Random(seed)
    val pad = rate * 3 / 10
    return FloatArray(x.size + 2 * pad) { (if (it - pad in x.indices) x[it - pad] else 0f) + (r.nextGaussian() * rms * 0.1).toFloat() }
}

/** dist[i][j]: recording i against reference j. */
fun matrix(refs: File, recs: File, speed: Float, config: M.Config): Array<FloatArray>? {
    // Some voice names are aliases of the default voice and give identical audio: that is not a test
    val first = File(recs, "00.wav")
    if (first.exists() && first.readBytes().contentEquals(File(refs, "00.wav").readBytes())) return null
    val r = (0 until 30).map { i -> load(File(refs, "%02d.wav".format(i)))?.let { M.fingerprintOf(it.samples, it.sampleRate, config) } }
    val q = (0 until 30).map { i ->
        load(File(recs, "%02d.wav".format(i)))?.let {
            // Reading the samples at a higher rate raises pitch, formants and speed together
            M.recordingFeatures(noisy(it.samples, it.sampleRate, i.toLong()), (it.sampleRate * speed).toInt(), config)
        }
    }
    if (r.all { it == null } || q.all { it == null }) return null
    val d = Array(30) { FloatArray(30) { Float.NaN } }
    java.util.stream.IntStream.range(0, 30).parallel().forEach { i ->
        val a = q[i] ?: return@forEach
        for (j in 0 until 30) r[j]?.let { d[i][j] = M.distance(a, it) }
    }
    return d
}

class Count(var accept: Int = 0, var falseOpen: Int = 0, var falseClosed: Int = 0, var top1: Int = 0, var n: Int = 0) {
    fun add(o: Count) { accept += o.accept; falseOpen += o.falseOpen; falseClosed += o.falseClosed; top1 += o.top1; n += o.n }
    private fun p(x: Int) = if (n == 0) "-" else "%.0f".format(100.0 * x / n)
    override fun toString() = "${p(accept)} | ${p(falseOpen)} | ${p(falseClosed)} | ${p(top1)}"
}

/** [maxPeers]: how many other words the app would compare with (those following the target in the list). */
fun score(d: Array<FloatArray>, config: M.Config, maxPeers: Int = 29): Count {
    val c = Count()
    val valid = (0 until 30).filter { d.any { row -> !row[it].isNaN() } }
    for (i in 0 until 30) {
        if (d[i].all { it.isNaN() }) continue
        c.n++
        fun check(target: Int, without: Int) = !d[i][target].isNaN() &&
            M.accepts(
                d[i][target],
                (1 until 30).map { (target + it) % 30 }.filter { it in valid && it != without }.take(maxPeers).map { d[i][it] },
                config
            )
        val next = (i + 1) % 30
        if (check(i, -1)) c.accept++
        if (check(next, i)) c.falseOpen++      // the spoken word is unknown to the matcher
        if (check(next, -1)) c.falseClosed++   // the spoken word is among the peers
        if (valid.minByOrNull { d[i][it] } == i) c.top1++
    }
    return c
}

fun main(args: Array<String>) {
    val testset = File(args[0]); val out = File(args[1])
    val extra = args.getOrNull(2) == "extra"
    val langs = if (extra) File(out, "ref").list()!!.sorted() else File(testset, "testset").list()!!.sorted()
    fun refs(l: String) = if (extra) File(out, "ref/$l") else File(testset, "testset/$l")
    val variants = listOf("var", "alt1", "alt2")
    if (args.getOrNull(2) == "tune") {
        // Constants are chosen on Hindi and Tamil with the other voices only
        val base = M.Config()
        val all = listOf("hi", "ta").flatMap { l ->
            listOf("alt1", "alt2").flatMap { v ->
                listOf(1f, 1.25f).mapNotNull { s -> matrix(File(testset, "testset/$l"), File(out, "$v/$l"), s, base) }
            }
        }
        for (tie in listOf(0.96f, 1.0f, 1.03f, 1.06f)) for (so in listOf(0.80f, 0.85f, 0.90f, 0.95f)) {
            val t = Count()
            all.forEach { t.add(score(it, base.copy(tieMargin = tie, standOutRatio = so))) }
            println("tie=$tie standOut=$so: $t")
        }
        return
    }
    val config = M.Config()
    println("| lang | recording | speed | accept | false accept (unknown word) | false accept (word in peers) | top-1 |")
    println("|---|---|---|---|---|---|---|")
    val totals = sortedMapOf<String, Count>()
    for (l in langs) for (v in variants) for (s in listOf(1f, 1.25f)) {
        val d = matrix(refs(l), File(out, "$v/$l"), s, config) ?: continue
        val c = score(d, config)
        val kind = if (v == "var") "same voice, slower and higher" else "other voice"
        totals.getOrPut("$kind | $s") { Count() }.add(c)
        for (k in listOf(9, 5)) totals.getOrPut("$kind, $k peers | $s") { Count() }.add(score(d, config, k))
        println("| $l | $v | $s | $c |")
    }
    totals.forEach { (k, c) -> println("| all | $k | $c |") }
}
