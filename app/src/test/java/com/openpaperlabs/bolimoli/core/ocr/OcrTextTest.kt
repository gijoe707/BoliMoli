package com.openpaperlabs.bolimoli.core.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OcrTextTest {
    @Test
    fun linesOfAParagraphAreJoined() {
        assertEquals("ஒரு ஊரில் ஒரு காகம்\nஅது பறந்தது", OcrText.tidy("ஒரு ஊரில்\n  ஒரு   காகம்\n\n12\n—|\n\nஅது பறந்தது\n"))
        assertEquals("", OcrText.tidy(" \n 3 \n"))
    }

    @Test
    fun scriptsWithoutAModelHaveNoCamera() {
        assertEquals("tam", OcrText.model("ta"))
        assertEquals("hin", OcrText.model("doi"))
        assertNull(OcrText.model("sat"))
        assertNull(OcrText.model("mni"))
    }

    @Test
    fun everyModelHasADownload() {
        val listed = java.io.File("../tools/ocr-models.sha256").readLines()
            .map { it.substringAfterLast(' ').removePrefix("*").removeSuffix(".traineddata") }
        val used = listOf(
            "ta", "hi", "sa", "mai", "brx", "doi", "mr", "kok", "ne", "te", "kn", "ml", "bn", "as", "gu", "pa", "or", "ur",
            "ks", "sd"
        ).map { OcrText.model(it) }
        assertEquals(listed.toSet(), used.toSet())
    }
}
