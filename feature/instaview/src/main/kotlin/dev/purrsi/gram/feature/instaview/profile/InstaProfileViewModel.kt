package dev.purrsi.gram.feature.instaview.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.model.MessageContent
import dev.purrsi.gram.core.domain.model.ProfilePhoto
import dev.purrsi.gram.core.domain.model.User
import dev.purrsi.gram.core.domain.model.UserFullInfo
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.UserProfileRepository
import dev.purrsi.gram.core.domain.repository.UserRepository
import dev.purrsi.gram.feature.instaview.InstaClock
import dev.purrsi.gram.feature.instaview.thumbFileId
import dev.purrsi.gram.feature.instaview.thumbMinithumbnail
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** One tile of the profile's media grid: the post's picture and how often it was seen (docs/INSTAVIEW.md §5). */
data class InstaGridTile(
    val thumbFileId: Int?,
    val minithumbnail: dev.purrsi.gram.core.domain.model.Minithumbnail? = null,
    val views: Int,
)

/** The profile tab's state: who the user is and their real counts (docs/INSTAVIEW.md §5). */
data class InstaProfileUi(
    val name: String = "",
    val username: String = "",
    val bio: String = "",
    val photo: ProfilePhoto? = null,
    val posts: Int = 0,
    val followers: Int = 0,
    val following: Int = 0,
    val views30d: Int = 0,
    val tiles: ImmutableList<InstaGridTile> = persistentListOf(),
)

/**
 * The InstaView profile (`docs/INSTAVIEW.md` §5): the account's own user and counts, dressed as the photo-sharing
 * client's profile. The counts come from what the messenger really knows — contacts, chats and the posts' own
 * view counts — never a fake.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class InstaProfileViewModel
    @Inject
    constructor(
        users: UserRepository,
        profiles: UserProfileRepository,
        chats: ChatRepository,
        private val profileRepo: dev.purrsi.gram.core.domain.repository.ProfileRepository,
    ) : ViewModel() {
        /** Makes the account's real profile link (the messenger's own), to share. */
        fun shareLink(onDone: (String) -> Unit) {
            viewModelScope.launch {
                val url = (profileRepo.profileLink() as? Outcome.Success)?.value?.url
                if (url != null) onDone(url)
            }
        }

        val me: StateFlow<InstaProfileUi> =
            combine(
                users.myUserId.flatMapLatest { id -> if (id == null) flowOf(null) else users.user(id) },
                users.myUserId.flatMapLatest { id -> if (id == null) flowOf(null) else profiles.fullInfo(id) },
                users.users,
                chats.chatList(ChatListType.Main),
            ) { user: User?, info, all, chatList: ImmutableList<Chat> ->
                InstaProfileUi(
                    name = user?.firstName.orEmpty(),
                    username = "@" + (user?.usernames?.firstOrNull() ?: ""),
                    bio = (info as? Outcome.Success<UserFullInfo>)?.value?.bio?.text ?: "",
                    photo = user?.profilePhoto,
                    posts = chatList.count { it.lastMessage?.isOutgoing == true },
                    followers = all.values.count { it.isMutualContact },
                    following = all.values.count { it.isContact },
                    views30d = chatList.sumOf { it.viewsInLastMonth() },
                    tiles = chatList.mapNotNull { it.toGridTileOrNull() }.toImmutableList(),
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InstaProfileUi())
    }

/** How often the chat's latest own post was seen, where it is recent enough to count (docs/INSTAVIEW.md §5). */
private fun Chat.viewsInLastMonth(): Int {
    val message = lastMessage ?: return 0
    val counts = message.isOutgoing && message.date >= InstaClock.nowSeconds() - VIEW_WINDOW_SECONDS
    return if (counts) message.interactionInfo?.viewCount ?: 0 else 0
}

/** The chat's latest own media post as a grid tile, where there is one (docs/INSTAVIEW.md §5). */
private fun Chat.toGridTileOrNull(): InstaGridTile? {
    val message = lastMessage?.takeIf { it.isOutgoing } ?: return null
    return message.content
        .thumbFileId(TILE_WIDTH)
        ?.let {
            InstaGridTile(
                thumbFileId = it,
                minithumbnail = message.content.thumbMinithumbnail(),
                views = message.interactionInfo?.viewCount ?: 0,
            )
        }
}

/** The width a grid tile shows at, in pixels: its file need not be the camera's original. */
private const val TILE_WIDTH = 640

/** Thirty days, the window of the dashboard's view count (docs/INSTAVIEW.md §5). */
private const val VIEW_WINDOW_SECONDS = 2_592_000L
