package dev.purrsi.gram.feature.settings.ui.oauth

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.settings.ui.preview.OauthLoginPreviewStates as States

// Previews of the "Log in with Telegram" sheet's content in each of its states.

@PurrsiPreviews
@Composable
private fun OauthLoginConfirmPreview() = Content(States.confirm)

@PurrsiPreviews
@Composable
private fun OauthLoginChosenPreview() = Content(States.confirmChosen)

@PurrsiPreviews
@Composable
private fun OauthLoginUnverifiedPreview() = Content(States.unverifiedApp)

@PurrsiPreviews
@Composable
private fun OauthLoginMatchCodePreview() = Content(States.matchCode)

@PurrsiPreviews
@Composable
private fun OauthLoginBusyPreview() = Content(States.busy)

@PurrsiPreviews
@Composable
private fun OauthLoginRefusedPreview() = Content(States.refused)

@PurrsiPreviews
@Composable
private fun OauthLoginDonePreview() = Content(States.done)

@PurrsiPreviews
@Composable
private fun OauthLoginFailedPreview() = Content(States.failed)

@Composable
private fun Content(state: OauthLoginUiState) {
    PurrsiPreview { OauthLoginContent(state, onEvent = {}, onClose = {}) }
}
