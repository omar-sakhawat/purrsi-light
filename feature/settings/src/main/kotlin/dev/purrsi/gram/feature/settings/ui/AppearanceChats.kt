package dev.purrsi.gram.feature.settings.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.purrsi.gram.core.domain.model.AccountWallpapers
import dev.purrsi.gram.core.domain.model.ChatHeaderStyle
import dev.purrsi.gram.core.domain.model.ChatWallpaper
import dev.purrsi.gram.core.domain.repository.ChatListSettings
import dev.purrsi.gram.core.ui.theme.isDarkTheme
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R
import kotlinx.collections.immutable.persistentListOf


/**
 * The "Chat list" group, how the list looks: "Chat type icons", the symbols before a group's or channel's name
 * (`docs/DESIGN_SYSTEM.md` §13.3), and "Show stories", whether the story rings show above the chats (they load only
 * then). The folder tabs' settings are on Chat folders.
 */
@Composable
internal fun ChatListGroup(
    chatList: ChatListSettings,
    onEvent: (AppearanceEvent) -> Unit,
) {
    SettingsGroup(title = stringResource(R.string.settings_section_chat_list)) {
        item { shapes ->
            SwitchItem(
                title = stringResource(R.string.settings_chat_type_icons),
                summary = stringResource(R.string.settings_chat_type_icons_summary),
                checked = chatList.showChatTypeIcons,
                shapes = shapes,
                onCheckedChange = { onEvent(AppearanceEvent.SetShowChatTypeIcons(it)) },
            )
        }
        item { shapes ->
            SwitchItem(
                title = stringResource(R.string.settings_show_stories),
                summary = stringResource(R.string.settings_show_stories_summary),
                checked = chatList.showStories,
                shapes = shapes,
                onCheckedChange = { onEvent(AppearanceEvent.SetShowStories(it)) },
            )
        }
    }
}

/**
 * The row that opens the account's wallpaper page (ADR 0041), so it is found without going through Chat appearance:
 * "Chat wallpaper" over what conversations show in the theme the page is in, as Chat appearance's "Wallpaper" row.
 */
@Composable
internal fun ChatWallpaperItem(
    themeColor: ChatWallpaper,
    wallpapers: AccountWallpapers,
    shapes: ListItemShapes,
    onClick: () -> Unit,
) {
    SettingsRow(
        title = stringResource(R.string.settings_chat_wallpaper_row),
        shapes = shapes,
        supportingContent = { Text(wallpaperSummary(themeColor, wallpapers.forTheme(isDarkTheme()))) },
        onClick = onClick,
    )
}

/**
 * "Chat header" (`docs/DESIGN_SYSTEM.md` §13.5) in one segment as "Group bubbles": its name over what the chosen style
 * shows, then Compact and Detailed as a connected button group ([ChoiceRow]).
 */
@Composable
internal fun ChatHeaderSegment(
    selected: ChatHeaderStyle,
    shapes: ListItemShapes,
    onSelect: (ChatHeaderStyle) -> Unit,
) {
    SettingsSegment(shapes) {
        SettingsListItem(
            shapes = shapes,
            supportingContent = { Text(stringResource(selected.summaryRes())) },
            colors = nestedItemColors(),
        ) {
            Text(stringResource(R.string.settings_chat_header))
        }
        ChoiceRow(
            options = ChatHeaderOptions,
            selected = selected,
            label = { stringResource(it.labelRes()) },
            onSelect = onSelect,
            contentPadding =
                PaddingValues(
                    start = MaterialTheme.spacing.large,
                    end = MaterialTheme.spacing.large,
                    bottom = MaterialTheme.spacing.large,
                ),
        )
    }
}

private val ChatHeaderOptions = persistentListOf(ChatHeaderStyle.Compact, ChatHeaderStyle.Detailed)

private fun ChatHeaderStyle.labelRes(): Int =
    when (this) {
        ChatHeaderStyle.Compact -> R.string.settings_chat_header_compact
        ChatHeaderStyle.Detailed -> R.string.settings_chat_header_detailed
    }

private fun ChatHeaderStyle.summaryRes(): Int =
    when (this) {
        ChatHeaderStyle.Compact -> R.string.settings_chat_header_compact_summary
        ChatHeaderStyle.Detailed -> R.string.settings_chat_header_detailed_summary
    }
