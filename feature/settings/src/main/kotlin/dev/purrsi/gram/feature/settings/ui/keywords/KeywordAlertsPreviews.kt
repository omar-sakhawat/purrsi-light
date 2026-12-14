package dev.purrsi.gram.feature.settings.ui.keywords

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import kotlinx.collections.immutable.persistentSetOf

@PurrsiPreviews
@Composable
private fun KeywordAlertsScreenPreview() {
    PurrsiPreview { KeywordAlertsScreen(KeywordAlertsPreviewStates.words, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun KeywordAlertsScreenEmptyPreview() {
    PurrsiPreview { KeywordAlertsScreen(KeywordAlertsPreviewStates.empty, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun KeywordAlertsScreenFullPreview() {
    PurrsiPreview { KeywordAlertsScreen(KeywordAlertsPreviewStates.full, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun KeywordAlertsScreenLoadingPreview() {
    PurrsiPreview { KeywordAlertsScreen(KeywordAlertsUiState(), onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun KeywordFoldersPreview() {
    PurrsiPreview {
        KeywordFoldersContent(KeywordAlertsPreviewStates.words, persistentSetOf(1), onEvent = {})
    }
}
