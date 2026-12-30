package dev.purrsi.gram.core.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.purrsi.gram.core.common.ApplicationScope
import dev.purrsi.gram.core.common.Dispatcher
import dev.purrsi.gram.core.common.PurrsiDispatchers.IO
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.data.di.AccountScoped
import dev.purrsi.gram.core.data.updates.updateRouter
import dev.purrsi.gram.core.domain.model.KeptDeletedMessage
import dev.purrsi.gram.core.domain.model.MessageEditVersion
import dev.purrsi.gram.core.domain.repository.KeptMessagesRepository
import dev.purrsi.gram.core.tdlib.AccountSlot
import dev.purrsi.gram.core.tdlib.TdlibClient
import dev.purrsi.gram.core.tdlib.TdlibDirectories
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import javax.inject.Inject

/**
 * [KeptMessagesRepository] in a small file of the account's TDLib directory (`kept-messages.txt`), which the
 * account leaving the device deletes with the rest of it — exactly as [FileBookmarkRepository] keeps bookmarks:
 * read once on the [io] dispatcher, written whole through a temporary file after each change, at most
 * [MAX_DELETED] deleted messages and [MAX_EDITS_PER_MESSAGE] versions of one message kept (the oldest dropped
 * first), and everything deleted when the account logs out (a [TdlibUpdateCache] for that). The demo keeps its
 * kept messages in memory only. Nothing of it leaves the device or is logged.
 */
@AccountScoped
class FileKeptMessagesRepository internal constructor(
    client: TdlibClient,
    private val scope: CoroutineScope,
    private val file: File?,
    private val io: CoroutineDispatcher,
) : KeptMessagesRepository,
    TdlibUpdateCache {
    @Inject
    constructor(
        client: TdlibClient,
        slot: AccountSlot,
        @ApplicationContext context: Context,
        @ApplicationScope scope: CoroutineScope,
        @Dispatcher(IO) io: CoroutineDispatcher,
    ) : this(
        client = client,
        scope = scope,
        file = if (slot.isDemo) null else TdlibDirectories.of(context.filesDir, slot).root.resolve(FILE_NAME),
        io = io,
    )

    /** Everything kept; null until read. */
    private val store = MutableStateFlow<KeptStore?>(null)
    private val mutex = Mutex()

    init {
        // Subscribed before the constructor returns, as for every TdlibUpdateCache.
        client.updateRouter(scope).onSessionEnd { scope.launch { clear() } }
    }

    override val keepDeletedEnabled: Flow<Boolean> = loaded { it.keepDeleted }

    override val keepEditsEnabled: Flow<Boolean> = loaded { it.keepEdits }

    override val deleted: Flow<ImmutableList<KeptDeletedMessage>> =
        loaded { store -> store.deleted.sortedByDescending { it.deletedAt }.toImmutableList() }

    override fun edits(
        chatId: Long,
        messageId: Long,
    ): Flow<ImmutableList<MessageEditVersion>> =
        loaded { store ->
            store.edits
                .filter { it.chatId == chatId && it.messageId == messageId }
                .sortedBy { it.editedAt }
                .toImmutableList()
        }

    override suspend fun setKeepDeletedEnabled(enabled: Boolean): Outcome<Unit> =
        change { store -> store.copy(keepDeleted = enabled) }

    override suspend fun setKeepEditsEnabled(enabled: Boolean): Outcome<Unit> =
        change { store -> store.copy(keepEdits = enabled) }

    override suspend fun recordDeleted(messages: List<KeptDeletedMessage>) {
        if (messages.isEmpty()) return
        change { store ->
            if (!store.keepDeleted) {
                store
            } else {
                val known = store.deleted.map { it.chatId to it.messageId }.toSet()
                val fresh = messages.filterNot { (it.chatId to it.messageId) in known }
                store.copy(deleted = (store.deleted + fresh).sortedBy { it.deletedAt }.takeLast(MAX_DELETED))
            }
        }
    }

    override suspend fun recordEdits(versions: List<MessageEditVersion>) {
        if (versions.isEmpty()) return
        change { store ->
            if (!store.keepEdits) {
                store
            } else {
                var edits = store.edits
                for (version in versions) {
                    val same = edits.filter { it.chatId == version.chatId && it.messageId == version.messageId }
                    val others = edits.filterNot { it.chatId == version.chatId && it.messageId == version.messageId }
                    edits = others + (same + version).sortedBy { it.editedAt }.takeLast(MAX_EDITS_PER_MESSAGE)
                }
                store.copy(edits = edits)
            }
        }
    }

    override suspend fun clearDeleted(): Outcome<Unit> = change { store -> store.copy(deleted = emptyList()) }

    private fun <T> loaded(map: (KeptStore) -> T): Flow<T> =
        flow {
            if (store.value == null) {
                mutex.withLock { store.value ?: withContext(io) { readKept(file) }.also { store.value = it } }
            }
            emitAll(store.filterNotNull().map(map))
        }.distinctUntilChanged()

    private suspend fun change(transform: (KeptStore) -> KeptStore): Outcome<Unit> =
        mutex.withLock {
            val next = transform(store.value ?: withContext(io) { readKept(file) }.also { store.value = it })
            store.value = next
            try {
                file?.let { target -> withContext(io) { writeKept(target, next) } }
                Outcome.Success(Unit)
            } catch (error: IOException) {
                Outcome.Failure(DomainError.Unknown(code = 0, message = "Kept messages not saved: ${error.message}"))
            }
        }

    private suspend fun clear() {
        mutex.withLock {
            store.value = KeptStore()
            withContext(io) { file?.delete() }
        }
    }

    internal companion object {
        const val FILE_NAME = "kept-messages.txt"

        /** The most deleted messages kept: a few hundred kilobytes at most. */
        const val MAX_DELETED = 500

        /** The most earlier versions kept of one message. */
        const val MAX_EDITS_PER_MESSAGE = 20
    }
}

/** The two switches, the deleted messages and the edit versions. */
private data class KeptStore(
    val keepDeleted: Boolean = true,
    val keepEdits: Boolean = true,
    val deleted: List<KeptDeletedMessage> = emptyList(),
    val edits: List<MessageEditVersion> = emptyList(),
)

private const val KIND_DELETED = "D"
private const val KIND_EDIT = "E"
private const val KIND_SWITCHES = "S"
private const val SWITCH_FIELDS = 3
private const val DELETED_FIELDS = 7
private const val EDIT_FIELDS = 5
private const val FIELD_CHAT_ID = 1
private const val FIELD_MESSAGE_ID = 2
private const val FIELD_THIRD = 3
private const val FIELD_FOURTH = 4
private const val FIELD_FIFTH = 5
private const val FIELD_SIXTH = 6

private fun readKept(file: File?): KeptStore {
    val lines =
        try {
            file?.takeIf { it.isFile }?.readLines().orEmpty()
        } catch (_: IOException) {
            emptyList()
        }
    val switches = lines.firstNotNullOfOrNull(::decodeSwitches) ?: KeptStore()
    return KeptStore(
        keepDeleted = switches.keepDeleted,
        keepEdits = switches.keepEdits,
        deleted = lines.mapNotNull(::decodeDeleted),
        edits = lines.mapNotNull(::decodeEdit),
    )
}

private fun decodeSwitches(line: String): KeptStore? {
    val fields =
        line.split('\t', limit = SWITCH_FIELDS).takeIf { it.size == SWITCH_FIELDS && it[0] == KIND_SWITCHES }
            ?: return null
    return KeptStore(keepDeleted = fields[FIELD_CHAT_ID] != "0", keepEdits = fields[FIELD_MESSAGE_ID] != "0")
}

private fun decodeDeleted(line: String): KeptDeletedMessage? {
    val fields =
        line.split('\t', limit = DELETED_FIELDS).takeIf { it.size == DELETED_FIELDS && it[0] == KIND_DELETED }
            ?: return null
    val chatId = fields[FIELD_CHAT_ID].toLongOrNull()
    val messageId = fields[FIELD_MESSAGE_ID].toLongOrNull()
    return if (chatId != null && messageId != null) {
        KeptDeletedMessage(
            chatId = chatId,
            messageId = messageId,
            sender = unescape(fields[FIELD_THIRD]),
            text = unescape(fields[FIELD_FOURTH]),
            date = fields[FIELD_FIFTH].toLongOrNull() ?: 0,
            deletedAt = fields[FIELD_SIXTH].toLongOrNull() ?: 0,
        )
    } else {
        null
    }
}

private fun decodeEdit(line: String): MessageEditVersion? {
    val fields =
        line.split('\t', limit = EDIT_FIELDS).takeIf { it.size == EDIT_FIELDS && it[0] == KIND_EDIT } ?: return null
    val chatId = fields[FIELD_CHAT_ID].toLongOrNull()
    val messageId = fields[FIELD_MESSAGE_ID].toLongOrNull()
    return if (chatId != null && messageId != null) {
        MessageEditVersion(
            chatId = chatId,
            messageId = messageId,
            text = unescape(fields[FIELD_THIRD]),
            editedAt = fields[FIELD_FOURTH].toLongOrNull() ?: 0,
        )
    } else {
        null
    }
}

/** Writes [store] whole through a temporary file, so a write cut short leaves the last good one. */
private fun writeKept(
    target: File,
    store: KeptStore,
) {
    target.parentFile?.mkdirs()
    val temporary = File(target.parentFile, "${target.name}.tmp")
    val text =
        buildString {
            append(KIND_SWITCHES)
                .append('\t')
                .append(if (store.keepDeleted) 1 else 0)
                .append('\t')
                .append(if (store.keepEdits) 1 else 0)
                .append('\n')
            store.deleted.forEach {
                append(KIND_DELETED)
                    .append('\t')
                    .append(it.chatId)
                    .append('\t')
                    .append(it.messageId)
                    .append('\t')
                    .append(escape(it.sender))
                    .append('\t')
                    .append(escape(it.text))
                    .append('\t')
                    .append(it.date)
                    .append('\t')
                    .append(it.deletedAt)
                    .append('\n')
            }
            store.edits.forEach {
                append(KIND_EDIT)
                    .append('\t')
                    .append(it.chatId)
                    .append('\t')
                    .append(it.messageId)
                    .append('\t')
                    .append(escape(it.text))
                    .append('\t')
                    .append(it.editedAt)
                    .append('\n')
            }
        }
    temporary.writeText(text)
    if (!temporary.renameTo(target)) throw IOException("Could not replace ${target.name}")
}
