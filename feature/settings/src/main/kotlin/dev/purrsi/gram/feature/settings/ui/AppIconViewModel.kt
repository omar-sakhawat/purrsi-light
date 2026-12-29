package dev.purrsi.gram.feature.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.AppIcon
import dev.purrsi.gram.core.domain.repository.AppIconRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The device-wide launcher-icon choice shown on the Appearance page. */
@HiltViewModel
internal class AppIconViewModel
    @Inject
    constructor(
        private val icons: AppIconRepository,
    ) : ViewModel() {
        val current: StateFlow<AppIcon> =
            icons.current.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), AppIcon.Default)

        private val errorChannel = Channel<DomainError>(Channel.BUFFERED)
        val errors: Flow<DomainError> = errorChannel.receiveAsFlow()

        fun choose(icon: AppIcon) {
            viewModelScope.launch {
                when (val result = icons.choose(icon)) {
                    is Outcome.Success -> Unit
                    is Outcome.Failure -> errorChannel.send(result.error)
                }
            }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
