package dev.purrsi.gram.feature.chat.ui

import dev.purrsi.gram.core.domain.model.SenderAction
import dev.purrsi.gram.feature.chat.ui.thread.ThreadState
import kotlinx.coroutines.flow.first

internal class ChatSources(
    val chat: ChatLookup,
    val group: ChatGroup,
    val actions: List<SenderAction>,
    /** Null until the chat was first shown. */
    val unreadAfterId: Long?,
    val thread: ThreadState,
)
