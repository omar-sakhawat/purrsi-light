package dev.purrsi.gram.feature.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.repository.KeptMediaRepository
import dev.purrsi.gram.core.domain.repository.KeptMessagesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The switches of «Purrsi Premium» that keep deleted messages and edit history on this phone (the owner's
 * 2026-12-23 free-Premium decision): each really flips [KeptMessagesRepository]'s switch, and the kept deleted
 * messages page opens from the same place.
 */
@HiltViewModel
internal class KeptMessagesViewModel
    @Inject
    constructor(
        private val kept: KeptMessagesRepository,
        private val keptMedia: KeptMediaRepository,
    ) : ViewModel() {
        /** Whether deleted messages are kept on this phone. */
        val keepDeleted: StateFlow<Boolean> =
            kept.keepDeletedEnabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), true)

        /** Whether edit history is kept on this phone. */
        val keepEdits: StateFlow<Boolean> =
            kept.keepEditsEnabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), true)

        /** Whether view-once photos and videos are kept on this phone (the owner's 2026-12-24 order). */
        val keepViewOnce: StateFlow<Boolean> =
            keptMedia.keepViewOnceEnabled.stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                true,
            )

        fun setKeepDeleted(enabled: Boolean) {
            viewModelScope.launch { kept.setKeepDeletedEnabled(enabled) }
        }

        fun setKeepEdits(enabled: Boolean) {
            viewModelScope.launch { kept.setKeepEditsEnabled(enabled) }
        }

        fun setKeepViewOnce(enabled: Boolean) {
            viewModelScope.launch { keptMedia.setKeepViewOnceEnabled(enabled) }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
