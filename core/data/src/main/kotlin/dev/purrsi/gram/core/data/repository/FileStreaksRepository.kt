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
import dev.purrsi.gram.core.data.updates.updatesOf
import dev.purrsi.gram.core.domain.model.ChatStreak
import dev.purrsi.gram.core.domain.repository.StreaksRepository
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
import org.drinkless.tdlib.TdApi
import java.io.File
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

/**
 * [StreaksRepository] on a file of the account's own directory (`chat-streaks.txt`) — the owner's 2026-12-24 order,
 * on this device only: it listens to TDLib's updates itself, and any message that arrives in a chat (sent or
 * received) marks today for that chat. Days older than [KEEP_DAYS] are forgotten, so the file stays small on the
 * oldest phones, and everything goes when the account logs out (a [TdlibUpdateCache] for that). Nothing of it
 * leaves the device or is logged.
 */
@AccountScoped
class FileStreaksRepository internal constructor(
    client: TdlibClient,
    scope: CoroutineScope,
    private val file: File?,
    private val io: CoroutineDispatcher,
) : StreaksRepository,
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

    /** Every chat's active days; null until read. */
    private val store = MutableStateFlow<StreakStore?>(null)
    private val mutex = Mutex()

    init {
        // Subscribed before the constructor returns, as for every TdlibUpdateCache.
        val router = client.updateRouter(scope)
        router.onSessionEnd { scope.launch { clear() } }
        scope.launch {
            router.updatesOf<TdApi.UpdateNewMessage>().collect { update ->
                markDay(update.message.chatId, dayOf(update.message.date))
            }
        }
    }

    override val streaks: Flow<ImmutableList<ChatStreak>> =
        flow {
            loadedOnce()
            emitAll(store.filterNotNull().map { streaksOf(it, today()) })
        }.distinctUntilChanged()

    override suspend fun clear(): Outcome<Unit> = change { StreakStore() }

    /** Marks [day] active for chat [chatId], where the store does not hold it yet. */
    private suspend fun markDay(
        chatId: Long,
        day: Long,
    ) {
        val current = loadedOnce()
        if (current.days[chatId]?.contains(day) == true) return
        change { store -> store.withDay(chatId, day) }
    }

    private suspend fun loadedOnce(): StreakStore {
        store.value?.let { return it }
        return mutex.withLock {
            store.value ?: withContext(io) { readStreaks(file) }.also { store.value = it }
        }
    }

    private suspend fun change(transform: (StreakStore) -> StreakStore): Outcome<Unit> =
        mutex.withLock {
            val current = store.value ?: withContext(io) { readStreaks(file) }.also { store.value = it }
            val next = transform(current).pruned(today())
            store.value = next
            try {
                file?.let { target -> withContext(io) { writeStreaks(target, next) } }
                Outcome.Success(Unit)
            } catch (error: IOException) {
                Outcome.Failure(DomainError.Unknown(code = 0, message = "Streak days not saved: ${error.message}"))
            }
        }

    internal companion object {
        const val FILE_NAME = "chat-streaks.txt"

        /** How many days back the file keeps; older days cannot make a streak anyway. */
        const val KEEP_DAYS = 400L
    }
}

/** Every chat's active days, as days since 1970-01-01. */
private data class StreakStore(
    val days: Map<Long, Set<Long>> = emptyMap(),
) {
    fun withDay(
        chatId: Long,
        day: Long,
    ): StreakStore = copy(days = days + (chatId to (days[chatId].orEmpty() + day)))

    /** The store without days before [today] minus [FileStreaksRepository.KEEP_DAYS]. */
    fun pruned(today: Long): StreakStore {
        val floor = today - FileStreaksRepository.KEEP_DAYS
        return copy(
            days =
                days
                    .mapValues { (_, set) -> set.filter { it >= floor }.toSet() }
                    .filterValues { it.isNotEmpty() },
        )
    }
}

/** The live streaks of [store] on [today]: runs of two days or more ending today or yesterday, longest first. */
private fun streaksOf(
    store: StreakStore,
    today: Long,
): ImmutableList<ChatStreak> =
    store.days
        .mapNotNull { (chatId, days) -> streakOf(chatId, days, today) }
        .filter { it.days >= 2 }
        .sortedByDescending { it.days }
        .toImmutableList()

/** Chat [chatId]'s run of consecutive days ending [today] or yesterday; null where it ended earlier. */
private fun streakOf(
    chatId: Long,
    days: Set<Long>,
    today: Long,
): ChatStreak? {
    val last = days.maxOrNull() ?: return null
    return if (last < today - 1) {
        null
    } else {
        var run = 0
        var day = last
        while (day in days) {
            run++
            day--
        }
        ChatStreak(chatId = chatId, days = run, lastDay = last)
    }
}

/** Today, as days since 1970-01-01, in the phone's own time zone. */
private fun today(): Long = LocalDate.now(ZoneId.systemDefault()).toEpochDay()

/** The day of Unix [seconds], in the phone's own time zone. */
private fun dayOf(seconds: Int): Long =
    Instant
        .ofEpochSeconds(seconds.toLong())
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .toEpochDay()

private const val KIND_STREAK = "S"
private const val STREAK_FIELDS = 3

private fun readStreaks(file: File?): StreakStore {
    val lines =
        try {
            file?.takeIf { it.isFile }?.readLines().orEmpty()
        } catch (_: IOException) {
            emptyList()
        }
    var store = StreakStore()
    for (line in lines) {
        val fields = line.split('\t')
        val chatId = fields.getOrNull(1)?.toLongOrNull()
        if (fields.size >= STREAK_FIELDS && fields[0] == KIND_STREAK && chatId != null) {
            val days = fields[2].split(',').mapNotNull { it.toLongOrNull() }.toSet()
            if (days.isNotEmpty()) store = store.copy(days = store.days + (chatId to days))
        }
    }
    return store
}

private fun writeStreaks(
    file: File,
    store: StreakStore,
) {
    val text =
        buildString {
            for ((chatId, days) in store.days) {
                append(KIND_STREAK)
                    .append('\t')
                    .append(chatId)
                    .append('\t')
                    .append(days.sorted().joinToString(","))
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
