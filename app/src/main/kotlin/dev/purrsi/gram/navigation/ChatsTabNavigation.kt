package dev.purrsi.gram.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import dagger.hilt.android.EntryPointAccessors
import dev.purrsi.gram.core.navigation.ArchiveRoute
import dev.purrsi.gram.core.navigation.ChatRoute
import dev.purrsi.gram.core.navigation.ChatsRoute
import dev.purrsi.gram.core.navigation.NewChatRoute
import dev.purrsi.gram.core.ui.transition.ProvideNavAnimatedVisibilityScope
import dev.purrsi.gram.feature.chat.navigation.navigateToScheduledMessages
import dev.purrsi.gram.feature.chats.navigation.ChatListHeaderActions
import dev.purrsi.gram.feature.chats.navigation.GlobalSearchState
import dev.purrsi.gram.feature.contacts.navigation.navigateToEditContact
import dev.purrsi.gram.feature.instaview.InstaViewGate
import dev.purrsi.gram.feature.media.navigation.navigateToNewStory
import dev.purrsi.gram.feature.media.navigation.navigateToStoryViewer
import dev.purrsi.gram.feature.miniapp.navigation.navigateToMiniApp
import dev.purrsi.gram.feature.settings.navigation.navigateToChatWallpaper
import dev.purrsi.gram.ui.ChatTapEntryPoint
import dev.purrsi.gram.ui.ChatsListDetail

/**
 * The Chats tab, [ChatsRoute]: the chat list beside the conversation and a page ([ChatsListDetail]); a chat opens with
 * [openChat], at a message or in a forum topic pushed as its chat would be, and media with [openMedia]. [chatComing]
 * says another app asked for a chat that has not reached the tab yet.
 */
internal fun NavGraphBuilder.chatsTab(
    navController: NavHostController,
    search: GlobalSearchState,
    headerActions: ChatListHeaderActions?,
    openChat: (chatId: Long) -> Unit,
    openMedia: (chatId: Long, messageId: Long) -> Unit,
    chatComing: () -> Boolean = { false },
) {
    val openMessage = { chatId: Long, messageId: Long ->
        navController.navigate(ChatRoute(chatId, messageId)) { launchSingleTop = true }
    }
    // The Chats tab lays out the chat list and the conversation side by side on expanded windows, and a profile or
    // an info page beside them on extra-large ones.
    composable<ChatsRoute> { entry ->
        val request by entry.savedStateHandle.chatToShow().collectAsStateWithLifecycle()
        val context = LocalContext.current
        val prefetch =
            remember(context) {
                EntryPointAccessors
                    .fromApplication(context.applicationContext, ChatTapEntryPoint::class.java)
                    .prefetchChatHistory()
            }
        // The conversation in the detail pane shares its media with the viewer, as the pushed one does.
        ProvideNavAnimatedVisibilityScope(this) {
            // While the InstaView shell is on (owner decision 2026-12-21, docs/INSTAVIEW.md), the tab shows it in
            // place of the chat list: the same chats underneath, dressed as the photo-sharing client.
            InstaViewGate(
                onOpenChat = openChat,
                onOpenStory = navController::navigateToStoryViewer,
                onOpenMedia = openMedia,
                onOpenSettings = { navController.openSettings(it) },
                content = {
                    ChatsListDetail(
                        search = search,
                        headerActions = headerActions,
                        onOpenArchive = { navController.navigate(ArchiveRoute) { launchSingleTop = true } },
                        onOpenChat = { chatId, messageId ->
                            if (messageId == null) openChat(chatId) else openMessage(chatId, messageId)
                        },
                        onOpenMedia = openMedia,
                        onOpenNewChat = { navController.navigate(NewChatRoute) { launchSingleTop = true } },
                        onOpenProfile = navController::navigateToProfile,
                        onOpenChatInfo = navController::navigateToChatInfo,
                        onEditContact = navController::navigateToEditContact,
                        onOpenStory = navController::navigateToStoryViewer,
                        onNewStory = navController::navigateToNewStory,
                        onEditFolder = navController::navigateToFolderEditor,
                        chatToShow = request.toChatToShow(),
                        onChatShown = { entry.savedStateHandle.chatShown() },
                        chatComing = chatComing,
                        onOpenScheduledMessages = navController::navigateToScheduledMessages,
                        onOpenWallpaper = navController::navigateToChatWallpaper,
                        onOpenMiniApp = navController::navigateToMiniApp,
                        onOpenTopic = navController::navigateToTopic,
                        prefetch = prefetch,
                    )
                },
            )
        }
    }
}
