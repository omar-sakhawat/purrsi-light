package dev.purrsi.gram.feature.settings.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.component.AvatarShape
import dev.purrsi.gram.core.ui.component.LocalIsDemo
import dev.purrsi.gram.core.ui.text.LocalPhoneNumbersHidden
import dev.purrsi.gram.core.ui.text.maskPhoneNumber
import dev.purrsi.gram.core.ui.text.userContent
import dev.purrsi.gram.core.ui.theme.experimentalTypography
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.feature.settings.ui.AccountLabel
import dev.purrsi.gram.feature.settings.ui.AccountUiModel
import dev.purrsi.gram.core.ui.R as UiR

/**
 * The account at the top of Settings home (`docs/DESIGN_SYSTEM.md` §13.9): the block Telegram 12.4's Settings draws
 * (phase 4) — the avatar (`experimentalAccountAvatar`) centered with its camera badge, the name under it as a
 * heading, and the phone number with the username in one line beneath, as "+888 992 911 • @alice" reads, the number
 * masked with the eye button that shows it on this screen (while "Hide phone numbers" is on it stays masked, without
 * the button). In the demo a "Demo" label stands in the number's place, and a Telegram Premium subscriber's card
 * says "Premium" under the line. The card's actions are icons: "QR code" ([onQrCode]) and, where there is anything
 * to switch to ([switcher]), the account menu; "Edit profile" is the home's Account row.
 */
@Composable
internal fun AccountCard(
    account: AccountUiModel,
    onQrCode: () -> Unit,
    switcher: AccountSwitcher?,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val spacing = MaterialTheme.spacing
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraLargeIncreased)
                .background(colors.primaryContainer)
                .padding(spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.medium),
    ) {
        CardAvatar(account)
        Text(
            text = account.name,
            modifier = Modifier.semantics { heading() },
            color = colors.onPrimaryContainer,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = MaterialTheme.experimentalTypography.headlineSmallWide.userContent,
        )
        ContactLine(account)
        // "Premium" for Telegram Premium subscribers, a status and never an offer (REQUIREMENTS.md §1.2).
        if (account.isPremium && !LocalIsDemo.current) {
            AccountLabel(
                text = stringResource(R.string.settings_account_premium),
                container = colors.tertiaryContainer,
                content = colors.onTertiaryContainer,
                modifier = Modifier.padding(vertical = spacing.extraSmall),
            )
        }
        if (LocalIsDemo.current) {
            AccountLabel(
                text = stringResource(R.string.settings_account_demo),
                container = colors.onPrimaryContainer,
                content = colors.primaryContainer,
                modifier = Modifier.padding(top = spacing.extraSmall),
            )
        }
        CardActions(onQrCode, switcher)
    }
}

/** The avatar in `Cookie9Sided` and its camera badge, decorative: "Edit profile" changes the photo. */
@Composable
private fun CardAvatar(account: AccountUiModel) {
    val sizes = MaterialTheme.sizes
    val colors = MaterialTheme.colorScheme
    Box {
        Avatar(
            photo = account.photo,
            name = account.name,
            id = account.userId,
            size = sizes.experimentalAccountAvatar,
            // The group shape's Cookie9Sided, as the owner's board draws the account.
            shape = AvatarShape.Circle,
        )
        Icon(
            painter = painterResource(UiR.drawable.ic_photo_camera_filled),
            contentDescription = null,
            modifier =
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(sizes.avatarBadge)
                    .background(colors.tertiaryContainer, CircleShape)
                    .border(sizes.avatarRing, colors.primaryContainer, CircleShape)
                    .padding((sizes.avatarBadge - sizes.badgeIcon) / 2),
            tint = colors.onTertiaryContainer,
        )
    }
}

/**
 * The phone number and the username in one centered line, as Telegram's Settings draws them; the number is masked
 * until the eye button shows it, and always masked while "Hide phone numbers" is on.
 */
@Composable
private fun ContactLine(account: AccountUiModel) {
    val hiddenEverywhere = LocalPhoneNumbersHidden.current
    var shown by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val username = account.username?.let { stringResource(R.string.settings_account_username, it) }
    val phone =
        when {
            LocalIsDemo.current || account.phoneNumber.isEmpty() -> null
            shown && !hiddenEverywhere -> account.phoneNumber
            else -> maskPhoneNumber(account.phoneNumber)
        }
    val text = listOfNotNull(phone, username).joinToString(separator = " \u2022 ")
    if (text.isEmpty()) return
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            color = colors.onPrimaryContainer,
            style = MaterialTheme.typography.bodyMedium.userContent,
        )
        if (phone != null && !hiddenEverywhere) {
            IconButton(onClick = { shown = !shown }, shapes = IconButtonDefaults.shapes()) {
                Icon(
                    painter =
                        painterResource(
                            if (shown) UiR.drawable.ic_visibility_off else UiR.drawable.ic_visibility,
                        ),
                    contentDescription =
                        stringResource(
                            if (shown) R.string.settings_home_hide_phone else R.string.settings_home_show_phone,
                        ),
                    tint = colors.onPrimaryContainer,
                )
            }
        }
    }
}

/** The card's icon actions, centered: "QR code" and the account menu's button, where there is one. */
@Composable
private fun CardActions(
    onQrCode: () -> Unit,
    switcher: AccountSwitcher?,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledTonalIconButton(onClick = onQrCode, shapes = IconButtonDefaults.shapes()) {
            Icon(
                painter = painterResource(UiR.drawable.ic_qr_code),
                contentDescription = stringResource(R.string.settings_home_qr_code),
            )
        }
        switcher?.let { SwitchAccountButton(it) }
    }
}

/**
 * The account menu from the card: an expressive [DropdownMenuPopup] of the other accounts (avatar, name, their unread
 * chats in a `primary` badge), then "Add account" in a second group while one can be added.
 */
@Composable
private fun SwitchAccountButton(switcher: AccountSwitcher) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Box {
        FilledTonalIconButton(onClick = { expanded = true }, shapes = IconButtonDefaults.shapes()) {
            Icon(
                painter = painterResource(R.drawable.ic_switch_account),
                contentDescription = stringResource(R.string.settings_home_switch_account),
            )
        }
        DropdownMenuPopup(expanded = expanded, onDismissRequest = { expanded = false }) {
            AccountMenuItems(switcher, onDone = { expanded = false })
        }
    }
}

/** The account menu's groups: the other accounts, then "Add account"; [onDone] closes the menu before acting. */
@Composable
private fun AccountMenuItems(
    switcher: AccountSwitcher,
    onDone: () -> Unit,
) {
    val groups = (if (switcher.accounts.isEmpty()) 0 else 1) + (if (switcher.canAdd) 1 else 0)
    if (switcher.accounts.isNotEmpty()) {
        DropdownMenuGroup(shapes = MenuDefaults.groupShape(index = 0, count = groups)) {
            switcher.accounts.forEachIndexed { index, account ->
                DropdownMenuItem(
                    onClick = {
                        onDone()
                        switcher.onSwitch(account.slot)
                    },
                    text = {
                        Text(
                            account.name,
                            maxLines = 1,
                            style = MaterialTheme.typography.bodyLarge.userContent,
                        )
                    },
                    shape = MenuDefaults.itemShape(index, switcher.accounts.size).shape,
                    leadingIcon = {
                        Avatar(
                            photo = account.photo,
                            name = account.name,
                            id = account.userId,
                            size = MaterialTheme.sizes.avatarExtraSmall,
                            account = account.slot,
                        )
                    },
                    trailingContent =
                        if (account.unreadChats > 0) {
                            {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ) { Text(account.unreadChats.toString()) }
                            }
                        } else {
                            null
                        },
                )
            }
        }
    }
    if (switcher.canAdd) {
        DropdownMenuGroup(shapes = MenuDefaults.groupShape(index = groups - 1, count = groups)) {
            DropdownMenuItem(
                onClick = {
                    onDone()
                    switcher.onAdd()
                },
                text = { Text(stringResource(R.string.settings_add_account)) },
                shape = MenuDefaults.itemShape(0, 1).shape,
                leadingIcon = { Icon(painterResource(UiR.drawable.ic_person_add), contentDescription = null) },
            )
        }
    }
}
