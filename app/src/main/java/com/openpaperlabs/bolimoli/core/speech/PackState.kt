package com.openpaperlabs.bolimoli.core.speech

/** The offline speech download of one language. */
sealed interface PackState {
    data object Checking : PackState

    /** Play did not answer, or cannot deliver it here. It may well work later, so the download stays offered. */
    data object Unavailable : PackState

    /** [bytes] is null when Play has not said how large it is. */
    data class NotDownloaded(val bytes: Long?) : PackState
    data class Downloading(val percent: Int) : PackState

    /** Play wants a yes before it downloads over mobile data. */
    data object NeedsConfirmation : PackState
    data object Installed : PackState
    data class Failed(val noSpace: Boolean) : PackState
}

/** The button under the download message. */
enum class PackButton { Download, Allow, Delete }

/** Only a download under way, or a phone that cannot run the model, has no button. */
fun packButton(state: PackState, canRun: Boolean): PackButton? = when {
    state == PackState.Installed -> PackButton.Delete
    !canRun -> null
    state is PackState.Downloading -> null
    state == PackState.NeedsConfirmation -> PackButton.Allow
    else -> PackButton.Download
}

/** A request that got no answer never replaces something already known. */
fun afterNoAnswer(known: PackState?): PackState =
    if (known == null || known == PackState.Checking) PackState.Unavailable else known
