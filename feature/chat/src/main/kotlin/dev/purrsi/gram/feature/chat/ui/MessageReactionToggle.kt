package dev.purrsi.gram.feature.chat.ui

import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.Message
import dev.purrsi.gram.core.domain.model.ReactionType
import dev.purrsi.gram.core.domain.repository.MessageActionRepository

/**
 * Takes the user's reaction [type] off [message] of chat [chatId] if they chose it, else adds it, without asking first:
 * TDLib refuses a reaction it does not offer. The conversation and the pinned messages page share it.
 */
internal suspend fun MessageActionRepository.toggleReaction(
    chatId: Long,
    message: Message,
    type: ReactionType,
): Outcome<Unit> {
    val chosen =
        message.interactionInfo
            ?.reactions
            .orEmpty()
            .any { it.type == type && it.isChosen }
    return if (chosen) removeReaction(chatId, message.id, type) else addReaction(chatId, message.id, type)
}
