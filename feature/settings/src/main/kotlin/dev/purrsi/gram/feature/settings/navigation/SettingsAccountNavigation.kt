package dev.purrsi.gram.feature.settings.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.toRoute
import dev.purrsi.gram.core.domain.model.PrivacySetting
import dev.purrsi.gram.core.navigation.AutoDeleteRoute
import dev.purrsi.gram.core.navigation.ChangePhoneNumberRoute
import dev.purrsi.gram.core.navigation.DeleteAccountRoute
import dev.purrsi.gram.core.navigation.EditProfileRoute
import dev.purrsi.gram.core.navigation.LoginEmailRoute
import dev.purrsi.gram.core.navigation.PersonalChannelRoute
import dev.purrsi.gram.core.navigation.PrivacySettingRoute
import dev.purrsi.gram.core.navigation.ProfileColorRoute
import dev.purrsi.gram.feature.settings.ui.EditProfileRoute as EditProfileScreenRoute
import dev.purrsi.gram.feature.settings.ui.account.DeleteAccountRoute as DeleteAccountScreenRoute
import dev.purrsi.gram.feature.settings.ui.account.autodelete.AutoDeleteRoute as AutoDeleteScreenRoute
import dev.purrsi.gram.feature.settings.ui.account.email.LoginEmailRoute as LoginEmailScreenRoute
import dev.purrsi.gram.feature.settings.ui.account.phone.ChangePhoneNumberRoute as ChangePhoneNumberScreenRoute
import dev.purrsi.gram.feature.settings.ui.personal.PersonalChannelRoute as PersonalChannelScreenRoute
import dev.purrsi.gram.feature.settings.ui.profilecolor.ProfileColorRoute as ProfileColorScreenRoute

/**
 * Edit profile, which leaves with [onProfileSaved] once it saved, and Change number, Personal channel and Your color
 * above it; the account's pages above Privacy and security: Login email, Auto-delete messages and Delete account.
 */
internal fun NavGraphBuilder.accountPages(
    onOpen: (route: Any) -> Unit,
    onBack: () -> Unit,
    onProfileSaved: () -> Unit,
) {
    settingsPage<EditProfileRoute> { entry ->
        EditProfileScreenRoute(
            onBack = onBack,
            openPhotoPicker = entry.toRoute<EditProfileRoute>().openPhotoPicker,
            onSaved = onProfileSaved,
            onChangeNumber = { onOpen(ChangePhoneNumberRoute) },
            onOpenBirthdatePrivacy = { onOpen(PrivacySettingRoute(PrivacySetting.Birthdate.name)) },
            onOpenPersonalChannel = { onOpen(PersonalChannelRoute) },
            onOpenProfileColor = { onOpen(ProfileColorRoute) },
        )
    }
    settingsPage<ProfileColorRoute> { ProfileColorScreenRoute(onBack = onBack) }
    settingsPage<PersonalChannelRoute> { PersonalChannelScreenRoute(onBack = onBack) }
    settingsPage<ChangePhoneNumberRoute> { ChangePhoneNumberScreenRoute(onBack = onBack) }
    settingsPage<LoginEmailRoute> { LoginEmailScreenRoute(onBack = onBack) }
    settingsPage<AutoDeleteRoute> { AutoDeleteScreenRoute(onBack = onBack) }
    settingsPage<DeleteAccountRoute> { DeleteAccountScreenRoute(onBack = onBack) }
}
