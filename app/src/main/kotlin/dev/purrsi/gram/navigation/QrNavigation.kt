package dev.purrsi.gram.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import dev.purrsi.gram.core.domain.model.LinkTarget
import dev.purrsi.gram.core.navigation.ChatFolderInviteRoute
import dev.purrsi.gram.core.navigation.ChatInviteRoute
import dev.purrsi.gram.core.navigation.ChatRoute
import dev.purrsi.gram.core.navigation.OauthLoginRoute
import dev.purrsi.gram.feature.profile.navigation.chatInviteSheet
import dev.purrsi.gram.feature.scanner.navigation.qrScannerScreen
import dev.purrsi.gram.feature.settings.navigation.chatFolderInviteSheet
import dev.purrsi.gram.feature.settings.navigation.oauthLoginSheet

/**
 * The QR code scanner (`REQUIREMENTS.md` FR-P5), full screen above the screen it was opened from. A Telegram link it
 * read closes it and goes to [onOpenLinkTarget] (`LinkDispatcher.show`), which opens the target's screen in its place:
 * a profile, a chat, the join sheet, the confirmation of a device's login.
 */
internal fun NavGraphBuilder.qrScanner(
    navController: NavHostController,
    onOpenLinkTarget: (LinkTarget) -> Unit,
) {
    qrScannerScreen(
        onBack = { navController.popBackStack() },
        onOpen = { target ->
            navController.popBackStack()
            onOpenLinkTarget(target)
        },
    )
}

/**
 * The join sheet of an invite link (`REQUIREMENTS.md` FR-P5), a dialog destination above the screen the link was
 * opened from. The chat the user joined (or was in already) opens in the sheet's place, so back returns to that screen.
 */
internal fun NavGraphBuilder.chatInvite(navController: NavHostController) {
    chatInviteSheet(
        onOpenChat = { chatId ->
            navController.popBackStack<ChatInviteRoute>(inclusive = true)
            navController.navigate(ChatRoute(chatId)) { launchSingleTop = true }
        },
        onClose = { navController.popBackStack<ChatInviteRoute>(inclusive = true) },
    )
}

/** The sheet of a shared folder's link (`t.me/addlist/…`), a dialog destination above the screen it was opened from. */
internal fun NavGraphBuilder.chatFolderInvite(navController: NavHostController) {
    chatFolderInviteSheet(onClose = { navController.popBackStack<ChatFolderInviteRoute>(inclusive = true) })
}

/** The sheet of a "Log in with Telegram" request, a dialog destination above the screen it was opened from. */
internal fun NavGraphBuilder.oauthLogin(navController: NavHostController) {
    oauthLoginSheet(onClose = { navController.popBackStack<OauthLoginRoute>(inclusive = true) })
}
