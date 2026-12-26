package dev.purrsi.gram.core.data.repository

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.purrsi.gram.core.common.ApplicationScope
import dev.purrsi.gram.core.common.Dispatcher
import dev.purrsi.gram.core.common.PurrsiDispatchers.IO
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.time.WallClock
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.TdApi
import java.io.File
import java.io.IOException
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

/**
 * [StreaksRepository] on a versioned file in the account's own directory (`chat-streaks.txt`), on this device only.
 * It listens to TDLib's updates itself; any sent or received message marks its local calendar day for that chat.
 * Collected streaks also follow the wall clock, so expired runs disappear after midnight without another message.
 * Days older than [KEEP_DAYS] are pruned, and everything is deleted when the account logs out (a [TdlibUpdateCache]
 * for that). Nothing leaves the device or is logged.
 */
@AccountScoped
class FileStreaksRepository internal constructor(
    client: TdlibClient,
    private val clock: WallClock,
    scope: CoroutineScope,
    private val file: File?,
    private val io: CoroutineDispatcher,
) : StreaksRepository,
    TdlibUpdateCache {
    @Inject
    constructor(
        client: TdlibClient,
        clock: WallClock,
        slot: AccountSlot,
        @ApplicationContext context: Context,
        @ApplicationScope scope: CoroutineScope,
        @Dispatcher(IO) io: CoroutineDispatcher,
    ) : this(
        client = client,
        clock = clock,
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
                val instant = Instant.ofEpochSecond(update.message.date.toLong())
                markDay(update.message.chatId, dayOf(instant, clock.zone()))
            }
        }
    }

    override val streaks: Flow<ImmutableList<ChatStreak>> =
        flow {
            loadedOnce()
            emitAll(
                combine(store.filterNotNull(), clock.minutes) { saved, now ->
                    streaksOf(saved, dayOf(now, clock.zone()))
                },
            )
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
            val next = transform(current).pruned(currentDay())
            try {
                file?.let { target ->
                    withContext(io) {
                        if (next.days.isEmpty()) {
                            deleteStreaks(target)
                        } else {
                            writeStreaks(target, next)
                        }
                    }
                }
                store.value = next
                Outcome.Success(Unit)
            } catch (error: IOException) {
                Outcome.Failure(DomainError.Unknown(code = 0, message = "Streak days not saved: ${error.message}"))
            }
        }

    private fun currentDay(): Long = dayOf(clock.now(), clock.zone())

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

    /** The store containing at most [FileStreaksRepository.KEEP_DAYS] calendar days through [today]. */
    fun pruned(today: Long): StreakStore {
        val floor = today - FileStreaksRepository.KEEP_DAYS + 1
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
        .sortedWith(
            compareByDescending<ChatStreak> { it.days }
                .thenByDescending { it.lastDay }
                .thenBy { it.chatId },
        ).toImmutableList()

/** Chat [chatId]'s run of consecutive days ending [today] or yesterday; null where it ended earlier. */
private fun streakOf(
    chatId: Long,
    days: Set<Long>,
    today: Long,
): ChatStreak? {
    val last = days.maxOrNull() ?: return null
    return if (last !in (today - 1)..today) {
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

/** The day of [instant], as days since 1970-01-01 in the phone's current [zone]. */
private fun dayOf(
    instant: Instant,
    zone: ZoneId,
): Long = instant.atZone(zone).toLocalDate().toEpochDay()

private const val KIND_VERSION = "V"
private const val KIND_STREAK = "S"
private const val FORMAT_VERSION = 1
private const val VERSION_FIELDS = 2
private const val STREAK_FIELDS = 3

private fun hasSupportedVersion(fields: List<String>?): Boolean {
    if (fields.isNullOrEmpty() || fields[0] != KIND_VERSION) return true
    return fields.size == VERSION_FIELDS && fields[1].toIntOrNull() == FORMAT_VERSION
}

private fun readStreaks(file: File?): StreakStore {
    val lines =
        try {
            file?.takeIf { it.isFile }?.readLines().orEmpty()
        } catch (_: IOException) {
            emptyList()
        }
    val first = lines.firstOrNull { it.isNotBlank() }?.split('\t')
    if (!hasSupportedVersion(first)) return StreakStore()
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

private fun deleteStreaks(file: File) {
    file.parentFile?.let { parent -> File(parent, file.name + ".tmp").delete() }
    if (file.exists() && !file.delete()) {
        throw IOException("Streak file could not be deleted")
    }
}

private fun writeStreaks(
    file: File,
    store: StreakStore,
) {
    val text =
        buildString {
            append(KIND_VERSION).append('\t').append(FORMAT_VERSION).append('\n')
            for ((chatId, days) in store.days.toSortedMap()) {
                append(KIND_STREAK)
                    .append('\t')
                    .append(chatId)
                    .append('\t')
                    .append(days.sorted().joinToString(","))
                    .append('\n')
            }
        }
    val parent = streakParent(file)
    ensureStreakDirectory(parent)
    val temp = File(parent, file.name + ".tmp")
    try {
        temp.writeText(text)
        moveStreakFile(temp, file)
    } finally {
        temp.delete()
    }
}

private fun streakParent(file: File): File =
    file.parentFile ?: throw IOException("Streak file has no parent directory")

private fun ensureStreakDirectory(directory: File) {
    if (!directory.isDirectory && !directory.mkdirs()) {
        throw IOException("Streak directory could not be created")
    }
}

private fun moveStreakFile(
    temp: File,
    file: File,
) {
    if (temp.renameTo(file)) return
    if (file.exists() && !file.delete()) {
        throw IOException("Old streak file could not be replaced")
    }
    if (!temp.renameTo(file)) {
        throw IOException("New streak file could not be moved into place")
    }
}
