package dev.purrsi.gram.feature.instaview.dm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.model.User
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.UserRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * The InstaView messages tab: the account's chat list ([ChatRepository]), dressed as the photo-sharing client's inbox
 * (`docs/INSTAVIEW.md` §3). Tapping a row opens the real conversation, so the messenger underneath keeps working.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class InstaDmViewModel
    @Inject
    constructor(
        chats: ChatRepository,
        users: UserRepository,
    ) : ViewModel() {
        /** The chats of the main list, newest first; never fails, an unreadable list is empty. */
        val chats: StateFlow<ImmutableList<Chat>> =
            chats
                .chatList(ChatListType.Main)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), persistentListOf())

        /** The account's own user id, to name the rows that are with the account itself (docs/INSTAVIEW.md §3). */
        val myUserId: StateFlow<Long?> =
            users.myUserId.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

        /** The account's own first name for its rows (owner decision 2026-12-21: the first name only). */
        val selfName: StateFlow<String> =
            users.myUserId
                .flatMapLatest { id -> if (id == null) flowOf(null) else users.user(id) }
                .map { user: User? -> user?.firstName ?: "" }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")

        /** The account's own handle for the inbox header (docs/INSTAVIEW.md §3). */
        val username: StateFlow<String> =
            users.myUserId
                .flatMapLatest { id -> if (id == null) flowOf(null) else users.user(id) }
                .map { user: User? -> "@" + (user?.usernames?.firstOrNull() ?: "") }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")
    }
