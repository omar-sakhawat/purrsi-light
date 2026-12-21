package dev.purrsi.gram.feature.settings.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import dev.purrsi.gram.core.domain.model.AppearanceSettings
import dev.purrsi.gram.core.domain.model.Contrast
import dev.purrsi.gram.core.domain.model.GroupBubbles
import dev.purrsi.gram.core.ui.theme.isDark
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.core.ui.theme.themeColorScheme
import dev.purrsi.gram.feature.settings.R
import kotlinx.collections.immutable.persistentListOf

// The Appearance page's groups (docs/DESIGN_SYSTEM.md §13.10, owner decision 2026-11-19): only how the app and its
// chats look; how chats behave is on the Chats page.

/**
 * The page's groups, in Telegram 12.4's Chat Settings order (owner decision 2026-12-16, phase 5: the old Chat
 * appearance page merged into this one, as Telegram keeps them on one page): the sample conversation ([ChatPreview])
 * over the wallpaper row ([ChatWallpaperItem]); "Messages" with text-size and bubble-corner sliders
 * ([TextSizeSegment], [BubbleCornersSegment]), "Color theme" with every theme as a chip in a row that scrolls
 * sideways ([ColorThemeRow]) and the contrast; "Light and dark" with the three modes as cards ([ThemeModeCards]) and
 * AMOLED black; "Chat list" ([ChatListGroup]); and "Chats" with the group bubbles, the chat header and Shouts.
 */
@Suppress("LongMethod") // This page declares its settings groups in the same order they are read.
@Composable
internal fun AppearanceContent(
    state: AppearanceUiState.Content,
    onEvent: (AppearanceEvent) -> Unit,
    pages: AppearancePages,
    wallpaperSchemes: WallpaperSchemes?,
    systemContrast: Contrast?,
) {
    val settings = state.settings
    SettingsGroup {
        item { shapes -> SettingsSegment(shapes) { ChatPreview(Modifier.clip(shapes.shape)) } }
        item { shapes ->
            ChatWallpaperItem(settings.chat.wallpaper, state.wallpapers, shapes, pages.onOpenWallpaper)
        }
    }
    SettingsGroup(title = stringResource(R.string.settings_chat_section_messages)) {
        item { shapes ->
            TextSizeSegment(settings.chat.textScale, shapes) { onEvent(AppearanceEvent.SetTextScale(it)) }
        }
        item { shapes ->
            BubbleCornersSegment(settings.chat.bubbleCorners, shapes) { onEvent(AppearanceEvent.SetBubbleCorners(it)) }
        }
    }
    SettingsGroup(title = stringResource(R.string.settings_section_colors)) {
        item { shapes ->
            ColorThemeRow(settings, wallpaperSchemes, shapes, pages.onOpenColorTheme) {
                onEvent(AppearanceEvent.SetColorTheme(it))
            }
        }
        item { shapes ->
            ContrastItem(
                contrast = systemContrast ?: settings.contrast,
                followsSystem = systemContrast != null,
                fallbackTheme =
                    ColorThemeOption.Palette(settings.palette).takeIf {
                        wallpaperSchemes != null && settings.dynamicColor && settings.contrast != Contrast.Standard
                    },
                shapes = shapes,
                onSelect = { onEvent(AppearanceEvent.SetContrast(it)) },
            )
        }
    }
    SettingsGroup(title = stringResource(R.string.settings_section_light_dark)) {
        item { shapes ->
            SettingsSegment(shapes) {
                ThemeModeCards(settings, wallpaperSchemes) { onEvent(AppearanceEvent.SetThemeMode(it)) }
            }
        }
        item { shapes ->
            SwitchItem(
                title = stringResource(R.string.settings_amoled),
                summary = stringResource(R.string.settings_amoled_summary),
                checked = settings.amoled,
                shapes = shapes,
                onCheckedChange = { onEvent(AppearanceEvent.SetAmoled(it)) },
            )
        }
    }
    ChatListGroup(state.chatList, onEvent)
    SettingsGroup(title = stringResource(R.string.settings_section_chats)) {
        item { shapes ->
            GroupBubblesSegment(settings.chat.groupBubbles, shapes) { onEvent(AppearanceEvent.SetGroupBubbles(it)) }
        }
        item { shapes ->
            ChatHeaderSegment(settings.chat.headerStyle, shapes) { onEvent(AppearanceEvent.SetChatHeaderStyle(it)) }
        }
        item { shapes -> ShoutsItem(settings.chat.shouts, shapes) { onEvent(AppearanceEvent.SetShouts(it)) } }
    }
    // The InstaView shell (docs/INSTAVIEW.md): the whole app dressed as the photo-sharing client, kept as its own
    // setting beside the look's so turning it off brings the usual UI back at once.
    SettingsGroup {
        item { shapes ->
            SwitchItem(
                title = stringResource(R.string.settings_instaview),
                summary = stringResource(R.string.settings_instaview_summary),
                checked = state.instaView,
                shapes = shapes,
                onCheckedChange = { onEvent(AppearanceEvent.SetInstaView(it)) },
            )
        }
    }
}

/** "Reset" at the end of the page's top bar: a tonal button, with Undo in its snackbar. */
@Composable
internal fun ResetAppearanceButton(onClick: () -> Unit) {
    FilledTonalButton(onClick = onClick, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(R.string.settings_appearance_reset))
    }
}

/**
 * The color themes as chips ([ThemeChip]) in a row that scrolls sideways, the wallpaper's colors first where the
 * device offers them, the chosen one morphed into a cookie; below them the chosen theme's name in the emphasized
 * weight, whether the wallpaper's colors are on, and "All themes", which opens the Theme page with its preview.
 */
@Composable
private fun ColorThemeRow(
    settings: AppearanceSettings,
    wallpaperSchemes: WallpaperSchemes?,
    shapes: ListItemShapes,
    onOpenThemes: () -> Unit,
    onSelect: (ColorThemeOption) -> Unit,
) {
    val selected = settings.colorTheme(wallpaperAvailable = wallpaperSchemes != null)
    val dark = settings.themeMode.isDark()
    val spacing = MaterialTheme.spacing
    SettingsSegment(shapes) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .selectableGroup()
                    .padding(start = spacing.large, end = spacing.large, top = spacing.large),
            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            if (wallpaperSchemes != null) {
                ThemeChip(
                    scheme = if (dark) wallpaperSchemes.dark else wallpaperSchemes.light,
                    name = ColorThemeOption.Wallpaper.name(),
                    selected = selected == ColorThemeOption.Wallpaper,
                    onClick = { onSelect(ColorThemeOption.Wallpaper) },
                )
            }
            ThemePalettes.forEach { palette ->
                val option = ColorThemeOption.Palette(palette)
                ThemeChip(
                    scheme = themeColorScheme(palette, dark, Contrast.Standard),
                    name = option.name(),
                    selected = selected == option,
                    onClick = { onSelect(option) },
                )
            }
        }
        ColorThemeCaption(selected, wallpaperAvailable = wallpaperSchemes != null, onOpenThemes)
    }
}

/**
 * Below the chips: the chosen theme's name in the emphasized weight, whether the wallpaper's colors are on, and
 * "All themes".
 */
@Composable
private fun ColorThemeCaption(
    selected: ColorThemeOption,
    wallpaperAvailable: Boolean,
    onOpenThemes: () -> Unit,
) {
    val spacing = MaterialTheme.spacing
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = spacing.large, end = spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val name = selected.name()
        val status =
            when {
                !wallpaperAvailable || selected == ColorThemeOption.ChatWallpaper -> null
                selected == ColorThemeOption.Wallpaper -> stringResource(R.string.settings_wallpaper_colors_on)
                else -> stringResource(R.string.settings_wallpaper_colors_off)
            }
        Text(
            text =
                buildAnnotatedString {
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface)) {
                        withStyle(MaterialTheme.typography.bodyMediumEmphasized.toSpanStyle()) { append(name) }
                    }
                    if (status != null) append(stringResource(R.string.settings_color_theme_status, status))
                },
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        TextButton(onClick = onOpenThemes, shapes = ButtonDefaults.shapes()) {
            Text(stringResource(R.string.settings_color_theme_all))
        }
    }
}

/**
 * "Group bubbles" (§13.6) in one segment: its name over what the chosen option does, then Default, Tinted and Vibrant
 * as a connected button group ([ChoiceRow]).
 */
@Composable
private fun GroupBubblesSegment(
    selected: GroupBubbles,
    shapes: ListItemShapes,
    onSelect: (GroupBubbles) -> Unit,
) {
    SettingsSegment(shapes) {
        SettingsListItem(
            shapes = shapes,
            supportingContent = { Text(stringResource(selected.summaryRes())) },
            colors = nestedItemColors(),
        ) {
            Text(stringResource(R.string.settings_group_bubbles))
        }
        ChoiceRow(
            options = GroupBubbleOptions,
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

private val GroupBubbleOptions = persistentListOf(GroupBubbles.Default, GroupBubbles.Tinted, GroupBubbles.Vibrant)

private fun GroupBubbles.labelRes(): Int =
    when (this) {
        GroupBubbles.Default -> R.string.settings_group_bubbles_default
        GroupBubbles.Tinted -> R.string.settings_group_bubbles_tinted
        GroupBubbles.Vibrant -> R.string.settings_group_bubbles_vivid
    }

private fun GroupBubbles.summaryRes(): Int =
    when (this) {
        GroupBubbles.Default -> R.string.settings_group_bubbles_default_summary

        GroupBubbles.Tinted -> R.string.settings_group_bubbles_tinted_summary

        // Kept under the old key, so the translations of "Vivid" stay.
        GroupBubbles.Vibrant -> R.string.settings_group_bubbles_vivid_summary
    }
