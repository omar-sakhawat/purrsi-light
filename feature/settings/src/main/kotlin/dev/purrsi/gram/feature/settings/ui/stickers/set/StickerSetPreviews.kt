package dev.purrsi.gram.feature.settings.ui.stickers.set

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.settings.ui.preview.StickerSetSheetPreviewStates

// Previews of the sticker set sheet's content in each of its states.

@PurrsiPreviews
@Composable
private fun StickerSetContentPreview() {
    PurrsiPreview {
        StickerSetContent(StickerSetSheetPreviewStates.notAdded, onEvent = {}, onLink = {}, onClose = {})
    }
}

@PurrsiPreviews
@Composable
private fun StickerSetContentAddedPreview() {
    PurrsiPreview {
        StickerSetContent(StickerSetSheetPreviewStates.added, onEvent = {}, onLink = {}, onClose = {})
    }
}

@PurrsiPreviews
@Composable
private fun StickerSetContentAddingPreview() {
    PurrsiPreview {
        StickerSetContent(StickerSetSheetPreviewStates.adding, onEvent = {}, onLink = {}, onClose = {})
    }
}

@PurrsiPreviews
@Composable
private fun StickerSetContentNotFoundPreview() {
    PurrsiPreview {
        StickerSetContent(StickerSetSheetPreviewStates.notFound, onEvent = {}, onLink = {}, onClose = {})
    }
}

@PurrsiPreviews
@Composable
private fun StickerSetContentLoadingPreview() {
    PurrsiPreview { StickerSetContent(StickerSetSheetUiState.Loading, onEvent = {}, onLink = {}, onClose = {}) }
}
