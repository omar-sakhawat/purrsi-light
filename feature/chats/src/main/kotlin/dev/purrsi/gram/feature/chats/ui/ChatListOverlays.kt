package dev.purrsi.gram.feature.chats.ui

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.purrsi.gram.core.ui.component.DeleteChatDialog
import dev.purrsi.gram.core.ui.component.DeleteDialog

/**
 * The list's overlays: the [SelectionToolbarHost] of [selection] where the navigation bar stood, and the
 * [DeleteChatDialog] its confirm asks with. One slot of [ChatListScreen]'s box.
 */
@Composable
internal fun BoxScope.ChatListOverlays(
    selection: ChatSelection?,
    deleteDialog: DeleteDialog?,
    backProgress: () -> Float,
    onEvent: (ChatListEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    SelectionToolbarHost(
        selection = selection,
        backProgress = backProgress,
        onAction = { onEvent(ChatListEvent.SelectionAction(it)) },
        modifier = modifier,
    )
    deleteDialog?.let { dialog ->
        DeleteChatDialog(
            dialog = dialog,
            onConfirm = { onEvent(ChatListEvent.ConfirmDelete(it)) },
            onDismiss = { onEvent(ChatListEvent.DismissDelete) },
        )
    }
}
