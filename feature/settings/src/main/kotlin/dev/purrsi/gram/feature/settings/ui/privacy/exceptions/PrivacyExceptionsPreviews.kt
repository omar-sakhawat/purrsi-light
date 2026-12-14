package dev.purrsi.gram.feature.settings.ui.privacy.exceptions

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.domain.model.PrivacyExceptionSide
import dev.purrsi.gram.core.domain.model.PrivacySetting
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.settings.ui.preview.PrivacyPreviewStates as States

// The previews of a privacy setting's exceptions, one per state (loading shows nothing for its first 200 ms, so none).

@PurrsiPreviews
@Composable
private fun PrivacyExceptionsPreview() = Preview(States.exceptions)

@PurrsiPreviews
@Composable
private fun PrivacyExceptionsEmptyPreview() = Preview(States.exceptionsEmpty, PrivacyExceptionSide.Always)

@PurrsiPreviews
@Composable
private fun PrivacyExceptionsSavingPreview() = Preview(States.exceptionsSaving)

@PurrsiPreviews
@Composable
private fun PrivacyExceptionsErrorPreview() = Preview(States.exceptionsError)

@PurrsiPreviews
@Composable
private fun PrivacyExceptionsPickerPreview() {
    PurrsiPreview { PrivacyExceptionsPickerContent(States.exceptionsPicker, onEvent = {}) }
}

@Composable
private fun Preview(
    state: PrivacyExceptionsUiState,
    side: PrivacyExceptionSide = PrivacyExceptionSide.Never,
) {
    PurrsiPreview {
        PrivacyExceptionsScreen(PrivacySetting.LastSeen, side, state, onEvent = {}, onBack = {})
    }
}
