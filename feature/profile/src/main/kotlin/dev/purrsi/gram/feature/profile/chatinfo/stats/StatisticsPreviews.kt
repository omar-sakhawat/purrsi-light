package dev.purrsi.gram.feature.profile.chatinfo.stats

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

@PurrsiPreviews
@Composable
private fun StatisticsChannelPreview() {
    PurrsiPreview { StatisticsScreen(StatisticsPreviewData.channel, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun StatisticsSupergroupPreview() {
    PurrsiPreview { StatisticsScreen(StatisticsPreviewData.supergroup, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun StatisticsGraphLoadingPreview() {
    PurrsiPreview { StatisticsScreen(StatisticsPreviewData.graphLoading, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun StatisticsErrorPreview() {
    PurrsiPreview { StatisticsScreen(StatisticsPreviewData.error, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun StatisticsLoadingPreview() {
    PurrsiPreview { StatisticsScreen(StatisticsUiState.Loading, onEvent = {}, onBack = {}) }
}
