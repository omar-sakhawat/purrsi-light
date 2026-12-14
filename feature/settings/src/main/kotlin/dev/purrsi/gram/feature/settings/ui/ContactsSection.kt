package dev.purrsi.gram.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.purrsi.gram.core.domain.model.ContactSyncStatus
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.feature.settings.ui.preview.SettingsPreviewData

// Privacy and security's "Contacts" group (docs/adr/0011-contacts-sync.md), driven by ContactSyncSettingViewModel and
// FrequentContactsViewModel.

/**
 * "Sync contacts": on while sync is on or paused, its summary saying what it does or why it is paused; then "Suggest
 * frequent contacts" once read ([suggestsFrequent]), whose summary says that turning it off clears them; then "Share my
 * phone number with new contacts" once read ([sharesPhoneNumber], off by default, `REQUIREMENTS.md` FR-X9), the choice
 * each new contact's form starts from; then "Birthdays" once read ([showsBirthdays], on by default, FR-X18), whether
 * the Contacts tab shows its Birthdays row.
 */
@Composable
internal fun ContactsSection(
    status: ContactSyncStatus,
    onCheckedChange: (Boolean) -> Unit,
    suggestsFrequent: Boolean? = null,
    onSuggestsFrequentChange: (Boolean) -> Unit = {},
    sharesPhoneNumber: Boolean? = null,
    onSharesPhoneNumberChange: (Boolean) -> Unit = {},
    showsBirthdays: Boolean? = null,
    onShowsBirthdaysChange: (Boolean) -> Unit = {},
) {
    SettingsGroup(title = stringResource(R.string.settings_section_contacts)) {
        item { shapes ->
            SwitchItem(
                title = stringResource(R.string.settings_contact_sync),
                summary =
                    stringResource(
                        when (status) {
                            ContactSyncStatus.Off -> R.string.settings_contact_sync_off
                            ContactSyncStatus.NeedsPermission -> R.string.settings_contact_sync_paused
                            is ContactSyncStatus.On -> R.string.settings_contact_sync_on
                        },
                    ),
                checked = status != ContactSyncStatus.Off,
                shapes = shapes,
                onCheckedChange = onCheckedChange,
            )
        }
        if (suggestsFrequent != null) {
            item { shapes ->
                SwitchItem(
                    title = stringResource(R.string.settings_frequent_contacts),
                    summary = stringResource(R.string.settings_frequent_contacts_summary),
                    checked = suggestsFrequent,
                    shapes = shapes,
                    onCheckedChange = onSuggestsFrequentChange,
                )
            }
        }
        if (sharesPhoneNumber != null) {
            item { shapes ->
                SwitchItem(
                    title = stringResource(R.string.settings_share_phone_number),
                    summary = stringResource(R.string.settings_share_phone_number_summary),
                    checked = sharesPhoneNumber,
                    shapes = shapes,
                    onCheckedChange = onSharesPhoneNumberChange,
                )
            }
        }
        if (showsBirthdays != null) {
            item { shapes ->
                SwitchItem(
                    title = stringResource(R.string.settings_birthdays_row),
                    summary = stringResource(R.string.settings_birthdays_row_summary),
                    checked = showsBirthdays,
                    shapes = shapes,
                    onCheckedChange = onShowsBirthdaysChange,
                )
            }
        }
    }
}

@PurrsiPreviews
@Composable
private fun PrivacySecurityScreenContactSyncOnPreview() {
    PurrsiPreview {
        PrivacySecurityScreen(
            state = SettingsPreviewData.privacySecurity,
            onEvent = {},
            onOpen = {},
            onBack = {},
            contactSync = ContactSyncStatus.On(lastSyncedAt = null),
            sharesPhoneNumber = false,
        )
    }
}

@PurrsiPreviews
@Composable
private fun PrivacySecurityScreenSharePhoneNumberPreview() {
    PurrsiPreview {
        PrivacySecurityScreen(
            state = SettingsPreviewData.privacySecurity,
            onEvent = {},
            onOpen = {},
            onBack = {},
            sharesPhoneNumber = true,
        )
    }
}
