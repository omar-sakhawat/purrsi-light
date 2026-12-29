package dev.purrsi.gram.feature.settings.ui.home

import android.content.res.Resources
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import dev.purrsi.gram.core.ui.theme.SolidIconHue
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.feature.settings.ui.OtherAccountUiModel
import dev.purrsi.gram.feature.settings.ui.SettingsPage
import dev.purrsi.gram.feature.settings.ui.SettingsPageSelection
import dev.purrsi.gram.feature.settings.ui.SettingsSubPage
import kotlinx.collections.immutable.ImmutableList
import java.text.Normalizer
import java.util.Locale
import dev.purrsi.gram.core.ui.R as UiR

// The one registry of Settings home's entries (docs/DESIGN_SYSTEM.md §13.9): its groups and
// what settings search finds.

/** Where an entry of Settings home leads: a settings page, or a page of another feature. */
internal sealed interface HomeDestination {
    data class Page(
        val page: SettingsPage,
    ) : HomeDestination

    /** The Bookmarks page (`:feature:chat`, `LocalBookmarksLauncher`), a tool of On this phone. */
    data object Bookmarks : HomeDestination

    /** A page above a page of Settings home, opened with that page below it (settings search only). */
    data class SubPage(
        val subPage: SettingsSubPage,
    ) : HomeDestination
}

/** An entry: where it leads ([destination]), its [title], [summary], [icon] and its row's [hue]. */
internal class HomeEntry(
    val destination: HomeDestination,
    @param:StringRes val title: Int,
    @param:StringRes val summary: Int,
    @param:DrawableRes val icon: Int,
    /** The hue of this row's icon square, or of its group's ([HomeGroup.hue]) where it has none of its own. */
    val hue: SolidIconHue? = null,
)

/**
 * A group of entries: one contiguous card ([SettingsGroup]), no heading on Settings home's cards (Telegram 12.4
 * draws none), with the rows' icons in solid gradient squares of their own Telegram hue (`SolidIconHue`,
 * `docs/DESIGN_SYSTEM.md` §13.9) or of its own [hue] where a row has none, and a [footer] where the group has one.
 */
internal class HomeGroup(
    @param:StringRes val title: Int?,
    val entries: List<HomeEntry>,
    val hue: SolidIconHue,
    @param:StringRes val footer: Int? = null,
)

/**
 * The color of [entry]'s icon square: its own hue where it has one, or of its parent page's group on Settings home
 * (settings search); blue for the QR code, which is in no group.
 */
internal fun homeHue(entry: HomeEntry): SolidIconHue {
    entry.hue?.let { return it }
    val destination =
        (entry.destination as? HomeDestination.SubPage)?.let { HomeDestination.Page(it.subPage.parent) }
            ?: entry.destination
    return HomeGroups.firstOrNull { group -> group.entries.any { it.destination == destination } }?.hue
        ?: SolidIconHue.Blue
}

internal fun page(
    page: SettingsPage,
    @StringRes title: Int,
    @StringRes summary: Int,
    @DrawableRes icon: Int,
    hue: SolidIconHue? = null,
) = HomeEntry(HomeDestination.Page(page), title, summary, icon, hue)

/**
 * Settings home's cards as Telegram 12.4 draws them (owner decisions of 2026-12-16 and 2026-12-16, phase 5): no
 * headings, the first card holding Telegram's own Settings rows in Telegram's order — Account, Chat Settings, Privacy
 * and Security, Notifications, Data and Storage, Chat Folders, Devices, Power Saving and Language, each on Telegram's
 * own icon hue (`IconBackgroundColors`: blue, orange, green, red, blue deep, blue alt, cyan, orange deep, purple) — and
 * a second card for the rest of this app's pages: how chats behave, stickers, the tools that keep what they hold on the
 * device (Reminders, chat streaks, Bookmarks, Focus, Keyword alerts, Backup; owner decision 2026-11-15, board 29g),
 * and About.
 */
internal val HomeGroups: List<HomeGroup> =
    listOf(
        HomeGroup(
            title = null,
            hue = SolidIconHue.Blue,
            entries =
                listOf(
                    page(
                        SettingsPage.EditProfile,
                        R.string.settings_home_account,
                        R.string.settings_home_account_summary,
                        UiR.drawable.ic_person_filled,
                        SolidIconHue.Blue,
                    ),
                    page(
                        SettingsPage.Appearance,
                        R.string.settings_appearance,
                        R.string.settings_appearance_summary,
                        UiR.drawable.ic_palette_filled,
                        SolidIconHue.Orange,
                    ),
                    page(
                        SettingsPage.PrivacySecurity,
                        R.string.settings_privacy_security,
                        R.string.settings_privacy_security_summary,
                        UiR.drawable.ic_shield_filled,
                        SolidIconHue.Green,
                    ),
                    page(
                        SettingsPage.Notifications,
                        R.string.settings_notifications,
                        R.string.settings_notifications_summary,
                        UiR.drawable.ic_notifications_filled,
                        SolidIconHue.Red,
                    ),
                    page(
                        SettingsPage.DataStorage,
                        R.string.settings_data_storage,
                        R.string.settings_data_storage_summary,
                        R.drawable.ic_storage,
                        SolidIconHue.BlueDeep,
                    ),
                    page(
                        SettingsPage.ChatFolders,
                        R.string.settings_chat_folders,
                        R.string.settings_chat_folders_summary,
                        UiR.drawable.ic_folder_filled,
                        SolidIconHue.BlueAlt,
                    ),
                    page(
                        SettingsPage.ActiveSessions,
                        R.string.settings_active_sessions,
                        R.string.settings_home_devices_summary,
                        R.drawable.ic_devices_filled,
                        SolidIconHue.Cyan,
                    ),
                    page(
                        SettingsPage.PowerSaving,
                        R.string.settings_power_saving,
                        R.string.settings_power_saving_summary,
                        R.drawable.ic_energy_savings_leaf_filled,
                        SolidIconHue.OrangeDeep,
                    ),
                    page(
                        SettingsPage.Language,
                        R.string.settings_language,
                        R.string.settings_language_summary,
                        R.drawable.ic_language,
                        SolidIconHue.Purple,
                    ),
                ),
        ),
        HomeGroup(
            title = null,
            hue = SolidIconHue.Blue,
            entries =
                listOf(
                    page(
                        SettingsPage.Chats,
                        R.string.settings_chats,
                        R.string.settings_chats_summary,
                        UiR.drawable.ic_chat_filled,
                        SolidIconHue.Cyan,
                    ),
                    page(
                        SettingsPage.Stickers,
                        R.string.settings_home_stickers_emoji,
                        R.string.settings_stickers_summary,
                        UiR.drawable.ic_mood_filled,
                        SolidIconHue.Purple,
                    ),
                    page(
                        SettingsPage.Reminders,
                        R.string.settings_reminders,
                        R.string.settings_reminders_summary,
                        UiR.drawable.ic_alarm_filled,
                        SolidIconHue.Orange,
                    ),
                    page(
                        SettingsPage.Streaks,
                        R.string.settings_streaks,
                        R.string.settings_streaks_summary,
                        UiR.drawable.ic_bar_chart,
                        SolidIconHue.Red,
                    ),
                    HomeEntry(
                        HomeDestination.Bookmarks,
                        R.string.settings_bookmarks,
                        R.string.settings_bookmarks_summary,
                        UiR.drawable.ic_bookmark_filled,
                        SolidIconHue.BlueDeep,
                    ),
                    page(
                        SettingsPage.Focus,
                        R.string.settings_focus,
                        R.string.settings_focus_summary,
                        UiR.drawable.ic_notifications_off_filled,
                        SolidIconHue.Gray,
                    ),
                    page(
                        SettingsPage.KeywordAlerts,
                        R.string.settings_keyword_alerts,
                        R.string.settings_keyword_alerts_summary,
                        UiR.drawable.ic_notifications_filled,
                        SolidIconHue.Red,
                    ),
                    page(
                        SettingsPage.Backup,
                        R.string.settings_backup,
                        R.string.settings_backup_summary,
                        UiR.drawable.ic_settings_backup_restore,
                        SolidIconHue.Green,
                    ),
                    page(
                        SettingsPage.About,
                        R.string.settings_about,
                        R.string.settings_about_summary,
                        R.drawable.ic_info_filled,
                        SolidIconHue.Gray,
                    ),
                ),
        ),
    )

/**
 * The entries of [entries] whose title or summary holds every word of [query], ignoring case and accents, in their
 * order; none for a blank query. [available] leaves out what this window cannot open (Bookmarks without its page).
 */
internal fun searchEntries(
    entries: List<HomeEntry>,
    query: String,
    resources: Resources,
    locale: Locale,
    available: (HomeEntry) -> Boolean = { true },
): List<HomeEntry> {
    val words = normalized(query, locale).split(WHITESPACE).filter { it.isNotEmpty() }
    if (words.isEmpty()) return emptyList()
    return entries.filter { entry ->
        val text = resources.getString(entry.title) + " " + resources.getString(entry.summary)
        available(entry) && normalized(text, locale).let { normalizedText -> words.all { it in normalizedText } }
    }
}

private fun normalized(
    text: String,
    locale: Locale,
): String =
    Normalizer
        .normalize(text, Normalizer.Form.NFD)
        .replace(COMBINING_MARKS, "")
        .lowercase(locale)

private val COMBINING_MARKS = Regex("\\p{Mn}+")
private val WHITESPACE = Regex("\\s+")

/** What the Accounts card offers: the device's other accounts, and "Add account" while [canAdd]. */
internal class AccountSwitcher(
    val accounts: ImmutableList<OtherAccountUiModel>,
    val canAdd: Boolean,
    val onSwitch: (slot: Int) -> Unit,
    val onAdd: () -> Unit,
)

/** What every row of the home shows besides its entry: the values beside rows, and the page open beside the list. */
internal class HomeRowState(
    val summaries: SettingsHomeSummaries,
    val selection: SettingsPageSelection?,
)
