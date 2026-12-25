package probe

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import android.view.WindowManager
import java.io.File
import java.util.Locale
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

/**
 * Lists the phone's TTS voices for every test language and writes each word as WAV in several variants:
 * `ref` (the voice the app gets from setLanguage), `alt1`/`alt2` (other installed offline voices) and
 * `var` (the app's voice, slower and higher). Output: <externalFiles>/out, "done.txt" when finished.
 */
class ProbeActivity : Activity() {
    private lateinit var tts: TextToSpeech
    private val finished = LinkedBlockingQueue<Boolean>()

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (intent.getStringExtra("mode") == "time") { thread { Timing.run(this) }; return }
        tts = TextToSpeech(this) { status -> if (status == TextToSpeech.SUCCESS) thread { synth() } }
    }

    private fun synth() {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String) {}
            override fun onDone(id: String) { finished.put(true) }
            @Deprecated("") override fun onError(id: String) { finished.put(false) }
        })
        val out = File(getExternalFilesDir(null), "out").apply { mkdirs() }
        val rows = assets.open("words.tsv").bufferedReader().readLines().map { it.split('\t') }
        val report = StringBuilder("engine=${tts.defaultEngine}\n")
        val audio = (assets.open("langs.txt").bufferedReader().readText()).trim().split(' ')
        for ((lang, words) in rows.groupBy { it[0] }) {
            val locale = Locale.forLanguageTag(words[0][1])
            val set = tts.setLanguage(locale)
            val chosen: Voice? = if (set >= TextToSpeech.LANG_AVAILABLE) tts.voice else null
            val own = runCatching { tts.voices.filter { it.locale.language == locale.language } }.getOrDefault(emptyList())
            val offline = own.filter { !it.isNetworkConnectionRequired && "notInstalled" !in it.features }.sortedBy { it.name }
            report.append("$lang set=$set chosen=${chosen?.name}(${chosen?.locale}) offline=${offline.map { it.name }} all=${own.size}\n")
            for (v in own.sortedBy { it.name }) {
                report.append("    ${v.name} network=${v.isNetworkConnectionRequired} notInstalled=${"notInstalled" in v.features}\n")
            }
            if (intent.getStringExtra("mode") == "voices") continue
            if (lang !in audio || chosen == null) continue
            val alts = offline.filter { it.name != chosen.name && !it.name.endsWith("-language") }.take(2)
            val variants = mutableListOf(Triple("ref", chosen, 1f to 1f), Triple("var", chosen, 0.75f to 1.2f))
            alts.forEachIndexed { i, v -> variants.add(Triple("alt${i + 1}", v, 1f to 1f)) }
            for ((name, voice, ratePitch) in variants) {
                tts.voice = voice
                tts.setSpeechRate(ratePitch.first)
                tts.setPitch(ratePitch.second)
                val dir = File(out, "$name/$lang").apply { mkdirs() }
                for (row in words) {
                    finished.clear()
                    tts.synthesizeToFile(row[3], Bundle(), File(dir, "${row[2]}.wav"), "u")
                    if (finished.poll(20, TimeUnit.SECONDS) != true) report.append("fail $lang $name ${row[2]}\n")
                }
                Log.i("probe", "done $lang $name ${voice.name}")
            }
        }
        File(out, "voices.txt").writeText(report.toString())
        File(out, "done.txt").writeText("ok")
        Log.i("probe", "ALL DONE")
    }
}
