package dev.purrsi.gram.feature.chat.ui

/**
 * What the edit-history sheet takes (the owner's 2026-12-23 free-Premium decision, «تاریخچهٔ ویرایش»). [Open] comes
 * from a message's actions, as a [ChatEvent] the route hands to `edits.EditHistoryViewModel` rather than the
 * conversation's view model.
 */
sealed interface EditHistoryEvent : ChatEvent {
    /** "Edit history" on message [messageId]: the sheet opens. */
    data class Open(
        val messageId: Long,
    ) : EditHistoryEvent

    /** The scrim, dragging or back. */
    data object Dismiss : EditHistoryEvent
}
