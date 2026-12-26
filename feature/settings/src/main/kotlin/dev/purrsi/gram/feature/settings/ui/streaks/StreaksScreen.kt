package dev.purrsi.gram.feature.settings.ui.streaks

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.ui.component.ConfirmationDialog
import dev.purrsi.gram.core.ui.text.errorMessage
import dev.purrsi.gram.core.ui.text.isDebuggable
import dev.purrsi.gram.core.ui.text.userContent
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.feature.settings.ui.SettingsGroup
import dev.purrsi.gram.feature.settings.ui.SettingsListItem
import dev.purrsi.gram.feature.settings.ui.SettingsLoading
import dev.purrsi.gram.feature.settings.ui.SettingsPageScaffold
import dev.purrsi.gram.feature.settings.ui.SettingsRow
import dev.purrsi.gram.feature.settings.ui.destructiveItemColors
import kotlinx.coroutines.launch

/** Hoists the account's local streaks and reports clear results. */
@Composable
internal fun StreaksRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StreaksViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val showErrorDetails = isDebuggable()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            val message =
                when (effect) {
                    StreaksEffect.WasCleared -> resources.getString(R.string.settings_streaks_cleared)
                    is StreaksEffect.ShowError -> errorMessage(resources, effect.error, showErrorDetails)
                }
            launch { snackbarHostState.showSnackbar(message) }
        }
    }
    StreaksScreen(state, viewModel::onEvent, onBack, modifier, snackbarHostState)
}

/**
 * Consecutive chat activity this phone observed, longest first. The page says explicitly that this is device-local,
 * leaves locked and secret chats out, and puts its destructive clear action behind confirmation.
 */
@Composable
internal fun StreaksScreen(
    state: StreaksUiState,
    onEvent: (StreaksEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    SettingsPageScaffold(
        title = stringResource(R.string.settings_streaks),
        onBack = onBack,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    ) {
        when {
            state.isLoading -> SettingsLoading(stringResource(R.string.settings_streaks_loading))
            state.rows.isEmpty() -> StreaksEmpty()
            else -> StreaksContent(state, onEvent)
        }
    }
    if (state.isClearDialogOpen) {
        ConfirmationDialog(
            title = stringResource(R.string.settings_streaks_clear_title),
            text = stringResource(R.string.settings_streaks_clear_text),
            confirm = stringResource(R.string.settings_streaks_clear_confirm),
            onConfirm = { onEvent(StreaksEvent.ConfirmClear) },
            onDismiss = { onEvent(StreaksEvent.DismissClear) },
        )
    }
}

@Composable
private fun StreaksEmpty() {
    SettingsGroup(footer = stringResource(R.string.settings_streaks_privacy_footer)) {
        item {
            SettingsRow(
                title = stringResource(R.string.settings_streaks_empty_title),
                supportingContent = { Text(stringResource(R.string.settings_streaks_empty_body)) },
                shapes = it,
            )
        }
    }
}

@Composable
private fun StreaksContent(
    state: StreaksUiState,
    onEvent: (StreaksEvent) -> Unit,
) {
    SettingsGroup(
        title = stringResource(R.string.settings_streaks_active),
        footer = stringResource(R.string.settings_streaks_privacy_footer),
    ) {
        state.rows.forEach { row ->
            item(key = row.chatId) { shapes ->
                SettingsListItem(
                    shapes = shapes,
                    supportingContent = {
                        Text(
                            stringResource(
                                if (row.isActiveToday) {
                                    R.string.settings_streaks_active_today
                                } else {
                                    R.string.settings_streaks_active_yesterday
                                },
                            ),
                        )
                    },
                    trailingContent = {
                        Text(
                            pluralStringResource(R.plurals.settings_streaks_days, row.days, row.days),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    },
                ) {
                    Text(row.title, style = MaterialTheme.typography.titleMedium.userContent)
                }
            }
        }
    }
    SettingsGroup {
        item { shapes ->
            SettingsRow(
                title = stringResource(R.string.settings_streaks_clear),
                shapes = shapes,
                onClick = { onEvent(StreaksEvent.Clear) },
                enabled = !state.isClearing,
                colors = destructiveItemColors(),
            )
        }
    }
}
