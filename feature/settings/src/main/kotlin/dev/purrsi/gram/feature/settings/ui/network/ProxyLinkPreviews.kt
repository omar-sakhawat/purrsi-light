package dev.purrsi.gram.feature.settings.ui.network

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.settings.ui.preview.ProxyPreviewStates as States

// Previews of the proxy link sheet's content in each of its states.

@PurrsiPreviews
@Composable
private fun ProxyLinkPreview() = Link(States.link)

@PurrsiPreviews
@Composable
private fun ProxyLinkCheckingPreview() = Link(States.linkChecking)

@PurrsiPreviews
@Composable
private fun ProxyLinkInUsePreview() = Link(States.linkInUse)

@PurrsiPreviews
@Composable
private fun ProxyLinkConnectingPreview() = Link(States.linkConnecting)

@PurrsiPreviews
@Composable
private fun ProxyLinkErrorPreview() = Link(States.linkError)

@PurrsiPreviews
@Composable
private fun ProxyLinkConnectedPreview() = Link(States.linkConnected)

@Composable
private fun Link(state: ProxyLinkUiState) {
    PurrsiPreview { ProxyLinkContent(state, onEvent = {}, onClose = {}) }
}
