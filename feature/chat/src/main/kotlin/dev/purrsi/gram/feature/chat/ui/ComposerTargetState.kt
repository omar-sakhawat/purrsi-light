package dev.purrsi.gram.feature.chat.ui

import dev.purrsi.gram.core.domain.model.Message
import dev.purrsi.gram.feature.chat.ui.composer.ComposerMode
import dev.purrsi.gram.feature.chat.ui.thread.composer

/** The composer's mode with the messages fetched for its bar: of this chat by id, and of another chat. */
internal class ComposerTargetState(
    val mode: ComposerMode,
    val targets: Map<Long, Message?>,
    val elsewhere: Message?,
)
