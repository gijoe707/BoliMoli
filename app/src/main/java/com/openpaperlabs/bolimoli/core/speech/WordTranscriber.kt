package com.openpaperlabs.bolimoli.core.speech

/** A speech model on the phone that writes out what was said. Both calls block; use them off the main thread. */
interface WordTranscriber {
    /** Loads the model. Takes seconds the first time, nothing afterwards. */
    fun load()

    /** [samples] are 16 kHz mono in -1..1. */
    fun transcribe(samples: FloatArray): String
}
