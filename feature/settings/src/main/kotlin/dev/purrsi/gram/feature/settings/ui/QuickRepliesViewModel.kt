package dev.purrsi.gram.feature.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.QuickReply
import dev.purrsi.gram.core.domain.repository.QuickReplyRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The quick replies page's view model (the owner's 2026-12-24 order). */
@HiltViewModel
internal class QuickRepliesViewModel
    @Inject
    constructor(
        private val replies: QuickReplyRepository,
    ) : ViewModel() {
        /** Every quick reply, in the order they were added. */
        val quickReplies: StateFlow<ImmutableList<QuickReply>> =
            replies.replies.stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                persistentListOf(),
            )

        fun add(text: String) {
            viewModelScope.launch { replies.add(text) }
        }

        fun delete(id: Long) {
            viewModelScope.launch { replies.delete(id) }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
