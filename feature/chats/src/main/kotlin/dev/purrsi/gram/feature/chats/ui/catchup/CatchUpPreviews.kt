package dev.purrsi.gram.feature.chats.ui.catchup

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

// Catch-up's states (CatchUpScreen), each in the previews' themes and sizes.

@PurrsiPreviews
@Composable
private fun CatchUpCardsPreview() {
    PurrsiPreview { CatchUpScreen(CatchUpPreviewData.cards, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun CatchUpReplyingPreview() {
    PurrsiPreview { CatchUpScreen(CatchUpPreviewData.replying, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun CatchUpDonePreview() {
    PurrsiPreview { CatchUpScreen(CatchUpPreviewData.done, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun CatchUpEmptyPreview() {
    PurrsiPreview { CatchUpScreen(CatchUpUiState(CatchUpStage.Empty), onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun CatchUpLoadingPreview() {
    PurrsiPreview { CatchUpScreen(CatchUpUiState(), onEvent = {}, onBack = {}) }
}
