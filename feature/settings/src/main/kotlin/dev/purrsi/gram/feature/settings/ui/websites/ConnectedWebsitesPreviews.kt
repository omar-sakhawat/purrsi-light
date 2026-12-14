package dev.purrsi.gram.feature.settings.ui.websites

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

@PurrsiPreviews
@Composable
private fun ConnectedWebsitesScreenPreview() {
    PurrsiPreview { ConnectedWebsitesScreen(ConnectedWebsitesPreviewStates.content, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun ConnectedWebsitesScreenBusyPreview() {
    PurrsiPreview { ConnectedWebsitesScreen(ConnectedWebsitesPreviewStates.busy, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun ConnectedWebsitesScreenDialogPreview() {
    PurrsiPreview { ConnectedWebsitesScreen(ConnectedWebsitesPreviewStates.dialog, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun ConnectedWebsitesScreenEmptyPreview() {
    PurrsiPreview { ConnectedWebsitesScreen(ConnectedWebsitesPreviewStates.empty, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun ConnectedWebsitesScreenLoadingPreview() {
    PurrsiPreview { ConnectedWebsitesScreen(ConnectedWebsitesPreviewStates.loading, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun ConnectedWebsitesScreenErrorPreview() {
    PurrsiPreview { ConnectedWebsitesScreen(ConnectedWebsitesPreviewStates.error, onEvent = {}, onBack = {}) }
}
