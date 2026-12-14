package dev.purrsi.gram.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.navigation.NavController
import dev.purrsi.gram.core.navigation.BackupRoute
import dev.purrsi.gram.core.navigation.CatchUpRoute
import dev.purrsi.gram.core.navigation.DownloadsRoute
import dev.purrsi.gram.core.navigation.DraftsRoute
import dev.purrsi.gram.core.navigation.FocusRoute
import dev.purrsi.gram.core.navigation.MentionsRoute
import dev.purrsi.gram.core.navigation.UnansweredRoute
import dev.purrsi.gram.feature.chats.navigation.ChatListHeaderActions
import dev.purrsi.gram.feature.chats.navigation.GlobalSearchState
import dev.purrsi.gram.navigation.TopLevelDestination
import dev.purrsi.gram.navigation.navigateToTopLevelDestination

/**
 * What the Chats tab's header gets from the shell (`docs/DESIGN_SYSTEM.md` §6 "Chat list top bar"; owner decision
 * 2026-11-06): its search button opens global search ([openSearch]) and grows into it, away while [searchOpen]; the
 * signed-in user's avatar opens the Settings tab, and a long press on it the [accountMenu] where there is one, as on
 * the Settings tab ([AccountMenuAnchor]); the Catch-up chip pushes Catch-up, and the Downloads button the Downloads
 * page. The Focus switcher's "Manage" pushes Settings → Focus above the tab.
 */
@Composable
internal fun rememberChatListHeaderActions(
    navController: NavController,
    search: GlobalSearchState,
    searchOpen: State<Boolean>,
    openSearch: () -> Unit,
    accountMenu: AccountMenuActions?,
): ChatListHeaderActions {
    // Search docks or not by the window at the time of the tap.
    val currentOpenSearch by rememberUpdatedState(openSearch)
    return remember(navController, search, searchOpen, accountMenu) {
        ChatListHeaderActions(
            search = search,
            searchOpen = searchOpen,
            openSearch = { currentOpenSearch() },
            openAccount = { navController.navigateToTopLevelDestination(TopLevelDestination.Settings) },
            accountMenu = { content ->
                AccountMenuAnchor(
                    menu = accountMenu?.state,
                    onSwitch = { accountMenu?.onSwitch?.invoke(it) },
                    onAdd = { accountMenu?.onAdd?.invoke() },
                    content = content,
                )
            },
            openCatchUp = { navController.navigate(CatchUpRoute) { launchSingleTop = true } },
            openMentions = { navController.navigate(MentionsRoute) { launchSingleTop = true } },
            openDrafts = { navController.navigate(DraftsRoute) { launchSingleTop = true } },
            openUnanswered = { navController.navigate(UnansweredRoute) { launchSingleTop = true } },
            openDownloads = { navController.navigate(DownloadsRoute) { launchSingleTop = true } },
            openFocus = { navController.navigate(FocusRoute) { launchSingleTop = true } },
            openBackup = { navController.navigate(BackupRoute(restore = it)) { launchSingleTop = true } },
        )
    }
}
