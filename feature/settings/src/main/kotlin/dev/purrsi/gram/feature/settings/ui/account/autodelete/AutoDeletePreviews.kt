package dev.purrsi.gram.feature.settings.ui.account.autodelete

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.settings.ui.preview.AccountPagePreviewStates as States

// The previews of the auto-delete page, one per state.

@PurrsiPreviews
@Composable
private fun AutoDeleteLoadingPreview() = AutoDelete(States.autoDeleteLoading)

@PurrsiPreviews
@Composable
private fun AutoDeleteErrorPreview() = AutoDelete(States.autoDeleteError)

@PurrsiPreviews
@Composable
private fun AutoDeletePreview() = AutoDelete(States.autoDelete)

@PurrsiPreviews
@Composable
private fun AutoDeleteOtherPreview() = AutoDelete(States.autoDeleteOther)

@PurrsiPreviews
@Composable
private fun AutoDeleteSavingPreview() = AutoDelete(States.autoDeleteSaving)

@Composable
private fun AutoDelete(state: AutoDeleteUiState) {
    PurrsiPreview { AutoDeleteScreen(state = state, onEvent = {}, onBack = {}) }
}
