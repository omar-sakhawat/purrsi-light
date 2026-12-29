package dev.purrsi.gram.feature.settings.navigation

import androidx.navigation.NavGraphBuilder
import dev.purrsi.gram.core.navigation.AppearanceRoute
import dev.purrsi.gram.core.navigation.ChatsShownFirstRoute
import dev.purrsi.gram.core.navigation.CleanupRoute
import dev.purrsi.gram.core.navigation.ColorThemeRoute
import dev.purrsi.gram.core.navigation.LocalFoldersRoute
import dev.purrsi.gram.core.navigation.MutedWordsRoute
import dev.purrsi.gram.core.navigation.QuickReactionRoute
import dev.purrsi.gram.core.navigation.QuickRepliesRoute
import dev.purrsi.gram.core.navigation.RaiseToListenRoute
import dev.purrsi.gram.core.navigation.SettingsChatsRoute
import dev.purrsi.gram.core.navigation.SnippetsRoute
import dev.purrsi.gram.core.navigation.SwipeActionsRoute
import dev.purrsi.gram.core.navigation.TranscriptionSettingsRoute
import dev.purrsi.gram.core.navigation.WallpaperRoute
import dev.purrsi.gram.feature.settings.ui.chats.ChatsPagePages
import dev.purrsi.gram.feature.settings.ui.chats.ChatsPageRoute
import dev.purrsi.gram.feature.settings.ui.wallpaper.WallpaperPageRoute
import dev.purrsi.gram.feature.settings.ui.AppearanceRoute as AppearanceScreenRoute
import dev.purrsi.gram.feature.settings.ui.ColorThemeRoute as ColorThemeScreenRoute
import dev.purrsi.gram.feature.settings.ui.chatlist.SwipeActionsRoute as SwipeActionsScreenRoute
import dev.purrsi.gram.feature.settings.ui.cleanup.CleanupRoute as CleanupScreenRoute
import dev.purrsi.gram.feature.settings.ui.localfolders.LocalFoldersRoute as LocalFoldersScreenRoute
import dev.purrsi.gram.feature.settings.ui.mutedwords.MutedWordsRoute as MutedWordsScreenRoute
import dev.purrsi.gram.feature.settings.ui.quickreplies.QuickRepliesRoute as QuickRepliesScreenRoute
import dev.purrsi.gram.feature.settings.ui.raisetolisten.RaiseToListenRoute as RaiseToListenScreenRoute
import dev.purrsi.gram.feature.settings.ui.reactions.QuickReactionRoute as QuickReactionScreenRoute
import dev.purrsi.gram.feature.settings.ui.shownfirst.ChatsShownFirstRoute as ChatsShownFirstScreenRoute
import dev.purrsi.gram.feature.settings.ui.snippets.SnippetsRoute as SnippetsScreenRoute
import dev.purrsi.gram.feature.settings.ui.transcription.TranscriptionSettingsRoute as TranscriptionSettingsScreenRoute

/** Appearance and Chats, and the pages they open with [onOpen]; [onBack] leaves each. */
internal fun NavGraphBuilder.appearanceAndChatPages(
    onOpen: (route: Any) -> Unit,
    onBack: () -> Unit,
) {
    appearancePages(onOpen, onBack)
    chatPages(onOpen, onBack)
}

/** Appearance and the pages it opens with [onOpen]: the Theme page and the wallpaper page. */
private fun NavGraphBuilder.appearancePages(
    onOpen: (route: Any) -> Unit,
    onBack: () -> Unit,
) {
    settingsPage<AppearanceRoute> {
        AppearanceScreenRoute(
            onOpenColorTheme = { onOpen(ColorThemeRoute) },
            onOpenWallpaper = { onOpen(WallpaperRoute) },
            onBack = onBack,
        )
    }
    settingsPage<ColorThemeRoute> { ColorThemeScreenRoute(onBack = onBack) }
    settingsPage<WallpaperRoute> { WallpaperPageRoute(chatId = null, onBack = onBack) }
}

/**
 * The Chats page and the pages it opens with [onOpen]: Double-tap to react, Snippets, voice message transcription,
 * Raise to listen, Swipe actions, Chats shown first, Muted words and Cleanup suggestions.
 */
private fun NavGraphBuilder.chatPages(
    onOpen: (route: Any) -> Unit,
    onBack: () -> Unit,
) {
    settingsPage<SettingsChatsRoute> {
        ChatsPageRoute(
            pages =
                ChatsPagePages(
                    onOpenQuickReaction = { onOpen(QuickReactionRoute) },
                    onOpenSnippets = { onOpen(SnippetsRoute) },
                    onOpenQuickReplies = { onOpen(QuickRepliesRoute) },
                    onOpenTranscription = { onOpen(TranscriptionSettingsRoute) },
                    onOpenSwipeActions = { onOpen(SwipeActionsRoute) },
                    onOpenShownFirst = { onOpen(ChatsShownFirstRoute) },
                    onOpenLocalFolders = { onOpen(LocalFoldersRoute) },
                    onOpenRaiseToListen = { onOpen(RaiseToListenRoute) },
                    onOpenMutedWords = { onOpen(MutedWordsRoute) },
                    onOpenCleanup = { onOpen(CleanupRoute) },
                ),
            onBack = onBack,
        )
    }
    settingsPage<QuickReactionRoute> { QuickReactionScreenRoute(onBack = onBack) }
    settingsPage<RaiseToListenRoute> { RaiseToListenScreenRoute(onBack = onBack) }
    settingsPage<SwipeActionsRoute> { SwipeActionsScreenRoute(onBack = onBack) }
    settingsPage<ChatsShownFirstRoute> { ChatsShownFirstScreenRoute(onBack = onBack) }
    settingsPage<TranscriptionSettingsRoute> { TranscriptionSettingsScreenRoute(onBack = onBack) }
    settingsPage<SnippetsRoute> { SnippetsScreenRoute(onBack = onBack) }
    settingsPage<QuickRepliesRoute> { QuickRepliesScreenRoute(onBack = onBack) }
    settingsPage<LocalFoldersRoute> { LocalFoldersScreenRoute(onBack = onBack) }
    settingsPage<MutedWordsRoute> { MutedWordsScreenRoute(onBack = onBack) }
    settingsPage<CleanupRoute> { CleanupScreenRoute(onBack = onBack) }
}
