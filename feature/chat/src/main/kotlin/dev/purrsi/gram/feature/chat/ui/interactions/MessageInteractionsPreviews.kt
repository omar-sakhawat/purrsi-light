package dev.purrsi.gram.feature.chat.ui.interactions

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.chat.ui.MessageActionsBottomSheet
import dev.purrsi.gram.feature.chat.ui.preview.InteractionsPreviewData

// Previews of the sheet of who saw a message and who reacted to it, a state each, and of the actions that open it.

@PurrsiPreviews
@Composable
private fun SeenByPreview() {
    PurrsiPreview { MessageInteractionsContent(InteractionsPreviewData.seen, onEvent = {}) }
}

@PurrsiPreviews
@Composable
private fun AllReactionsPreview() {
    PurrsiPreview { MessageInteractionsContent(InteractionsPreviewData.allReactions, onEvent = {}) }
}

@PurrsiPreviews
@Composable
private fun AdminReactionsPreview() {
    PurrsiPreview { MessageInteractionsContent(InteractionsPreviewData.adminReactions, onEvent = {}) }
}

@PurrsiPreviews
@Composable
private fun RemoveReactionsDialogPreview() {
    PurrsiPreview { RemoveReactionsDialog(InteractionsPreviewData.removeAll, onEvent = {}) }
}

@PurrsiPreviews
@Composable
private fun OneReactionPreview() {
    PurrsiPreview { MessageInteractionsContent(InteractionsPreviewData.oneReaction, onEvent = {}) }
}

@PurrsiPreviews
@Composable
private fun InteractionsLoadingPreview() {
    PurrsiPreview { MessageInteractionsContent(InteractionsPreviewData.loading, onEvent = {}) }
}

@PurrsiPreviews
@Composable
private fun InteractionsEmptyPreview() {
    PurrsiPreview { MessageInteractionsContent(InteractionsPreviewData.empty, onEvent = {}) }
}

@PurrsiPreviews
@Composable
private fun InteractionsErrorPreview() {
    PurrsiPreview { MessageInteractionsContent(InteractionsPreviewData.error, onEvent = {}) }
}

/** A group message's actions, "Seen by" and "Reactions" first. */
@PurrsiPreviews
@Composable
private fun GroupMessageActionsPreview() {
    PurrsiPreview {
        val actions = InteractionsPreviewData.groupActionsSheet.messageActions
        if (actions != null) MessageActionsBottomSheet(actions, onEvent = {})
    }
}
