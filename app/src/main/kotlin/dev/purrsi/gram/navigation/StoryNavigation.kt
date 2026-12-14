package dev.purrsi.gram.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import dev.purrsi.gram.core.domain.model.SharedContent
import dev.purrsi.gram.core.domain.model.SharedStory
import dev.purrsi.gram.core.navigation.NewStoryRoute
import dev.purrsi.gram.core.navigation.StoryAlbumPickerRoute
import dev.purrsi.gram.core.navigation.StoryAlbumRoute
import dev.purrsi.gram.core.navigation.StoryViewerRoute
import dev.purrsi.gram.feature.chat.ui.share.ShareInbox
import dev.purrsi.gram.feature.media.navigation.navigateToStoryAlbumPicker
import dev.purrsi.gram.feature.media.navigation.navigateToStoryAlbumViewer
import dev.purrsi.gram.feature.media.navigation.newStoryScreen
import dev.purrsi.gram.feature.media.navigation.storyAlbumPickerScreen
import dev.purrsi.gram.feature.media.navigation.storyAlbumScreen
import dev.purrsi.gram.feature.media.navigation.storyViewerScreen

/**
 * The stories viewer, posting stories, an opened story album and picking stories for one, in the main graph. The
 * viewer's share button opens the share sheet above it through [shares] (board 26), where the story goes to the chats
 * picked.
 */
internal fun NavGraphBuilder.stories(
    navController: NavHostController,
    shares: ShareInbox? = null,
) {
    storyViewerScreen(
        // The viewer and nothing below it: a second close, e.g. a swipe while its exit plays, does nothing.
        onClose = { navController.popBackStack<StoryViewerRoute>(inclusive = true) },
        onShare = { posterChatId, storyId ->
            val story = SharedContent(story = SharedStory(posterChatId, storyId))
            shares?.let { navController.openShare(story, chatId = null, inbox = it, fromOutside = false) }
        },
    )
    newStoryScreen(onClose = { navController.popBackStack<NewStoryRoute>(inclusive = true) })
    storyAlbumScreen(
        onBack = { navController.popBackStack<StoryAlbumRoute>(inclusive = true) },
        onOpenStory = navController::navigateToStoryAlbumViewer,
        onPickStories = navController::navigateToStoryAlbumPicker,
    )
    storyAlbumPickerScreen(
        onDone = { navController.popBackStack<StoryAlbumPickerRoute>(inclusive = true) },
        onClose = { navController.popBackStack<StoryAlbumPickerRoute>(inclusive = true) },
    )
}
