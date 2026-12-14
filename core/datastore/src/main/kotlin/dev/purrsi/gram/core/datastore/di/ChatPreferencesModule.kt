package dev.purrsi.gram.core.datastore.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.purrsi.gram.core.datastore.DataStoreArchiveRowRepository
import dev.purrsi.gram.core.datastore.DataStoreChatListSettingsRepository
import dev.purrsi.gram.core.datastore.DataStoreChatsShownFirstRepository
import dev.purrsi.gram.core.datastore.DataStoreComposerSettingsRepository
import dev.purrsi.gram.core.datastore.DataStoreDoubleTapSettingsRepository
import dev.purrsi.gram.core.datastore.DataStoreHiddenPinsRepository
import dev.purrsi.gram.core.datastore.DataStoreHiddenTranslateBarsRepository
import dev.purrsi.gram.core.datastore.DataStoreRecentEmojiRepository
import dev.purrsi.gram.core.datastore.DataStoreStickerSettingsRepository
import dev.purrsi.gram.core.datastore.DataStoreWelcomePackRepository
import dev.purrsi.gram.core.domain.repository.ArchiveRowRepository
import dev.purrsi.gram.core.domain.repository.ChatListSettingsRepository
import dev.purrsi.gram.core.domain.repository.ChatsShownFirstRepository
import dev.purrsi.gram.core.domain.repository.ComposerSettingsRepository
import dev.purrsi.gram.core.domain.repository.DoubleTapSettingsRepository
import dev.purrsi.gram.core.domain.repository.HiddenPinsRepository
import dev.purrsi.gram.core.domain.repository.HiddenTranslateBarsRepository
import dev.purrsi.gram.core.domain.repository.RecentEmojiRepository
import dev.purrsi.gram.core.domain.repository.StickerSettingsRepository
import dev.purrsi.gram.core.domain.repository.WelcomePackRepository

/**
 * The repositories of the settings file ([DataStoreModule]) that conversations and the chat list read: the composer's,
 * the bars', the chat list's own settings, the archive row's, the chats the forward and share sheets show first, and
 * the stickers' (suggestions, looping).
 * Those of what the screen shows of the user's chats are [ChatPrivacyModule]'s.
 */
@Module
@InstallIn(SingletonComponent::class)
interface ChatPreferencesModule {
    @Binds
    fun composerSettingsRepository(repository: DataStoreComposerSettingsRepository): ComposerSettingsRepository

    @Binds
    fun doubleTapSettingsRepository(repository: DataStoreDoubleTapSettingsRepository): DoubleTapSettingsRepository

    @Binds
    fun recentEmojiRepository(repository: DataStoreRecentEmojiRepository): RecentEmojiRepository

    @Binds
    fun hiddenPinsRepository(repository: DataStoreHiddenPinsRepository): HiddenPinsRepository

    @Binds
    fun archiveRowRepository(repository: DataStoreArchiveRowRepository): ArchiveRowRepository

    @Binds
    fun hiddenTranslateBarsRepository(repository: DataStoreHiddenTranslateBarsRepository): HiddenTranslateBarsRepository

    @Binds
    fun welcomePackRepository(repository: DataStoreWelcomePackRepository): WelcomePackRepository

    @Binds
    fun chatListSettingsRepository(repository: DataStoreChatListSettingsRepository): ChatListSettingsRepository

    @Binds
    fun chatsShownFirstRepository(repository: DataStoreChatsShownFirstRepository): ChatsShownFirstRepository

    @Binds
    fun stickerSettingsRepository(repository: DataStoreStickerSettingsRepository): StickerSettingsRepository
}
