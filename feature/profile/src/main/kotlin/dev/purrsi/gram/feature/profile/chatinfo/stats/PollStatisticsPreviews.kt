package dev.purrsi.gram.feature.profile.chatinfo.stats

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

// Previews of a poll's statistics page in each of its states.

@PurrsiPreviews
@Composable
private fun PollStatisticsPreview() = Page(PollStatisticsPreviewData.content)

@PurrsiPreviews
@Composable
private fun PollStatisticsNoGraphPreview() = Page(PollStatisticsPreviewData.noGraph)

@PurrsiPreviews
@Composable
private fun PollStatisticsGraphLoadingPreview() = Page(PollStatisticsPreviewData.graphLoading)

@PurrsiPreviews
@Composable
private fun PollStatisticsErrorPreview() = Page(PollStatisticsPreviewData.error)

@PurrsiPreviews
@Composable
private fun PollStatisticsLoadingPreview() = Page(PollStatisticsUiState.Loading)

@Composable
private fun Page(state: PollStatisticsUiState) {
    PurrsiPreview { PollStatisticsScreen(state, onRetry = {}, onBack = {}) }
}
