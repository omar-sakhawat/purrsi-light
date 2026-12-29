package dev.purrsi.gram.feature.settings.ui.quickreplies

import androidx.compose.runtime.Immutable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.QuickReply
import dev.purrsi.gram.core.domain.repository.QuickReplyRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The account's quick replies and the add/delete dialog that is currently open. */
@Immutable
internal sealed interface QuickRepliesUiState {
    data object Loading : QuickRepliesUiState

    data class Content(
        val replies: ImmutableList<QuickReply>,
        val draft: String? = null,
        val deleting: QuickReply? = null,
    ) : QuickRepliesUiState
}

internal sealed interface QuickRepliesEvent {
    data object StartAdd : QuickRepliesEvent

    data class EditDraft(
        val text: String,
    ) : QuickRepliesEvent

    data object SaveDraft : QuickRepliesEvent

    data object CancelDraft : QuickRepliesEvent

    data class AskDelete(
        val id: Long,
    ) : QuickRepliesEvent

    data object ConfirmDelete : QuickRepliesEvent

    data object CancelDelete : QuickRepliesEvent
}

internal sealed interface QuickRepliesEffect {
    data class ShowError(
        val error: DomainError,
    ) : QuickRepliesEffect
}

/** Manages this account's device-local quick replies; failed writes keep their dialog and visible state unchanged. */
@HiltViewModel
internal class QuickRepliesViewModel
    @Inject
    constructor(
        private val savedStateHandle: SavedStateHandle,
        private val repository: QuickReplyRepository,
    ) : ViewModel() {
        private val adding = savedStateHandle.getStateFlow(KEY_ADDING, false)
        private val draft = savedStateHandle.getStateFlow(KEY_DRAFT, "")
        private val deletingId = savedStateHandle.getStateFlow<Long?>(KEY_DELETING, null)
        private val effectsChannel = Channel<QuickRepliesEffect>(Channel.BUFFERED)

        val effects: Flow<QuickRepliesEffect> = effectsChannel.receiveAsFlow()
        val uiState: StateFlow<QuickRepliesUiState> =
            combine(repository.replies, adding, draft, deletingId) { replies, isAdding, text, deleting ->
                QuickRepliesUiState.Content(
                    replies = replies,
                    draft = text.takeIf { isAdding },
                    deleting = replies.firstOrNull { it.id == deleting },
                )
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), QuickRepliesUiState.Loading)

        fun onEvent(event: QuickRepliesEvent) {
            when (event) {
                QuickRepliesEvent.StartAdd -> {
                    savedStateHandle[KEY_DRAFT] = ""
                    savedStateHandle[KEY_ADDING] = true
                }

                is QuickRepliesEvent.EditDraft -> {
                    savedStateHandle[KEY_DRAFT] = event.text
                }

                QuickRepliesEvent.SaveDraft -> {
                    save(draft.value)
                }

                QuickRepliesEvent.CancelDraft -> {
                    savedStateHandle[KEY_ADDING] = false
                }

                is QuickRepliesEvent.AskDelete -> {
                    savedStateHandle[KEY_DELETING] = event.id
                }

                QuickRepliesEvent.ConfirmDelete -> {
                    deletingId.value?.let(::delete)
                }

                QuickRepliesEvent.CancelDelete -> {
                    savedStateHandle[KEY_DELETING] = null
                }
            }
        }

        private fun save(text: String) {
            if (text.isBlank()) return
            viewModelScope.launch {
                when (val result = repository.add(text)) {
                    is Outcome.Success -> savedStateHandle[KEY_ADDING] = false
                    is Outcome.Failure -> effectsChannel.send(QuickRepliesEffect.ShowError(result.error))
                }
            }
        }

        private fun delete(id: Long) {
            viewModelScope.launch {
                when (val result = repository.delete(id)) {
                    is Outcome.Success -> savedStateHandle[KEY_DELETING] = null
                    is Outcome.Failure -> effectsChannel.send(QuickRepliesEffect.ShowError(result.error))
                }
            }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
            const val KEY_ADDING = "quickReplies.adding"
            const val KEY_DRAFT = "quickReplies.draft"
            const val KEY_DELETING = "quickReplies.deleting"
        }
    }
