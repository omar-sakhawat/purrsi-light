package dev.purrsi.gram.feature.chat.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import dev.purrsi.gram.core.navigation.ScheduledMessagesRoute
import dev.purrsi.gram.feature.chat.ui.scheduled.ScheduledMessagesRoute as ScheduledMessagesScreenRoute

/**
 * Adds the list of a chat's scheduled messages, [ScheduledMessagesRoute] (`REQUIREMENTS.md` FR-C5), to the graph:
 * pushed above the conversation whose bar opens it, also from the Chats tab's detail pane, with the shared axis on X.
 * [onBack] leaves it.
 */
fun NavGraphBuilder.scheduledMessagesScreen(onBack: () -> Unit) {
    composable<ScheduledMessagesRoute> { entry ->
        ScheduledMessagesScreenRoute(chatId = entry.toRoute<ScheduledMessagesRoute>().chatId, onBack = onBack)
    }
}

/** Pushes the scheduled messages of chat [chatId], unless they are shown already. */
fun NavController.navigateToScheduledMessages(chatId: Long) {
    navigate(ScheduledMessagesRoute(chatId)) { launchSingleTop = true }
}
