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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
 * The account at the top of Settings home as Telegram 12.4 draws it (phase 5, 2026-12-16, the owner's screenshot):
 * on the page's own background, no card: the avatar (`experimentalAccountAvatar`) centered with its camera badge, the
 * name under it as a heading, and the phone number with the username in one line beneath, as "+888 992 911 • @alice"
 * reads, the number masked with the eye button that shows it on this screen (while "Hide phone numbers" is on it stays
 * masked, without the button). In the demo a "Demo" label stands in the number's place, and a Telegram Premium
 * subscriber's line says "Premium" below the number. "Edit profile" is the home's first row; the QR code is on the
 * Profile tab and the other accounts are in the card below ([AccountsCard]).
 */
@Composable
internal fun AccountCard(
    account: AccountUiModel,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val spacing = MaterialTheme.spacing
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = spacing.large, vertical = spacing.small),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.small),
    ) {
        CardAvatar(account)
        Text(
            text = account.name,
            modifier = Modifier.semantics { heading() },
            color = colors.onSurface,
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
            )
        }
        if (LocalIsDemo.current) {
            AccountLabel(
                text = stringResource(R.string.settings_account_demo),
                container = colors.secondaryContainer,
                content = colors.onSecondaryContainer,
            )
        }
    }
}

/** The avatar in `CircleShape` and its camera badge, decorative: "Edit profile" changes the photo. */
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
                    .border(sizes.avatarRing, colors.surfaceContainerHigh, CircleShape)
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
            color = colors.onSurfaceVariant,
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
                    tint = colors.onSurfaceVariant,
                )
            }
        }
    }
}
