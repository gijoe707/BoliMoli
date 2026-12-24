package com.openpaperlabs.bolimoli.feature.readaloud

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadAlongTrackerSongTest {
    private fun words(line: String) = line.split(" ")
    private fun song(vararg lines: String, forms: Map<String, List<String>> = emptyMap()): ReadAlongTracker {
        val split = lines.map(::words)
        return ReadAlongTracker(split.flatten(), grading = LyricGrading.of(split), writtenForms = forms)
    }

    private fun ReadAlongTracker.hear(text: String, done: Boolean = true) = accept(listOf(text), done)

    @Test
    fun tunesLettersAndWordsAreToldApart() {
        val g = WordGrading.GRADED
        val l = WordGrading.LENIENT
        val s = WordGrading.SUNG
        assertEquals(listOf(s, s, s, s, g), LyricGrading.of(listOf(words("ஆ ஆ ஆ ஆ ஆமை"))))
        assertEquals(listOf(l, l, g, g), LyricGrading.of(listOf(words("அ, ஆ, படித்தேன் நான்"))))
        // Real words of one letter, and a word said twice
        assertEquals(listOf(g, g, g, g), LyricGrading.of(listOf(words("நீ வா வா என்றேன்"))))
        // Dashes do not break the tune, and letters at the end have nothing after them
        assertEquals(listOf(g, s, g, s, s), LyricGrading.of(listOf(words("பாடு ஓ - ஓ ஓ"))))
        assertEquals(listOf(g, s, s), LyricGrading.of(listOf(words("படி அ ஆ"))))
    }

    @Test
    fun aTuneIsPassedOverWithoutBeingHeard() {
        val tracker = song("ஆ ஆ ஆ ஆ ஆமை அசைந்துவரும்", "ஹா ஹா ஹா")
        assertEquals(4, tracker.position)
        tracker.hear("ஆமை அசைந்துவரும்")
        assertTrue(tracker.isFinished)
        assertTrue(tracker.statuses.none { it == WordStatus.WRONG })
    }

    @Test
    fun loneLettersAreNeverWrong() {
        val tracker = song("அ, ஆ, இ, ஈ, படித்தேன் நான்")
        assertTrue(tracker.hear("ஆயி").isEmpty())
        assertFalse(tracker.isBlocked)
        tracker.startTranscript()
        tracker.hear("இ", done = false)
        assertEquals(3, tracker.position)
        tracker.hear("இ படித்தேன் நான்")
        assertTrue(tracker.isFinished)
    }

    @Test
    fun aWordAfterTheLettersIsStillJudged() {
        val tracker = song("அ, ஆ, படித்தேன் நான்")
        tracker.hear("படித்தேன் மரம்")
        assertEquals(WordStatus.WRONG, tracker.statuses[3])
    }

    @Test
    fun repeatedLinesAreReadOneAtATime() {
        val line = "உடனே வா ஊர்வசியக்கா"
        val tracker = song(line, line, line)
        tracker.hear("உடனே", done = false)
        assertEquals(1, tracker.position)
        tracker.hear("உடனே வா", done = false)
        tracker.hear(line, done = false)
        assertEquals(3, tracker.position)
        tracker.hear(line)
        assertEquals(3, tracker.position)
        tracker.startTranscript()
        tracker.hear(line)
        assertEquals(6, tracker.position)
        assertFalse(tracker.isFinished)
    }

    @Test
    fun theBookSpellingOfAnEverydayWordIsRight() {
        val heard = "உட்கார்ந்து பேசு"
        val strict = song("உக்காந்து பேசு")
        strict.hear(heard)
        assertTrue(strict.isBlocked)
        val tracker = song("உக்காந்து பேசு", forms = mapOf("உக்காந்து" to listOf("உட்கார்ந்து")))
        tracker.hear(heard)
        assertTrue(tracker.isFinished)
    }

    @Test
    fun withoutGradingNothingChanges() {
        val tracker = ReadAlongTracker(listOf("அ", "வா"))
        tracker.hear("வா")
        assertEquals(WordStatus.WRONG, tracker.statuses[0])
    }
}
