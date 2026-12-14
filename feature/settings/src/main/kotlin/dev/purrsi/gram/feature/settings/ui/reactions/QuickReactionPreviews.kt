package dev.purrsi.gram.feature.settings.ui.reactions

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

@PurrsiPreviews
@Composable
private fun QuickReactionScreenPreview() {
    PurrsiPreview {
        QuickReactionScreen(QuickReactionPreviewStates.content, onEvent = {}, onBack = {})
    }
}

@PurrsiPreviews
@Composable
private fun QuickReactionScreenCustomEmojiPreview() {
    PurrsiPreview {
        QuickReactionScreen(QuickReactionPreviewStates.customEmoji, onEvent = {}, onBack = {})
    }
}

@PurrsiPreviews
@Composable
private fun QuickReactionScreenLoadingPreview() {
    PurrsiPreview {
        QuickReactionScreen(QuickReactionPreviewStates.loading, onEvent = {}, onBack = {})
    }
}
