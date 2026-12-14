package dev.purrsi.gram.feature.settings.ui.privacy.messages

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.settings.ui.preview.PrivacyPreviewStates as States

// The previews of "Who can message me", one per state (loading shows nothing for its first 200 ms, so none).

@PurrsiPreviews
@Composable
private fun NewChatPrivacyPreview() = Preview(States.newChats)

@PurrsiPreviews
@Composable
private fun NewChatPrivacyRestrictedPreview() = Preview(States.newChatsRestricted)

@PurrsiPreviews
@Composable
private fun NewChatPrivacyWithoutPremiumPreview() = Preview(States.newChatsWithoutPremium)

@PurrsiPreviews
@Composable
private fun NewChatPrivacyPaidPreview() = Preview(States.newChatsPaid)

@PurrsiPreviews
@Composable
private fun NewChatPrivacySavingPreview() = Preview(States.newChatsSaving)

@PurrsiPreviews
@Composable
private fun NewChatPrivacyErrorPreview() = Preview(States.newChatsError)

@Composable
private fun Preview(state: NewChatPrivacyUiState) {
    PurrsiPreview { NewChatPrivacyScreen(state = state, onEvent = {}, onBack = {}) }
}
