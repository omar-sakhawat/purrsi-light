package dev.purrsi.gram.core.data.repository

import dev.purrsi.gram.core.common.ApplicationScope
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.result.getOrNull
import dev.purrsi.gram.core.common.result.map
import dev.purrsi.gram.core.common.result.onSuccess
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.data.mapper.toInputMessageReplyTo
import dev.purrsi.gram.core.data.mapper.toMessage
import dev.purrsi.gram.core.data.mapper.toRichMessage
import dev.purrsi.gram.core.data.mapper.toTdFormattedText
import dev.purrsi.gram.core.data.mapper.toTdMessageTopic
import dev.purrsi.gram.core.data.repository.HistoryPage.Kind
import dev.purrsi.gram.core.domain.model.ChatHistory
import dev.purrsi.gram.core.domain.model.FormattedText
import dev.purrsi.gram.core.domain.model.KeptDeletedMessage
import dev.purrsi.gram.core.domain.model.Message
import dev.purrsi.gram.core.domain.model.MessageContent
import dev.purrsi.gram.core.domain.model.MessageEditVersion
import dev.purrsi.gram.core.domain.model.MessageSender
import dev.purrsi.gram.core.domain.model.MessageTopic
import dev.purrsi.gram.core.domain.model.ReplyTarget
import dev.purrsi.gram.core.domain.model.SendOptions
import dev.purrsi.gram.core.domain.repository.KeptMessagesRepository
import dev.purrsi.gram.core.domain.repository.MessageRepository
import dev.purrsi.gram.core.domain.text.splitForSending
import dev.purrsi.gram.core.domain.text.withTypedMarkup
import dev.purrsi.gram.core.tdlib.TdlibClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.drinkless.tdlib.TdApi
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import kotlin.reflect.KClass

/**
 * [MessageRepository] on TDLib's chat history. Each history someone observes, or loaded recently (a chat's, or one of
 * its forum topics' or message threads', [HistoryKey]), has a window of loaded messages ([HistoryCache]) that TDLib's
 * updates keep current; [history] counts its collectors, so observed windows are
 * never evicted, and [trimMemory] drops the others.
 *
 * Loads ask TDLib for a page ([HistoryPages]) as `docs/PERFORMANCE.md` §3 says: first only what TDLib has locally,
 * then, when that is not enough, from the server. [loadOlder] asks for the page before the oldest loaded message,
 * [loadNewer] for the one after the newest, [loadNewest] for the newest page and [loadAround] for a page around a
 * message (`getChatHistory` with a negative offset, which returns messages on both sides of it), the last two replacing
 * the window. Loads of a chat run one at a time, shared by the callers that ask meanwhile, in the application scope
 * ([HistoryLoads]).
 *
 * [repliedMessage] serves the reply quotes of messages whose replied message is older than the loaded ones; the window
 * keeps what it fetched.
 *
 * [message] serves the composer's reply and edit bars from the window, or from TDLib.
 *
 * [loadFullRichMessage] puts the whole of a rich message Telegram sent only the start of into the windows that hold it.
 *
 * [sendText] and [setDraft] only send requests: the message being sent reaches the window through TDLib's updates, as
 * every other new message does, and the draft reaches the chat through `updateChatDraftMessage`.
 */
@AccountScoped
@Suppress("TooManyFunctions") // One function per request of MessageRepository.
class TdlibMessageRepository
    @Inject
    constructor(
        private val client: TdlibClient,
        @ApplicationScope private val scope: CoroutineScope,
        private val linkPreviews: SecretChatLinkPreviews,
        // Null where links go as written; the app always has one.
        private val outgoingLinks: OutgoingLinkCleaner? = null,
        // Null where options go as given; the app always has one.
        private val sendDefaults: SendDefaults? = null,
        // Null where nothing is kept; the app always has one (the owner's 2026-12-23 keep-deleted decision).
        private val keptMessages: KeptMessagesRepository? = null,
    ) : MessageRepository,
        TdlibUpdateCache {
        private val store = UpdateStore(client, scope, HISTORY_UPDATES, HistoryCache(), HistoryCache::reduce)

        private val loads = HistoryLoads(store, scope)

        init {
            val kept = keptMessages
            if (kept != null) {
                scope.launch {
                    store.state.collect { cache ->
                        if (cache.removedForKeep.isNotEmpty() || cache.editedForKeep.isNotEmpty()) drainKept(kept)
                    }
                }
            }
        }

        /**
         * Moves what the windows kept aside into [kept] (the owner's 2026-12-23 decisions), with the senders' names
         * asked of TDLib and each edit's earlier text compared with the message as it is now, so only real text
         * changes become versions. The switches inside [KeptMessagesRepository] drop what the user turned off.
         */
        private suspend fun drainKept(kept: KeptMessagesRepository) {
            var removed: List<Message> = emptyList()
            var edited: List<Message> = emptyList()
            store.update { cache ->
                removed = cache.removedForKeep
                edited = cache.editedForKeep
                cache.withoutKept()
            }
            val now = System.currentTimeMillis() / MILLIS_PER_SECOND
            if (removed.isNotEmpty()) {
                kept.recordDeleted(removed.map { message -> message.toKeptDeleted(senderNameOf(message), now) })
            }
            if (edited.isNotEmpty()) {
                val versions =
                    edited.mapNotNull { old ->
                        val before = old.keptText()
                        val current = currentMessage(old.chatId, old.id)?.keptText()
                        if (before.isEmpty() || before == current) {
                            null
                        } else {
                            MessageEditVersion(chatId = old.chatId, messageId = old.id, text = before, editedAt = now)
                        }
                    }
                kept.recordEdits(versions)
            }
        }

        /** The loaded message [messageId] of [chatId] as a window holds it now; null when none does. */
        private fun currentMessage(
            chatId: Long,
            messageId: Long,
        ): Message? =
            store.state.value.windows.entries.firstNotNullOfOrNull { (key, window) ->
                if (key.chatId == chatId) window.message(messageId) else null
            }

        /** The sender's name as TDLib has it now; empty when it cannot be read. */
        private suspend fun senderNameOf(message: Message): String =
            when (val sender = message.sender) {
                is MessageSender.User -> {
                    when (val user = client.request(TdApi.GetUser(sender.userId))) {
                        is Outcome.Success -> {
                            listOf(
                                user.value.firstName,
                                user.value.lastName,
                            ).filter { it.isNotBlank() }.joinToString(" ")
                        }

                        is Outcome.Failure -> {
                            ""
                        }
                    }
                }

                is MessageSender.Chat -> {
                    when (val chat = client.request(TdApi.GetChat(sender.chatId))) {
                        is Outcome.Success -> chat.value.title
                        is Outcome.Failure -> ""
                    }
                }

                else -> {
                    ""
                }
            }

        private val pages = HistoryPages(client)

        override fun history(
            chatId: Long,
            topic: MessageTopic?,
        ): Flow<ChatHistory> =
            flow {
                val key = HistoryKey(chatId, topic)
                store.update { cache -> cache.observing(key) }
                try {
                    emitAll(store.state.mapNotNull { cache -> cache.windows[key]?.history }.distinctUntilChanged())
                } finally {
                    store.update { cache -> cache.releasing(key) }
                }
            }

        override suspend fun loadOlder(
            chatId: Long,
            topic: MessageTopic?,
        ): Outcome<Unit> {
            val key = HistoryKey(chatId, topic)
            return loads.load(LoadKey(key, LoadKind.Older)) { window ->
                val oldestId = window.messages.lastOrNull()?.id
                when {
                    window.reachedStart -> Outcome.Success(null)
                    oldestId == null -> pages.newest(key)
                    else -> pages.older(key, oldestId)
                }
            }
        }

        override suspend fun loadNewer(
            chatId: Long,
            topic: MessageTopic?,
        ): Outcome<Unit> {
            val key = HistoryKey(chatId, topic)
            return loads.load(LoadKey(key, LoadKind.Newer)) { window ->
                val newestId = window.messages.firstOrNull()?.id
                if (window.reachedEnd || newestId == null) Outcome.Success(null) else pages.newer(key, newestId)
            }
        }

        override suspend fun loadAround(
            chatId: Long,
            messageId: Long,
            topic: MessageTopic?,
        ): Outcome<Unit> = around(HistoryKey(chatId, topic), messageId, prefetch = false)

        override suspend fun loadNewest(
            chatId: Long,
            topic: MessageTopic?,
        ): Outcome<Unit> = newest(HistoryKey(chatId, topic), prefetch = false)

        /**
         * The page the conversation opens at from the chat list, as `ChatWindow` chooses it there: around the last read
         * message while anything is unread, else the newest. `getChat` is answered from TDLib's memory and changes no
         * read state; the loads are the conversation's own ([around], [newest]), so it joins them.
         */
        override suspend fun prefetchOpening(chatId: Long): Outcome<Unit> {
            val key = HistoryKey(chatId, topic = null)
            val lastRead =
                client
                    .request(TdApi.GetChat(chatId))
                    .getOrNull()
                    ?.takeIf { it.unreadCount > 0 }
                    ?.lastReadInboxMessageId
                    ?.takeIf { it > 0 }
            return if (lastRead != null) around(key, lastRead, prefetch = true) else newest(key, prefetch = true)
        }

        override fun holdsHistory(
            chatId: Long,
            topic: MessageTopic?,
        ): Boolean =
            store.state.value.windows[HistoryKey(chatId, topic)]
                ?.let { it.messages.isNotEmpty() || it.reachedStart } ==
                true

        /** The page around [messageId]; a [prefetch] one reads on locally to a screenful, and stops when left alone. */
        private suspend fun around(
            key: HistoryKey,
            messageId: Long,
            prefetch: Boolean,
        ): Outcome<Unit> =
            loads.load(LoadKey(key, LoadKind.Around, messageId), cancellable = prefetch) { window ->
                if (window.messages.indexOfId(messageId) >= 0) {
                    Outcome.Success(null)
                } else {
                    pages.around(key, messageId, fill = prefetch)
                }
            }

        /** The newest page; a [prefetch] one reads on locally to a screenful, and stops when left alone. */
        private suspend fun newest(
            key: HistoryKey,
            prefetch: Boolean,
        ): Outcome<Unit> =
            loads.load(LoadKey(key, LoadKind.Newest), cancellable = prefetch) { window ->
                val reachesNewest = window.reachedEnd && (window.messages.isNotEmpty() || window.reachedStart)
                if (reachesNewest) Outcome.Success(null) else pages.newest(key, fill = prefetch)
            }

        /**
         * The replied message from the chat's window, loaded or kept there, else `getRepliedMessage`, whose answer the
         * window keeps when it is a message of the chat. An update that overtakes that answer is not applied to it:
         * the quote may show the replied message as it was until its next change.
         */
        override suspend fun repliedMessage(
            chatId: Long,
            messageId: Long,
        ): Outcome<Message> {
            store.state.value
                .windowsOf(chatId)
                .firstNotNullOfOrNull { it.repliedTo(messageId) }
                ?.let { return Outcome.Success(it) }
            val replied = client.request(TdApi.GetRepliedMessage(chatId, messageId)).map { it.toMessage() }
            replied.onSuccess { message -> store.update { cache -> cache.keepingReplied(chatId, message) } }
            return replied
        }

        /** The message from the chat's window, loaded or kept there, else `getMessage`. */
        override suspend fun message(
            chatId: Long,
            messageId: Long,
        ): Outcome<Message> {
            store.state.value
                .windowsOf(chatId)
                .firstNotNullOfOrNull { it.message(messageId) }
                ?.let { return Outcome.Success(it) }
            return client.request(TdApi.GetMessage(chatId, messageId)).map { it.toMessage() }
        }

        /**
         * `getFullRichMessage`, whose answer replaces the content of the message in every window that holds it: TDLib
         * sends no update for it.
         */
        override suspend fun loadFullRichMessage(
            chatId: Long,
            messageId: Long,
        ): Outcome<Unit> =
            client.request(TdApi.GetFullRichMessage(chatId, messageId)).map { rich ->
                val full = MessageContent.RichMessage(rich.toRichMessage())
                store.update { cache ->
                    cache.editing(chatId, messageId) { message ->
                        if (message.content is MessageContent.RichMessage) message.copy(content = full) else message
                    }
                }
            }

        override fun trimMemory() = store.update { cache -> cache.trimmed() }

        /**
         * `sendMessage` of an `inputMessageText` that clears the draft, its links without tracking parameters while the
         * setting says so ([OutgoingLinkCleaner]), with TDLib's default link preview (none in a secret chat unless
         * allowed, [SecretChatLinkPreviews]) and [options]' notification, scheduling and topic,
         * replying as [replyTo] says (a message of the chat or of another one, with its quote). TDLib puts the message
         * into the chat as being sent (`updateNewMessage`) before it answers, so the window shows it at once
         * (`docs/PERFORMANCE.md` §1: tap to bubble ≤ 50 ms); `updateMessageSendSucceeded` or `updateMessageSendFailed`
         * replace it. The answer itself is not applied: the update has it.
         */
        override suspend fun sendText(
            chatId: Long,
            text: FormattedText,
            options: SendOptions,
            replyTo: ReplyTarget?,
        ): Outcome<Unit> {
            val sent = (outgoingLinks?.clean(text) ?: text).withTypedMarkup()
            val resolved = sendDefaults?.resolve(options) ?: options
            var outcome: Outcome<Unit> = Outcome.Success(Unit)
            for ((index, part) in sent.splitForSending().withIndex()) {
                val content = TdApi.InputMessageText(part.toTdFormattedText(), linkPreviews.optionsFor(chatId), true)
                val tdReplyTo = if (index == 0) replyTo?.toInputMessageReplyTo() else null
                val send =
                    TdApi.SendMessage(
                        chatId,
                        resolved.tdTopic(),
                        tdReplyTo,
                        resolved.toTdOptions(),
                        null,
                        content,
                    )
                outcome = client.request(send).map {}
                if (outcome !is Outcome.Success) break
            }
            return outcome
        }

        /**
         * `setChatDraftMessage` of the chat itself (no topic) with a text draft replying as [replyTo] says, or none for
         * an empty [text] without a reply. TDLib dates the draft itself, and reports it in `updateChatDraftMessage`.
         */
        override suspend fun setDraft(
            chatId: Long,
            text: FormattedText,
            replyTo: ReplyTarget?,
        ): Outcome<Unit> {
            val draft =
                if (text.text.isEmpty() && replyTo == null) {
                    null
                } else {
                    TdApi.DraftMessage(
                        replyTo?.toInputMessageReplyTo(),
                        0,
                        TdApi.DraftMessageContentText(text.toTdFormattedText(), null),
                        0,
                        null,
                    )
                }
            return client.request(TdApi.SetChatDraftMessage(chatId, null, draft)).map {}
        }
    }

/**
 * A reply to the whole message [messageId] of the same chat, without a quote (td_api.tl `inputMessageReplyToMessage`:
 * no checklist task, no poll option).
 */
internal fun replyToMessage(messageId: Long) = TdApi.InputMessageReplyToMessage(messageId, null, 0, "")

private const val MILLIS_PER_SECOND = 1000L

/** What the message said, for keeping: its text or its caption; empty for what has neither. */
private fun Message.keptText(): String =
    when (val content = content) {
        is MessageContent.Text -> content.text.text
        is MessageContent.Photo -> content.caption.text
        is MessageContent.Video -> content.caption.text
        is MessageContent.Animation -> content.caption.text
        is MessageContent.VoiceNote -> content.caption.text
        is MessageContent.Audio -> content.caption.text
        is MessageContent.Document -> content.caption.text
        else -> ""
    }

/** The kept copy of this deleted message, noticed at [deletedAt]. */
private fun Message.toKeptDeleted(
    senderName: String,
    deletedAt: Long,
) = KeptDeletedMessage(
    chatId = chatId,
    messageId = id,
    sender = senderName,
    text = keptText(),
    date = date,
    deletedAt = deletedAt,
)

/**
 * The forum topic or message thread the message goes into (td_api.tl `sendMessage.topic_id`); null for the chat. A
 * Saved Messages topic is not passed: what the user sends to Saved Messages goes into their notes, as in Telegram's
 * apps, whichever topic shows.
 */
internal fun SendOptions.tdTopic(): TdApi.MessageTopic? =
    topic?.takeUnless { it is MessageTopic.SavedMessages }?.toTdMessageTopic()

/**
 * `messageSendOptions` for [SendOptions]: silent disables the notification (a [SendOptions] left to the default is
 * resolved first, [SendDefaults]), a scheduled time holds the message until
 * then (`messageSchedulingStateSendAtDate`, repeated every [SendOptions.repeatPeriod] seconds where that is more than
 * 0), both together where both are asked; a suggested post goes free, at any time (`inputSuggestedPostInfo` without a
 * price or date); everything else is TDLib's default for a user's message.
 */
internal fun SendOptions.toTdOptions(): TdApi.MessageSendOptions =
    TdApi.MessageSendOptions().also { options ->
        options.disableNotification = silent == true
        options.schedulingState =
            scheduledAt?.let { TdApi.MessageSchedulingStateSendAtDate(it.toInt(), repeatPeriod.coerceAtLeast(0)) }
        if (suggestAsPost) options.suggestedPostInfo = TdApi.InputSuggestedPostInfo(null, 0)
    }

/** The updates its store's reducer handles. */
private val HISTORY_UPDATES: Set<KClass<out TdApi.Update>> =
    setOf(
        TdApi.UpdateDeleteMessages::class,
        TdApi.UpdateMessageContent::class,
        TdApi.UpdateMessageContentOpened::class,
        TdApi.UpdateMessageEdited::class,
        TdApi.UpdateMessageInteractionInfo::class,
        TdApi.UpdateMessageIsPinned::class,
        TdApi.UpdateMessageMentionRead::class,
        TdApi.UpdateMessageSendFailed::class,
        TdApi.UpdateMessageSendSucceeded::class,
        TdApi.UpdateMessageSuggestedPostInfo::class,
        TdApi.UpdateNewMessage::class,
        TdApi.UpdatePoll::class,
    )
