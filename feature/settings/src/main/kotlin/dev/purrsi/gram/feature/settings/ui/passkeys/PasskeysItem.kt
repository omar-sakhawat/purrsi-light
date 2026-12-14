package dev.purrsi.gram.feature.settings.ui.passkeys

import androidx.compose.ui.res.stringResource
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.feature.settings.ui.PageItem
import dev.purrsi.gram.feature.settings.ui.SettingsGroupScope
import dev.purrsi.gram.core.ui.R as UiR

/** Privacy and security's "Passkeys" row, which opens the Passkeys page (`docs/adr/0037-passkeys.md`). */
internal fun SettingsGroupScope.passkeysItem(onClick: () -> Unit) =
    item { shapes ->
        PageItem(
            title = stringResource(R.string.settings_passkeys),
            summary = stringResource(R.string.settings_passkeys_summary),
            shapes = shapes,
            onClick = onClick,
        )
    }
