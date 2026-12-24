package com.openpaperlabs.bolimoli.content

import com.openpaperlabs.bolimoli.core.curriculum.conceptKey
import com.openpaperlabs.bolimoli.core.language.LanguageRegistry
import com.openpaperlabs.bolimoli.core.language.PackPhrase
import com.openpaperlabs.bolimoli.core.language.PackSong
import com.openpaperlabs.bolimoli.core.language.PackValidator
import com.openpaperlabs.bolimoli.core.progress.ActivityKeys
import com.openpaperlabs.bolimoli.core.progress.PathProgress
import com.openpaperlabs.bolimoli.core.progress.ProgressLogic
import com.openpaperlabs.bolimoli.core.progress.ProgressState
import com.openpaperlabs.bolimoli.core.speech.PhraseMatching
import com.openpaperlabs.bolimoli.feature.curriculum.LanguageContent
import com.openpaperlabs.bolimoli.feature.readaloud.WordGrading
import com.openpaperlabs.bolimoli.feature.songs.SongSheet
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** songs.json and phrases.json of every pack that has them. */
class SongsAndPhrasesTest {
    private val app = TestPacks.contents(TestPacks.appFolder)
    private val tamil = app.single { it.id == "ta" }.loaded
    private val phrases = tamil.talk!!.groups.flatMap { it.phrases }

    @Test
    fun tamilHasBothAndAPackWithoutTheFilesHasNeither() {
        assertEquals(13, tamil.songs!!.songs.size)
        assertEquals(24, phrases.size)
        val sample = TestPacks.contents(TestPacks.sampleFolder).first().loaded
        assertNull(sample.songs)
        assertNull(sample.talk)
    }

    @Test
    fun everySongCanBeRead() {
        app.flatMap { it.loaded.songs?.songs.orEmpty() }.forEach { song ->
            val sheet = SongSheet(song)
            assertEquals(song.id, sheet.sentences.sumOf { it.words.size }, sheet.grading.size)
            assertTrue(song.id, sheet.grading.count { it == WordGrading.GRADED } >= 10)
            assertTrue(song.id, sheet.sentences.none { "{" in it.text })
        }
    }

    @Test
    fun recordingsThatAreNamedExist() {
        val missing = app.flatMap { c -> c.loaded.songs?.songs.orEmpty().map { c.id to it.audioAssetKey } }
            .filter { (id, key) -> key.isNotBlank() && !File(TestPacks.appFolder, "$id/audio/$key").exists() }
        assertEquals(emptyList<Pair<String, String>>(), missing)
    }

    @Test
    fun conceptsFollowTheRule() {
        app.flatMap { it.loaded.talk?.groups.orEmpty() }.flatMap { it.phrases }
            .forEach { assertEquals(conceptKey(it.englishMeaning), it.concept) }
    }

    @Test
    fun meaningsComeFromTheInterfaceLanguageOrElseEnglish() {
        TestPacks.installApp()
        val inTamil = LanguageContent.loadMeanings("ta", "hi")
        assertEquals("பசிக்குது", inTamil.ofPhrase("i_m_hungry", "I'm hungry"))
        assertEquals("Nothing", inTamil.ofPhrase("no_such_phrase", "Nothing"))
        assertEquals("I'm hungry", LanguageContent.loadMeanings("en", "ta").ofPhrase("i_m_hungry", "I'm hungry"))
        assertNotNull(LanguageRegistry.loadTalk("ta"))
    }

    @Test
    fun theValidatorFindsMistakes() {
        val songs = tamil.songs!!
        fun problems(change: (PackSong) -> PackSong) =
            PackValidator.validate(tamil.copy(songs = songs.copy(songs = songs.songs.map(change))))
        assertEquals(emptyList<String>(), problems { it })
        assertTrue(problems { it.copy(id = "ta:same") }.any { it.startsWith("Id used twice") })
        assertTrue(problems { it.copy(lines = it.lines + "") }.any { it.startsWith("Empty text") })
        assertTrue(problems { it.copy(title = "\u0B95\u0BC6\u0BBE") }.any { it.startsWith("Not NFC") })
        val talk = tamil.talk!!
        val odd = talk.copy(groups = talk.groups.map { it.copy(key = "market") })
        assertTrue(PackValidator.validate(tamil.copy(talk = odd)).any { it.startsWith("Unknown key market") })
    }

    private fun accepts(phrase: PackPhrase, heard: String): Boolean {
        fun forms(p: PackPhrase) = listOfNotNull(p.spoken, p.written)
        return PhraseMatching.isMatch(listOf(heard), forms(phrase), (phrases - phrase).flatMap(::forms))
    }

    @Test
    fun aPhraseIsAcceptedInBothFormsAndNoOtherPhraseIs() {
        phrases.forEach { phrase ->
            assertTrue(phrase.id, accepts(phrase, phrase.spoken))
            assertTrue(phrase.id, accepts(phrase, phrase.written!!))
            (phrases - phrase).forEach { other ->
                assertFalse("${other.id} as ${phrase.id}", accepts(phrase, other.spoken))
                assertFalse("${other.id} as ${phrase.id}", accepts(phrase, other.written!!))
            }
        }
        // The recognizer mixes the two forms
        assertTrue(accepts(phrases.single { it.id == "ta:p_give_me_water" }, "தண்ணி கொடு"))
    }

    @Test
    fun progressIsSavedUnderKeysThatCanBeStored() {
        val songIds = tamil.songs!!.songs.map { it.id }
        val phraseIds = phrases.map { it.id }
        val keys = songIds.map(ActivityKeys::song) + phraseIds.map(ActivityKeys::phrase)
        assertEquals(keys.size, keys.toSet().size)
        assertTrue(keys.none { ':' in it || ',' in it })

        fun stops(state: ProgressState) = PathProgress.stops(
            state, emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), true, songIds, phraseIds
        )
        val said = phraseIds.fold(ProgressState()) { s, id -> ProgressLogic.recordPhraseSaid(s, id, 1L) }
        assertTrue(stops(said)[8].done)
        assertFalse(stops(said)[7].done)
        assertEquals(0, said.totalStars)
    }
}
