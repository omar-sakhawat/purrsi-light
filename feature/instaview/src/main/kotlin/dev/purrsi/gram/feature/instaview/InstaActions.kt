package dev.purrsi.gram.feature.instaview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.Bookmark
import dev.purrsi.gram.core.domain.model.FormattedText
import dev.purrsi.gram.core.domain.model.ForwardOptions
import dev.purrsi.gram.core.domain.model.MessageTopic
import dev.purrsi.gram.core.domain.model.ReactionType
import dev.purrsi.gram.core.domain.model.ReplyTarget
import dev.purrsi.gram.core.domain.model.SendOptions
import dev.purrsi.gram.core.domain.repository.BookmarkRepository
import dev.purrsi.gram.core.domain.repository.ChatJoinRepository
import dev.purrsi.gram.core.domain.repository.MessageActionRepository
import dev.purrsi.gram.core.domain.repository.MessageRepository
import dev.purrsi.gram.core.domain.repository.UserRepository
import dev.purrsi.gram.feature.instaview.feed.InstaPost
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The heart of the photo-sharing client is a reaction the messenger keeps (never a local-only like). */
private const val LIKE_EMOJI = "❤"

/**
 * The real messenger work behind the InstaView buttons (owner rule ② — every button really works): likes are the
 * messenger's own reactions, saves are bookmarks, reposts forward to the account's Saved Messages and comments are
 * messages of the post's thread. Nothing here is display-only.
 */
class InstaPostInteractions
    @Inject
    constructor(
        private val actions: MessageActionRepository,
        private val bookmarks: BookmarkRepository,
        private val messages: MessageRepository,
        private val users: UserRepository,
        private val joins: ChatJoinRepository,
    ) {
        /** Puts the heart on [post] where [liked] is, or takes it off; returns where the heart stands after. */
        suspend fun toggleLike(
            post: InstaPost,
            liked: Boolean,
        ): Boolean {
            val reaction = ReactionType.Emoji(LIKE_EMOJI)
            val outcome =
                if (liked) {
                    actions.addReaction(post.chatId, post.messageId, reaction)
                } else {
                    actions.removeReaction(post.chatId, post.messageId, reaction)
                }
            return outcome is Outcome.Success && liked
        }

        /** Saves [post] where [saved] is, or takes the save back; returns where the bookmark stands after. */
        suspend fun toggleSave(
            post: InstaPost,
            saved: Boolean,
        ): Boolean {
            val outcome =
                if (saved) {
                    bookmarks.save(Bookmark(chatId = post.chatId, messageId = post.messageId, savedAt = post.time))
                } else {
                    bookmarks.remove(post.chatId, post.messageId)
                }
            return outcome is Outcome.Success && saved
        }

        /** Forwards [post] to the account's Saved Messages — the repost button's real work. */
        suspend fun repostToSavedMessages(post: InstaPost): Boolean {
            val me = users.myUserId.first() ?: return false
            val outcome =
                actions.forward(
                    fromChatId = post.chatId,
                    messageIds = listOf(post.messageId),
                    toChatId = me,
                    comment = null,
                    options = ForwardOptions(),
                )
            return outcome is Outcome.Success
        }

        /** Puts [reaction] on the comment [messageId] of chat [chatId]; the comment's own heart. */
        suspend fun addCommentReaction(
            chatId: Long,
            messageId: Long,
            reaction: ReactionType,
        ): Boolean = actions.addReaction(chatId, messageId, reaction) is Outcome.Success

        /** Takes [reaction] off the comment [messageId] of chat [chatId]. */
        suspend fun removeCommentReaction(
            chatId: Long,
            messageId: Long,
            reaction: ReactionType,
        ): Boolean = actions.removeReaction(chatId, messageId, reaction) is Outcome.Success

        /**
         * Follows the post's chat (joins the channel) — the «دنبال‌کردن» pill's real work, never a local-only
         * state.
         */
        suspend fun followChat(chatId: Long): Boolean = joins.join(chatId) is Outcome.Success

        /** Sends [text] as a comment of [post]: a message of the post's thread, the messenger's own comments. */
        suspend fun sendComment(
            post: InstaPost,
            text: String,
        ): Boolean {
            if (text.isBlank()) return false
            val outcome =
                messages.sendText(
                    chatId = post.chatId,
                    text = FormattedText(text.trim(), persistentListOf()),
                    options = SendOptions(topic = MessageTopic.Thread(post.messageId)),
                    replyTo = ReplyTarget(messageId = post.messageId),
                )
            return outcome is Outcome.Success
        }
    }

/**
 * The InstaView buttons' worker, scoped like the other view models: the tabs call it and forget the coroutines; the
 * messenger does the work ([InstaPostInteractions]).
 */
@HiltViewModel
class InstaActionsViewModel
    @Inject
    constructor(
        private val interactions: InstaPostInteractions,
    ) : ViewModel() {
        /** See [InstaPostInteractions.toggleLike]; runs off the composition and reports where the heart stands. */
        fun toggleLike(
            post: InstaPost,
            liked: Boolean,
            onDone: (Boolean) -> Unit = {},
        ) {
            viewModelScope.launch { onDone(interactions.toggleLike(post, liked)) }
        }

        /** See [InstaPostInteractions.toggleSave]. */
        fun toggleSave(
            post: InstaPost,
            saved: Boolean,
            onDone: (Boolean) -> Unit = {},
        ) {
            viewModelScope.launch { onDone(interactions.toggleSave(post, saved)) }
        }

        /** See [InstaPostInteractions.repostToSavedMessages]. */
        fun repost(
            post: InstaPost,
            onDone: (Boolean) -> Unit = {},
        ) {
            viewModelScope.launch { onDone(interactions.repostToSavedMessages(post)) }
        }

        /** See [InstaPostInteractions.followChat]. */
        fun followChat(
            chatId: Long,
            onDone: (Boolean) -> Unit = {},
        ) {
            viewModelScope.launch { onDone(interactions.followChat(chatId)) }
        }
    }
