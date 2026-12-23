package dev.purrsi.gram.feature.instaview.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.model.MessageContent
import dev.purrsi.gram.core.domain.model.ProfilePhoto
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.feature.instaview.captionText
import dev.purrsi.gram.feature.instaview.photoRatio
import dev.purrsi.gram.feature.instaview.stripAutoSignature
import dev.purrsi.gram.feature.instaview.thumbFileId
import dev.purrsi.gram.feature.instaview.thumbMinithumbnail
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** One story of the feed's tray: a chat whose latest post stands in for its story (docs/INSTAVIEW.md §4). */
data class InstaStoryItem(
    val chatId: Long,
    val title: String,
    val photo: ProfilePhoto?,
    /** Whether the story is already seen (read chat): seen rings go gray, unseen rings keep the gradient. */
    val seen: Boolean = true,
)

/** One feed post: the chat's latest post card with its counts and its media (docs/INSTAVIEW.md §4). */
data class InstaPost(
    val chatId: Long,
    val messageId: Long,
    val title: String,
    val photo: ProfilePhoto?,
    val caption: String,
    val likeCount: Int,
    val commentCount: Int,
    val forwardCount: Int,
    val viewCount: Int,
    val time: Long,
    val isVideo: Boolean,
    /** The file of the post's picture (a photo's size, a video's thumbnail); null for a plain text post. */
    val thumbFileId: Int? = null,
    val minithumbnail: dev.purrsi.gram.core.domain.model.Minithumbnail? = null,
    /** The picture's width/height where it is known, so the card keeps its natural shape. */
    val photoRatio: Float? = null,
    /** The saves of the post where the messenger reports them; it reports none, so this stays zero. */
    val saveCount: Int = 0,
)

/**
 * The InstaView feed (`docs/INSTAVIEW.md` §4): the account's channel posts as a feed of cards, with the stories tray
 * on top. It reads the same chat list the messenger shows; nothing is faked.
 */
@HiltViewModel
class InstaFeedViewModel
    @Inject
    constructor(
        chats: ChatRepository,
    ) : ViewModel() {
        private val chatList: StateFlow<ImmutableList<Chat>> =
            chats
                .chatList(ChatListType.Main)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), persistentListOf())

        /** The stories tray: the active chats, newest first; the owner's own story goes first of all (the right). */
        val stories: StateFlow<ImmutableList<InstaStoryItem>> =
            chatList
                .map { list ->
                    list
                        .take(12)
                        .map {
                            InstaStoryItem(
                                chatId = it.id,
                                title = it.title,
                                photo = it.photo,
                                seen = it.unreadCount == 0,
                            )
                        }.toImmutableList()
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), persistentListOf())

        /** The feed: the latest post of every channel, newest first. */
        val posts: StateFlow<ImmutableList<InstaPost>> =
            chatList
                .map { list ->
                    list
                        .mapNotNull { it.toPostOrNull() }
                        .toImmutableList()
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), persistentListOf())
    }

/** A chat's latest message as a feed post, where it is a channel post. */
private fun Chat.toPostOrNull(): InstaPost? {
    val message = lastMessage?.takeIf { it.isChannelPost } ?: return null
    val content = message.content
    val ratio = content.photoRatio()
    return InstaPost(
        chatId = id,
        messageId = message.id,
        title = title,
        photo = photo,
        caption = if (message.isOutgoing) content.captionText().stripAutoSignature() else content.captionText(),
        likeCount = message.interactionInfo?.reactions?.sumOf { it.totalCount } ?: 0,
        commentCount = message.interactionInfo?.replyCount ?: 0,
        forwardCount = message.interactionInfo?.forwardCount ?: 0,
        viewCount = message.interactionInfo?.viewCount ?: 0,
        time = message.date,
        isVideo = content is MessageContent.Video || content is MessageContent.VideoNote,
        thumbFileId = content.thumbFileId(),
        minithumbnail = content.thumbMinithumbnail(),
        photoRatio = ratio?.takeIf { it > 0f },
    )
}
