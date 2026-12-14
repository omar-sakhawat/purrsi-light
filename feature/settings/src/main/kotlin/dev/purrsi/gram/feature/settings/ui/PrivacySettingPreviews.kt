package dev.purrsi.gram.feature.settings.ui

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.domain.model.PrivacyChoice
import dev.purrsi.gram.core.domain.model.PrivacySetting
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.settings.ui.preview.SettingsPreviewData

// The previews of a privacy setting's page, one per state.

@PurrsiPreviews
@Composable
private fun PrivacySettingScreenPreview() {
    PurrsiPreview { PrivacySettingScreen(state = SettingsPreviewData.privacySetting, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun PrivacySettingScreenSavingPreview() {
    PurrsiPreview {
        PrivacySettingScreen(
            state = SettingsPreviewData.privacySetting.copy(savingChoice = PrivacyChoice.Nobody),
            onEvent = {},
            onBack = {},
        )
    }
}

@PurrsiPreviews
@Composable
private fun PrivacySettingScreenPremiumRequiredPreview() {
    PurrsiPreview { PrivacySettingScreen(state = SettingsPreviewData.voiceMessages, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun PrivacySettingScreenLoadingPreview() {
    PurrsiPreview {
        PrivacySettingScreen(state = PrivacySettingUiState(PrivacySetting.Calls), onEvent = {}, onBack = {})
    }
}

@PurrsiPreviews
@Composable
private fun PrivacySettingScreenErrorPreview() {
    PurrsiPreview {
        PrivacySettingScreen(
            state = PrivacySettingUiState(PrivacySetting.Calls, PrivacyRulesState.Failed(DomainError.Network)),
            onEvent = {},
            onBack = {},
        )
    }
}
