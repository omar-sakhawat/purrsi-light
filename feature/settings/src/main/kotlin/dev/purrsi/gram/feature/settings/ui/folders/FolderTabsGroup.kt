package dev.purrsi.gram.feature.settings.ui.folders

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.purrsi.gram.core.domain.repository.ChatListSettings
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.feature.settings.ui.SettingsListRowStyle
import dev.purrsi.gram.feature.settings.ui.SettingsSectionHeader
import dev.purrsi.gram.feature.settings.ui.SwitchItem
import dev.purrsi.gram.feature.settings.ui.settingsListRow
import kotlinx.collections.immutable.toImmutableList

private const val HEADER_TABS = "headerTabs"
private const val TAB_SWITCH = "tabSwitch"
private const val EDIT_BUTTON = "editFoldersButton"
private const val TAB_COUNTERS = "folderTabCounters"
private const val TAB_ROWS = 2
