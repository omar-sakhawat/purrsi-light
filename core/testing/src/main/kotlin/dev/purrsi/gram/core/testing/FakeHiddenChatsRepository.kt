package dev.purrsi.gram.core.testing

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.HiddenChat
import dev.purrsi.gram.core.domain.repository.HiddenChatsRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * [HiddenChatsRepository] in memory, for tests of what follows hidden chats: the hidden set is set directly
 * ([hide], [unhide], [setHidden]), and nothing fails.
 */
class FakeHiddenChatsRepository(
    hidden: Set<Long> = emptySet(),
) : HiddenChatsRepository {
    private val state = MutableStateFlow(hidden.map { HiddenChat(chatId = it) })

    override val hidden: Flow<ImmutableList<HiddenChat>> = state

    override fun isHidden(chatId: Long): Flow<Boolean> = state.map { list -> list.any { it.chatId == chatId } }

    override suspend fun hide(chatId: Long): Outcome<Unit> {
        state.value = (state.value.filterNot { it.chatId == chatId } + HiddenChat(chatId = chatId))
        return Outcome.Success(Unit)
    }

    override suspend fun unhide(chatId: Long): Outcome<Unit> {
        state.value = state.value.filterNot { it.chatId == chatId }
        return Outcome.Success(Unit)
    }

    /** Hides exactly [chatIds], as if read from the file. */
    fun setHidden(chatIds: Set<Long>) {
        state.value = chatIds.map { HiddenChat(chatId = it) }
    }
}
