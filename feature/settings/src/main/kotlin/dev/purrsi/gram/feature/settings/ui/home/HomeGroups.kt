package dev.purrsi.gram.feature.settings.ui.home

import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.purrsi.gram.core.ui.component.LocalBookmarksLauncher
import dev.purrsi.gram.core.ui.component.SolidIconBadge
import dev.purrsi.gram.core.ui.theme.CategoryColors
import dev.purrsi.gram.core.ui.theme.SolidIconHue
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.feature.settings.ui.SettingsGroup
import dev.purrsi.gram.feature.settings.ui.SettingsListItem
import dev.purrsi.gram.feature.settings.ui.SettingsPage
import dev.purrsi.gram.feature.settings.ui.SettingsPageSelection
import dev.purrsi.gram.feature.settings.ui.settingsRowColors
import java.util.Locale

/**
 * Settings home's cards ([HomeGroups], `docs/DESIGN_SYSTEM.md` §13.9): one contiguous card per group of [HomeEntryRow]s
 * — no headings (Telegram 12.4 draws none) — each row's icon a solid Telegram hue square ([SolidIconBadge]), and a
 * footer where the group has one.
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
                    HomeEntryRow(entry, group.hue, shapes, rowState, onClick = { onOpen(entry.destination) })
                }
            }
        }
    }
}

/**
 * An entry's row: Material's segmented list item (two lines, at least 72 dp) in the group's contiguous card, its icon
 * a solid square of the entry's own Telegram hue ([HomeEntry.hue]) or [hue]'s (`primary` on the selected row), its
 * title and summary, and a value at its end in `labelLarge` `primary` where the entry has one (a bookmark count).
 */
@Composable
internal fun HomeEntryRow(
    entry: HomeEntry,
    hue: SolidIconHue,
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
    val leading = @Composable { EntryBadge(entry, entry.hue ?: hue, selected == true) }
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

/**
 * The entry's icon in a solid square of [hue]'s Telegram gradient, or on `primary` / `onPrimary` on the [selected] row.
 */
@Composable
private fun EntryBadge(
    entry: HomeEntry,
    hue: SolidIconHue,
    selected: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    SolidIconBadge(
        icon = painterResource(entry.icon),
        hue = hue,
        colors = if (selected) CategoryColors(colors.primary, colors.onPrimary) else null,
    )
}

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
