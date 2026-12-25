package dev.purrsi.gram.feature.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.HiddenChatsRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The hidden chats page's view model (the owner's 2026-12-24 order). */
@HiltViewModel
internal class HiddenChatsViewModel
    @Inject
    constructor(
        private val hiddenChats: HiddenChatsRepository,
        chats: ChatRepository,
    ) : ViewModel() {
        /** The main list's chats, for naming the hidden ones and picking more. */
        val mainChats: StateFlow<ImmutableList<Chat>> =
            chats
                .chatList(ChatListType.Main)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), persistentListOf())

        /** Every hidden chat this phone knows a title for, the newest hidden first. */
        val hiddenTitles: StateFlow<ImmutableList<Chat>> =
            combine(hiddenChats.hidden, chats.chatList(ChatListType.Main)) { hidden, main ->
                val byId = main.associateBy { it.id }
                hidden.mapNotNull { byId[it.chatId] }.toImmutableList()
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), persistentListOf())

        init {
            viewModelScope.launch { chats.loadChats(ChatListType.Main) }
        }

        fun toggle(chatId: Long) {
            viewModelScope.launch {
                if (hiddenChats.isHidden(chatId).first()) hiddenChats.unhide(chatId) else hiddenChats.hide(chatId)
            }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
