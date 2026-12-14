package dev.purrsi.gram.feature.chat.ui

import dev.purrsi.gram.core.domain.repository.AttachmentRepository
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.GroupRepository
import dev.purrsi.gram.core.domain.repository.MessageRepository
import dev.purrsi.gram.core.domain.repository.SearchRepository
import dev.purrsi.gram.core.domain.repository.UserRepository

/**
 * What most parts of a conversation reach, which [ChatViewModel] hands to the holders of its parts beside their own
 * repositories: the users, chats, groups and search, and the history, texts sent and attachments ([messages] and
 * [attachments] the topic's in a topic's conversation).
 */
internal class ConversationRepositories(
    val users: UserRepository,
    val chats: ChatRepository,
    val search: SearchRepository,
    val groups: GroupRepository,
    val messages: MessageRepository,
    val attachments: AttachmentRepository,
)
