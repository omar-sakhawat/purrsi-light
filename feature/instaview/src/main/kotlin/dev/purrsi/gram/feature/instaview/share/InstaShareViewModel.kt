package dev.purrsi.gram.feature.instaview.share

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.model.ForwardOptions
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.MessageActionRepository
import dev.purrsi.gram.feature.instaview.feed.InstaPost
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The share sheet's state: the chats to send to, what is picked, and whether a send has just finished. */
data class InstaShareUi(
    val picked: Set<Long> = emptySet(),
    val sending: Boolean = false,
    val sent: Boolean = false,
    val notice: String? = null,
)

/**
 * The share sheet's worker (owner Track-6, mock `ui-previews/instaview-share.svg`): the account's real chats to
 * pick from and a real forward of the post to every picked chat — the messenger sends it, nothing is faked.
 */
@HiltViewModel
class InstaShareViewModel
    @Inject
    constructor(
        chatRepository: ChatRepository,
        private val actions: MessageActionRepository,
    ) : ViewModel() {
        /** The chats the account may send to, as the messenger lists them. */
        val chats: StateFlow<ImmutableList<Chat>> =
            chatRepository
                .chatList(ChatListType.Main)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), persistentListOf())

        private val _ui = MutableStateFlow(InstaShareUi())

        /** What is picked and how the last send went. */
        val ui: StateFlow<InstaShareUi> = _ui.asStateFlow()

        /** Picks or unpicks a chat for the send. */
        fun toggle(chatId: Long) {
            val picked = _ui.value.picked
            _ui.value =
                _ui.value.copy(picked = if (chatId in picked) picked - chatId else picked + chatId)
        }

        /** Forwards [post] to every picked chat, one real forward per chat. */
        fun send(post: InstaPost) {
            val targets = _ui.value.picked
            if (targets.isEmpty() || _ui.value.sending) return
            viewModelScope.launch {
                _ui.value = _ui.value.copy(sending = true, notice = null)
                var all = true
                for (toChatId in targets) {
                    val outcome =
                        actions.forward(
                            fromChatId = post.chatId,
                            messageIds = listOf(post.messageId),
                            toChatId = toChatId,
                            comment = null,
                            options = ForwardOptions(),
                        )
                    if (outcome !is Outcome.Success) all = false
                }
                _ui.value =
                    _ui.value.copy(
                        sending = false,
                        sent = all,
                        notice = if (all) null else "ارسال به برخی گفتگوها ممکن نشد",
                    )
            }
        }

        /** Creates the post's real link (the messenger's own), to copy. */
        fun createLink(
            post: InstaPost,
            onDone: (String) -> Unit,
        ) {
            viewModelScope.launch {
                val link =
                    (
                        actions.messageLink(
                            post.chatId,
                            post.messageId,
                            forAlbum = false,
                            inThread = false,
                        ) as? Outcome.Success
                    )?.value
                        ?.link
                if (link != null) onDone(link)
            }
        }

        /** Forgets the finished send so the sheet may open again. */
        fun reset() {
            _ui.value = InstaShareUi()
        }
    }
