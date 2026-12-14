package dev.purrsi.gram.feature.chat.ui.interactions

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.AddedReactionsPage
import dev.purrsi.gram.core.domain.model.MessageSender
import dev.purrsi.gram.core.domain.model.MessageViewer
import dev.purrsi.gram.core.domain.model.ReactionType
import dev.purrsi.gram.core.domain.repository.MessageInteractionRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * Answers [viewers] with [onViewers] and [addedReactions] with [onReactions], recording every request ([requests]:
 * `viewers:<chat>:<message>`, `reactions:<chat>:<message>:<type or all>:<offset>`).
 */
class FakeMessageInteractionRepository : MessageInteractionRepository {
    var onViewers: suspend () -> Outcome<ImmutableList<MessageViewer>> = { Outcome.Success(persistentListOf()) }

    var onReactions: suspend (type: ReactionType?, offset: String) -> Outcome<AddedReactionsPage> = { _, _ ->
        Outcome.Success(AddedReactionsPage(0, persistentListOf(), nextOffset = ""))
    }

    val requests = mutableListOf<String>()

    override suspend fun viewers(
        chatId: Long,
        messageId: Long,
    ): Outcome<ImmutableList<MessageViewer>> {
        requests += "viewers:$chatId:$messageId"
        return onViewers()
    }

    override suspend fun addedReactions(
        chatId: Long,
        messageId: Long,
        type: ReactionType?,
        offset: String,
        limit: Int,
    ): Outcome<AddedReactionsPage> {
        requests += "reactions:$chatId:$messageId:${type ?: "all"}:$offset"
        return onReactions(type, offset)
    }

    /** Answers both removals, recorded in [requests] as `remove:<message>:<sender>` and `removeAll:<sender>`. */
    var onRemove: suspend () -> Outcome<Unit> = { Outcome.Success(Unit) }

    override suspend fun removeReactions(
        chatId: Long,
        messageId: Long,
        sender: MessageSender,
    ): Outcome<Unit> {
        requests += "remove:$messageId:$sender"
        return onRemove()
    }

    override suspend fun removeAllRecentReactions(
        chatId: Long,
        sender: MessageSender,
    ): Outcome<Unit> {
        requests += "removeAll:$sender"
        return onRemove()
    }
}
