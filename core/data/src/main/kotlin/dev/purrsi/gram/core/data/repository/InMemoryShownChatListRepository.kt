package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.repository.ShownChatListRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** [ShownChatListRepository] in memory, for the process: the main list until the Chats tab shows another. */
@Singleton
class InMemoryShownChatListRepository
    @Inject
    constructor() : ShownChatListRepository {
        private val mutableShown = MutableStateFlow<ChatListType>(ChatListType.Main)

        override val shown: StateFlow<ChatListType> = mutableShown.asStateFlow()

        override fun show(list: ChatListType) {
            mutableShown.value = list
        }
    }
