package dev.purrsi.gram.feature.settings.ui.network

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.settings.ui.preview.ProxyPreviewStates as States

// The previews of the page that adds or edits a proxy, one per state.

@PurrsiPreviews
@Composable
private fun NewProxyPreview() = EditProxy(States.newProxy)

@PurrsiPreviews
@Composable
private fun EditProxyPreview() = EditProxy(States.editProxy)

@PurrsiPreviews
@Composable
private fun HttpProxyPreview() = EditProxy(States.httpProxy)

@PurrsiPreviews
@Composable
private fun MtprotoErrorsPreview() = EditProxy(States.mtprotoErrors)

@PurrsiPreviews
@Composable
private fun SavingProxyPreview() = EditProxy(States.savingProxy)

@Composable
private fun EditProxy(state: EditProxyUiState) {
    PurrsiPreview { EditProxyScreen(state, onEvent = {}, onBack = {}) }
}
