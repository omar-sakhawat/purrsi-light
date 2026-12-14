package dev.purrsi.gram.feature.settings.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavGraphBuilder
import androidx.navigation.toRoute
import dev.purrsi.gram.core.domain.model.PrivacyExceptionSide
import dev.purrsi.gram.core.domain.model.PrivacySetting
import dev.purrsi.gram.core.navigation.ActiveSessionsRoute
import dev.purrsi.gram.core.navigation.AutoDeleteRoute
import dev.purrsi.gram.core.navigation.BlockedUsersRoute
import dev.purrsi.gram.core.navigation.ConnectedWebsitesRoute
import dev.purrsi.gram.core.navigation.DeleteAccountRoute
import dev.purrsi.gram.core.navigation.LockedChatsRoute
import dev.purrsi.gram.core.navigation.LoginEmailRoute
import dev.purrsi.gram.core.navigation.NewChatPrivacyRoute
import dev.purrsi.gram.core.navigation.PasscodeLockRoute
import dev.purrsi.gram.core.navigation.PasskeysRoute
import dev.purrsi.gram.core.navigation.PrivacyExceptionsRoute
import dev.purrsi.gram.core.navigation.PrivacySecurityRoute
import dev.purrsi.gram.core.navigation.PrivacySettingRoute
import dev.purrsi.gram.core.navigation.TwoStepVerificationRoute
import dev.purrsi.gram.feature.settings.ui.PrivacySecurityPage
import dev.purrsi.gram.feature.settings.ui.passkeys.PasskeysLink
import dev.purrsi.gram.feature.settings.ui.BlockedUsersRoute as BlockedUsersScreenRoute
import dev.purrsi.gram.feature.settings.ui.PrivacySecurityRoute as PrivacySecurityScreenRoute
import dev.purrsi.gram.feature.settings.ui.PrivacySettingRoute as PrivacySettingScreenRoute
import dev.purrsi.gram.feature.settings.ui.lockedchats.LockedChatsRoute as LockedChatsScreenRoute
import dev.purrsi.gram.feature.settings.ui.passkeys.PasskeysRoute as PasskeysScreenRoute
import dev.purrsi.gram.feature.settings.ui.privacy.exceptions.PrivacyExceptionsRoute as PrivacyExceptionsScreenRoute
import dev.purrsi.gram.feature.settings.ui.privacy.messages.NewChatPrivacyRoute as NewChatPrivacyScreenRoute
import dev.purrsi.gram.feature.settings.ui.websites.ConnectedWebsitesRoute as ConnectedWebsitesScreenRoute

/**
 * Privacy and security and the privacy pages above it: each setting, its exceptions, who can message the user, and
 * blocked users. The pages of the account, sessions, the passcode and 2-step verification it opens are elsewhere.
 */
internal fun NavGraphBuilder.privacyPages(
    onOpen: (route: Any) -> Unit,
    onBack: () -> Unit,
) {
    settingsPage<PrivacySecurityRoute> {
        PrivacySecurityScreenRoute(onOpen = { onOpen(it.route) }, onBack = onBack)
    }
    settingsPage<NewChatPrivacyRoute> { NewChatPrivacyScreenRoute(onBack = onBack) }
    settingsPage<PrivacyExceptionsRoute> { entry ->
        val route = entry.toRoute<PrivacyExceptionsRoute>()
        val setting = PrivacySetting.entries.firstOrNull { it.name == route.setting } ?: PrivacySetting.LastSeen
        val side = if (route.always) PrivacyExceptionSide.Always else PrivacyExceptionSide.Never
        PrivacyExceptionsScreenRoute(setting = setting, side = side, onBack = onBack)
    }
    settingsPage<PrivacySettingRoute> { entry ->
        val setting = PrivacySetting.entries.firstOrNull { it.name == entry.toRoute<PrivacySettingRoute>().setting }
        if (setting != null) {
            PrivacySettingScreenRoute(
                setting = setting,
                onBack = onBack,
                onOpenExceptions = { side ->
                    onOpen(PrivacyExceptionsRoute(setting.name, always = side == PrivacyExceptionSide.Always))
                },
            )
        } else {
            // A setting this version does not know, e.g. from a back stack restored after an update.
            LaunchedEffect(Unit) { onBack() }
        }
    }
    settingsPage<BlockedUsersRoute> { BlockedUsersScreenRoute(onBack = onBack) }
    settingsPage<ConnectedWebsitesRoute> { ConnectedWebsitesScreenRoute(onBack = onBack) }
    settingsPage<PasskeysRoute> {
        PasskeysScreenRoute(
            onOpen = { link ->
                when (link) {
                    PasskeysLink.TwoStepVerification -> onOpen(TwoStepVerificationRoute)
                    PasskeysLink.ActiveSessions -> onOpen(ActiveSessionsRoute)
                }
            },
            onBack = onBack,
        )
    }
    settingsPage<LockedChatsRoute> {
        LockedChatsScreenRoute(onOpenPasscodeLock = { onOpen(PasscodeLockRoute) }, onBack = onBack)
    }
}

private val PrivacySecurityPage.route: Any
    get() =
        when (this) {
            is PrivacySecurityPage.Setting -> PrivacySettingRoute(setting.name)
            PrivacySecurityPage.BlockedUsers -> BlockedUsersRoute
            PrivacySecurityPage.ActiveSessions -> ActiveSessionsRoute
            PrivacySecurityPage.Websites -> ConnectedWebsitesRoute
            PrivacySecurityPage.Passkeys -> PasskeysRoute
            PrivacySecurityPage.TwoStepVerification -> TwoStepVerificationRoute
            PrivacySecurityPage.PasscodeLock -> PasscodeLockRoute
            PrivacySecurityPage.LockedChats -> LockedChatsRoute
            PrivacySecurityPage.DeleteAccount -> DeleteAccountRoute
            PrivacySecurityPage.LoginEmail -> LoginEmailRoute
            PrivacySecurityPage.AutoDelete -> AutoDeleteRoute
            PrivacySecurityPage.NewChats -> NewChatPrivacyRoute
        }
