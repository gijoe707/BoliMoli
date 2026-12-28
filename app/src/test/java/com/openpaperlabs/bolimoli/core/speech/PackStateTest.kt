package com.openpaperlabs.bolimoli.core.speech

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PackStateTest {
    private val notDownloaded = listOf(
        PackState.Checking,
        PackState.Unavailable,
        PackState.NotDownloaded(null),
        PackState.Failed(noSpace = false),
        PackState.Failed(noSpace = true)
    )

    @Test
    fun aLanguageThatIsNotDownloadedAlwaysHasTheDownloadButton() {
        notDownloaded.forEach { assertEquals("$it", PackButton.Download, packButton(it, canRun = true)) }
    }

    @Test
    fun theOtherStates() {
        assertEquals(PackButton.Delete, packButton(PackState.Installed, canRun = true))
        assertEquals(PackButton.Delete, packButton(PackState.Installed, canRun = false))
        assertEquals(PackButton.Allow, packButton(PackState.NeedsConfirmation, canRun = true))
        assertNull(packButton(PackState.Downloading(10), canRun = true))
        notDownloaded.forEach { assertNull("$it", packButton(it, canRun = false)) }
    }

    @Test
    fun aFailedRequestKeepsWhatWasKnown() {
        assertEquals(PackState.Unavailable, afterNoAnswer(null))
        assertEquals(PackState.Unavailable, afterNoAnswer(PackState.Checking))
        listOf(PackState.Installed, PackState.NotDownloaded(5), PackState.Downloading(1), PackState.NeedsConfirmation)
            .forEach { assertEquals(it, afterNoAnswer(it)) }
    }
}
