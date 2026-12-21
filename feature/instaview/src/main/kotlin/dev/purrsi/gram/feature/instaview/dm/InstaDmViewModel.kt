package dev.purrsi.gram.feature.instaview.dm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.repository.ChatRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * The InstaView messages tab: the account's chat list ([ChatRepository]), dressed as the photo-sharing client's inbox
 * (`docs/INSTAVIEW.md` §3). Tapping a row opens the real conversation, so the messenger underneath keeps working.
 */
@HiltViewModel
class InstaDmViewModel
    @Inject
    constructor(
        chats: ChatRepository,
    ) : ViewModel() {
        /** The chats of the main list, newest first; never fails, an unreadable list is empty. */
        val chats: StateFlow<ImmutableList<Chat>> =
            chats
                .chatList(ChatListType.Main)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), persistentListOf())
    }
