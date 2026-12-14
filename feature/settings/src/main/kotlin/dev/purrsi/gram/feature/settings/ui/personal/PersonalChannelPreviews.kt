package dev.purrsi.gram.feature.settings.ui.personal

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

@PurrsiPreviews
@Composable
private fun PersonalChannelScreenPreview() {
    PurrsiPreview { PersonalChannelScreen(PersonalChannelPreviewStates.content, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun PersonalChannelScreenSavingPreview() {
    PurrsiPreview { PersonalChannelScreen(PersonalChannelPreviewStates.saving, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun PersonalChannelScreenNoChannelsPreview() {
    PurrsiPreview { PersonalChannelScreen(PersonalChannelPreviewStates.noChannels, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun PersonalChannelScreenLoadingPreview() {
    PurrsiPreview { PersonalChannelScreen(PersonalChannelPreviewStates.loading, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun PersonalChannelScreenErrorPreview() {
    PurrsiPreview { PersonalChannelScreen(PersonalChannelPreviewStates.error, onEvent = {}, onBack = {}) }
}
