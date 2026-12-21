package dev.purrsi.gram.feature.chats.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.domain.repository.InstaViewRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import dev.purrsi.gram.core.ui.R as UiR

/**
 * The InstaView toggle in the chat list's header (owner decision 2026-12-21, `docs/INSTAVIEW.md`): one tap dresses
 * the whole app as the photo-sharing client, or brings the usual UI back. Its own state, beside the search button.
 *
 * Pure UI: the route supplies the state and the flip ([InstaViewHeaderViewModel]), so tests that compose the screen
 * on a plain activity never touch Hilt's view-model factory.
 */
@Composable
internal fun InstaViewHeaderButton(
    enabled: Boolean,
    onToggle: () -> Unit,
) {
    IconButton(
        onClick = onToggle,
        shapes = IconButtonDefaults.shapes(),
    ) {
        Icon(
            painter = painterResource(UiR.drawable.ic_photo_library_filled),
            contentDescription = null,
            tint =
                if (enabled) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
        )
    }
}

/** The header toggle's state: whether the InstaView shell shows, saved like the other settings. */
@HiltViewModel
class InstaViewHeaderViewModel
    @Inject
    constructor(
        private val repository: InstaViewRepository,
    ) : ViewModel() {
        /** Whether the InstaView shell shows; `false` (Purrsi itself) where the setting cannot be read. */
        val enabled: StateFlow<Boolean> =
            repository.enabled.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

        /** Flips the shell on or off, saving the choice. */
        fun toggle() {
            viewModelScope.launch { repository.setEnabled(!enabled.value) }
        }
    }
