package dev.purrsi.gram.feature.settings.ui.account.phone

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.settings.ui.preview.ChangePhoneNumberPreviewStates

// The previews of Change number, one per state.

@PurrsiPreviews
@Composable
private fun ChangePhoneNumberIntroPreview() = Preview(ChangePhoneNumberPreviewStates.intro)

@PurrsiPreviews
@Composable
private fun ChangePhoneNumberNumberPreview() = Preview(ChangePhoneNumberPreviewStates.number)

@PurrsiPreviews
@Composable
private fun ChangePhoneNumberOccupiedPreview() = Preview(ChangePhoneNumberPreviewStates.numberOccupied)

@PurrsiPreviews
@Composable
private fun ChangePhoneNumberSendingPreview() = Preview(ChangePhoneNumberPreviewStates.sending)

@PurrsiPreviews
@Composable
private fun ChangePhoneNumberCodePreview() = Preview(ChangePhoneNumberPreviewStates.code)

@PurrsiPreviews
@Composable
private fun ChangePhoneNumberCodeWrongPreview() = Preview(ChangePhoneNumberPreviewStates.codeWrong)

@PurrsiPreviews
@Composable
private fun ChangePhoneNumberFloodWaitPreview() = Preview(ChangePhoneNumberPreviewStates.floodWait)

@PurrsiPreviews
@Composable
private fun ChangePhoneNumberDonePreview() = Preview(ChangePhoneNumberPreviewStates.done)

@Composable
private fun Preview(state: ChangePhoneNumberUiState) {
    PurrsiPreview { ChangePhoneNumberScreen(state = state, onEvent = {}, onBack = {}) }
}
