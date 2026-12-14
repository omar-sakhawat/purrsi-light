package dev.purrsi.gram.feature.settings.ui.mutedwords

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

@PurrsiPreviews
@Composable
private fun MutedWordsScreenPreview() {
    PurrsiPreview { MutedWordsScreen(MutedWordsPreviewStates.words, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun MutedWordsScreenEmptyPreview() {
    PurrsiPreview { MutedWordsScreen(MutedWordsPreviewStates.empty, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun MutedWordsScreenFullPreview() {
    PurrsiPreview { MutedWordsScreen(MutedWordsPreviewStates.full, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun MutedWordsScreenLoadingPreview() {
    PurrsiPreview { MutedWordsScreen(MutedWordsUiState(), onEvent = {}, onBack = {}) }
}
