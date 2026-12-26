package com.openpaperlabs.bolimoli.core.speech

import java.io.File

/** The normal app ships no speech model. The test build has its own version of this file (src/indic). */
object IndicModel {
    @Suppress("UNUSED_PARAMETER")
    fun find(filesDir: File, language: String): WordTranscriber? = null
}
