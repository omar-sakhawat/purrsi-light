package dev.purrsi.gram.feature.instaview.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.PersianCount
import dev.purrsi.gram.feature.instaview.R
import dev.purrsi.gram.feature.instaview.icon.InstaAddIcon
import dev.purrsi.gram.feature.instaview.icon.InstaChevronIcon
import dev.purrsi.gram.feature.instaview.icon.InstaMenuIcon
import dev.purrsi.gram.feature.instaview.icon.InstaThreadsIcon

/**
 * The InstaView profile tab (docs/INSTAVIEW.md §5, from the owner's screenshots): the top bar, the avatar with its
 * ring and badge at the right, the name and the stats beside it, then the sections below. Every number is the
 * account's own.
 */
@Composable
@Suppress("DEPRECATION") // LocalClipboardManager still copies fine; LocalClipboard migration comes later.
internal fun InstaProfileTab(
    modifier: Modifier = Modifier,
    onEditProfile: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenFollows: () -> Unit = {},
    viewModel: InstaProfileViewModel = hiltViewModel(),
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    val me by viewModel.me.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize().background(colors.page)) {
        InstaProfileTopBar(username = me.username, onOpenSettings = onOpenSettings)
        InstaProfileIdentity(me, onOpenFollows = onOpenFollows)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = dim.large),
            horizontalArrangement = Arrangement.spacedBy(dim.small),
        ) {
            ProfileChip(
                label = stringResource(R.string.insta_edit_profile),
                modifier = Modifier.weight(1f),
                onClick = onEditProfile,
            )
            ProfileChip(
                label = stringResource(R.string.insta_share_profile),
                modifier = Modifier.weight(1f),
                onClick = {
                    viewModel.shareLink { url ->
                        clipboard.setText(AnnotatedString(url))
                        copied = true
                    }
                },
            )
        }
        if (copied) {
            Text(
                stringResource(R.string.insta_copied),
                color = colors.secondary,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = dim.large),
            )
        }
        InstaProfileSections(me)
    }
}

/**
 * The profile's top bar: the menu and threads-ish mark at the end (left), the username centered with its chevron
 * and notice dot, the new-post plus at the start (right) — as the screenshots have them.
 */
@Composable
private fun InstaProfileTopBar(
    username: String,
    onOpenSettings: () -> Unit = {},
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InstaAddIcon(color = colors.text)
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    username.removePrefix("@").ifBlank { "purrsi" },
                    color = colors.text,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.width(dim.xSmall))
            InstaChevronIcon(color = colors.text)
            Spacer(Modifier.width(dim.xSmall))
            Box(
                Modifier
                    .size(dim.xSmall)
                    .clip(CircleShape)
                    .background(colors.heart),
            )
        }
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            InstaThreadsIcon(color = colors.text)
            Spacer(Modifier.width(dim.small))
            InstaMenuIcon(color = colors.text, modifier = Modifier.clickable(onClick = onOpenSettings))
        }
    }
}

/** The avatar with its ring and "+" badge at the right, the name and the stats beside it (docs/INSTAVIEW.md §5). */
@Composable
private fun InstaProfileIdentity(
    me: InstaProfileUi,
    onOpenFollows: () -> Unit = {},
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                Modifier
                    .size(dim.profileAvatar)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(colors.ringGradient))
                    .padding(dim.ringPadding)
                    .clip(CircleShape)
                    .background(colors.page),
            ) {
                Avatar(
                    photo = me.photo,
                    name = me.name,
                    id = 1L,
                    size = dim.profileAvatar - dim.ringPadding - dim.ringPadding,
                )
            }
            Box(
                Modifier
                    .size(dim.badge)
                    .clip(CircleShape)
                    .background(colors.blue),
                contentAlignment = Alignment.Center,
            ) {
                InstaAddIcon(color = colors.page, modifier = Modifier.size(dim.badge))
            }
        }
        Spacer(Modifier.width(dim.mediumPlus))
        Column(Modifier.weight(1f)) {
            Text(
                me.name,
                color = colors.text,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            InstaProfileStats(me, onOpenFollows = onOpenFollows)
        }
    }
}

/**
 * The stats under the name: posts, followers and following — the counts of what the messenger really knows
 * (docs/INSTAVIEW.md §5), never a fake.
 */
@Composable
private fun InstaProfileStats(
    me: InstaProfileUi,
    onOpenFollows: () -> Unit = {},
) {
    Row(Modifier.fillMaxWidth()) {
        StatColumn(
            value = PersianCount.format(me.posts),
            label = stringResource(R.string.insta_posts),
            modifier = Modifier.weight(1f),
        )
        StatColumn(
            value = PersianCount.format(me.followers),
            label = stringResource(R.string.insta_followers),
            modifier = Modifier.weight(1f).clickable(onClick = onOpenFollows),
        )
        StatColumn(
            value = PersianCount.format(me.following),
            label = stringResource(R.string.insta_following),
            modifier = Modifier.weight(1f).clickable(onClick = onOpenFollows),
        )
    }
}

/** One stat of the profile: the value above its label, centered in its column. */
@Composable
private fun StatColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalInstaColors.current
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = colors.text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, color = colors.text, style = MaterialTheme.typography.bodyMedium)
    }
}

/** One chip of the profile page: the dark rounded button of the reference layout, really clickable. */
@Composable
private fun ProfileChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Text(
        label,
        color = colors.text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier =
            modifier
                .clip(RoundedCornerShape(dim.medium))
                .background(colors.chip)
                .clickable(onClick = onClick)
                .padding(vertical = dim.small),
    )
}
