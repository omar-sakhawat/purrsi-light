package dev.purrsi.gram.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.settings.R

/**
 * Privacy and security's "Remove tracking from links" (`REQUIREMENTS.md` FR-X8): a switch row, [checked] while links
 * lose their tracking parameters when sent and when opened. No icon, as the Privacy group's other rows have none.
 */
internal fun SettingsGroupScope.cleanLinksItem(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) = item(key = CLEAN_LINKS) { shapes ->
    SwitchItem(
        title = stringResource(R.string.settings_clean_links),
        summary = stringResource(R.string.settings_clean_links_summary),
        checked = checked,
        shapes = shapes,
        onCheckedChange = onCheckedChange,
    )
}

private const val CLEAN_LINKS = "clean_links"

@PurrsiPreviews
@Composable
private fun CleanLinksItemPreview() {
    PurrsiPreview {
        SettingsGroup(title = stringResource(R.string.settings_section_privacy)) {
            cleanLinksItem(checked = true, onCheckedChange = {})
        }
    }
}

@PurrsiPreviews
@Composable
private fun CleanLinksItemOffPreview() {
    PurrsiPreview {
        SettingsGroup(title = stringResource(R.string.settings_section_privacy)) {
            cleanLinksItem(checked = false, onCheckedChange = {})
        }
    }
}
