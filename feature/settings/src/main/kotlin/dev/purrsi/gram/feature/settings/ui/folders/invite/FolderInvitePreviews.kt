package dev.purrsi.gram.feature.settings.ui.folders.invite

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.settings.ui.preview.FolderInvitePreviewStates

// The shared folder sheet's content in each of its states, without the sheet's window.

@Composable
private fun Preview(state: FolderInviteUiState) {
    PurrsiPreview { FolderInviteContent(state = state, onEvent = {}, onCancel = {}) }
}

@PurrsiPreviews
@Composable
private fun FolderInviteNewFolderPreview() = Preview(FolderInvitePreviewStates.newFolder)

@PurrsiPreviews
@Composable
private fun FolderInviteNewChatsPreview() = Preview(FolderInvitePreviewStates.newChats)

@PurrsiPreviews
@Composable
private fun FolderInviteAddedPreview() = Preview(FolderInvitePreviewStates.added)

@PurrsiPreviews
@Composable
private fun FolderInviteAddingPreview() = Preview(FolderInvitePreviewStates.adding)

@PurrsiPreviews
@Composable
private fun FolderInviteFailedPreview() = Preview(FolderInvitePreviewStates.offline)

@PurrsiPreviews
@Composable
private fun FolderInviteLoadingPreview() = Preview(FolderInviteUiState.Loading)
