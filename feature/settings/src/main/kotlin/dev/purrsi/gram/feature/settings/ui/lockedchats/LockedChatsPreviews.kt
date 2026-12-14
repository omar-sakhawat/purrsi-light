package dev.purrsi.gram.feature.settings.ui.lockedchats

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

@Composable
private fun LockedChatsPreview(state: LockedChatsUiState) {
    PurrsiPreview {
        LockedChatsScreen(state, onEvent = {}, onOpenChat = {}, onOpenPasscodeLock = {}, onBack = {})
    }
}

@PurrsiPreviews
@Composable
private fun LockedChatsScreenPreview() {
    LockedChatsPreview(LockedChatsPreviewStates.content)
}

@PurrsiPreviews
@Composable
private fun LockedChatsScreenEmptyPreview() {
    LockedChatsPreview(LockedChatsPreviewStates.empty)
}

@PurrsiPreviews
@Composable
private fun LockedChatsScreenNoPasscodePreview() {
    LockedChatsPreview(LockedChatsUiState.NoPasscode)
}

@PurrsiPreviews
@Composable
private fun LockedChatsPickerPreview() {
    PurrsiPreview { LockedChatsPickerContent(LockedChatsPreviewStates.picker, onEvent = {}) }
}
