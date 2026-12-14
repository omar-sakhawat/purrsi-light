package dev.purrsi.gram.feature.settings.ui.shownfirst

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

@Composable
private fun ChatsShownFirstPreview(state: ChatsShownFirstUiState) {
    PurrsiPreview { ChatsShownFirstScreen(state, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun ChatsShownFirstScreenPreview() {
    ChatsShownFirstPreview(ChatsShownFirstPreviewStates.content)
}

@PurrsiPreviews
@Composable
private fun ChatsShownFirstScreenEmptyPreview() {
    ChatsShownFirstPreview(ChatsShownFirstPreviewStates.empty)
}

@PurrsiPreviews
@Composable
private fun ChatsShownFirstPickerPreview() {
    PurrsiPreview { ShownFirstPickerContent(ChatsShownFirstPreviewStates.picker, onEvent = {}) }
}
