package dev.purrsi.gram.feature.chats.navigation

import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.purrsi.gram.core.ui.transition.ProvideNavAnimatedVisibilityScope
import dev.purrsi.gram.feature.chats.ui.downloads.DownloadsRoute
import dev.purrsi.gram.core.navigation.DownloadsRoute as DownloadsDestination

/**
 * Adds Downloads (`REQUIREMENTS.md` "Downloads"), [DownloadsDestination], to the graph, growing out of the Chats
 * header's button when that opened it ([headerPageTransform]); [onBack] leaves it, a file
 * shows its message through [onOpenMessage], and "Automatic download" opens Data and storage through
 * [onOpenAutomaticDownload].
 */
fun NavGraphBuilder.downloadsScreen(
    onBack: () -> Unit,
    onOpenMessage: (chatId: Long, messageId: Long) -> Unit,
    onOpenAutomaticDownload: () -> Unit,
) {
    composable<DownloadsDestination> {
        ProvideNavAnimatedVisibilityScope(this) {
            DownloadsRoute(
                onBack = onBack,
                onOpenMessage = onOpenMessage,
                onOpenAutomaticDownload = onOpenAutomaticDownload,
                modifier = Modifier.headerPageTransform(HeaderPage.Downloads),
            )
        }
    }
}

/** Pushes Downloads above what shows, once. */
fun NavController.navigateToDownloads() {
    navigate(DownloadsDestination) { launchSingleTop = true }
}
