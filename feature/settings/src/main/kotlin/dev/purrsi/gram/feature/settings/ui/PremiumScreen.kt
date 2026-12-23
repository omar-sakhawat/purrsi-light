package dev.purrsi.gram.feature.settings.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.navigation.AppearanceRoute
import dev.purrsi.gram.core.navigation.PasscodeLockRoute
import dev.purrsi.gram.core.navigation.PrivacySecurityRoute
import dev.purrsi.gram.core.navigation.TranscriptionSettingsRoute
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.feature.settings.ui.network.DataOptionsEvent
import dev.purrsi.gram.feature.settings.ui.network.DataOptionsUiState
import dev.purrsi.gram.feature.settings.ui.network.DataOptionsViewModel

/**
 * «Purrsi Premium» (owner decision 2026-12-23): every Premium feature Purrsi unlocks for free, on the user's own
 * account — no subscription. The switches below really change the account's official library options; what needs
 * Telegram's own servers is said on the page, honestly.
 */
@Composable
internal fun PremiumRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpen: (route: Any) -> Unit = {},
    viewModel: DataOptionsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    PremiumScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        onOpen = onOpen,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    )
}

/** The «Purrsi Premium» page: what it unlocks ([state], [onEvent]) and what that means. */
@Composable
internal fun PremiumScreen(
    state: DataOptionsUiState,
    onEvent: (DataOptionsEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpen: (route: Any) -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    SettingsPageScaffold(
        title = stringResource(R.string.settings_premium),
        onBack = onBack,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    ) {
        Text(
            text = stringResource(R.string.settings_premium_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = settingsGroupSpacing()),
        )
        SettingsGroup {
            item { shapes ->
                SwitchItem(
                    title = stringResource(R.string.settings_premium_sensitive),
                    summary = stringResource(R.string.settings_premium_sensitive_summary),
                    checked = state.showsSensitiveContent == true,
                    shapes = shapes,
                    onCheckedChange = { onEvent(DataOptionsEvent.SetShowsSensitiveContent(it)) },
                )
            }
            item { shapes ->
                SwitchItem(
                    title = stringResource(R.string.settings_premium_platform),
                    summary = stringResource(R.string.settings_premium_platform_summary),
                    checked = state.ignoresPlatformRestrictions == true,
                    shapes = shapes,
                    onCheckedChange = { onEvent(DataOptionsEvent.SetIgnoresPlatformRestrictions(it)) },
                )
            }
        }
        PremiumFreePagesGroup(onOpen = onOpen)
    }
}

/**
 * The free features this app already gives, each row opening its real page: voice to text on the device, the
 * passcode lock, privacy (typing status and the rest) and appearance — the everyday part of what Premium
 * sells elsewhere.
 */
@Composable
private fun PremiumFreePagesGroup(onOpen: (route: Any) -> Unit) {
    SettingsGroup {
        item { shapes ->
            PageItem(
                title = stringResource(R.string.settings_premium_transcription),
                summary = stringResource(R.string.settings_premium_transcription_summary),
                shapes = shapes,
                onClick = { onOpen(TranscriptionSettingsRoute) },
            )
        }
        item { shapes ->
            PageItem(
                title = stringResource(R.string.settings_premium_passcode),
                summary = stringResource(R.string.settings_premium_passcode_summary),
                shapes = shapes,
                onClick = { onOpen(PasscodeLockRoute) },
            )
        }
        item { shapes ->
            PageItem(
                title = stringResource(R.string.settings_premium_privacy),
                summary = stringResource(R.string.settings_premium_privacy_summary),
                shapes = shapes,
                onClick = { onOpen(PrivacySecurityRoute) },
            )
        }
        item { shapes ->
            PageItem(
                title = stringResource(R.string.settings_premium_appearance),
                summary = stringResource(R.string.settings_premium_appearance_summary),
                shapes = shapes,
                onClick = { onOpen(AppearanceRoute) },
            )
        }
    }
}
