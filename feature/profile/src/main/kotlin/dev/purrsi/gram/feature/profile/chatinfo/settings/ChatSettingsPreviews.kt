package dev.purrsi.gram.feature.profile.chatinfo.settings

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.profile.chatinfo.settings.ChatSettingsPreviewData as Data

// The previews of a group's or channel's settings page and its discussion picker, one per state.

@PurrsiPreviews
@Composable
private fun ChannelSettingsPreview() = Settings(Data.channel)

@PurrsiPreviews
@Composable
private fun SupergroupSettingsPreview() = Settings(Data.supergroup)

@PurrsiPreviews
@Composable
private fun BasicGroupSettingsPreview() = Settings(Data.basicGroup)

@PurrsiPreviews
@Composable
private fun UpgradeDialogPreview() = Settings(Data.upgradeDialog)

@PurrsiPreviews
@Composable
private fun SavingSettingsPreview() = Settings(Data.saving)

@PurrsiPreviews
@Composable
private fun SettingsLoadingPreview() = Settings(ChatSettingsUiState.Loading)

@PurrsiPreviews
@Composable
private fun SettingsErrorPreview() = Settings(Data.error)

@PurrsiPreviews
@Composable
private fun DiscussionPickerPreview() {
    PurrsiPreview { DiscussionPickerContent(Data.pickerGroups, onEvent = {}) }
}

@PurrsiPreviews
@Composable
private fun DiscussionPickerEmptyPreview() {
    PurrsiPreview { DiscussionPickerContent(Data.pickerEmpty, onEvent = {}) }
}

@Composable
private fun Settings(state: ChatSettingsUiState) {
    PurrsiPreview { ChatSettingsScreen(state, onEvent = {}, onBack = {}) }
}
