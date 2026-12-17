package dev.purrsi.gram.feature.settings.ui

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.component.LocalIsDemo
import dev.purrsi.gram.feature.settings.ui.home.AccountCard
import dev.purrsi.gram.feature.settings.ui.home.AccountSwitcher
import dev.purrsi.gram.feature.settings.ui.home.AccountsCard
import dev.purrsi.gram.feature.settings.ui.home.FrozenAccountBanner
import dev.purrsi.gram.feature.settings.ui.home.HomeDestination
import dev.purrsi.gram.feature.settings.ui.home.SettingsHomeGroups
import dev.purrsi.gram.feature.settings.ui.home.SettingsHomeSummaries

// What Settings home shows (SettingsScreen, docs/DESIGN_SYSTEM.md §13.9).

/**
 * Settings home (`docs/DESIGN_SYSTEM.md` §13.9; Telegram 12.4's layout, phase 5): while Telegram keeps the account
 * frozen, its notice ([FrozenAccountBanner]); the account's header on the page's own background ([AccountCard]); the
 * Accounts card ([AccountsCard]) where there are other accounts to switch to or one to add; then the cards of
 * [SettingsHomeGroups]. "Log out" is the top bar's overflow menu
 * ([dev.purrsi.gram.feature.settings.ui.home.SettingsTopBar]).
 */
@Composable
internal fun SettingsHome(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    onOpen: (HomeDestination) -> Unit,
    selection: SettingsPageSelection?,
    summaries: SettingsHomeSummaries,
) {
    val isDemo = LocalIsDemo.current
    summaries.freeze?.let { FrozenAccountBanner(it) }
    state.account?.let {
        AccountCard(it)
        val switcher =
            if (!isDemo && (state.otherAccounts.isNotEmpty() || state.canAddAccount)) {
                AccountSwitcher(
                    accounts = state.otherAccounts,
                    canAdd = state.canAddAccount,
                    onSwitch = { slot -> onEvent(SettingsEvent.SwitchAccount(slot)) },
                    onAdd = { onEvent(SettingsEvent.AddAccount) },
                )
            } else {
                null
            }
        switcher?.let { AccountsCard(it) }
    }
    SettingsHomeGroups(summaries, onOpen, selection, hasAccount = state.account != null)
}
