package dev.purrsi.gram.feature.settings.ui.chatlist

import dev.purrsi.gram.core.domain.repository.SwipeAction

/** The states of the Swipe actions page, shared by previews and screenshot tests. */
internal object SwipeActionsPreviewStates {
    val content = SwipeActionsUiState.Content(start = SwipeAction.Read, end = SwipeAction.Archive)

    val changed = SwipeActionsUiState.Content(start = SwipeAction.Pin, end = SwipeAction.None)

    val changesFolder =
        SwipeActionsUiState.Content(start = SwipeAction.Read, end = SwipeAction.Archive, changesFolder = true)

    val loading = SwipeActionsUiState.Loading
}
