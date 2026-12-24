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
 * [QuickReplyRepository] on a file of the account's own directory (`quick-replies.txt`) — the owner's 2026-12-24
 * order, on this device only, as many replies as the user likes, everything deleted when the account logs out (a
 * [TdlibUpdateCache] for that). The demo keeps its replies in memory only. Nothing of it leaves the device or is
 * logged.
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

    /** Everything; null until read. */
    private val store = MutableStateFlow<List<QuickReply>?>(null)
    private val mutex = Mutex()

    init {
        // Subscribed before the constructor returns, as for every TdlibUpdateCache.
        client.updateRouter(scope).onSessionEnd { scope.launch { clear() } }
    }

    override val replies: Flow<ImmutableList<QuickReply>> =
        flow {
            loadedOnce()
            emitAll(store.filterNotNull().map { it.toImmutableList() })
        }.distinctUntilChanged()

    override suspend fun add(text: String): Outcome<Long> {
        val kept = text.trim()
        if (kept.isEmpty()) {
            return Outcome.Failure(DomainError.Unknown(code = 0, message = "A quick reply needs text"))
        }
        var made = 0L
        val result =
            change { current ->
                made = (current.maxOfOrNull { it.id } ?: 0L) + 1L
                current + QuickReply(id = made, text = kept)
            }
        return when (result) {
            is Outcome.Success -> Outcome.Success(made)
            is Outcome.Failure -> result
        }
    }

    override suspend fun delete(id: Long): Outcome<Unit> = change { current -> current.filterNot { it.id == id } }

    private suspend fun clear() {
        mutex.withLock {
            store.value = emptyList()
            withContext(io) { file?.delete() }
        }
    }

    private suspend fun loadedOnce(): List<QuickReply> {
        store.value?.let { return it }
        return mutex.withLock {
            store.value ?: withContext(io) { readQuickReplies(file) }.also { store.value = it }
        }
    }

    private suspend fun change(transform: (List<QuickReply>) -> List<QuickReply>): Outcome<Unit> =
        mutex.withLock {
            val current = store.value ?: withContext(io) { readQuickReplies(file) }.also { store.value = it }
            val next = transform(current)
            store.value = next
            try {
                file?.let { target -> withContext(io) { writeQuickReplies(target, next) } }
                Outcome.Success(Unit)
            } catch (error: IOException) {
                Outcome.Failure(DomainError.Unknown(code = 0, message = "Quick replies not saved: ${error.message}"))
            }
        }

    internal companion object {
        const val FILE_NAME = "quick-replies.txt"
    }
}

private const val KIND_REPLY = "Q"
private const val REPLY_FIELDS = 3
private const val FIELD_ID = 1
private const val FIELD_TEXT = 2

private fun readQuickReplies(file: File?): List<QuickReply> {
    val lines =
        try {
            file?.takeIf { it.isFile }?.readLines().orEmpty()
        } catch (_: IOException) {
            emptyList()
        }
    return lines.mapNotNull { line ->
        val fields = line.split('\t')
        val id = fields.getOrNull(FIELD_ID)?.toLongOrNull()
        if (fields.size >= REPLY_FIELDS && fields[0] == KIND_REPLY && id != null) {
            QuickReply(id = id, text = unescape(fields[FIELD_TEXT]))
        } else {
            null
        }
    }
}

private fun writeQuickReplies(
    file: File,
    replies: List<QuickReply>,
) {
    val text =
        buildString {
            for (reply in replies) {
                append(KIND_REPLY)
                    .append('\t')
                    .append(reply.id)
                    .append('\t')
                    .append(escape(reply.text))
                    .append('\n')
            }
        }
    file.parentFile?.mkdirs()
    val temp = File(file.parentFile, file.name + ".tmp")
    temp.writeText(text)
    if (!temp.renameTo(file)) {
        file.delete()
        temp.renameTo(file)
    }
}
