package dev.purrsi.gram.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.feature.settings.ui.network.DataOptionsEvent
import dev.purrsi.gram.feature.settings.ui.network.DataOptionsUiState

/**
 * The «Purrsi Premium» unlocks on the Privacy page (owner 2026-12-23: every Premium feature free where the library
 * allows it): showing sensitive content everywhere and lifting this system's restrictions — Telegram's own writable
 * options (`docs/TDLIB.md`), asked for by the account like any other setting.
 */
@Composable
internal fun PremiumOptionsGroup(
    options: DataOptionsUiState,
    onEvent: (DataOptionsEvent) -> Unit,
) {
    SettingsGroup {
        item { shapes ->
            SwitchItem(
                title = stringResource(R.string.settings_premium_sensitive),
                summary = stringResource(R.string.settings_premium_sensitive_summary),
                checked = options.showsSensitiveContent == true,
                shapes = shapes,
                onCheckedChange = { onEvent(DataOptionsEvent.SetShowsSensitiveContent(it)) },
            )
        }
        item { shapes ->
            SwitchItem(
                title = stringResource(R.string.settings_premium_platform),
                summary = stringResource(R.string.settings_premium_platform_summary),
                checked = options.ignoresPlatformRestrictions == true,
                shapes = shapes,
                onCheckedChange = { onEvent(DataOptionsEvent.SetIgnoresPlatformRestrictions(it)) },
            )
        }
    }
}
