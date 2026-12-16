package dev.purrsi.gram.feature.settings.ui.home

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.purrsi.gram.core.ui.component.CategoryIconBadge
import dev.purrsi.gram.core.ui.component.LocalBookmarksLauncher
import dev.purrsi.gram.core.ui.theme.CategoryColors
import dev.purrsi.gram.core.ui.theme.CategoryHue
import dev.purrsi.gram.core.ui.theme.purrsiColors
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.feature.settings.ui.SettingsGroup
import dev.purrsi.gram.feature.settings.ui.SettingsListItem
import dev.purrsi.gram.feature.settings.ui.SettingsPage
import dev.purrsi.gram.feature.settings.ui.SettingsPageSelection
import dev.purrsi.gram.feature.settings.ui.settingsRowColors
import java.util.Locale

/**
 * Settings home's cards ([HomeGroups], `docs/DESIGN_SYSTEM.md` §13.9): segmented rows ([HomeEntryRow]) under a
 * `titleSmallEmphasized` `primary` header where the group has one — Settings home's cards have none, as Telegram
 * 12.4's do not (phase 4) — with each row's icon a rounded square in its own Telegram hue, and a footer where the
 * group has one.
 * Account is left out where there is no account to edit, Bookmarks where the app does not provide its page, and a
 * group without a row is not shown.
 */
@Composable
internal fun SettingsHomeGroups(
    summaries: SettingsHomeSummaries,
    onOpen: (HomeDestination) -> Unit,
    selection: SettingsPageSelection?,
    hasAccount: Boolean = true,
    groups: List<HomeGroup> = HomeGroups,
) {
    val hasBookmarks = LocalBookmarksLauncher.current != null
    val rowState = HomeRowState(summaries, selection)
    groups.forEach { group ->
        val entries =
            group.entries.filter { entry ->
                (hasAccount || entry.destination != HomeDestination.Page(SettingsPage.EditProfile)) &&
                    (hasBookmarks || entry.destination != HomeDestination.Bookmarks)
            }
        if (entries.isEmpty()) return@forEach
        SettingsGroup(
            title = group.title?.let { stringResource(it) },
            footer = group.footer?.let { stringResource(it) },
        ) {
            entries.forEach { entry ->
                item(key = entry.title) { shapes ->
                    HomeEntryRow(entry, group.category, shapes, rowState, onClick = { onOpen(entry.destination) })
                }
            }
        }
    }
}

/**
 * An entry's row: Material's segmented list item (two lines, at least 72 dp), its icon in a rounded square of the
 * entry's own hue ([HomeEntry.category]) or [category]'s (`primary` on the selected row), its title and summary, and
 * a value at its end in `labelLarge` `primary` where the entry has one (a bookmark count).
 */
@Composable
internal fun HomeEntryRow(
    entry: HomeEntry,
    category: CategoryHue,
    shapes: ListItemShapes,
    state: HomeRowState,
    onClick: () -> Unit,
) {
    val summaries = state.summaries
    val selection = state.selection
    val value = entryValue(entry, summaries)
    val summary = entrySummary(entry, summaries)
    val page = (entry.destination as? HomeDestination.Page)?.page
    val selected = selection?.let { page != null && it.openPage == page }
    val leading = @Composable { EntryBadge(entry, entry.category ?: category, selected == true) }
    val trailing: (@Composable () -> Unit)? =
        value?.let {
            {
                Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            }
        }
    if (selected != null) {
        SettingsListItem(
            selected = selected,
            onClick = onClick,
            shapes = shapes,
            leadingContent = leading,
            trailingContent = trailing,
            supportingContent = { Text(summary) },
            colors = settingsRowColors(),
        ) { Text(stringResource(entry.title)) }
    } else {
        SettingsListItem(
            onClick = onClick,
            shapes = shapes,
            leadingContent = leading,
            trailingContent = trailing,
            supportingContent = { Text(summary) },
            colors = settingsRowColors(),
        ) { Text(stringResource(entry.title)) }
    }
}

/** The entry's icon in a rounded square of [category]'s color, or `primary` / `onPrimary` on the [selected] row. */
@Composable
private fun EntryBadge(
    entry: HomeEntry,
    category: CategoryHue,
    selected: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    CategoryIconBadge(
        icon = painterResource(entry.icon),
        colors =
            if (selected) {
                CategoryColors(colors.primary, colors.onPrimary)
            } else {
                MaterialTheme.purrsiColors.categories[category]
            },
        shape = RoundedCornerShape(ICON_CORNER_RADIUS),
    )
}

/** The row icon's corner radius: 10 dp on its 40 dp square, as Telegram's settings rows draw it (phase 4). */
private val ICON_CORNER_RADIUS: Dp = 10.dp

/**
 * The line under a row's title: Telegram's own for Language, where the current language stands in for a summary, as
 * "English" does on its Settings (phase 4); Reminders' how many are still to come; the entry's summary otherwise.
 */
@Composable
private fun entrySummary(
    entry: HomeEntry,
    summaries: SettingsHomeSummaries,
): String {
    val reminders = summaries.upcomingReminders
    val resources = LocalResources.current
    return when {
        entry.destination == HomeDestination.Page(SettingsPage.Language) -> {
            val tag = summaries.languageTag
            if (tag == null) {
                stringResource(R.string.settings_language_system)
            } else {
                val locale = Locale.forLanguageTag(tag)
                locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) }
            }
        }

        entry.destination == HomeDestination.Page(SettingsPage.Reminders) && reminders != null && reminders > 0 -> {
            resources.getQuantityString(R.plurals.settings_reminders_upcoming, reminders, reminders.toString())
        }

        else -> {
            stringResource(entry.summary)
        }
    }
}

/** The value at a row's end: how many bookmarks are saved, where that row has one. */
@Composable
private fun entryValue(
    entry: HomeEntry,
    summaries: SettingsHomeSummaries,
): String? =
    summaries.bookmarkCount
        ?.takeIf { it > 0 && entry.destination == HomeDestination.Bookmarks }
        ?.toString()
