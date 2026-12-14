package dev.purrsi.gram.feature.chat.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import dev.purrsi.gram.core.domain.model.ChatHeaderStyle
import dev.purrsi.gram.core.domain.model.ConnectionStatus
import dev.purrsi.gram.core.ui.component.CallStarter
import dev.purrsi.gram.core.ui.component.LocalCallStarter
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.chat.R
import dev.purrsi.gram.feature.chat.ui.preview.ChatPreviewData
import dev.purrsi.gram.feature.chat.ui.preview.SecretChatPreviewData
import dev.purrsi.gram.feature.chat.ui.preview.TopicsPreviewData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import dev.purrsi.gram.core.ui.R as UiR

/**
 * The conversation's top bar in [style] (owner decision 2026-12-04, `docs/DESIGN_SYSTEM.md` §13.5), one under the
 * other: a private chat with a person who can be called, a group, a channel, a secret chat, a forum's topic list with
 * "New topic", selection mode and a private chat while connecting. For previews and screenshot tests.
 */
@Composable
internal fun ChatTopBarGallery(style: ChatHeaderStyle) {
    val private = ChatPreviewData.privateChat.header?.copy(callUserId = ChatPreviewData.ADA)
    CompositionLocalProvider(LocalCallStarter provides PreviewCalls) {
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
            ChatTopBar(header = private, onBack = {}, onSearch = {}, style = style)
            ChatTopBar(
                header = ChatPreviewData.groupChat.header?.copy(opensChatInfo = true),
                onBack = {},
                onSearch = {},
                onOpenChatInfo = {},
                style = style,
            )
            ChatTopBar(
                header = ChatPreviewData.channel.header?.copy(opensChatInfo = true, isChannel = true),
                onBack = {},
                onSearch = {},
                onOpenChatInfo = {},
                style = style,
            )
            ChatTopBar(header = SecretChatPreviewData.ready.header, onBack = {}, onSearch = {}, style = style)
            ChatTopBar(
                header = TopicsPreviewData.header,
                onBack = {},
                topicAction = BarAction(R.string.topics_new, UiR.drawable.ic_add),
                style = style,
            )
            ChatTopBar(header = private, onBack = {}, selectedCount = SELECTED, style = style)
            ChatTopBar(
                header = private,
                onBack = {},
                onSearch = {},
                connection = ConnectionStatus.Connecting,
                style = style,
            )
        }
    }
}

/** Calls that can be made, with video, so the bars show what a private chat with a person offers. */
private object PreviewCalls : CallStarter {
    override fun call(userId: Long) = Unit

    override fun videoCall(userId: Long) = Unit

    override fun canVideoCall(userId: Long): Flow<Boolean> = flowOf(true)
}

/** "3 selected". */
private const val SELECTED = 3

@PurrsiPreviews
@Composable
private fun CompactTopBarsPreview() = PurrsiPreview { ChatTopBarGallery(ChatHeaderStyle.Compact) }

@PurrsiPreviews
@Composable
private fun DetailedTopBarsPreview() = PurrsiPreview { ChatTopBarGallery(ChatHeaderStyle.Detailed) }
