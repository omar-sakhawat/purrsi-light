package dev.purrsi.gram.feature.settings.ui.chatlist

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

@PurrsiPreviews
@Composable
private fun SwipeActionsScreenPreview() {
    PurrsiPreview {
        SwipeActionsScreen(SwipeActionsPreviewStates.content, onEvent = {}, onBack = {})
    }
}

@PurrsiPreviews
@Composable
private fun SwipeActionsScreenChangedPreview() {
    PurrsiPreview {
        SwipeActionsScreen(SwipeActionsPreviewStates.changed, onEvent = {}, onBack = {})
    }
}

@PurrsiPreviews
@Composable
private fun SwipeActionsScreenChangesFolderPreview() {
    PurrsiPreview {
        SwipeActionsScreen(SwipeActionsPreviewStates.changesFolder, onEvent = {}, onBack = {})
    }
}

@PurrsiPreviews
@Composable
private fun SwipeActionsScreenLoadingPreview() {
    PurrsiPreview {
        SwipeActionsScreen(SwipeActionsPreviewStates.loading, onEvent = {}, onBack = {})
    }
}
