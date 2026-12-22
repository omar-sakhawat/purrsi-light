package dev.purrsi.gram.feature.instaview.reels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.feature.instaview.feed.InstaPost
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * The InstaView reels (`docs/INSTAVIEW.md` §6): the account's videos, newest first, from the same chats the
 * messenger shows. Playback streams like the reference client (owner decision 2026-12-21: shown while it buffers,
 * never download-first).
 */
@HiltViewModel
class InstaReelsViewModel
    @Inject
    constructor(
        chats: ChatRepository,
    ) : ViewModel() {
        /** The reels: every latest post that is a video. */
        val reels: StateFlow<ImmutableList<InstaPost>> =
            chats
                .chatList(ChatListType.Main)
                .map { list ->
                    list
                        .mapNotNull { it.toReelOrNull() }
                        .toImmutableList()
                }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), persistentListOf())
    }

/** The chat's latest post where it is a video, as a reel (docs/INSTAVIEW.md §6). */
private fun dev.purrsi.gram.core.domain.model.Chat.toReelOrNull(): InstaPost? {
    val message = lastMessage ?: return null
    val isVideo =
        message.content is dev.purrsi.gram.core.domain.model.MessageContent.Video ||
            message.content is dev.purrsi.gram.core.domain.model.MessageContent.VideoNote
    return if (!isVideo) {
        null
    } else {
        val thumb =
            when (val content = message.content) {
                is dev.purrsi.gram.core.domain.model.MessageContent.Video -> {
                    content.video.thumbnail
                        ?.file
                        ?.id
                }

                is dev.purrsi.gram.core.domain.model.MessageContent.VideoNote -> {
                    content.videoNote.thumbnail
                        ?.file
                        ?.id
                }

                else -> {
                    null
                }
            }
        InstaPost(
            chatId = id,
            messageId = message.id,
            title = title,
            photo = photo,
            caption = "",
            likeCount = message.interactionInfo?.reactions?.sumOf { it.totalCount } ?: 0,
            commentCount = message.interactionInfo?.replyCount ?: 0,
            forwardCount = message.interactionInfo?.forwardCount ?: 0,
            viewCount = message.interactionInfo?.viewCount ?: 0,
            time = message.date,
            isVideo = true,
            thumbFileId = thumb,
        )
    }
}
