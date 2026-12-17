package dev.purrsi.gram.feature.settings.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.text.userContent
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.core.ui.theme.unreadBadgeColors
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.feature.settings.ui.OtherAccountUiModel
import dev.purrsi.gram.feature.settings.ui.settingsRowContainerColor
import dev.purrsi.gram.core.ui.R as UiR

/**
 * The Accounts card at the top of Settings home as Telegram 12.4 draws it (phase 5, 2026-12-16, the owner's
 * screenshot): one card under the account's header, its heading "Accounts" ([R.string.settings_accounts]), then one row
 * per other signed-in account — its avatar (`sizes.accountRowAvatar`), its name in the emphasized weight, its unread
 * chats in a `primary` badge where it has any and the chevron that says the row switches accounts — and "Add account"
 * last while one can be added. Each row is `sizes.accountRowHeight` tall, as Telegram's AccountCell measures.
 */
@Composable
internal fun AccountsCard(
    switcher: AccountSwitcher,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .background(settingsRowContainerColor(), MaterialTheme.shapes.large),
    ) {
        Text(
            text = stringResource(R.string.settings_accounts),
            modifier = Modifier.padding(start = spacing.large, end = spacing.large, top = spacing.medium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleSmall,
        )
        Column(Modifier.padding(bottom = spacing.small)) {
            switcher.accounts.forEach { account ->
                AccountRow(account, onClick = { switcher.onSwitch(account.slot) })
            }
            if (switcher.canAdd) {
                AddAccountRow(onClick = switcher.onAdd)
            }
        }
    }
}

/** Another account's row: avatar, name, unread badge and chevron; a tap switches to it. */
@Composable
private fun AccountRow(
    account: OtherAccountUiModel,
    onClick: () -> Unit,
) {
    val spacing = MaterialTheme.spacing
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = MaterialTheme.sizes.accountRowHeight)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = spacing.large, vertical = spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
    ) {
        Avatar(
            photo = account.photo,
            name = account.name,
            id = account.userId,
            size = MaterialTheme.sizes.accountRowAvatar,
            account = account.slot,
        )
        Text(
            text = account.name,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style =
                MaterialTheme.typography.titleMedium.userContent.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
        )
        if (account.unreadChats > 0) {
            // Muted, as Telegram draws another account's count (the owner's screenshot, phase 5).
            val badge = MaterialTheme.colorScheme.unreadBadgeColors(muted = true)
            Badge(
                containerColor = badge.container,
                contentColor = badge.content,
            ) {
                Text(
                    text = account.unreadChats.toString(),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
        Icon(
            painter = painterResource(UiR.drawable.ic_chevron_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** "Add account": plain text in the card's rows, opening a new account's sign-in. */
@Composable
private fun AddAccountRow(onClick: () -> Unit) {
    val spacing = MaterialTheme.spacing
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = MaterialTheme.sizes.accountRowHeight)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = spacing.large, vertical = spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.settings_add_account),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}
