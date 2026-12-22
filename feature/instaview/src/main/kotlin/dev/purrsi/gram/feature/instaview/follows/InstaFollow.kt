package dev.purrsi.gram.feature.instaview.follows

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.User
import dev.purrsi.gram.core.domain.repository.ContactRepository
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.R
import javax.inject.Inject

/**
 * The follow button's real work (owner rule ②): following someone is the messenger's own contact — added by their
 * username where they have one, taken back out with a tap; a row whose user has no username opens their real chat
 * instead, so every button does something real.
 */
class InstaFollowInteractions
    @Inject
    constructor(
        private val contacts: ContactRepository,
    ) {
        /** Whether [user] is followed now: a contact of the account. */
        suspend fun isFollowing(user: User): Boolean = user.isContact

        /**
         * Follows [user] where [following] is, or takes it back; answers where it stands after. Following a user
         * with no username opens nothing to add — the caller falls back to their chat.
         */
        suspend fun setFollowing(
            user: User,
            following: Boolean,
        ): Boolean {
            val username = user.usernames.firstOrNull() ?: return user.isContact
            val outcome =
                if (following) {
                    contacts.addByUsername(username, user.firstName, user.lastName, sharePhoneNumber = false)
                } else {
                    contacts.delete(user.id)
                }
            return if (outcome is Outcome.Success) following else user.isContact
        }

        /** The id of the private chat with [user], to open it. */
        suspend fun privateChatId(user: User): Long? = (contacts.privateChatId(user.id) as? Outcome.Success)?.value
    }

/** One person row: the person and where their follow pill stands. */
data class InstaPersonRow(
    val user: User,
    val following: Boolean,
)

/**
 * One person row of the likes, follows and activity pages (the mock `ui-previews/instaview-likes.svg`): the lettered
 * avatar at the start (right), the name and subtitle beside it, the working follow pill at the end (left).
 */
@Composable
internal fun InstaUserRow(
    user: User,
    subtitle: String,
    following: Boolean,
    onToggleFollow: () -> Unit,
    onOpenChat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = modifier.padding(horizontal = dim.large, vertical = dim.smallPlus),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dim.medium),
    ) {
        Avatar(photo = user.profilePhoto, name = user.firstName, id = user.id, size = dim.rowAvatar)
        Spacer(Modifier.width(dim.small))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                user.firstName,
                color = colors.text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
            )
            if (subtitle.isNotEmpty()) {
                Text(" · ", color = colors.secondary, style = MaterialTheme.typography.labelMedium)
                Text(subtitle, color = colors.secondary, style = MaterialTheme.typography.labelMedium)
            }
        }
        Spacer(Modifier.weight(1f))
        FollowPill(
            following = following,
            hasUsername = user.usernames.isNotEmpty(),
            onClick = { if (user.usernames.isEmpty()) onOpenChat() else onToggleFollow() },
        )
    }
}

/** The row's pill: «دنبال‌کردن» blue where the account does not follow yet, «دنبال‌شدن» chip where it does. */
@Composable
internal fun FollowPill(
    following: Boolean,
    hasUsername: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    val fill = if (following || !hasUsername) colors.chip else colors.blue
    val label =
        if (following) {
            stringResource(R.string.insta_follow_state)
        } else if (hasUsername) {
            stringResource(R.string.insta_follow)
        } else {
            stringResource(R.string.insta_message)
        }
    Text(
        label,
        color = if (following || !hasUsername) colors.text else colors.onBlue,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        modifier =
            Modifier
                .clip(CircleShape)
                .background(fill)
                .clickable(onClick = onClick)
                .padding(horizontal = dim.mediumPlus, vertical = dim.xSmall),
    )
}
