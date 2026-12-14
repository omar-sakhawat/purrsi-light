@file:Suppress("TooManyFunctions") // One preview per page and state.

package dev.purrsi.gram.feature.profile.chatinfo

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.preview.PurrsiVariantPreviews
import dev.purrsi.gram.feature.profile.chatinfo.preview.ChatInfoPreviewData
import dev.purrsi.gram.feature.profile.ui.SharedMediaActions
import dev.purrsi.gram.feature.profile.ui.SharedMediaUiState
import dev.purrsi.gram.feature.profile.ui.preview.ProfilePreviewData

// Previews of the info page of groups and channels and the pages it opens, in each of their states.

@Composable
private fun ChatInfoPreviewContent(
    state: ChatInfoUiState,
    media: SharedMediaUiState = ProfilePreviewData.media,
    twoPanes: Boolean = false,
) {
    PurrsiPreview {
        ChatInfoScreen(
            state = state,
            media = media,
            onEvent = {},
            onMediaEvent = {},
            onBack = {},
            mediaActions = SharedMediaActions({ _, _ -> }, { _, _ -> }, {}),
            twoPanes = twoPanes,
        )
    }
}

@PurrsiPreviews
@PurrsiVariantPreviews
@Composable
private fun ChatInfoScreenGroupPreview() {
    ChatInfoPreviewContent(ChatInfoPreviewData.group)
}

@PurrsiPreviews
@Composable
private fun ChatInfoScreenChannelPreview() {
    ChatInfoPreviewContent(ChatInfoPreviewData.channel, ProfilePreviewData.emptyMedia)
}

@PurrsiPreviews
@Composable
private fun ChatInfoScreenChannelColorPreview() {
    ChatInfoPreviewContent(ChatInfoPreviewData.channelWithColor, ProfilePreviewData.emptyMedia)
}

@PurrsiPreviews
@Composable
private fun ChatInfoScreenLoadingPreview() {
    ChatInfoPreviewContent(ChatInfoUiState.Loading)
}

@PurrsiPreviews
@Composable
private fun ChatInfoScreenErrorPreview() {
    ChatInfoPreviewContent(ChatInfoUiState.Error(DomainError.NotFound))
}

@Preview(name = "Expanded", widthDp = EXPANDED_PREVIEW_WIDTH, heightDp = EXPANDED_PREVIEW_HEIGHT)
@Composable
private fun ChatInfoScreenExpandedPreview() {
    ChatInfoPreviewContent(ChatInfoPreviewData.group, twoPanes = true)
}

@PurrsiPreviews
@PurrsiVariantPreviews
@Composable
private fun ChatMembersScreenPreview() {
    PurrsiPreview { ChatMembersScreen(ChatInfoPreviewData.membersPage, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun ChatMembersScreenEmptyPreview() {
    PurrsiPreview { ChatMembersScreen(ChatInfoPreviewData.membersEmpty, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun ChatMembersScreenLoadingPreview() {
    PurrsiPreview { ChatMembersScreen(ChatMembersUiState(), onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun ChatMembersScreenErrorPreview() {
    PurrsiPreview {
        ChatMembersScreen(ChatMembersUiState(list = MembersList.Error(DomainError.Network)), onEvent = {}, onBack = {})
    }
}

@PurrsiPreviews
@Composable
private fun MemberRightsScreenPreview() {
    PurrsiPreview { MemberRightsScreen(ChatInfoPreviewData.adminRights, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun MemberRestrictionsScreenPreview() {
    PurrsiPreview { MemberRightsScreen(ChatInfoPreviewData.restrictions, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun MemberRightsScreenErrorPreview() {
    PurrsiPreview { MemberRightsScreen(MemberRightsUiState.Error(DomainError.Network), onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun ChatPermissionsScreenPreview() {
    PurrsiPreview { ChatPermissionsScreen(ChatInfoPreviewData.permissions, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun ChatPermissionsScreenLoadingPreview() {
    PurrsiPreview { ChatPermissionsScreen(ChatPermissionsUiState.Loading, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun EditChatInfoScreenPreview() {
    PurrsiPreview {
        EditChatInfoScreen(ChatInfoPreviewData.editInfo, onEvent = {}, onBack = {})
    }
}

@PurrsiPreviews
@Composable
private fun EditChatInfoScreenUploadingPreview() {
    PurrsiPreview {
        EditChatInfoScreen(ChatInfoPreviewData.editInfoUploading, onEvent = {}, onBack = {})
    }
}

@PurrsiPreviews
@Composable
private fun InviteLinksScreenPreview() {
    PurrsiPreview { InviteLinksScreen(ChatInfoPreviewData.inviteLinks, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun InviteLinksScreenEmptyPreview() {
    PurrsiPreview { InviteLinksScreen(InviteLinksUiState.Content(), onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun InviteLinksScreenErrorPreview() {
    PurrsiPreview { InviteLinksScreen(InviteLinksUiState.Error(DomainError.Network), onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun EditInviteLinkScreenPreview() {
    PurrsiPreview { EditInviteLinkScreen(ChatInfoPreviewData.newLink, onEvent = {}, onBack = {}) }
}

private const val EXPANDED_PREVIEW_WIDTH = 1000
private const val EXPANDED_PREVIEW_HEIGHT = 800
