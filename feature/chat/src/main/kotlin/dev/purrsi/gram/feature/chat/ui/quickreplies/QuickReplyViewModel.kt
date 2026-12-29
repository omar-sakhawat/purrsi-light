package dev.purrsi.gram.feature.chat.ui.quickreplies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.QuickReply
import dev.purrsi.gram.core.domain.repository.QuickReplyRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Opens this account's device-local quick replies for explicit insertion into the current composer. */
@HiltViewModel
internal class QuickReplyViewModel
    @Inject
    constructor(
        repository: QuickReplyRepository,
    ) : ViewModel() {
        private val mutableShowing = MutableStateFlow(false)

        val showing: StateFlow<Boolean> = mutableShowing
        val replies: StateFlow<ImmutableList<QuickReply>> =
            repository.replies.stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                persistentListOf(),
            )

        fun open() {
            mutableShowing.value = true
        }

        fun close() {
            mutableShowing.value = false
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
