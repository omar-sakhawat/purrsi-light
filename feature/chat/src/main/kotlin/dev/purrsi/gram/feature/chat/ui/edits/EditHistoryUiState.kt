package dev.purrsi.gram.feature.chat.ui.edits

import androidx.compose.runtime.Immutable
import dev.purrsi.gram.core.ui.text.UiText
import kotlinx.collections.immutable.ImmutableList

/**
 * The edit-history sheet of one message (the owner's 2026-12-23 free-Premium decision, «تاریخچهٔ ویرایش»), on this
 * device only: the earlier versions this phone saw before each edit, the oldest first, what the message says now, and
 * that all of it stays on this phone.
 *
 * @property versions the kept earlier versions, the oldest first; empty where this phone kept none.
 * @property currentText what the message says now; null where it cannot be read any more.
 */
@Immutable
internal data class EditHistorySheetUiState(
    val versions: ImmutableList<EditHistoryVersion>,
    val currentText: String?,
)

/**
 * One earlier version of an edited message: what it said ([text]) and when the edit replaced it ([editedAt], already
 * in words for the device's language and clock).
 */
@Immutable
internal data class EditHistoryVersion(
    val text: String,
    val editedAt: UiText,
)
