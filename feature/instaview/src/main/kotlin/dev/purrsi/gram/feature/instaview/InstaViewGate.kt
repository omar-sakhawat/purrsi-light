package dev.purrsi.gram.feature.instaview

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.repository.InstaViewRepository
import dev.purrsi.gram.core.ui.component.HideNavigationBar
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * The InstaView gate (owner decision 2026-12-21, `docs/INSTAVIEW.md`): while the shell is on, the Chats tab shows it
 * instead of the chat list — the same chats underneath, dressed as the photo-sharing client — and the app's own bars
 * step aside for the shell's tabs. Turning it off in the settings brings the usual UI back at once.
 */
@Composable
fun InstaViewGate(
    onOpenChat: (Long) -> Unit,
    onOpenStory: (Long) -> Unit,
    onOpenMedia: (chatId: Long, messageId: Long) -> Unit,
    onOpenSettings: (dev.purrsi.gram.core.domain.model.SettingsPage) -> Unit = {},
    content: @Composable () -> Unit,
    viewModel: InstaViewGateViewModel = hiltViewModel(),
) {
    val enabled by viewModel.enabled.collectAsStateWithLifecycle()
    if (enabled) {
        // The shell has its own bottom tabs; the app's bar must not sit on top of them.
        HideNavigationBar(hidden = true)
        InstaViewShell(
            onOpenChat = onOpenChat,
            onOpenStory = onOpenStory,
            onOpenMedia = onOpenMedia,
            onOpenSettings = onOpenSettings,
        )
    } else {
        content()
    }
}

/** The gate's state: whether the InstaView shell shows, from the user's saved setting. */
@HiltViewModel
class InstaViewGateViewModel
    @Inject
    constructor(
        repository: InstaViewRepository,
    ) : ViewModel() {
        /** Whether InstaView shows; `false` (Purrsi itself) where the setting cannot be read. */
        val enabled: StateFlow<Boolean> =
            repository.enabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
    }
