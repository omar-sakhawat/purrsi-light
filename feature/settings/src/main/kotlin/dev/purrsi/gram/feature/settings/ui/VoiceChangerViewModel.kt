package dev.purrsi.gram.feature.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.VoiceEffect
import dev.purrsi.gram.core.domain.repository.VoiceChangerRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The voice changer page's view model: the chosen effect, and choosing another. */
@HiltViewModel
class VoiceChangerViewModel
    @Inject
    constructor(
        private val voiceChanger: VoiceChangerRepository,
    ) : ViewModel() {
        val effect: StateFlow<VoiceEffect?> =
            voiceChanger.effect.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

        /** Chooses [effect] for every voice message recorded from now on. */
        fun choose(effect: VoiceEffect) {
            viewModelScope.launch {
                val _ = voiceChanger.setEffect(effect)
            }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
