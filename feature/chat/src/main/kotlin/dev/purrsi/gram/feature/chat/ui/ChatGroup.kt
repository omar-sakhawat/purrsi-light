package dev.purrsi.gram.feature.chat.ui

import dev.purrsi.gram.core.domain.model.BasicGroup
import dev.purrsi.gram.core.domain.model.SecretChat
import dev.purrsi.gram.core.domain.model.Supergroup

/**
 * The basic group or supergroup of a group or channel chat, the secret chat of a secret chat; none for other chats,
 * nor while unknown.
 */
internal data class ChatGroup(
    val basicGroup: BasicGroup? = null,
    val supergroup: Supergroup? = null,
    val secretChat: SecretChat? = null,
) {
    /** Null while unknown, and for other chats. */
    val memberCount: Int? get() = basicGroup?.memberCount ?: supergroup?.memberCount
}
