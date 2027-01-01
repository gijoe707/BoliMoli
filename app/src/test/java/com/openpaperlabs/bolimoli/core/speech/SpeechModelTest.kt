package com.openpaperlabs.bolimoli.core.speech

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeechModelTest {
    @Test
    fun `an installed model is never downgraded by a check`() {
        assertEquals(SpeechModel.Installed, afterCheck(SpeechModel.Installed, installed = false, offered = true))
        assertEquals(SpeechModel.Installed, afterCheck(SpeechModel.Installed, installed = false, offered = false))
    }

    @Test
    fun `a check answers for a model not known yet`() {
        assertEquals(SpeechModel.Missing, afterCheck(SpeechModel.Unknown, installed = false, offered = true))
        assertEquals(SpeechModel.Unsupported, afterCheck(SpeechModel.Unknown, installed = false, offered = false))
        assertEquals(SpeechModel.Installed, afterCheck(SpeechModel.Missing, installed = true, offered = true))
    }
}
