package dev.purrsi.gram.feature.settings.ui.account

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.settings.ui.preview.DeleteAccountPreviewStates

// The previews of the Delete account page, one per state.

@PurrsiPreviews
@Composable
private fun DeleteAccountScreenPreview() {
    PurrsiPreview { DeleteAccountScreen(state = DeleteAccountPreviewStates.withPassword, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun DeleteAccountScreenWithoutPasswordPreview() {
    PurrsiPreview {
        DeleteAccountScreen(state = DeleteAccountPreviewStates.withoutPassword, onEvent = {}, onBack = {})
    }
}

@PurrsiPreviews
@Composable
private fun DeleteAccountScreenDeletingPreview() {
    PurrsiPreview { DeleteAccountScreen(state = DeleteAccountPreviewStates.deleting, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun DeleteAccountScreenConfirmingPreview() {
    PurrsiPreview { DeleteAccountScreen(state = DeleteAccountPreviewStates.confirming, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun DeleteAccountScreenWrongPasswordPreview() {
    PurrsiPreview {
        DeleteAccountScreen(state = DeleteAccountPreviewStates.wrongPassword, onEvent = {}, onBack = {})
    }
}

@PurrsiPreviews
@Composable
private fun DeleteAccountScreenFloodWaitPreview() {
    PurrsiPreview { DeleteAccountScreen(state = DeleteAccountPreviewStates.floodWait, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun DeleteAccountScreenLoadingPreview() {
    PurrsiPreview { DeleteAccountScreen(state = DeleteAccountUiState.Loading, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun DeleteAccountScreenErrorPreview() {
    PurrsiPreview {
        DeleteAccountScreen(state = DeleteAccountUiState.Error(DomainError.Network), onEvent = {}, onBack = {})
    }
}

@Preview(name = "Expanded", widthDp = 840, heightDp = 891)
@Composable
private fun DeleteAccountScreenExpandedPreview() {
    PurrsiPreview { DeleteAccountScreen(state = DeleteAccountPreviewStates.withPassword, onEvent = {}, onBack = {}) }
}
