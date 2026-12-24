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

/**
 * The quick replies sheet of a conversation (the owner's 2026-12-24 order): whether it shows, and the user's replies
 * from the [QuickReplyRepository] while it does — a tap on one puts its text into the composer. Unlimited, on this
 * device only.
 */
@HiltViewModel
internal class QuickReplyViewModel
    @Inject
    constructor(
        replies: QuickReplyRepository,
    ) : ViewModel() {
        private val showing = MutableStateFlow(false)

        /** The sheet while it shows, else false. */
        val sheet: StateFlow<Boolean> = showing

        /** Every quick reply, in the order they were added. */
        val replies: StateFlow<ImmutableList<QuickReply>> =
            replies.replies.stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                persistentListOf(),
            )

        fun open() {
            showing.value = true
        }

        fun close() {
            showing.value = false
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }

