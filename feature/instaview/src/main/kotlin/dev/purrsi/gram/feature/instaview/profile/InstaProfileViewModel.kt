package dev.purrsi.gram.feature.instaview.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.model.ProfilePhoto
import dev.purrsi.gram.core.domain.model.User
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.UserRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** The profile tab's state: who the user is and their real counts (docs/INSTAVIEW.md §5). */
data class InstaProfileUi(
    val name: String = "",
    val username: String = "",
    val photo: ProfilePhoto? = null,
    val posts: Int = 0,
    val followers: Int = 0,
    val following: Int = 0,
)

/**
 * The InstaView profile (`docs/INSTAVIEW.md` §5): the account's own user and counts, dressed as the photo-sharing
 * client's profile. The counts come from what the messenger really knows — contacts and chats — never a fake.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class InstaProfileViewModel
    @Inject
    constructor(
        users: UserRepository,
        chats: ChatRepository,
    ) : ViewModel() {
        val me: StateFlow<InstaProfileUi> =
            combine(
                users.myUserId.flatMapLatest { id -> if (id == null) flowOf(null) else users.user(id) },
                users.users,
                chats.chatList(ChatListType.Main),
            ) { user: User?, all, chatList: ImmutableList<Chat> ->
                InstaProfileUi(
                    name = listOfNotNull(user?.firstName, user?.lastName).joinToString(" "),
                    username = "@" + (user?.usernames?.firstOrNull() ?: ""),
                    photo = user?.profilePhoto,
                    posts = chatList.count { it.lastMessage?.isOutgoing == true },
                    followers = all.values.count { it.isMutualContact },
                    following = all.values.count { it.isContact },
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InstaProfileUi())
    }
