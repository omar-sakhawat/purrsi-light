package dev.purrsi.gram.feature.chat.ui.kept

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.KeptDeletedMessage
import dev.purrsi.gram.core.domain.model.KeptMedia
import dev.purrsi.gram.core.domain.repository.KeptMediaRepository
import dev.purrsi.gram.core.domain.repository.KeptMessagesRepository
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The messages others deleted that this phone kept (the owner's 2026-12-23 free-Premium decision): the newest
 * deletion first, each with its sender and what it said, and a "Clear all" that really forgets them. They live on
 * this device only and go when the account logs out.
 */
@HiltViewModel
internal class KeptDeletedViewModel
    @Inject
    constructor(
        private val kept: KeptMessagesRepository,
        private val keptMediaRepository: KeptMediaRepository,
    ) : ViewModel() {
        /** Every kept deleted message, the newest deletion first. */
        val deleted: StateFlow<ImmutableList<KeptDeletedMessage>> =
            kept.deleted.stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                persistentListOf(),
            )

        /**
         * The view-once photos and videos this phone kept a copy of, the newest first (the owner's 2026-12-24
         * order).
         */
        val keptMedia: StateFlow<ImmutableList<KeptMedia>> =
            keptMediaRepository.media.stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                persistentListOf(),
            )

        fun clearAll() {
            viewModelScope.launch {
                kept.clearDeleted()
                keptMediaRepository.clear()
            }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
