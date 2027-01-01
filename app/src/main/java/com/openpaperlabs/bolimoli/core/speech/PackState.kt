package com.openpaperlabs.bolimoli.core.speech

/** The offline speech download of one language. */
sealed interface PackState {
    data object Checking : PackState

    /** Play did not answer, or cannot deliver it here. It may well work later, so the download stays offered. */
    data object Unavailable : PackState

    /** [bytes] is null when Play has not said how large it is. */
    data class NotDownloaded(val bytes: Long?) : PackState
    /** [doneMb] and [totalMb] are null until Play has said how large the download is. */
    data class Downloading(val percent: Int, val doneMb: Int? = null, val totalMb: Int? = null) : PackState

    /** Play wants a yes before it downloads over mobile data. */
    data object NeedsConfirmation : PackState
    data object Installed : PackState
    data class Failed(val noSpace: Boolean) : PackState
}

/** The button under the download message. */
enum class PackButton { Download, Retry, Allow, Cancel, Delete }

/** Only a phone that cannot run the model has no button. */
fun packButton(state: PackState, canRun: Boolean): PackButton? = when {
    state == PackState.Installed -> PackButton.Delete
    !canRun -> null
    state is PackState.Downloading -> PackButton.Cancel
    state is PackState.Failed -> PackButton.Retry
    state == PackState.NeedsConfirmation -> PackButton.Allow
    else -> PackButton.Download
}

/** A request that got no answer never replaces something already known. */
fun afterNoAnswer(known: PackState?): PackState =
    if (known == null || known == PackState.Checking) PackState.Unavailable else known
