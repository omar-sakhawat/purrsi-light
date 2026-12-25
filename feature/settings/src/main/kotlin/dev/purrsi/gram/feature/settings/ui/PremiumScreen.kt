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
import dev.purrsi.gram.core.navigation.ChannelFeedRoute
import dev.purrsi.gram.core.navigation.HiddenChatsRoute
import dev.purrsi.gram.core.navigation.LocalFoldersRoute
import dev.purrsi.gram.core.navigation.MergeFilePartsRoute
import dev.purrsi.gram.core.navigation.MessageEffectsRoute
import dev.purrsi.gram.core.navigation.PasscodeLockRoute
import dev.purrsi.gram.core.navigation.PrivacySecurityRoute
import dev.purrsi.gram.core.navigation.QuickRepliesRoute
import dev.purrsi.gram.core.navigation.StreaksRoute
import dev.purrsi.gram.core.navigation.TranscriptionSettingsRoute
import dev.purrsi.gram.core.navigation.VoiceChangerRoute
import dev.purrsi.gram.core.ui.component.LocalKeptDeletedLauncher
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
    keptViewModel: KeptMessagesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val keepDeleted by keptViewModel.keepDeleted.collectAsStateWithLifecycle()
    val keepEdits by keptViewModel.keepEdits.collectAsStateWithLifecycle()
    val keepViewOnce by keptViewModel.keepViewOnce.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    PremiumScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        onOpen = onOpen,
        keepDeleted = keepDeleted,
        keepEdits = keepEdits,
        keepViewOnce = keepViewOnce,
        onKeepDeletedChange = keptViewModel::setKeepDeleted,
        onKeepEditsChange = keptViewModel::setKeepEdits,
        onKeepViewOnceChange = keptViewModel::setKeepViewOnce,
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
    keepDeleted: Boolean = true,
    keepEdits: Boolean = true,
    keepViewOnce: Boolean = true,
    onKeepDeletedChange: (Boolean) -> Unit = {},
    onKeepEditsChange: (Boolean) -> Unit = {},
    onKeepViewOnceChange: (Boolean) -> Unit = {},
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
        PremiumKeptGroup(
            switches = KeptSwitches(keepDeleted = keepDeleted, keepEdits = keepEdits, keepViewOnce = keepViewOnce),
            onKeepDeletedChange = onKeepDeletedChange,
            onKeepEditsChange = onKeepEditsChange,
            onKeepViewOnceChange = onKeepViewOnceChange,
        )
        PremiumFreePagesGroup(onOpen = onOpen)
    }
}

/**
 * The three keeping switches «Purrsi Premium» shows: deleted messages, edit history (the owner's 2026-12-23
 * decisions) and view-once media (2026-12-24).
 */
private data class KeptSwitches(
    val keepDeleted: Boolean,
    val keepEdits: Boolean,
    val keepViewOnce: Boolean,
)

/**
 * Keeping what others delete and the edit history, on this phone only (the owner's 2026-12-23 free-Premium
 * decision): two real switches, and the page of kept deleted messages where the app provides one.
 */
@Composable
private fun PremiumKeptGroup(
    switches: KeptSwitches,
    onKeepDeletedChange: (Boolean) -> Unit,
    onKeepEditsChange: (Boolean) -> Unit,
    onKeepViewOnceChange: (Boolean) -> Unit,
) {
    val openKeptDeleted = LocalKeptDeletedLauncher.current
    SettingsGroup {
        item { shapes ->
            SwitchItem(
                title = stringResource(R.string.settings_premium_keep_deleted),
                summary = stringResource(R.string.settings_premium_keep_deleted_summary),
                checked = switches.keepDeleted,
                shapes = shapes,
                onCheckedChange = onKeepDeletedChange,
            )
        }
        item { shapes ->
            SwitchItem(
                title = stringResource(R.string.settings_premium_keep_edits),
                summary = stringResource(R.string.settings_premium_keep_edits_summary),
                checked = switches.keepEdits,
                shapes = shapes,
                onCheckedChange = onKeepEditsChange,
            )
        }
        item { shapes ->
            SwitchItem(
                title = stringResource(R.string.settings_premium_keep_view_once),
                summary = stringResource(R.string.settings_premium_keep_view_once_summary),
                checked = switches.keepViewOnce,
                shapes = shapes,
                onCheckedChange = onKeepViewOnceChange,
            )
        }
        if (openKeptDeleted != null) {
            item { shapes ->
                PageItem(
                    title = stringResource(R.string.settings_premium_kept_deleted),
                    summary = stringResource(R.string.settings_premium_kept_deleted_summary),
                    shapes = shapes,
                    onClick = openKeptDeleted,
                )
            }
        }
    }
}

/**
 * The free features this app already gives, each row opening its real page: voice to text on the device, the
 * passcode lock, privacy (typing status and the rest) and appearance — the everyday part of what Premium
 * sells elsewhere.
 */
@Composable
@Suppress("LongMethod") // One row per free page of the app, listed in the order the owner reads them.
private fun PremiumFreePagesGroup(onOpen: (route: Any) -> Unit) {
    SettingsGroup {
        item { shapes ->
            PageItem(
                title = stringResource(R.string.settings_premium_hidden_chats),
                summary = stringResource(R.string.settings_premium_hidden_chats_summary),
                shapes = shapes,
                onClick = { onOpen(HiddenChatsRoute) },
            )
        }
        item { shapes ->
            PageItem(
                title = stringResource(R.string.settings_premium_voice_changer),
                summary = stringResource(R.string.settings_premium_voice_changer_summary),
                shapes = shapes,
                onClick = { onOpen(VoiceChangerRoute) },
            )
        }
        item { shapes ->
            PageItem(
                title = stringResource(R.string.settings_premium_merge_parts),
                summary = stringResource(R.string.settings_premium_merge_parts_summary),
                shapes = shapes,
                onClick = { onOpen(MergeFilePartsRoute) },
            )
        }
        item { shapes ->
            PageItem(
                title = stringResource(R.string.settings_premium_channel_feed),
                summary = stringResource(R.string.settings_premium_channel_feed_summary),
                shapes = shapes,
                onClick = { onOpen(ChannelFeedRoute) },
            )
        }
        item { shapes ->
            PageItem(
                title = stringResource(R.string.settings_premium_message_effects),
                summary = stringResource(R.string.settings_premium_message_effects_summary),
                shapes = shapes,
                onClick = { onOpen(MessageEffectsRoute) },
            )
        }
        item { shapes ->
            PageItem(
                title = stringResource(R.string.settings_premium_quick_replies),
                summary = stringResource(R.string.settings_premium_quick_replies_summary),
                shapes = shapes,
                onClick = { onOpen(QuickRepliesRoute) },
            )
        }
        item { shapes ->
            PageItem(
                title = stringResource(R.string.settings_premium_streaks),
                summary = stringResource(R.string.settings_premium_streaks_summary),
                shapes = shapes,
                onClick = { onOpen(StreaksRoute) },
            )
        }
        item { shapes ->
            PageItem(
                title = stringResource(R.string.settings_premium_local_folders),
                summary = stringResource(R.string.settings_premium_local_folders_summary),
                shapes = shapes,
                onClick = { onOpen(LocalFoldersRoute) },
            )
        }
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
