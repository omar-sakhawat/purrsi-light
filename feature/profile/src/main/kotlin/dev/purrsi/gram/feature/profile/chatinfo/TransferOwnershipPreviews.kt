package dev.purrsi.gram.feature.profile.chatinfo

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.profile.chatinfo.preview.ChatInfoPreviewData

@PurrsiPreviews
@Composable
private fun OwnerRightsScreenPreview() {
    PurrsiPreview { MemberRightsScreen(ChatInfoPreviewData.ownerRights, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun TransferOwnershipDialogPreview() {
    PurrsiPreview {
        MemberRightsScreen(
            ChatInfoPreviewData.ownerRights,
            onEvent = {},
            onBack = {},
            transfer = ChatInfoPreviewData.transferDialog,
        )
    }
}

@PurrsiPreviews
@Composable
private fun TransferWrongPasswordPreview() {
    PurrsiPreview {
        MemberRightsScreen(
            ChatInfoPreviewData.ownerRights,
            onEvent = {},
            onBack = {},
            transfer = ChatInfoPreviewData.transferWrongPassword,
            transferPassword = remember { TextFieldState("hunter2") },
        )
    }
}

@PurrsiPreviews
@Composable
private fun TransferringPreview() {
    PurrsiPreview {
        MemberRightsScreen(
            ChatInfoPreviewData.ownerRights,
            onEvent = {},
            onBack = {},
            transfer = ChatInfoPreviewData.transferring,
            transferPassword = remember { TextFieldState("hunter2") },
        )
    }
}
