package dev.purrsi.gram.feature.settings.ui.network

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.preview.PurrsiVariantPreviews
import dev.purrsi.gram.feature.settings.ui.preview.ProxyPreviewStates as States

// The previews of the Proxy page, one per state.

@PurrsiPreviews
@PurrsiVariantPreviews
@Composable
private fun ProxiesPreview() = Proxies(States.proxies)

@PurrsiPreviews
@Composable
private fun ProxiesOffPreview() = Proxies(States.proxiesOff)

@PurrsiPreviews
@Composable
private fun ProxiesEmptyPreview() = Proxies(States.proxiesEmpty)

@PurrsiPreviews
@Composable
private fun ProxiesDeletingPreview() = Proxies(States.proxiesDeleting)

@PurrsiPreviews
@Composable
private fun ProxiesLoadingPreview() = Proxies(States.proxiesLoading)

@PurrsiPreviews
@Composable
private fun ProxiesErrorPreview() = Proxies(States.proxiesError)

@Composable
private fun Proxies(state: ProxiesUiState) {
    PurrsiPreview { ProxiesScreen(state, onEvent = {}, onAddProxy = {}, onEditProxy = {}, onBack = {}) }
}
