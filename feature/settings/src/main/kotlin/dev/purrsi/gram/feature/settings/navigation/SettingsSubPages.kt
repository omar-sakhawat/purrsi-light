package dev.purrsi.gram.feature.settings.navigation

import dev.purrsi.gram.core.domain.model.AutoDownloadNetwork
import dev.purrsi.gram.core.domain.model.PrivacySetting
import dev.purrsi.gram.core.navigation.AutoDeleteRoute
import dev.purrsi.gram.core.navigation.AutoDownloadRoute
import dev.purrsi.gram.core.navigation.BlockedUsersRoute
import dev.purrsi.gram.core.navigation.ChatsShownFirstRoute
import dev.purrsi.gram.core.navigation.CleanupRoute
import dev.purrsi.gram.core.navigation.ColorThemeRoute
import dev.purrsi.gram.core.navigation.ConnectedWebsitesRoute
import dev.purrsi.gram.core.navigation.DeleteAccountRoute
import dev.purrsi.gram.core.navigation.LocalFoldersRoute
import dev.purrsi.gram.core.navigation.LockedChatsRoute
import dev.purrsi.gram.core.navigation.LoginEmailRoute
import dev.purrsi.gram.core.navigation.MutedWordsRoute
import dev.purrsi.gram.core.navigation.NetworkUsageRoute
import dev.purrsi.gram.core.navigation.NewChatPrivacyRoute
import dev.purrsi.gram.core.navigation.OpenSourceLicensesRoute
import dev.purrsi.gram.core.navigation.PasscodeLockRoute
import dev.purrsi.gram.core.navigation.PasskeysRoute
import dev.purrsi.gram.core.navigation.PersonalChannelRoute
import dev.purrsi.gram.core.navigation.PrivacySettingRoute
import dev.purrsi.gram.core.navigation.ProfileColorRoute
import dev.purrsi.gram.core.navigation.ProxiesRoute
import dev.purrsi.gram.core.navigation.QuickReactionRoute
import dev.purrsi.gram.core.navigation.QuickRepliesRoute
import dev.purrsi.gram.core.navigation.RaiseToListenRoute
import dev.purrsi.gram.core.navigation.ReactionNotificationsRoute
import dev.purrsi.gram.core.navigation.SnippetsRoute
import dev.purrsi.gram.core.navigation.StickerSetListRoute
import dev.purrsi.gram.core.navigation.StickersRoute
import dev.purrsi.gram.core.navigation.SwipeActionsRoute
import dev.purrsi.gram.core.navigation.TranscriptionSettingsRoute
import dev.purrsi.gram.core.navigation.TwoStepVerificationRoute
import dev.purrsi.gram.core.navigation.WallpaperRoute
import dev.purrsi.gram.feature.settings.ui.SettingsSubPage

/** The route of the page settings search opens above its parent page, as that parent opens it. */
internal val SettingsSubPage.route: Any
    get() =
        when (this) {
            SettingsSubPage.ColorTheme -> ColorThemeRoute
            SettingsSubPage.ChatWallpaper -> WallpaperRoute
            SettingsSubPage.DoubleTapReaction -> QuickReactionRoute
            SettingsSubPage.SwipeActions -> SwipeActionsRoute
            SettingsSubPage.ChatsShownFirst -> ChatsShownFirstRoute
            SettingsSubPage.MutedWords -> MutedWordsRoute
            SettingsSubPage.Cleanup -> CleanupRoute
            SettingsSubPage.Snippets -> SnippetsRoute
            SettingsSubPage.QuickReplies -> QuickRepliesRoute
            SettingsSubPage.LocalFolders -> LocalFoldersRoute
            SettingsSubPage.Transcription -> TranscriptionSettingsRoute
            SettingsSubPage.RaiseToListen -> RaiseToListenRoute
            SettingsSubPage.TrendingStickers -> StickerSetListRoute(archived = false, emoji = false)
            SettingsSubPage.ArchivedStickers -> StickerSetListRoute(archived = true, emoji = false)
            SettingsSubPage.CustomEmoji -> StickersRoute(emoji = true)
            SettingsSubPage.ReactionNotifications -> ReactionNotificationsRoute
            SettingsSubPage.AutoDownloadMobile -> AutoDownloadRoute(AutoDownloadNetwork.Mobile.name)
            SettingsSubPage.AutoDownloadWiFi -> AutoDownloadRoute(AutoDownloadNetwork.WiFi.name)
            SettingsSubPage.AutoDownloadRoaming -> AutoDownloadRoute(AutoDownloadNetwork.Roaming.name)
            SettingsSubPage.Proxies -> ProxiesRoute
            SettingsSubPage.NetworkUsage -> NetworkUsageRoute
            SettingsSubPage.Licenses -> OpenSourceLicensesRoute
            SettingsSubPage.LastSeen -> privacy(PrivacySetting.LastSeen)
            SettingsSubPage.PhoneNumberPrivacy -> privacy(PrivacySetting.PhoneNumber)
            SettingsSubPage.ProfilePhotoPrivacy -> privacy(PrivacySetting.ProfilePhoto)
            SettingsSubPage.BioPrivacy -> privacy(PrivacySetting.Bio)
            SettingsSubPage.BirthdayPrivacy -> privacy(PrivacySetting.Birthdate)
            SettingsSubPage.ForwardedMessagesPrivacy -> privacy(PrivacySetting.ForwardedMessages)
            SettingsSubPage.CallsPrivacy -> privacy(PrivacySetting.Calls)
            SettingsSubPage.InvitationsPrivacy -> privacy(PrivacySetting.ChatInvites)
            SettingsSubPage.VoiceMessagesPrivacy -> privacy(PrivacySetting.VoiceMessages)
            SettingsSubPage.NewChats -> NewChatPrivacyRoute
            SettingsSubPage.BlockedUsers -> BlockedUsersRoute
            SettingsSubPage.Websites -> ConnectedWebsitesRoute
            SettingsSubPage.Passkeys -> PasskeysRoute
            SettingsSubPage.TwoStepVerification -> TwoStepVerificationRoute
            SettingsSubPage.PasscodeLock -> PasscodeLockRoute
            SettingsSubPage.LockedChats -> LockedChatsRoute
            SettingsSubPage.AutoDelete -> AutoDeleteRoute
            SettingsSubPage.DeleteAccount -> DeleteAccountRoute
            SettingsSubPage.LoginEmail -> LoginEmailRoute
            SettingsSubPage.PersonalChannel -> PersonalChannelRoute
            SettingsSubPage.ProfileColor -> ProfileColorRoute
        }

private fun privacy(setting: PrivacySetting) = PrivacySettingRoute(setting.name)
