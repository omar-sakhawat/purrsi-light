package dev.purrsi.gram.feature.profile.invite

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.domain.model.GroupKind
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

@PurrsiPreviews
@Composable
private fun ChatInviteGroupPreview() {
    PurrsiPreview { ChatInviteContent(ChatInvitePreviewData.group, {}, {}) }
}

@PurrsiPreviews
@Composable
private fun ChatInviteChannelRequestPreview() {
    PurrsiPreview { ChatInviteContent(ChatInvitePreviewData.channelRequest, {}, {}) }
}

@PurrsiPreviews
@Composable
private fun ChatInviteRequestSentPreview() {
    PurrsiPreview { ChatInviteContent(ChatInviteUiState.RequestSent(GroupKind.Channel), {}, {}) }
}

@PurrsiPreviews
@Composable
private fun ChatInviteFailedPreview() {
    PurrsiPreview { ChatInviteContent(ChatInviteUiState.Failed(DomainError.InviteLinkInvalid, false), {}, {}) }
}

@PurrsiPreviews
@Composable
private fun ChatInviteLoadingPreview() {
    PurrsiPreview { ChatInviteContent(ChatInviteUiState.Loading, {}, {}) }
}
