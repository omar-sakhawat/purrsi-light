package dev.purrsi.gram.feature.profile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.component.AvatarShape
import dev.purrsi.gram.core.ui.text.userContent
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.profile.R
import dev.purrsi.gram.core.ui.R as UiR

/** The account's personal channel as a distinct card below its profile music. */
@Composable
internal fun PersonalChannelCard(
    channel: PersonalChannel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier.padding(spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(
                photo = channel.photo,
                name = channel.title,
                id = channel.chatId,
                size = MaterialTheme.sizes.avatarExtraSmall,
                shape = AvatarShape.Circle,
                contentDescription = channel.title,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = channel.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMediumEmphasized.userContent,
                )
                Text(
                    text = stringResource(R.string.profile_personal_channel),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Icon(
                painter = painterResource(UiR.drawable.ic_chevron_right),
                contentDescription = null,
                modifier = Modifier.size(MaterialTheme.sizes.inlineIcon),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
