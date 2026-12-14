package dev.purrsi.gram.feature.settings.ui.network

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.settings.ui.preview.NetworkUsagePreviewStates as States

// The previews of the Network usage page, one per state.

@PurrsiPreviews
@Composable
private fun NetworkUsagePreview() = Usage(States.wifi)

@PurrsiPreviews
@Composable
private fun NetworkUsageEmptyPreview() = Usage(States.roaming)

@PurrsiPreviews
@Composable
private fun NetworkUsageResetDialogPreview() = Usage(States.resetDialog)

@PurrsiPreviews
@Composable
private fun NetworkUsageResettingPreview() = Usage(States.resetting)

@PurrsiPreviews
@Composable
private fun NetworkUsageLoadingPreview() = Usage(States.loading)

@PurrsiPreviews
@Composable
private fun NetworkUsageErrorPreview() = Usage(States.error)

@Composable
private fun Usage(state: NetworkUsageUiState) {
    PurrsiPreview { NetworkUsageScreen(state, onEvent = {}, onBack = {}) }
}
