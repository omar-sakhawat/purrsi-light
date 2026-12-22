package dev.purrsi.gram.feature.instaview.post

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.Message
import dev.purrsi.gram.core.domain.model.MessageSender
import dev.purrsi.gram.core.domain.model.MessageTopic
import dev.purrsi.gram.core.domain.model.ProfilePhoto
import dev.purrsi.gram.core.domain.model.ReactionType
import dev.purrsi.gram.core.domain.repository.MessageRepository
import dev.purrsi.gram.core.domain.repository.UserRepository
import dev.purrsi.gram.feature.instaview.InstaPostInteractions
import dev.purrsi.gram.feature.instaview.captionText
import dev.purrsi.gram.feature.instaview.feed.InstaPost
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/** One comment of the post's thread, as the comments page shows it (docs/INSTAVIEW.md §4). */
internal data class InstaCommentUi(
    val messageId: Long,
    val name: String,
    val photo: ProfilePhoto?,
    val text: String,
    val time: Long,
    val likes: Int,
    val liked: Boolean,
)

/** The comments page's whole state: the post, its thread's comments oldest first, and the account's own face. */
internal data class InstaPostDetailUi(
    val post: InstaPost,
    val comments: ImmutableList<InstaCommentUi>,
    val selfName: String,
    val selfPhoto: ProfilePhoto?,
    val liked: Boolean,
    val saved: Boolean,
    val sending: Boolean = false,
    val notice: String? = null,
)

/** The heart of the comments page is the messenger's own reaction (the same one the feed's heart puts). */
private const val LIKE_EMOJI = "❤"

/** The composer's failure line under the comment bar. */
private const val SEND_FAILED = "ارسال نظر ممکن نشد"

/**
 * The post's comments page (owner Track-6, mock `ui-previews/instaview-post.svg`): the post on top, its comment
 * thread under it (a real thread of the messenger, `MessageTopic.Thread`), and the composer that sends a real
 * message of the thread. Nothing is faked: the comments are the replies the messenger holds.
 */
@HiltViewModel
internal class InstaPostDetailViewModel
    @Inject
    constructor(
        private val messages: MessageRepository,
        private val users: UserRepository,
        private val interactions: InstaPostInteractions,
    ) : ViewModel() {
        private val _state = MutableStateFlow<InstaPostDetailUi?>(null)

        /** The page's state; null until [open]. */
        val state: StateFlow<InstaPostDetailUi?> = _state.asStateFlow()

        private var threadJob: Job? = null

        /** Shows [post] with its comment thread; safe to call again for the same post. */
        fun open(post: InstaPost) {
            if (_state.value?.post == post) return
            threadJob?.cancel()
            threadJob =
                viewModelScope.launch {
                    val meId = users.myUserId.first()
                    val me = meId?.let { users.user(it).first() }
                    val thread = MessageTopic.Thread(post.messageId)
                    messages.history(post.chatId, thread).collect { history ->
                        val comments =
                            history.messages
                                .sortedBy { it.date }
                                .map { it.toCommentUi() }
                                .toImmutableList()
                        val earlier = _state.value
                        _state.value =
                            InstaPostDetailUi(
                                post = post,
                                comments = comments,
                                selfName = me?.firstName ?: "",
                                selfPhoto = me?.photo,
                                liked = earlier?.liked ?: false,
                                saved = earlier?.saved ?: false,
                            )
                    }
                }
        }

        /** Takes the page down; its thread stops being observed. */
        fun close() {
            threadJob?.cancel()
            threadJob = null
            _state.value = null
        }

        /** The composer's send: a real comment of the post's thread. */
        fun sendComment(text: String) {
            val current = _state.value ?: return
            if (text.isBlank()) return
            viewModelScope.launch {
                _state.value = current.copy(sending = true, notice = null)
                val ok = interactions.sendComment(current.post, text)
                _state.value =
                    _state.value?.copy(sending = false, notice = if (ok) null else SEND_FAILED)
            }
        }

        /** The post's heart, backed by the messenger's own reaction. */
        fun toggleLike() {
            val current = _state.value ?: return
            val now = !current.liked
            _state.value = current.copy(liked = now)
            viewModelScope.launch {
                if (!interactions.toggleLike(current.post, now)) {
                    _state.value = _state.value?.copy(liked = !now)
                }
            }
        }

        /** The post's bookmark, backed by a real save. */
        fun toggleSave() {
            val current = _state.value ?: return
            val now = !current.saved
            _state.value = current.copy(saved = now)
            viewModelScope.launch {
                if (!interactions.toggleSave(current.post, now)) {
                    _state.value = _state.value?.copy(saved = !now)
                }
            }
        }

        /** One comment's heart; the comment's own reactions in the messenger. */
        fun toggleCommentLike(comment: InstaCommentUi) {
            val current = _state.value ?: return
            val now = !comment.liked
            viewModelScope.launch {
                val reaction = ReactionType.Emoji(LIKE_EMOJI)
                val ok =
                    if (now) {
                        interactions.addCommentReaction(current.post.chatId, comment.messageId, reaction)
                    } else {
                        interactions.removeCommentReaction(current.post.chatId, comment.messageId, reaction)
                    }
                if (ok) {
                    val likes = (comment.likes + if (now) 1 else -1).coerceAtLeast(0)
                    _state.value =
                        current.copy(
                            comments =
                                current.comments
                                    .map {
                                        if (it.messageId ==
                                            comment.messageId
                                        ) {
                                            it.copy(likes = likes, liked = now)
                                        } else {
                                            it
                                        }
                                    }.toImmutableList(),
                        )
                }
            }
        }

        private suspend fun Message.toCommentUi(): InstaCommentUi {
            val senderId = (sender as? MessageSender.User)?.userId ?: 0L
            val user = users.knownUser(senderId)
            val reactions = interactionInfo?.reactions.orEmpty()
            return InstaCommentUi(
                messageId = id,
                name = user?.firstName ?: "",
                photo = user?.photo,
                text = content.captionText(),
                time = date,
                likes = reactions.sumOf { it.totalCount },
                liked = reactions.any { it.isChosen },
            )
        }
    }
