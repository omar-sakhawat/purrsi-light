package dev.purrsi.gram.feature.chats.navigation

import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.purrsi.gram.core.ui.transition.ProvideNavAnimatedVisibilityScope
import dev.purrsi.gram.feature.chats.ui.unanswered.UnansweredRoute
import dev.purrsi.gram.core.navigation.UnansweredRoute as UnansweredDestination

/**
 * Adds Unanswered (`REQUIREMENTS.md` FR-X22), [UnansweredDestination], to the graph; [onBack] leaves it, and a row's
 * Reply opens its chat, its message box focused, through [onReply].
 */
fun NavGraphBuilder.unansweredScreen(
    onBack: () -> Unit,
    onReply: (chatId: Long) -> Unit,
) {
    composable<UnansweredDestination> {
        ProvideNavAnimatedVisibilityScope(this) {
            UnansweredRoute(
                onBack = onBack,
                onReply = onReply,
                modifier = Modifier.headerPageTransform(HeaderPage.Unanswered),
            )
        }
    }
}
