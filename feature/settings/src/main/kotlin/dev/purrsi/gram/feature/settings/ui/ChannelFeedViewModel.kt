package dev.purrsi.gram.feature.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.model.ChatType
import dev.purrsi.gram.core.domain.model.Message
import dev.purrsi.gram.core.domain.model.MessageContent
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.MessageRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/** One channel's newest post, as the channel feed lists it. */
data class ChannelPost(
    val chatId: Long,
    val chatTitle: String,
    val messageId: Long,
    val preview: String,
    val date: Long,
)

/** What the channel feed shows: loading, the posts, or why there are none. */
sealed interface ChannelFeedUiState {
    data object Loading : ChannelFeedUiState

    data class Ready(
        val posts: ImmutableList<ChannelPost>,
    ) : ChannelFeedUiState
}

/**
 * The channel feed: the newest posts of the account's channels, newest first, gathered on this device by asking
 * each channel's loaded history for its latest messages. Nothing is stored anywhere; a refresh asks again.
 */
@HiltViewModel
class ChannelFeedViewModel
    @Inject
    constructor(
        private val chatRepository: ChatRepository,
        private val messageRepository: MessageRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow<ChannelFeedUiState>(ChannelFeedUiState.Loading)
        val uiState: StateFlow<ChannelFeedUiState> = _uiState

        init {
            refresh()
        }

        /** Asks every channel for its newest posts again. */
        fun refresh() {
            _uiState.value = ChannelFeedUiState.Loading
            viewModelScope.launch {
                _uiState.value = ChannelFeedUiState.Ready(gatherPosts().toImmutableList())
            }
        }

        private suspend fun gatherPosts(): List<ChannelPost> {
            val channels =
                chatRepository
                    .chatList(ChatListType.Main)
                    .first()
                    .filter { it.isChannel() }
                    .take(FEED_CHANNELS)
            return channels
                .flatMap { channel -> postsOf(channel) }
                .sortedByDescending { it.date }
                .take(FEED_POSTS)
        }

        private suspend fun postsOf(channel: Chat): List<ChannelPost> {
            val _ = messageRepository.loadNewest(channel.id)
            val history = messageRepository.history(channel.id).first()
            return history.messages
                .mapNotNull { message -> message.toPost(channel) }
                .take(POSTS_PER_CHANNEL)
        }

        private fun Message.toPost(channel: Chat): ChannelPost? {
            val text = previewText() ?: return null
            return ChannelPost(
                chatId = channel.id,
                chatTitle = channel.title,
                messageId = id,
                preview = text.take(PREVIEW_CHARS),
                date = date,
            )
        }

        private fun Message.previewText(): String? =
            when (val body = content) {
                is MessageContent.Text -> body.text.text
                is MessageContent.Photo -> body.caption.text
                is MessageContent.Video -> body.caption.text
                is MessageContent.Animation -> body.caption.text
                else -> null
            }?.takeIf { it.isNotBlank() }

        private fun Chat.isChannel(): Boolean = (type as? ChatType.Supergroup)?.isChannel == true

        private companion object {
            const val FEED_CHANNELS = 12
            const val POSTS_PER_CHANNEL = 2
            const val FEED_POSTS = 40
            const val PREVIEW_CHARS = 160
        }
    }
