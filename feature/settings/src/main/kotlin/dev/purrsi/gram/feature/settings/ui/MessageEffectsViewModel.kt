package dev.purrsi.gram.feature.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.MessageEffectStyle
import dev.purrsi.gram.core.domain.model.MessageEffectsSettings
import dev.purrsi.gram.core.domain.repository.MessageEffectsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The message effects page's view model (the owner's 2026-12-24 order). */
@HiltViewModel
internal class MessageEffectsViewModel
    @Inject
    constructor(
        private val effects: MessageEffectsRepository,
    ) : ViewModel() {
        /** The switch and style in effect. */
        val settings: StateFlow<MessageEffectsSettings> =
            effects.settings.stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                MessageEffectsSettings(),
            )

        fun setEnabled(enabled: Boolean) {
            viewModelScope.launch { effects.setEnabled(enabled) }
        }

        fun setStyle(style: MessageEffectStyle) {
            viewModelScope.launch { effects.setStyle(style) }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
