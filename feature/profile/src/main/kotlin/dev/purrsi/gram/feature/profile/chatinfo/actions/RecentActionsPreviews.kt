package dev.purrsi.gram.feature.profile.chatinfo.actions

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

@PurrsiPreviews
@Composable
private fun RecentActionsScreenPreview() {
    PurrsiPreview { RecentActionsScreen(RecentActionsPreviewData.content, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun RecentActionsFilteringPreview() {
    PurrsiPreview { RecentActionsScreen(RecentActionsPreviewData.filtering, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun RecentActionsPageErrorPreview() {
    PurrsiPreview { RecentActionsScreen(RecentActionsPreviewData.pageError, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun RecentActionsEmptyPreview() {
    PurrsiPreview { RecentActionsScreen(RecentActionsPreviewData.empty, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun RecentActionsErrorPreview() {
    PurrsiPreview { RecentActionsScreen(RecentActionsPreviewData.error, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun RecentActionsLoadingPreview() {
    PurrsiPreview { RecentActionsScreen(RecentActionsUiState.Loading, onEvent = {}, onBack = {}) }
}
