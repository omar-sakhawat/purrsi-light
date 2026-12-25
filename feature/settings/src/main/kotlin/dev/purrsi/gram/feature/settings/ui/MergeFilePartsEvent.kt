package dev.purrsi.gram.feature.settings.ui

/** What the page asks of [MergeFilePartsViewModel]. */
sealed interface MergeFilePartsEvent {
    /** The document picker returned [uris]. */
    data class PartsPicked(
        val uris: List<String>,
    ) : MergeFilePartsEvent

    /** Joins the selected parts and saves the merged file. */
    data object Merge : MergeFilePartsEvent
}
