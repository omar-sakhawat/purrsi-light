package dev.purrsi.gram.feature.settings.ui.streaks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.common.time.WallClock
import dev.purrsi.gram.core.domain.model.Chat
import dev.purrsi.gram.core.domain.model.ChatStreak
import dev.purrsi.gram.core.domain.model.ChatType
import dev.purrsi.gram.core.domain.repository.ChatLockRepository
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.StreaksRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

/**
 * Device-local streaks with their current chat names. Locked chats stay out while hidden, and secret chats never
 * appear: neither their names nor their activity should be disclosed from Settings. Clearing delegates to the
 * account-scoped [StreaksRepository], so it affects this account only.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StreaksViewModel internal constructor(
    private val streaks: StreaksRepository,
    chats: ChatRepository,
    chatLocks: ChatLockRepository,
    clock: WallClock,
    private val zone: () -> ZoneId,
) : ViewModel() {
    @Inject
    constructor(
        streaks: StreaksRepository,
        chats: ChatRepository,
        chatLocks: ChatLockRepository,
        clock: WallClock,
    ) : this(streaks, chats, chatLocks, clock, ZoneId::systemDefault)

    private val clearDialog = MutableStateFlow(false)
    private val clearing = MutableStateFlow(false)
    private val effectChannel = Channel<StreaksEffect>(Channel.BUFFERED)
    val effects: Flow<StreaksEffect> = effectChannel.receiveAsFlow()

    private val visibleStreaks =
        combine(streaks.streaks, chatLocks.hiddenChatIds.filterNotNull(), clock.minutes) { all, hidden, now ->
            val today = now.atZone(zone()).toLocalDate().toEpochDay()
            withoutHidden(all, hidden) to today
        }.flatMapLatest { (all, today) -> rowsOf(all, chats, today) }

    val uiState: StateFlow<StreaksUiState> =
        combine(visibleStreaks, clearDialog, clearing) { rows, dialog, isClearing ->
            StreaksUiState(
                rows = rows,
                isLoading = false,
                isClearDialogOpen = dialog,
                isClearing = isClearing,
            )
        }.distinctUntilChanged()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), StreaksUiState())

    fun onEvent(event: StreaksEvent) {
        when (event) {
            StreaksEvent.Clear -> clearDialog.value = true
            StreaksEvent.DismissClear -> clearDialog.value = false
            StreaksEvent.ConfirmClear -> clear()
        }
    }

    private fun clear() {
        clearDialog.value = false
        if (clearing.value) return
        clearing.value = true
        viewModelScope.launch {
            when (val outcome = streaks.clear()) {
                is Outcome.Success -> effectChannel.send(StreaksEffect.WasCleared)
                is Outcome.Failure -> effectChannel.send(StreaksEffect.ShowError(outcome.error))
            }
            clearing.value = false
        }
    }
}

/** Removes streaks whose locked chat is currently hidden, before any chat title is resolved. */
internal fun withoutHidden(
    streaks: List<ChatStreak>,
    hiddenChatIds: Set<Long>,
): List<ChatStreak> = streaks.filterNot { it.chatId in hiddenChatIds }

/** Resolves streak chat names live, omitting missing and secret chats. */
private fun rowsOf(
    streaks: List<ChatStreak>,
    chats: ChatRepository,
    today: Long,
): Flow<ImmutableList<StreakRow>> =
    if (streaks.isEmpty()) {
        flowOf(emptyList<StreakRow>().toImmutableList())
    } else {
        combine(
            streaks.map { streak -> chats.chat(streak.chatId).map { streakRowOf(streak, it, today) } },
        ) { rows -> rows.filterNotNull().toImmutableList() }
    }

/** The row a non-secret [chat] may disclose for [streak], or null when no chat may be shown. */
internal fun streakRowOf(
    streak: ChatStreak,
    chat: Chat?,
    today: Long,
): StreakRow? =
    if (chat == null || chat.type is ChatType.Secret) {
        null
    } else {
        StreakRow(streak.chatId, chat.title, streak.days, streak.lastDay == today)
    }

private const val STOP_TIMEOUT_MILLIS = 5_000L
