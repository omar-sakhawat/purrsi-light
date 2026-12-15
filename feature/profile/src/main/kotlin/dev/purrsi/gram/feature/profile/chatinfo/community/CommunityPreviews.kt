package dev.purrsi.gram.feature.profile.chatinfo.community

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.ui.component.AvatarShape
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.text.UiText
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf

/** Sample community pages for previews and goldens. */
internal object CommunityPreviewData {
    val owner =
        CommunityUiState.Content(
            header =
                CommunityHeader(
                    id = 77,
                    name = "Kyra Labs Community",
                    photo = null,
                    role = CommunityRoleLabel.Owner,
                    canRename = true,
                    canDelete = true,
                    isJoined = true,
                    canEditChatList = true,
                ),
            requests =
                persistentListOf(
                    AddChatRequestItem(
                        chat =
                            CommunityChatItem(
                                chatId = 6,
                                title = "Kyra Labs Design",
                                photo = null,
                                shape = AvatarShape.Circle,
                                kind = CommunityChatKind.Group,
                                memberCount = 48,
                                isHidden = true,
                            ),
                        senderName = UiText.Plain("Riya Sharma"),
                    ),
                ),
            chats =
                persistentListOf(
                    CommunityChatItem(
                        chatId = 1,
                        title = "Kyra Labs Updates",
                        photo = null,
                        shape = AvatarShape.Circle,
                        kind = CommunityChatKind.Channel,
                        memberCount = 3_904,
                        membership = Membership.Joined,
                    ),
                    CommunityChatItem(
                        chatId = 2,
                        title = "Purrsi Beta",
                        photo = null,
                        shape = AvatarShape.Circle,
                        kind = CommunityChatKind.Group,
                        memberCount = 1_120,
                        membership = Membership.Joined,
                    ),
                    CommunityChatItem(
                        chatId = 3,
                        title = "Spenzia Waitlist",
                        photo = null,
                        shape = AvatarShape.Circle,
                        kind = CommunityChatKind.Group,
                        memberCount = 640,
                        membership = Membership.CanJoin,
                    ),
                    CommunityChatItem(
                        chatId = 4,
                        title = "Kyra Build Bot",
                        photo = null,
                        shape = AvatarShape.Circle,
                        kind = CommunityChatKind.Bot,
                    ),
                    CommunityChatItem(
                        chatId = 5,
                        title = "Moderators",
                        photo = null,
                        shape = AvatarShape.Circle,
                        kind = CommunityChatKind.Group,
                        memberCount = 6,
                        isHidden = true,
                        membership = Membership.Joined,
                    ),
                ),
        )

    val addChats =
        AddChatsSheet(
            chats =
                persistentListOf(
                    CommunityChatItem(
                        chatId = 7,
                        title = "Kyra Labs Jobs",
                        photo = null,
                        shape = AvatarShape.Circle,
                        kind = CommunityChatKind.Channel,
                        memberCount = 812,
                    ),
                    CommunityChatItem(
                        chatId = 8,
                        title = "Purrsi Translators",
                        photo = null,
                        shape = AvatarShape.Circle,
                        kind = CommunityChatKind.Group,
                        memberCount = 37,
                    ),
                ),
            picked = persistentSetOf(8),
            isHidden = true,
        )

    val member =
        owner.copy(
            header = owner.header.copy(role = null, canRename = false, canDelete = false, canEditChatList = false),
            requests = persistentListOf(),
            chats =
                persistentListOf(
                    owner.chats[0],
                    owner.chats[2].copy(membership = Membership.Joining),
                    owner.chats[3],
                ),
        )
}

/** The page's states: the owner's, a member's while joining, loading and a failure. */
internal class CommunityStates : PreviewParameterProvider<CommunityUiState> {
    override val values: Sequence<CommunityUiState> =
        sequenceOf(
            CommunityPreviewData.owner,
            CommunityPreviewData.member,
            CommunityUiState.Loading,
            CommunityUiState.Error(DomainError.Network),
        )
}

@PurrsiPreviews
@Composable
private fun CommunityScreenPreview(
    @PreviewParameter(CommunityStates::class) state: CommunityUiState,
) {
    PurrsiPreview { CommunityScreen(state, onEvent = {}, onBack = {}) }
}

@PurrsiPreviews
@Composable
private fun RenameCommunityDialogPreview() {
    PurrsiPreview { RenameCommunityDialog("Kyra Labs Community", isBusy = false, onEvent = {}) }
}

@PurrsiPreviews
@Composable
private fun AddChatsContentPreview(
    @PreviewParameter(AddChatsStates::class) sheet: AddChatsSheet,
) {
    PurrsiPreview { AddChatsContent(sheet, isDirect = true, onEvent = {}) }
}

/** The sheet that adds chats: two chats with one picked, loading, none to add and a failure. */
internal class AddChatsStates : PreviewParameterProvider<AddChatsSheet> {
    override val values: Sequence<AddChatsSheet> =
        sequenceOf(
            CommunityPreviewData.addChats,
            AddChatsSheet(),
            AddChatsSheet(chats = persistentListOf()),
            AddChatsSheet(error = DomainError.Network),
        )
}
