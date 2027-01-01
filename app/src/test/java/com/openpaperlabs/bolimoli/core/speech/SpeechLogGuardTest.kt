package com.openpaperlabs.bolimoli.core.speech

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/** Files that handle what the child says must log through [speechLog], which is silent in release builds. */
class SpeechLogGuardTest {

    @Test
    fun heardSpeechIsNeverLoggedDirectly() {
        val root = File("src/main/java/com/openpaperlabs/bolimoli")
        val files = listOf(
            "core/speech/OnDeviceSpeech.kt",
            "core/speech/SpeechRecognizerEngine.kt",
            "core/speech/StreamingSpeechListener.kt",
            "feature/curriculum/LessonScreen.kt",
            "feature/curriculum/LessonListenViews.kt",
            "feature/curriculum/LessonIntroViews.kt",
            "feature/curriculum/LessonWordView.kt",
            "feature/curriculum/LessonSayLetterView.kt",
            "feature/readaloud/LetterDrillController.kt",
            "feature/readaloud/ReadAlongController.kt"
        )
        val direct = Regex("""\b(Log\.[vdi]\(|println\()""")
        val found = files.flatMap { path ->
            File(root, path).readLines().filter { direct.containsMatchIn(it) }.map { "$path: ${it.trim()}" }
        }
        assertEquals(emptyList<String>(), found)
    }
}
