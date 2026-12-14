package dev.purrsi.gram.feature.settings.ui.focus

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

@PurrsiPreviews
@Composable
private fun FocusScreenPreview() {
    PurrsiPreview { FocusScreen(FocusPreviewStates.content, onEvent = {}, onOpenProfile = { _, _ -> }, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun FocusScreenEmptyPreview() {
    PurrsiPreview { FocusScreen(FocusPreviewStates.empty, onEvent = {}, onOpenProfile = { _, _ -> }, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun FocusScreenLoadingPreview() {
    PurrsiPreview { FocusScreen(FocusUiState(), onEvent = {}, onOpenProfile = { _, _ -> }, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun FocusEditScreenPreview() {
    PurrsiPreview { FocusEditScreen(FocusPreviewStates.editing, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun FocusEditScreenNewPreview() {
    PurrsiPreview { FocusEditScreen(FocusPreviewStates.newByHand, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun FocusEditScreenDeletePreview() {
    PurrsiPreview { FocusEditScreen(FocusPreviewStates.askDelete, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun FocusEditScreenLoadingPreview() {
    PurrsiPreview { FocusEditScreen(FocusEditUiState(), onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun FocusChatPickerPreview() {
    PurrsiPreview { FocusChatPickerContent(FocusPreviewStates.chatPicker, onEvent = {}) }
}
