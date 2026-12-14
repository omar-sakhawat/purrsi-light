package dev.purrsi.gram.feature.settings.ui.account.email

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.settings.ui.preview.AccountPagePreviewStates as States

// The previews of the login email page, one per state (loading shows nothing for its first 200 ms, so none).

@PurrsiPreviews
@Composable
private fun LoginEmailErrorPreview() = LoginEmail(States.loginEmailError)

@PurrsiPreviews
@Composable
private fun LoginEmailIntroPreview() = LoginEmail(States.loginEmailIntro)

@PurrsiPreviews
@Composable
private fun LoginEmailNonePreview() = LoginEmail(States.loginEmailNone)

@PurrsiPreviews
@Composable
private fun LoginEmailAddressPreview() = LoginEmail(States.loginEmailAddress)

@PurrsiPreviews
@Composable
private fun LoginEmailAddressErrorPreview() = LoginEmail(States.loginEmailAddressError)

@PurrsiPreviews
@Composable
private fun LoginEmailCodePreview() = LoginEmail(States.loginEmailCode)

@PurrsiPreviews
@Composable
private fun LoginEmailCodeWrongPreview() = LoginEmail(States.loginEmailCodeWrong)

@PurrsiPreviews
@Composable
private fun LoginEmailFloodWaitPreview() = LoginEmail(States.loginEmailFloodWait)

@PurrsiPreviews
@Composable
private fun LoginEmailDonePreview() = LoginEmail(States.loginEmailDone)

@Composable
private fun LoginEmail(state: LoginEmailUiState) {
    PurrsiPreview { LoginEmailScreen(state = state, onEvent = {}, onBack = {}) }
}
