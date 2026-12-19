package dev.purrsi.gram.feature.settings.ui.folders

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.purrsi.gram.core.domain.repository.ChatListSettings
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.feature.settings.ui.SettingsListRowStyle
import dev.purrsi.gram.feature.settings.ui.SettingsSectionHeader
import dev.purrsi.gram.feature.settings.ui.SwitchItem
import dev.purrsi.gram.feature.settings.ui.settingsListRow

/**
 * The "Folder tabs" group of the Chat folders page (owner decision 2026-11-19, moved from Appearance with the keys
 * they had): what each tab shows ("Folder tabs", owner decision 2026-11-08), whether the tabs end in "Edit folders"
 * ("Edit folders button", owner decision 2026-11-07), and whether they show their unread counts ("Unread counters",
 * `REQUIREMENTS.md` FR-X10).
 */
internal fun LazyListScope.folderTabs(
    tabs: ChatListSettings,
    style: SettingsListRowStyle,
    onEvent: (ChatFoldersEvent) -> Unit,
) {
    item(key = HEADER_TABS, contentType = HEADER_TABS) {
        SettingsSectionHeader(
            stringResource(R.string.settings_chat_folders_section_tabs),
            // A group's distance from the one above it, less the gap every item keeps.
            Modifier
                .settingsListRow(this, style)
                .padding(top = MaterialTheme.spacing.extraLarge - ListItemDefaults.SegmentedGap),
        )
    }
    item(key = EDIT_BUTTON, contentType = TAB_SWITCH) {
        SwitchItem(
            title = stringResource(R.string.settings_edit_folders_button),
            summary = stringResource(R.string.settings_edit_folders_button_summary),
            checked = tabs.showEditFoldersButton,
            shapes = ListItemDefaults.segmentedShapes(0, TAB_ROWS),
            modifier = Modifier.settingsListRow(this, style),
            onCheckedChange = { onEvent(ChatFoldersEvent.SetShowEditFoldersButton(it)) },
        )
    }
    item(key = TAB_COUNTERS, contentType = TAB_SWITCH) {
        SwitchItem(
            title = stringResource(R.string.settings_folder_tab_counters),
            summary = stringResource(R.string.settings_folder_tab_counters_summary),
            checked = tabs.showFolderTabCounters,
            shapes = ListItemDefaults.segmentedShapes(TAB_ROWS - 1, TAB_ROWS),
            modifier = Modifier.settingsListRow(this, style),
            onCheckedChange = { onEvent(ChatFoldersEvent.SetShowFolderTabCounters(it)) },
        )
    }
}

private const val HEADER_TABS = "headerTabs"
private const val TAB_SWITCH = "tabSwitch"
private const val EDIT_BUTTON = "editFoldersButton"
private const val TAB_COUNTERS = "folderTabCounters"
private const val TAB_ROWS = 2
