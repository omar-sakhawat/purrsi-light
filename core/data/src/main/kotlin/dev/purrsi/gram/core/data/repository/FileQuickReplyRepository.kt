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
import dev.purrsi.gram.core.domain.model.QuickReply
import dev.purrsi.gram.core.domain.repository.QuickReplyRepository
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
 * [QuickReplyRepository] in a versioned file under the account's private directory (`quick-replies.txt`). The demo
 * keeps replies in memory only. Session end deletes the account's file. State is published only after a successful
 * write, and file replacement failures are reported instead of silently losing the previous value.
 */
@AccountScoped
class FileQuickReplyRepository internal constructor(
    client: TdlibClient,
    scope: CoroutineScope,
    private val file: File?,
    private val io: CoroutineDispatcher,
) : QuickReplyRepository,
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

    private val store = MutableStateFlow<QuickReplyStore?>(null)
    private val mutex = Mutex()

    init {
        // Subscribed before the constructor returns, as for every TdlibUpdateCache.
        client.updateRouter(scope).onSessionEnd { scope.launch { clear() } }
    }

    override val replies: Flow<ImmutableList<QuickReply>> =
        flow {
            loadedOnce()
            emitAll(store.filterNotNull().map { it.replies.toImmutableList() })
        }.distinctUntilChanged()

    override suspend fun add(text: String): Outcome<Long> {
        if (text.isBlank()) {
            return Outcome.Failure(DomainError.Unknown(code = 0, message = "A quick reply needs text"))
        }
        var made = 0L
        val result =
            change { current ->
                made = (current.replies.maxOfOrNull { it.id } ?: 0L) + 1L
                current.copy(replies = current.replies + QuickReply(id = made, text = text))
            }
        return when (result) {
            is Outcome.Success -> Outcome.Success(made)
            is Outcome.Failure -> result
        }
    }

    override suspend fun delete(id: Long): Outcome<Unit> =
        change { current -> current.copy(replies = current.replies.filterNot { it.id == id }) }

    private suspend fun clear(): Outcome<Unit> = change { QuickReplyStore() }

    private suspend fun loadedOnce(): QuickReplyStore {
        store.value?.let { return it }
        return mutex.withLock {
            store.value ?: withContext(io) { readQuickReplies(file) }.also { store.value = it }
        }
    }

    private suspend fun change(transform: (QuickReplyStore) -> QuickReplyStore): Outcome<Unit> =
        mutex.withLock {
            val current = store.value ?: withContext(io) { readQuickReplies(file) }.also { store.value = it }
            val next = transform(current)
            try {
                file?.let { target ->
                    withContext(io) {
                        if (next.replies.isEmpty()) {
                            deleteQuickReplies(target)
                        } else {
                            writeQuickReplies(target, next)
                        }
                    }
                }
                store.value = next
                Outcome.Success(Unit)
            } catch (error: IOException) {
                Outcome.Failure(DomainError.Unknown(code = 0, message = "Quick replies not saved: ${error.message}"))
            }
        }

    internal companion object {
        const val FILE_NAME = "quick-replies.txt"
    }
}

private data class QuickReplyStore(
    val replies: List<QuickReply> = emptyList(),
)

private const val KIND_VERSION = "V"
private const val FORMAT_VERSION = 1
private const val KIND_REPLY = "Q"
private const val REPLY_FIELDS = 3
private const val FIELD_ID = 1
private const val FIELD_TEXT = 2

private fun readQuickReplies(file: File?): QuickReplyStore {
    val lines =
        try {
            file?.takeIf { it.isFile }?.readLines().orEmpty()
        } catch (_: IOException) {
            emptyList()
        }
    val version = lines.firstOrNull { it.isNotBlank() }?.split('\t')
    if (!hasSupportedReplyVersion(version)) return QuickReplyStore()
    val ids = mutableSetOf<Long>()
    val replies =
        lines.mapNotNull { line ->
            val fields = line.split('\t')
            val id = fields.getOrNull(FIELD_ID)?.toLongOrNull()
            val text = fields.getOrNull(FIELD_TEXT)?.let(::unescape)
            if (
                fields.size >= REPLY_FIELDS &&
                fields[0] == KIND_REPLY &&
                id != null &&
                id > 0 &&
                text?.isNotBlank() == true &&
                ids.add(id)
            ) {
                QuickReply(id = id, text = text)
            } else {
                null
            }
        }
    return QuickReplyStore(replies)
}

private fun hasSupportedReplyVersion(fields: List<String>?): Boolean =
    fields?.getOrNull(0) == KIND_VERSION && fields.getOrNull(1)?.toIntOrNull() == FORMAT_VERSION

private fun deleteQuickReplies(file: File) {
    file.parentFile?.let { parent -> File(parent, file.name + ".tmp").delete() }
    if (file.exists() && !file.delete()) {
        throw IOException("Quick reply file could not be deleted")
    }
}

private fun writeQuickReplies(
    file: File,
    store: QuickReplyStore,
) {
    val text =
        buildString {
            append(KIND_VERSION).append('\t').append(FORMAT_VERSION).append('\n')
            for (reply in store.replies) {
                append(KIND_REPLY)
                    .append('\t')
                    .append(reply.id)
                    .append('\t')
                    .append(escape(reply.text))
                    .append('\n')
            }
        }
    val parent = replyParent(file)
    ensureReplyDirectory(parent)
    val temp = File(parent, file.name + ".tmp")
    try {
        temp.writeText(text)
        moveReplyFile(temp, file)
    } finally {
        temp.delete()
    }
}

private fun replyParent(file: File): File = file.parentFile ?: throw IOException("Quick reply file has no parent")

private fun ensureReplyDirectory(directory: File) {
    if (!directory.isDirectory && !directory.mkdirs()) {
        throw IOException("Quick reply directory could not be created")
    }
}

private fun moveReplyFile(
    temp: File,
    file: File,
) {
    if (temp.renameTo(file)) return
    if (file.exists() && !file.delete()) {
        throw IOException("Old quick reply file could not be replaced")
    }
    if (!temp.renameTo(file)) {
        throw IOException("New quick reply file could not be moved into place")
    }
}
