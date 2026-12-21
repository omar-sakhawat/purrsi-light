package dev.purrsi.gram.feature.instaview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.component.LeftToRightLayout
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.dm.InstaDmTab
import dev.purrsi.gram.feature.instaview.dm.InstaDmViewModel
import dev.purrsi.gram.feature.instaview.feed.InstaFeedTab
import dev.purrsi.gram.feature.instaview.feed.InstaFeedViewModel
import dev.purrsi.gram.feature.instaview.profile.InstaProfileTab
import dev.purrsi.gram.feature.instaview.profile.InstaProfileViewModel
import dev.purrsi.gram.feature.instaview.reels.InstaReelsTab
import dev.purrsi.gram.feature.instaview.reels.InstaReelsViewModel
import dev.purrsi.gram.feature.instaview.search.InstaSearchTab

/**
 * The InstaView shell (owner decision 2026-12-21, `docs/INSTAVIEW.md`): the whole UI dressed as the photo-sharing
 * client's — feed, messages, reels and profile — over the messenger, which keeps every feature. Its five tabs run
 * left-to-right as the owner's screenshots have them: profile, search, messages, reels, home, with home at the end.
 */
@Composable
fun InstaViewShell(
    onOpenChat: (Long) -> Unit,
    onOpenStory: (Long) -> Unit,
    onOpenMedia: (chatId: Long, messageId: Long) -> Unit,
    modifier: Modifier = Modifier,
    feedViewModel: InstaFeedViewModel = hiltViewModel(),
    dmViewModel: InstaDmViewModel = hiltViewModel(),
    reelsViewModel: InstaReelsViewModel = hiltViewModel(),
    profileViewModel: InstaProfileViewModel = hiltViewModel(),
) {
    val colors = LocalInstaColors.current
    var tab by rememberSaveable { mutableStateOf(InstaTab.Home) }
    Box(modifier.fillMaxSize().background(colors.page)) {
        when (tab) {
            InstaTab.Home -> InstaFeedTab(onOpenStory = onOpenStory, viewModel = feedViewModel)
            InstaTab.Search -> InstaSearchTab()
            InstaTab.Dm -> InstaDmTab(onOpenChat = onOpenChat, viewModel = dmViewModel)
            InstaTab.Reels -> InstaReelsTab(onOpenMedia = onOpenMedia, viewModel = reelsViewModel)
            InstaTab.Profile -> InstaProfileTab(viewModel = profileViewModel)
        }
        InstaBottomNav(
            selected = tab,
            onSelect = { tab = it },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

/** The shell's tabs, matching the owner's screenshots: home at the end (the right), profile at the start. */
internal enum class InstaTab {
    Profile,
    Search,
    Dm,
    Reels,
    Home,
}

/**
 * The five-tab bottom bar of the reference client (docs/INSTAVIEW.md §2): the user's avatar with the red dot, search,
 * the paper plane of messages, reels and home with its pick pill — laid out left-to-right as the screenshots show.
 */
@Composable
private fun InstaBottomNav(
    selected: InstaTab,
    onSelect: (InstaTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    LeftToRightLayout(
        modifier = modifier.fillMaxWidth().background(colors.page).height(dim.tabBar),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = dim.small),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InstaNavProfile(selected == InstaTab.Profile) { onSelect(InstaTab.Profile) }
            InstaNavItem(selected == InstaTab.Search, label = stringResource(R.string.insta_tab_search)) {
                onSelect(InstaTab.Search)
            }
            InstaNavItem(selected == InstaTab.Dm, label = stringResource(R.string.insta_tab_dm)) {
                onSelect(InstaTab.Dm)
            }
            InstaNavItem(selected == InstaTab.Reels, label = stringResource(R.string.insta_tab_reels)) {
                onSelect(InstaTab.Reels)
            }
            InstaNavItem(selected == InstaTab.Home, label = stringResource(R.string.insta_tab_home)) {
                onSelect(InstaTab.Home)
            }
        }
    }
}

/** The profile tab button: the user's avatar with the red dot of the new-story pill, as the screenshots have it. */
@Composable
private fun InstaNavProfile(
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    val size = if (selected) dim.navAvatarPicked else dim.navAvatar
    Box(
        modifier = Modifier.padding(dim.small).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(size).clip(CircleShape).background(colors.secondary.copy(alpha = NAV_FADED_ALPHA)),
            contentAlignment = Alignment.Center,
        ) {
            Avatar(photo = null, name = "Purrsi", id = 0L, size = size)
        }
    }
}

/** One tab button: a labeled icon; the picked one gets the pill behind its label, as the screenshots show. */
@Composable
private fun InstaNavItem(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.padding(dim.xSmall).clip(CircleShape).clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(dim.badge)
                .clip(CircleShape)
                .background(if (selected) colors.text else colors.secondary.copy(alpha = NAV_FADED_ALPHA)),
        )
        if (selected) {
            Text(
                label,
                color = colors.text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier =
                    Modifier
                        .padding(start = dim.small)
                        .clip(CircleShape)
                        .background(colors.chip)
                        .padding(horizontal = dim.mediumPlus, vertical = dim.xSmall),
            )
        }
    }
}

/** The un-picked tabs' faded icons ([InstaNavProfile], [InstaNavItem]). */
private const val NAV_FADED_ALPHA = 0.5f
