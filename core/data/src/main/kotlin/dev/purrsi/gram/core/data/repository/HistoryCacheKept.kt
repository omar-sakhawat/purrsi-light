package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.domain.model.KeptDeletedMessage
import dev.purrsi.gram.core.domain.model.MessageEditVersion
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import org.drinkless.tdlib.TdApi

/**
 * The messages this update is about to erase or replace, kept aside before the windows apply it (the owner's
 * 2026-12-23 decisions: keep deleted messages, keep edit history, both on this device only): a permanent
 * deletion's loaded messages (`updateDeleteMessages` not from the cache), and the old version of a message whose
 * content `updateMessageContent` replaces. Only messages loaded in a window can be kept; the drain in
 * [TdlibMessageRepository] moves these into [KeptMessagesRepository] and calls [withoutKept].
 */
internal fun HistoryCache.capturing(
    update: TdApi.Update,
    keys: Collection<HistoryKey>,
): HistoryCache =
    when {
        update is TdApi.UpdateDeleteMessages && !update.fromCache -> {
            val ids = update.messageIds.toSet()
            val doomed =
                keys.flatMapTo(mutableListOf()) { key ->
                    windows[key]
                        ?.messages
                        ?.filter { it.id in ids }
                        .orEmpty()
                }
            if (doomed.isEmpty()) this else copy(removedForKeep = (removedForKeep + doomed).toPersistentList())
        }

        update is TdApi.UpdateMessageContent -> {
            val old = keys.firstNotNullOfOrNull { key -> windows[key]?.message(update.messageId) }
            if (old == null) this else copy(editedForKeep = (editedForKeep + old).toPersistentList())
        }

        else -> {
            this
        }
    }

/** The kept-aside messages are taken and gone from the cache. */
internal fun HistoryCache.withoutKept(): HistoryCache =
    if (removedForKeep.isEmpty() && editedForKeep.isEmpty()) {
        this
    } else {
        copy(removedForKeep = persistentListOf(), editedForKeep = persistentListOf())
    }
