package dev.purrsi.gram.feature.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.model.AppIcon
import dev.purrsi.gram.core.domain.repository.AppIconRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The launcher icon choice of the Appearance page (the owner's 2026-12-24 order). */
@HiltViewModel
internal class AppIconViewModel
    @Inject
    constructor(
        private val icons: AppIconRepository,
    ) : ViewModel() {
        /** The icon in use now. */
        val current: StateFlow<AppIcon> =
            icons.current.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), AppIcon.Default)

        fun choose(icon: AppIcon) {
            viewModelScope.launch { icons.choose(icon) }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
