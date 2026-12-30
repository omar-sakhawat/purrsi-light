package dev.purrsi.gram.feature.chat.ui.edits

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.common.result.getOrNull
import dev.purrsi.gram.core.common.time.WallClock
import dev.purrsi.gram.core.domain.repository.KeptMessagesRepository
import dev.purrsi.gram.core.domain.repository.MessageRepository
import dev.purrsi.gram.core.ui.time.ReminderTimeLabels
import dev.purrsi.gram.core.ui.time.TimePatterns
import dev.purrsi.gram.feature.chat.ui.EditHistoryEvent
import dev.purrsi.gram.feature.chat.ui.composer.textOrCaption
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import java.time.Instant
import java.util.Locale

/**
 * The earlier versions of an edited message of chat [chatId] (the owner's 2026-12-23 free-Premium decision,
 * «تاریخچهٔ ویرایش»), kept on this device only ([KeptMessagesRepository.edits]): the sheet lists them the oldest
 * first, each with when the edit replaced it, and what the message says now. Which message the sheet shows is in the
 * saved state, so it survives process death.
 */
@Suppress("LongParameterList") // Its repositories, and the clock, patterns and locale its time labels need.
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = EditHistoryViewModel.Factory::class)
internal class EditHistoryViewModel internal constructor(
    private val chatId: Long,
    private val savedStateHandle: SavedStateHandle,
    private val kept: KeptMessagesRepository,
    private val messages: MessageRepository,
    private val clock: WallClock,
    private val timePatterns: TimePatterns,
    private val locale: () -> Locale,
) : ViewModel() {
    @AssistedInject
    constructor(
        @Assisted chatId: Long,
        savedStateHandle: SavedStateHandle,
        kept: KeptMessagesRepository,
        messages: MessageRepository,
        clock: WallClock,
        timePatterns: TimePatterns,
    ) : this(chatId, savedStateHandle, kept, messages, clock, timePatterns, Locale::getDefault)

    @AssistedFactory
    interface Factory {
        fun create(chatId: Long): EditHistoryViewModel
    }

    private val messageId = savedStateHandle.getStateFlow(KEY_MESSAGE, 0L)

    private var labels: ReminderTimeLabels? = null

    /** The sheet while it shows, else null. */
    val sheet: StateFlow<EditHistorySheetUiState?> =
        messageId
            .flatMapLatest { id -> if (id == 0L) flowOf(null) else sheetOf(id) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    fun onEvent(event: EditHistoryEvent) {
        when (event) {
            is EditHistoryEvent.Open -> savedStateHandle[KEY_MESSAGE] = event.messageId
            EditHistoryEvent.Dismiss -> savedStateHandle[KEY_MESSAGE] = 0L
        }
    }

    private fun sheetOf(id: Long): Flow<EditHistorySheetUiState> =
        combine(kept.edits(chatId, id), currentText(id)) { edits, current ->
            val now = clock.now()
            val timeLabels = labels()
            EditHistorySheetUiState(
                versions =
                    edits
                        .map { edit ->
                            EditHistoryVersion(
                                text = edit.text,
                                editedAt = timeLabels.label(Instant.ofEpochSecond(edit.editedAt), now),
                            )
                        }.toImmutableList(),
                currentText = current,
            )
        }

    /** What the message says now; null where it cannot be read any more. */
    private fun currentText(id: Long): Flow<String?> =
        flow {
            val message = messages.message(chatId, id).getOrNull()
            emit(message?.textOrCaption?.text)
        }

    /**
     * The labels for the current time zone, language and clock setting, made again only when one of them
     * changed.
     */
    private fun labels(): ReminderTimeLabels {
        val zone = clock.zone()
        val current = locale()
        val is24HourClock = timePatterns.is24HourClock()
        return labels?.takeIf { it.isFor(zone, current, is24HourClock) }
            ?: ReminderTimeLabels(zone, current, is24HourClock, timePatterns).also { labels = it }
    }

    private companion object {
        const val KEY_MESSAGE = "editHistory.message"
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
