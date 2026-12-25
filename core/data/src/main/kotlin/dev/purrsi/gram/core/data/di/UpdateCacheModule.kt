package dev.purrsi.gram.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.migration.DisableInstallInCheck
import dagger.multibindings.IntoSet
import dev.purrsi.gram.core.data.attachment.UploadCleaner
import dev.purrsi.gram.core.data.repository.ChatOpeningRecorder
import dev.purrsi.gram.core.data.repository.FileBirthdayReminderRepository
import dev.purrsi.gram.core.data.repository.FileBookmarkRepository
import dev.purrsi.gram.core.data.repository.FileChatNoteRepository
import dev.purrsi.gram.core.data.repository.FileChatOpeningsRepository
import dev.purrsi.gram.core.data.repository.FileHiddenChatsRepository
import dev.purrsi.gram.core.data.repository.FileKeptMediaRepository
import dev.purrsi.gram.core.data.repository.FileKeptMessagesRepository
import dev.purrsi.gram.core.data.repository.FileLocalFolderRepository
import dev.purrsi.gram.core.data.repository.FileMiniAppConsentRepository
import dev.purrsi.gram.core.data.repository.FileQuickReplyRepository
import dev.purrsi.gram.core.data.repository.FileReminderRepository
import dev.purrsi.gram.core.data.repository.FileSnippetRepository
import dev.purrsi.gram.core.data.repository.FileStreaksRepository
import dev.purrsi.gram.core.data.repository.FileTranscriptRepository
import dev.purrsi.gram.core.data.repository.FileUnansweredDismissalRepository
import dev.purrsi.gram.core.data.repository.TdlibAccentColorRepository
import dev.purrsi.gram.core.data.repository.TdlibAccountFreezeRepository
import dev.purrsi.gram.core.data.repository.TdlibAiTextRepository
import dev.purrsi.gram.core.data.repository.TdlibBirthdayRepository
import dev.purrsi.gram.core.data.repository.TdlibCallRepository
import dev.purrsi.gram.core.data.repository.TdlibChatActionRepository
import dev.purrsi.gram.core.data.repository.TdlibChatRepository
import dev.purrsi.gram.core.data.repository.TdlibChatSettingsRepository
import dev.purrsi.gram.core.data.repository.TdlibCommunityRepository
import dev.purrsi.gram.core.data.repository.TdlibConferenceCallRepository
import dev.purrsi.gram.core.data.repository.TdlibContactSyncRepository
import dev.purrsi.gram.core.data.repository.TdlibDirectMessagesTopicRepository
import dev.purrsi.gram.core.data.repository.TdlibFileRepository
import dev.purrsi.gram.core.data.repository.TdlibGroupCallRepository
import dev.purrsi.gram.core.data.repository.TdlibGroupRepository
import dev.purrsi.gram.core.data.repository.TdlibKeywordHitRepository
import dev.purrsi.gram.core.data.repository.TdlibMessageRepository
import dev.purrsi.gram.core.data.repository.TdlibNotificationRepository
import dev.purrsi.gram.core.data.repository.TdlibProfileRepository
import dev.purrsi.gram.core.data.repository.TdlibQuickReactionRepository
import dev.purrsi.gram.core.data.repository.TdlibReactionNotificationRepository
import dev.purrsi.gram.core.data.repository.TdlibSavedMessagesTopicRepository
import dev.purrsi.gram.core.data.repository.TdlibSecretChatRepository
import dev.purrsi.gram.core.data.repository.TdlibStoryRepository
import dev.purrsi.gram.core.data.repository.TdlibTransferRepository
import dev.purrsi.gram.core.data.repository.TdlibUpdateCache
import dev.purrsi.gram.core.data.repository.TdlibUserRepository
import dev.purrsi.gram.core.data.repository.TdlibWallpaperRepository

/**
 * The set of every [TdlibUpdateCache] of an account ([AccountComponent.updateCaches]), which `PurrsiApplication`
 * makes so each cache exists, and is subscribed to TDLib's updates, before TDLib starts. Every new caching repository
 * joins it here.
 *
 * One binding per caching repository, so it has as many functions as there are caches (`TooManyFunctions`): splitting
 * it would scatter the one list of caches.
 */
@Suppress("TooManyFunctions")
@Module
@DisableInstallInCheck
interface UpdateCacheModule {
    @Binds
    @IntoSet
    fun userCache(repository: TdlibUserRepository): TdlibUpdateCache

    @Binds
    @IntoSet
    fun fileCache(repository: TdlibFileRepository): TdlibUpdateCache

    /** Follows the messages being sent from their first update on. */
    @Binds
    @IntoSet
    fun transferCache(repository: TdlibTransferRepository): TdlibUpdateCache

    @Binds
    @IntoSet
    fun chatCache(repository: TdlibChatRepository): TdlibUpdateCache

    @Binds
    @IntoSet
    fun messageCache(repository: TdlibMessageRepository): TdlibUpdateCache

    @Binds
    @IntoSet
    fun chatActionCache(repository: TdlibChatActionRepository): TdlibUpdateCache

    @Binds
    @IntoSet
    fun groupCache(repository: TdlibGroupRepository): TdlibUpdateCache

    /** TDLib announces each secret chat once, before its chat, and again only when it changes. */
    @Binds
    @IntoSet
    fun secretChatCache(repository: TdlibSecretChatRepository): TdlibUpdateCache

    /** TDLib announces the name colors only with `updateAccentColors`, once per start. */
    @Binds
    @IntoSet
    fun accentColorCache(repository: TdlibAccentColorRepository): TdlibUpdateCache

    /** TDLib announces the wallpapers only with updates: the account's once per start, a chat's with the chat. */
    @Binds
    @IntoSet
    fun wallpaperCache(repository: TdlibWallpaperRepository): TdlibUpdateCache

    /** TDLib announces the AI editor's styles only with `updateTextCompositionStyles`, once per start. */
    @Binds
    @IntoSet
    fun aiTextCache(repository: TdlibAiTextRepository): TdlibUpdateCache

    /** Not a cache of TDLib's state: it deletes the account's transcripts when it logs out. */
    @Binds
    @IntoSet
    fun transcriptCache(repository: FileTranscriptRepository): TdlibUpdateCache

    /** Not a cache of TDLib's state: it deletes the account's reminders when it logs out. */
    @Binds
    @IntoSet
    fun reminderCache(repository: FileReminderRepository): TdlibUpdateCache

    /** Not a cache of TDLib's state: it deletes the account's birthday reminders when it logs out. */
    @Binds
    @IntoSet
    fun birthdayReminderCache(repository: FileBirthdayReminderRepository): TdlibUpdateCache

    /** Not a cache of TDLib's state: it deletes the account's chat notes and names when it logs out. */
    @Binds
    @IntoSet
    fun chatNoteCache(repository: FileChatNoteRepository): TdlibUpdateCache

    /** Not a cache of TDLib's state: it forgets the account's dismissed unanswered chats when it logs out. */
    @Binds
    @IntoSet
    fun unansweredDismissalCache(repository: FileUnansweredDismissalRepository): TdlibUpdateCache

    /** Not a cache of TDLib's state: it forgets the bots whose Mini Apps the account agreed to when it logs out. */
    @Binds
    @IntoSet
    fun miniAppConsentCache(repository: FileMiniAppConsentRepository): TdlibUpdateCache

    /** Not a cache of TDLib's state: it forgets when the account's chats were opened when it logs out. */
    @Binds
    @IntoSet
    fun chatOpeningsCache(repository: FileChatOpeningsRepository): TdlibUpdateCache

    /** Not a cache of TDLib's state: it records chats as their conversation shows, from the account's start. */
    @Binds
    @IntoSet
    fun chatOpeningRecorder(recorder: ChatOpeningRecorder): TdlibUpdateCache

    /** Not a cache of TDLib's state: it deletes the account's bookmarks when it logs out. */
    @Binds
    @IntoSet
    fun bookmarkCache(repository: FileBookmarkRepository): TdlibUpdateCache

    @Binds
    @IntoSet
    fun keptMessagesCache(repository: FileKeptMessagesRepository): TdlibUpdateCache

    /** Not a cache of TDLib's state: it deletes the account's kept view-once media when it logs out. */
    @Binds
    @IntoSet
    fun keptMediaCache(repository: FileKeptMediaRepository): TdlibUpdateCache

    /** Not a cache of TDLib's state: it deletes the account's local folders when it logs out. */
    @Binds
    @IntoSet
    fun localFolderCache(repository: FileLocalFolderRepository): TdlibUpdateCache

    /** Not a cache of TDLib's state: it deletes the account's streak days when it logs out. */
    @Binds
    @IntoSet
    fun streaksCache(repository: FileStreaksRepository): TdlibUpdateCache

    /** Not a cache of TDLib's state: it deletes the account's quick replies when it logs out. */
    @Binds
    @IntoSet
    fun quickReplyCache(repository: FileQuickReplyRepository): TdlibUpdateCache

    /** Not a cache of TDLib's state: it forgets the account's hidden chats when it logs out. */
    @Binds
    @IntoSet
    fun hiddenChatsCache(repository: FileHiddenChatsRepository): TdlibUpdateCache

    /** Not a cache of TDLib's state: it deletes the account's snippets when it logs out. */
    @Binds
    @IntoSet
    fun snippetCache(repository: FileSnippetRepository): TdlibUpdateCache

    /** It matches new messages with the keyword alert words, and deletes the account's matches when it logs out. */
    @Binds
    @IntoSet
    fun keywordHitCache(repository: TdlibKeywordHitRepository): TdlibUpdateCache

    /** TDLib announces each community only with `updateCommunity`. */
    @Binds
    @IntoSet
    fun communityCache(repository: TdlibCommunityRepository): TdlibUpdateCache

    /** TDLib announces each chat's active stories only with `updateChatActiveStories`. */
    @Binds
    @IntoSet
    fun storyCache(repository: TdlibStoryRepository): TdlibUpdateCache

    @Binds
    @IntoSet
    fun savedMessagesTopicCache(repository: TdlibSavedMessagesTopicRepository): TdlibUpdateCache

    /** TDLib announces a channel's direct messages topics only with `updateDirectMessagesChatTopic`. */
    @Binds
    @IntoSet
    fun directMessagesTopicCache(repository: TdlibDirectMessagesTopicRepository): TdlibUpdateCache

    /** TDLib announces each call, an incoming one too, only with `updateCall`. */
    @Binds
    @IntoSet
    fun callCache(repository: TdlibCallRepository): TdlibUpdateCache

    /** TDLib announces a chat's voice chat with the chat, and group calls and their participants only by updates. */
    @Binds
    @IntoSet
    fun groupCallCache(repository: TdlibGroupCallRepository): TdlibUpdateCache

    /** TDLib announces a conference call's verification and its blockchain's members only by updates. */
    @Binds
    @IntoSet
    fun conferenceCallCache(repository: TdlibConferenceCallRepository): TdlibUpdateCache

    @Binds
    @IntoSet
    fun profileCache(repository: TdlibProfileRepository): TdlibUpdateCache

    /** TDLib sends the notifications that stay active from before the start only once, right after it starts. */
    @Binds
    @IntoSet
    fun notificationCache(repository: TdlibNotificationRepository): TdlibUpdateCache

    /** Not a cache, but it clears contacts sync's settings at logout, which it sees only from the updates. */
    @Binds
    @IntoSet
    fun contactSyncCache(repository: TdlibContactSyncRepository): TdlibUpdateCache

    /** For the emoji Telegram offers as reactions, which come once at TDLib's start. */
    @Binds
    @IntoSet
    fun chatSettingsCache(repository: TdlibChatSettingsRepository): TdlibUpdateCache

    /** For whether the account is frozen, which TDLib announces only as an update. */
    @Binds
    @IntoSet
    fun accountFreezeCache(repository: TdlibAccountFreezeRepository): TdlibUpdateCache

    /** For the reaction notification settings, which TDLib announces once per start and cannot be asked for. */
    @Binds
    @IntoSet
    fun reactionNotificationCache(repository: TdlibReactionNotificationRepository): TdlibUpdateCache

    /** For the quick reaction, which TDLib announces once per start and cannot be asked for. */
    @Binds
    @IntoSet
    fun quickReactionCache(repository: TdlibQuickReactionRepository): TdlibUpdateCache

    /** For the contacts with a close birthday, which TDLib announces at start and cannot be asked for. */
    @Binds
    @IntoSet
    fun birthdayCache(repository: TdlibBirthdayRepository): TdlibUpdateCache

    /** Not a repository, but it follows the messages being sent from their first update on, to delete their copies. */
    @Binds
    @IntoSet
    fun uploadCleaner(cleaner: UploadCleaner): TdlibUpdateCache
}
