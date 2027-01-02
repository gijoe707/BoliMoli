package com.openpaperlabs.bolimoli.core.ocr

/** What the text recognition can read, and how its answer is made fit for reading aloud. */
object OcrText {
    /**
     * The Tesseract model for a learning language, or null when there is none for its script (Ol Chiki, Meetei Mayek).
     * Languages in a shared script borrow the closest model of that script.
     */
    fun model(languageId: String): String? = when (languageId) {
        "ta" -> "tam"
        "hi", "sa", "mai", "brx", "doi" -> "hin"
        "mr", "kok" -> "mar"
        "ne" -> "nep"
        "te" -> "tel"
        "kn" -> "kan"
        "ml" -> "mal"
        "bn" -> "ben"
        "as" -> "asm"
        "gu" -> "guj"
        "pa" -> "pan"
        "or" -> "ori"
        "ur", "ks" -> "urd"
        "sd" -> "snd"
        else -> null
    }

    /**
     * Joins the printed lines of a paragraph, keeps the gaps between paragraphs, and drops lines with no letter in
     * them, which are mostly page numbers, borders and specks.
     */
    fun tidy(raw: String): String = raw.split(Regex("\\n\\s*\\n"))
        .map { paragraph ->
            paragraph.lines()
                .map { it.trim() }
                .filter { line -> line.any { it.isLetter() } }
                .joinToString(" ")
                .replace(Regex("\\s+"), " ")
        }
        .filter { it.isNotEmpty() }
        .joinToString("\n")
}
