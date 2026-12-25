package dev.purrsi.gram.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.migration.DisableInstallInCheck
import dev.purrsi.gram.core.data.emoji.AndroidEmojiCatalogRepository
import dev.purrsi.gram.core.data.export.DocumentChatExporter
import dev.purrsi.gram.core.data.repository.AndroidBatterySaverRepository
import dev.purrsi.gram.core.data.repository.AndroidDeviceContactsRepository
import dev.purrsi.gram.core.data.repository.AndroidDeviceLanguageDetector
import dev.purrsi.gram.core.data.repository.AndroidDeviceLocationRepository
import dev.purrsi.gram.core.data.repository.AndroidNetworkRepository
import dev.purrsi.gram.core.data.repository.AndroidPickedPhotoRepository
import dev.purrsi.gram.core.data.repository.AndroidSharedStorageRepository
import dev.purrsi.gram.core.data.repository.DefaultAppLockRepository
import dev.purrsi.gram.core.data.repository.DefaultAutoDownloadPolicy
import dev.purrsi.gram.core.data.repository.DefaultChatLockRepository
import dev.purrsi.gram.core.data.repository.DefaultPowerSavingPolicy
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
import dev.purrsi.gram.core.data.repository.TdlibAccountRepository
import dev.purrsi.gram.core.data.repository.TdlibAiTextRepository
import dev.purrsi.gram.core.data.repository.TdlibArchiveSettingsRepository
import dev.purrsi.gram.core.data.repository.TdlibAttachmentRepository
import dev.purrsi.gram.core.data.repository.TdlibAuthRepository
import dev.purrsi.gram.core.data.repository.TdlibBirthdayRepository
import dev.purrsi.gram.core.data.repository.TdlibBlockListRepository
import dev.purrsi.gram.core.data.repository.TdlibBotButtonRepository
import dev.purrsi.gram.core.data.repository.TdlibBotInfoRepository
import dev.purrsi.gram.core.data.repository.TdlibCallHistoryRepository
import dev.purrsi.gram.core.data.repository.TdlibCallRepository
import dev.purrsi.gram.core.data.repository.TdlibChatActionBarRepository
import dev.purrsi.gram.core.data.repository.TdlibChatActionRepository
import dev.purrsi.gram.core.data.repository.TdlibChatBoostRepository
import dev.purrsi.gram.core.data.repository.TdlibChatCountRepository
import dev.purrsi.gram.core.data.repository.TdlibChatCreationRepository
import dev.purrsi.gram.core.data.repository.TdlibChatEventLogRepository
import dev.purrsi.gram.core.data.repository.TdlibChatExportRepository
import dev.purrsi.gram.core.data.repository.TdlibChatFolderRepository
import dev.purrsi.gram.core.data.repository.TdlibChatJoinRepository
import dev.purrsi.gram.core.data.repository.TdlibChatMediaRepository
import dev.purrsi.gram.core.data.repository.TdlibChatRepository
import dev.purrsi.gram.core.data.repository.TdlibChatSearchRepository
import dev.purrsi.gram.core.data.repository.TdlibChatSettingsRepository
import dev.purrsi.gram.core.data.repository.TdlibChatStatisticsRepository
import dev.purrsi.gram.core.data.repository.TdlibChecklistRepository
import dev.purrsi.gram.core.data.repository.TdlibCommunityRepository
import dev.purrsi.gram.core.data.repository.TdlibConferenceCallRepository
import dev.purrsi.gram.core.data.repository.TdlibConnectedWebsiteRepository
import dev.purrsi.gram.core.data.repository.TdlibConnectionRepository
import dev.purrsi.gram.core.data.repository.TdlibContactJoinedRepository
import dev.purrsi.gram.core.data.repository.TdlibContactRepository
import dev.purrsi.gram.core.data.repository.TdlibContactSyncRepository
import dev.purrsi.gram.core.data.repository.TdlibCountryRepository
import dev.purrsi.gram.core.data.repository.TdlibCustomEmojiRepository
import dev.purrsi.gram.core.data.repository.TdlibDataOptionsRepository
import dev.purrsi.gram.core.data.repository.TdlibDirectMessagesTopicRepository
import dev.purrsi.gram.core.data.repository.TdlibDownloadsRepository
import dev.purrsi.gram.core.data.repository.TdlibEmojiSearchRepository
import dev.purrsi.gram.core.data.repository.TdlibFileRepository
import dev.purrsi.gram.core.data.repository.TdlibFileStreamRepository
import dev.purrsi.gram.core.data.repository.TdlibForumTopicRepository
import dev.purrsi.gram.core.data.repository.TdlibFrequentContactsRepository
import dev.purrsi.gram.core.data.repository.TdlibGiveawayRepository
import dev.purrsi.gram.core.data.repository.TdlibGroupAdministrationRepository
import dev.purrsi.gram.core.data.repository.TdlibGroupCallRepository
import dev.purrsi.gram.core.data.repository.TdlibGroupInfoRepository
import dev.purrsi.gram.core.data.repository.TdlibGroupRepository
import dev.purrsi.gram.core.data.repository.TdlibInlineBotRepository
import dev.purrsi.gram.core.data.repository.TdlibInviteLinkRepository
import dev.purrsi.gram.core.data.repository.TdlibJoinRequestRepository
import dev.purrsi.gram.core.data.repository.TdlibKeywordHitRepository
import dev.purrsi.gram.core.data.repository.TdlibLinkRepository
import dev.purrsi.gram.core.data.repository.TdlibLoginEmailRepository
import dev.purrsi.gram.core.data.repository.TdlibMentionRepository
import dev.purrsi.gram.core.data.repository.TdlibMessageActionRepository
import dev.purrsi.gram.core.data.repository.TdlibMessageInteractionRepository
import dev.purrsi.gram.core.data.repository.TdlibMessageRepository
import dev.purrsi.gram.core.data.repository.TdlibMessageThreadRepository
import dev.purrsi.gram.core.data.repository.TdlibMiniAppRepository
import dev.purrsi.gram.core.data.repository.TdlibNetworkUsageRepository
import dev.purrsi.gram.core.data.repository.TdlibNotificationRepository
import dev.purrsi.gram.core.data.repository.TdlibNotificationSettingsRepository
import dev.purrsi.gram.core.data.repository.TdlibOauthLoginRepository
import dev.purrsi.gram.core.data.repository.TdlibPasskeyRepository
import dev.purrsi.gram.core.data.repository.TdlibPersonalChannelRepository
import dev.purrsi.gram.core.data.repository.TdlibPhoneNumberChangeRepository
import dev.purrsi.gram.core.data.repository.TdlibPinnedMessageRepository
import dev.purrsi.gram.core.data.repository.TdlibPollRepository
import dev.purrsi.gram.core.data.repository.TdlibPrivacyRepository
import dev.purrsi.gram.core.data.repository.TdlibProfileMusicRepository
import dev.purrsi.gram.core.data.repository.TdlibProfileRepository
import dev.purrsi.gram.core.data.repository.TdlibProxyRepository
import dev.purrsi.gram.core.data.repository.TdlibPushRepository
import dev.purrsi.gram.core.data.repository.TdlibQuickReactionRepository
import dev.purrsi.gram.core.data.repository.TdlibReactionNotificationRepository
import dev.purrsi.gram.core.data.repository.TdlibSavedGifRepository
import dev.purrsi.gram.core.data.repository.TdlibSavedMessagesTagRepository
import dev.purrsi.gram.core.data.repository.TdlibSavedMessagesTopicRepository
import dev.purrsi.gram.core.data.repository.TdlibScheduledMessageRepository
import dev.purrsi.gram.core.data.repository.TdlibSearchRepository
import dev.purrsi.gram.core.data.repository.TdlibSecretChatRepository
import dev.purrsi.gram.core.data.repository.TdlibSendAsRepository
import dev.purrsi.gram.core.data.repository.TdlibSessionRepository
import dev.purrsi.gram.core.data.repository.TdlibShareRepository
import dev.purrsi.gram.core.data.repository.TdlibSharedMediaRepository
import dev.purrsi.gram.core.data.repository.TdlibSponsoredMessageRepository
import dev.purrsi.gram.core.data.repository.TdlibStickerMakerRepository
import dev.purrsi.gram.core.data.repository.TdlibStickerRepository
import dev.purrsi.gram.core.data.repository.TdlibStickerSetCreationRepository
import dev.purrsi.gram.core.data.repository.TdlibStickerSetRepository
import dev.purrsi.gram.core.data.repository.TdlibStorageRepository
import dev.purrsi.gram.core.data.repository.TdlibStoryAlbumRepository
import dev.purrsi.gram.core.data.repository.TdlibStoryPostRepository
import dev.purrsi.gram.core.data.repository.TdlibStoryRepository
import dev.purrsi.gram.core.data.repository.TdlibSuggestedPostRepository
import dev.purrsi.gram.core.data.repository.TdlibTransferRepository
import dev.purrsi.gram.core.data.repository.TdlibTranslationRepository
import dev.purrsi.gram.core.data.repository.TdlibTwoStepVerificationRepository
import dev.purrsi.gram.core.data.repository.TdlibUnreadPostsRepository
import dev.purrsi.gram.core.data.repository.TdlibUserProfileRepository
import dev.purrsi.gram.core.data.repository.TdlibUserRepository
import dev.purrsi.gram.core.data.repository.TdlibVideoNoteRepository
import dev.purrsi.gram.core.data.repository.TdlibVoiceNoteRepository
import dev.purrsi.gram.core.data.repository.TdlibWallpaperRepository
import dev.purrsi.gram.core.data.repository.TdlibWelcomeMessageRepository
import dev.purrsi.gram.core.domain.repository.AccentColorRepository
import dev.purrsi.gram.core.domain.repository.AccountFreezeRepository
import dev.purrsi.gram.core.domain.repository.AccountRepository
import dev.purrsi.gram.core.domain.repository.AiTextRepository
import dev.purrsi.gram.core.domain.repository.AppLockRepository
import dev.purrsi.gram.core.domain.repository.ArchiveSettingsRepository
import dev.purrsi.gram.core.domain.repository.AttachmentRepository
import dev.purrsi.gram.core.domain.repository.AuthRepository
import dev.purrsi.gram.core.domain.repository.AutoDownloadPolicy
import dev.purrsi.gram.core.domain.repository.BatterySaverRepository
import dev.purrsi.gram.core.domain.repository.BirthdayReminderRepository
import dev.purrsi.gram.core.domain.repository.BirthdayRepository
import dev.purrsi.gram.core.domain.repository.BlockListRepository
import dev.purrsi.gram.core.domain.repository.BookmarkRepository
import dev.purrsi.gram.core.domain.repository.BotButtonRepository
import dev.purrsi.gram.core.domain.repository.BotInfoRepository
import dev.purrsi.gram.core.domain.repository.CallHistoryRepository
import dev.purrsi.gram.core.domain.repository.CallRepository
import dev.purrsi.gram.core.domain.repository.ChatActionBarRepository
import dev.purrsi.gram.core.domain.repository.ChatActionRepository
import dev.purrsi.gram.core.domain.repository.ChatBoostRepository
import dev.purrsi.gram.core.domain.repository.ChatCountRepository
import dev.purrsi.gram.core.domain.repository.ChatCreationRepository
import dev.purrsi.gram.core.domain.repository.ChatEventLogRepository
import dev.purrsi.gram.core.domain.repository.ChatExportRepository
import dev.purrsi.gram.core.domain.repository.ChatExporter
import dev.purrsi.gram.core.domain.repository.ChatFolderRepository
import dev.purrsi.gram.core.domain.repository.ChatJoinRepository
import dev.purrsi.gram.core.domain.repository.ChatLockRepository
import dev.purrsi.gram.core.domain.repository.ChatMediaRepository
import dev.purrsi.gram.core.domain.repository.ChatNoteRepository
import dev.purrsi.gram.core.domain.repository.ChatOpeningsRepository
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.ChatSearchRepository
import dev.purrsi.gram.core.domain.repository.ChatSettingsRepository
import dev.purrsi.gram.core.domain.repository.ChatStatisticsRepository
import dev.purrsi.gram.core.domain.repository.ChecklistRepository
import dev.purrsi.gram.core.domain.repository.CommunityRepository
import dev.purrsi.gram.core.domain.repository.ConferenceCallRepository
import dev.purrsi.gram.core.domain.repository.ConnectedWebsiteRepository
import dev.purrsi.gram.core.domain.repository.ConnectionRepository
import dev.purrsi.gram.core.domain.repository.ContactJoinedRepository
import dev.purrsi.gram.core.domain.repository.ContactRepository
import dev.purrsi.gram.core.domain.repository.ContactSyncRepository
import dev.purrsi.gram.core.domain.repository.CountryRepository
import dev.purrsi.gram.core.domain.repository.CustomEmojiRepository
import dev.purrsi.gram.core.domain.repository.DataOptionsRepository
import dev.purrsi.gram.core.domain.repository.DeviceContactsRepository
import dev.purrsi.gram.core.domain.repository.DeviceLanguageDetector
import dev.purrsi.gram.core.domain.repository.DeviceLocationRepository
import dev.purrsi.gram.core.domain.repository.DirectMessagesTopicRepository
import dev.purrsi.gram.core.domain.repository.DownloadsRepository
import dev.purrsi.gram.core.domain.repository.EmojiCatalogRepository
import dev.purrsi.gram.core.domain.repository.EmojiSearchRepository
import dev.purrsi.gram.core.domain.repository.FileRepository
import dev.purrsi.gram.core.domain.repository.FileStreamRepository
import dev.purrsi.gram.core.domain.repository.ForumTopicRepository
import dev.purrsi.gram.core.domain.repository.FrequentContactsRepository
import dev.purrsi.gram.core.domain.repository.GiveawayRepository
import dev.purrsi.gram.core.domain.repository.GroupAdministrationRepository
import dev.purrsi.gram.core.domain.repository.GroupCallRepository
import dev.purrsi.gram.core.domain.repository.GroupInfoRepository
import dev.purrsi.gram.core.domain.repository.GroupRepository
import dev.purrsi.gram.core.domain.repository.HiddenChatsRepository
import dev.purrsi.gram.core.domain.repository.InlineBotRepository
import dev.purrsi.gram.core.domain.repository.InviteLinkRepository
import dev.purrsi.gram.core.domain.repository.JoinRequestRepository
import dev.purrsi.gram.core.domain.repository.KeptMediaRepository
import dev.purrsi.gram.core.domain.repository.KeptMessagesRepository
import dev.purrsi.gram.core.domain.repository.KeywordHitRepository
import dev.purrsi.gram.core.domain.repository.LinkRepository
import dev.purrsi.gram.core.domain.repository.LocalFolderRepository
import dev.purrsi.gram.core.domain.repository.LoginEmailRepository
import dev.purrsi.gram.core.domain.repository.MentionRepository
import dev.purrsi.gram.core.domain.repository.MessageActionRepository
import dev.purrsi.gram.core.domain.repository.MessageInteractionRepository
import dev.purrsi.gram.core.domain.repository.MessageRepository
import dev.purrsi.gram.core.domain.repository.MessageThreadRepository
import dev.purrsi.gram.core.domain.repository.MiniAppConsentRepository
import dev.purrsi.gram.core.domain.repository.MiniAppRepository
import dev.purrsi.gram.core.domain.repository.NetworkRepository
import dev.purrsi.gram.core.domain.repository.NetworkUsageRepository
import dev.purrsi.gram.core.domain.repository.NotificationRepository
import dev.purrsi.gram.core.domain.repository.NotificationSettingsRepository
import dev.purrsi.gram.core.domain.repository.OauthLoginRepository
import dev.purrsi.gram.core.domain.repository.PasskeyRepository
import dev.purrsi.gram.core.domain.repository.PersonalChannelRepository
import dev.purrsi.gram.core.domain.repository.PhoneNumberChangeRepository
import dev.purrsi.gram.core.domain.repository.PickedPhotoRepository
import dev.purrsi.gram.core.domain.repository.PinnedMessageRepository
import dev.purrsi.gram.core.domain.repository.PollRepository
import dev.purrsi.gram.core.domain.repository.PowerSavingPolicy
import dev.purrsi.gram.core.domain.repository.PrivacyRepository
import dev.purrsi.gram.core.domain.repository.ProfileMusicRepository
import dev.purrsi.gram.core.domain.repository.ProfileRepository
import dev.purrsi.gram.core.domain.repository.ProxyRepository
import dev.purrsi.gram.core.domain.repository.PushRepository
import dev.purrsi.gram.core.domain.repository.QuickReactionRepository
import dev.purrsi.gram.core.domain.repository.QuickReplyRepository
import dev.purrsi.gram.core.domain.repository.ReactionNotificationRepository
import dev.purrsi.gram.core.domain.repository.ReminderRepository
import dev.purrsi.gram.core.domain.repository.SavedGifRepository
import dev.purrsi.gram.core.domain.repository.SavedMessagesTagRepository
import dev.purrsi.gram.core.domain.repository.SavedMessagesTopicRepository
import dev.purrsi.gram.core.domain.repository.ScheduledMessageRepository
import dev.purrsi.gram.core.domain.repository.SearchRepository
import dev.purrsi.gram.core.domain.repository.SecretChatRepository
import dev.purrsi.gram.core.domain.repository.SendAsRepository
import dev.purrsi.gram.core.domain.repository.SessionRepository
import dev.purrsi.gram.core.domain.repository.ShareRepository
import dev.purrsi.gram.core.domain.repository.SharedMediaRepository
import dev.purrsi.gram.core.domain.repository.SharedStorageRepository
import dev.purrsi.gram.core.domain.repository.SnippetRepository
import dev.purrsi.gram.core.domain.repository.SponsoredMessageRepository
import dev.purrsi.gram.core.domain.repository.StickerMakerRepository
import dev.purrsi.gram.core.domain.repository.StickerRepository
import dev.purrsi.gram.core.domain.repository.StickerSetCreationRepository
import dev.purrsi.gram.core.domain.repository.StickerSetRepository
import dev.purrsi.gram.core.domain.repository.StorageRepository
import dev.purrsi.gram.core.domain.repository.StoryAlbumRepository
import dev.purrsi.gram.core.domain.repository.StoryPostRepository
import dev.purrsi.gram.core.domain.repository.StoryRepository
import dev.purrsi.gram.core.domain.repository.StreaksRepository
import dev.purrsi.gram.core.domain.repository.SuggestedPostRepository
import dev.purrsi.gram.core.domain.repository.TranscriptRepository
import dev.purrsi.gram.core.domain.repository.TransferRepository
import dev.purrsi.gram.core.domain.repository.TranslationRepository
import dev.purrsi.gram.core.domain.repository.TwoStepVerificationRepository
import dev.purrsi.gram.core.domain.repository.UnansweredDismissalRepository
import dev.purrsi.gram.core.domain.repository.UnreadPostsRepository
import dev.purrsi.gram.core.domain.repository.UserProfileRepository
import dev.purrsi.gram.core.domain.repository.UserRepository
import dev.purrsi.gram.core.domain.repository.VideoNoteRepository
import dev.purrsi.gram.core.domain.repository.VoiceNoteRepository
import dev.purrsi.gram.core.domain.repository.WallpaperRepository
import dev.purrsi.gram.core.domain.repository.WelcomeMessageRepository

/**
 * Binds each account's repositories to their interfaces, in [AccountComponent] (`docs/adr/0031-multiple-accounts.md`).
 * Caching ones also join the set in [UpdateCacheModule]; [ActiveAccountModule] hands the active account's to the rest
 * of the app; what belongs to the device is bound in [DeviceModule]. One binding per repository, hence
 * `TooManyFunctions` is suppressed.
 */
@Suppress("TooManyFunctions")
@Module
@DisableInstallInCheck
interface RepositoryModule {
    @Binds
    fun authRepository(repository: TdlibAuthRepository): AuthRepository

    @Binds
    fun chatCountRepository(repository: TdlibChatCountRepository): ChatCountRepository

    @Binds
    fun chatLockRepository(repository: DefaultChatLockRepository): ChatLockRepository

    @Binds
    fun connectionRepository(repository: TdlibConnectionRepository): ConnectionRepository

    @Binds
    fun countryRepository(repository: TdlibCountryRepository): CountryRepository

    @Binds
    fun userRepository(repository: TdlibUserRepository): UserRepository

    @Binds
    fun fileRepository(repository: TdlibFileRepository): FileRepository

    @Binds
    fun fileStreamRepository(repository: TdlibFileStreamRepository): FileStreamRepository

    @Binds
    fun transferRepository(repository: TdlibTransferRepository): TransferRepository

    @Binds
    fun chatRepository(repository: TdlibChatRepository): ChatRepository

    @Binds
    fun messageRepository(repository: TdlibMessageRepository): MessageRepository

    @Binds
    fun messageActionRepository(repository: TdlibMessageActionRepository): MessageActionRepository

    @Binds
    fun sponsoredMessageRepository(repository: TdlibSponsoredMessageRepository): SponsoredMessageRepository

    @Binds
    fun pinnedMessageRepository(repository: TdlibPinnedMessageRepository): PinnedMessageRepository

    @Binds
    fun scheduledMessageRepository(repository: TdlibScheduledMessageRepository): ScheduledMessageRepository

    @Binds
    fun forumTopicRepository(repository: TdlibForumTopicRepository): ForumTopicRepository

    @Binds
    fun savedMessagesTopicRepository(repository: TdlibSavedMessagesTopicRepository): SavedMessagesTopicRepository

    @Binds
    fun directMessagesTopicRepository(repository: TdlibDirectMessagesTopicRepository): DirectMessagesTopicRepository

    @Binds
    fun messageThreadRepository(repository: TdlibMessageThreadRepository): MessageThreadRepository

    @Binds
    fun messageInteractionRepository(repository: TdlibMessageInteractionRepository): MessageInteractionRepository

    @Binds
    fun attachmentRepository(repository: TdlibAttachmentRepository): AttachmentRepository

    @Binds
    fun voiceNoteRepository(repository: TdlibVoiceNoteRepository): VoiceNoteRepository

    @Binds
    fun videoNoteRepository(repository: TdlibVideoNoteRepository): VideoNoteRepository

    @Binds
    fun chatActionRepository(repository: TdlibChatActionRepository): ChatActionRepository

    @Binds
    fun chatMediaRepository(repository: TdlibChatMediaRepository): ChatMediaRepository

    @Binds
    fun groupRepository(repository: TdlibGroupRepository): GroupRepository

    @Binds
    fun searchRepository(repository: TdlibSearchRepository): SearchRepository

    @Binds
    fun mentionRepository(repository: TdlibMentionRepository): MentionRepository

    @Binds
    fun unreadPostsRepository(repository: TdlibUnreadPostsRepository): UnreadPostsRepository

    @Binds
    fun contactRepository(repository: TdlibContactRepository): ContactRepository

    @Binds
    fun contactSyncRepository(repository: TdlibContactSyncRepository): ContactSyncRepository

    @Binds
    fun chatCreationRepository(repository: TdlibChatCreationRepository): ChatCreationRepository

    @Binds
    fun storageRepository(repository: TdlibStorageRepository): StorageRepository

    @Binds
    fun privacyRepository(repository: TdlibPrivacyRepository): PrivacyRepository

    @Binds
    fun archiveSettingsRepository(repository: TdlibArchiveSettingsRepository): ArchiveSettingsRepository

    @Binds
    fun blockListRepository(repository: TdlibBlockListRepository): BlockListRepository

    @Binds
    fun userProfileRepository(repository: TdlibUserProfileRepository): UserProfileRepository

    @Binds
    fun groupInfoRepository(repository: TdlibGroupInfoRepository): GroupInfoRepository

    @Binds
    fun groupAdministrationRepository(repository: TdlibGroupAdministrationRepository): GroupAdministrationRepository

    @Binds
    fun inviteLinkRepository(repository: TdlibInviteLinkRepository): InviteLinkRepository

    @Binds
    fun chatJoinRepository(repository: TdlibChatJoinRepository): ChatJoinRepository

    @Binds
    fun chatBoostRepository(repository: TdlibChatBoostRepository): ChatBoostRepository

    @Binds
    fun storyPostRepository(repository: TdlibStoryPostRepository): StoryPostRepository

    @Binds
    fun storyAlbumRepository(repository: TdlibStoryAlbumRepository): StoryAlbumRepository

    @Binds
    fun profileMusicRepository(repository: TdlibProfileMusicRepository): ProfileMusicRepository

    @Binds
    fun sharedMediaRepository(repository: TdlibSharedMediaRepository): SharedMediaRepository

    @Binds
    fun sessionRepository(repository: TdlibSessionRepository): SessionRepository

    @Binds
    fun chatFolderRepository(repository: TdlibChatFolderRepository): ChatFolderRepository

    @Binds
    fun accountRepository(repository: TdlibAccountRepository): AccountRepository

    @Binds
    fun phoneNumberChangeRepository(repository: TdlibPhoneNumberChangeRepository): PhoneNumberChangeRepository

    @Binds
    fun loginEmailRepository(repository: TdlibLoginEmailRepository): LoginEmailRepository

    @Binds
    fun joinRequestRepository(repository: TdlibJoinRequestRepository): JoinRequestRepository

    @Binds
    fun chatEventLogRepository(repository: TdlibChatEventLogRepository): ChatEventLogRepository

    @Binds
    fun chatStatisticsRepository(repository: TdlibChatStatisticsRepository): ChatStatisticsRepository

    @Binds
    fun chatSettingsRepository(repository: TdlibChatSettingsRepository): ChatSettingsRepository

    @Binds
    fun reactionNotificationRepository(repository: TdlibReactionNotificationRepository): ReactionNotificationRepository

    @Binds
    fun accountFreezeRepository(repository: TdlibAccountFreezeRepository): AccountFreezeRepository

    @Binds
    fun oauthLoginRepository(repository: TdlibOauthLoginRepository): OauthLoginRepository

    @Binds
    fun quickReactionRepository(repository: TdlibQuickReactionRepository): QuickReactionRepository

    @Binds
    fun birthdayRepository(repository: TdlibBirthdayRepository): BirthdayRepository

    @Binds
    fun connectedWebsiteRepository(repository: TdlibConnectedWebsiteRepository): ConnectedWebsiteRepository

    @Binds
    fun passkeyRepository(repository: TdlibPasskeyRepository): PasskeyRepository

    @Binds
    fun contactJoinedRepository(repository: TdlibContactJoinedRepository): ContactJoinedRepository

    @Binds
    fun dataOptionsRepository(repository: TdlibDataOptionsRepository): DataOptionsRepository

    @Binds
    fun frequentContactsRepository(repository: TdlibFrequentContactsRepository): FrequentContactsRepository

    @Binds
    fun personalChannelRepository(repository: TdlibPersonalChannelRepository): PersonalChannelRepository

    @Binds
    fun proxyRepository(repository: TdlibProxyRepository): ProxyRepository

    @Binds
    fun networkUsageRepository(repository: TdlibNetworkUsageRepository): NetworkUsageRepository

    @Binds
    fun twoStepVerificationRepository(repository: TdlibTwoStepVerificationRepository): TwoStepVerificationRepository

    @Binds
    fun sendAsRepository(repository: TdlibSendAsRepository): SendAsRepository

    @Binds
    fun chatSearchRepository(repository: TdlibChatSearchRepository): ChatSearchRepository

    @Binds
    fun botButtonRepository(repository: TdlibBotButtonRepository): BotButtonRepository

    @Binds
    fun pollRepository(repository: TdlibPollRepository): PollRepository

    @Binds
    fun checklistRepository(repository: TdlibChecklistRepository): ChecklistRepository

    @Binds
    fun chatActionBarRepository(repository: TdlibChatActionBarRepository): ChatActionBarRepository

    @Binds
    fun suggestedPostRepository(repository: TdlibSuggestedPostRepository): SuggestedPostRepository

    @Binds
    fun giveawayRepository(repository: TdlibGiveawayRepository): GiveawayRepository

    @Binds
    fun botInfoRepository(repository: TdlibBotInfoRepository): BotInfoRepository

    @Binds
    fun inlineBotRepository(repository: TdlibInlineBotRepository): InlineBotRepository

    @Binds
    fun miniAppRepository(repository: TdlibMiniAppRepository): MiniAppRepository

    @Binds
    fun miniAppConsentRepository(repository: FileMiniAppConsentRepository): MiniAppConsentRepository

    @Binds
    fun secretChatRepository(repository: TdlibSecretChatRepository): SecretChatRepository

    @Binds
    fun communityRepository(repository: TdlibCommunityRepository): CommunityRepository

    @Binds
    fun accentColorRepository(repository: TdlibAccentColorRepository): AccentColorRepository

    @Binds
    fun wallpaperRepository(repository: TdlibWallpaperRepository): WallpaperRepository

    @Binds
    fun aiTextRepository(repository: TdlibAiTextRepository): AiTextRepository

    @Binds
    fun stickerSetCreationRepository(repository: TdlibStickerSetCreationRepository): StickerSetCreationRepository

    @Binds
    fun stickerMakerRepository(repository: TdlibStickerMakerRepository): StickerMakerRepository

    @Binds
    fun welcomeMessageRepository(repository: TdlibWelcomeMessageRepository): WelcomeMessageRepository

    @Binds
    fun storyRepository(repository: TdlibStoryRepository): StoryRepository

    @Binds
    fun callRepository(repository: TdlibCallRepository): CallRepository

    @Binds
    fun callHistoryRepository(repository: TdlibCallHistoryRepository): CallHistoryRepository

    @Binds
    fun downloadsRepository(repository: TdlibDownloadsRepository): DownloadsRepository

    @Binds
    fun groupCallRepository(repository: TdlibGroupCallRepository): GroupCallRepository

    @Binds
    fun conferenceCallRepository(repository: TdlibConferenceCallRepository): ConferenceCallRepository

    @Binds
    fun profileRepository(repository: TdlibProfileRepository): ProfileRepository

    @Binds
    fun notificationRepository(repository: TdlibNotificationRepository): NotificationRepository

    @Binds
    fun notificationSettingsRepository(repository: TdlibNotificationSettingsRepository): NotificationSettingsRepository

    @Binds
    fun stickerRepository(repository: TdlibStickerRepository): StickerRepository

    @Binds
    fun emojiSearchRepository(repository: TdlibEmojiSearchRepository): EmojiSearchRepository

    @Binds
    fun savedGifRepository(repository: TdlibSavedGifRepository): SavedGifRepository

    @Binds
    fun savedMessagesTagRepository(repository: TdlibSavedMessagesTagRepository): SavedMessagesTagRepository

    @Binds
    fun stickerSetRepository(repository: TdlibStickerSetRepository): StickerSetRepository

    @Binds
    fun linkRepository(repository: TdlibLinkRepository): LinkRepository

    @Binds
    fun shareRepository(repository: TdlibShareRepository): ShareRepository

    @Binds
    fun translationRepository(repository: TdlibTranslationRepository): TranslationRepository

    @Binds
    fun transcriptRepository(repository: FileTranscriptRepository): TranscriptRepository

    @Binds
    fun reminderRepository(repository: FileReminderRepository): ReminderRepository

    @Binds
    fun birthdayReminderRepository(repository: FileBirthdayReminderRepository): BirthdayReminderRepository

    @Binds
    fun chatNoteRepository(repository: FileChatNoteRepository): ChatNoteRepository

    @Binds
    fun unansweredDismissalRepository(repository: FileUnansweredDismissalRepository): UnansweredDismissalRepository

    @Binds
    fun chatOpeningsRepository(repository: FileChatOpeningsRepository): ChatOpeningsRepository

    @Binds
    fun bookmarkRepository(repository: FileBookmarkRepository): BookmarkRepository

    @Binds
    fun keptMessagesRepository(repository: FileKeptMessagesRepository): KeptMessagesRepository

    @Binds
    fun keptMediaRepository(repository: FileKeptMediaRepository): KeptMediaRepository

    @Binds
    fun localFolderRepository(repository: FileLocalFolderRepository): LocalFolderRepository

    @Binds
    fun streaksRepository(repository: FileStreaksRepository): StreaksRepository

    @Binds
    fun quickReplyRepository(repository: FileQuickReplyRepository): QuickReplyRepository

    @Binds
    fun hiddenChatsRepository(repository: FileHiddenChatsRepository): HiddenChatsRepository

    @Binds
    fun snippetRepository(repository: FileSnippetRepository): SnippetRepository

    @Binds
    fun keywordHitRepository(repository: TdlibKeywordHitRepository): KeywordHitRepository

    @Binds
    fun customEmojiRepository(repository: TdlibCustomEmojiRepository): CustomEmojiRepository

    @Binds
    fun chatExportRepository(repository: TdlibChatExportRepository): ChatExportRepository

    @Binds
    fun chatExporter(exporter: DocumentChatExporter): ChatExporter

    @Binds
    fun pushRepository(repository: TdlibPushRepository): PushRepository
}
