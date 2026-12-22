package dev.purrsi.gram.feature.instaview

import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.purrsi.gram.core.domain.model.SettingsPage
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.component.LeftToRightLayout
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.InstaActionsViewModel
import dev.purrsi.gram.feature.instaview.activity.InstaActivityScreen
import dev.purrsi.gram.feature.instaview.dm.InstaDmTab
import dev.purrsi.gram.feature.instaview.dm.InstaDmViewModel
import dev.purrsi.gram.feature.instaview.editprofile.InstaEditProfileScreen
import dev.purrsi.gram.feature.instaview.feed.InstaFeedTab
import dev.purrsi.gram.feature.instaview.feed.InstaFeedViewModel
import dev.purrsi.gram.feature.instaview.feed.InstaPost
import dev.purrsi.gram.feature.instaview.follows.InstaFollowsScreen
import dev.purrsi.gram.feature.instaview.icon.InstaHomeIcon
import dev.purrsi.gram.feature.instaview.icon.InstaReelsIcon
import dev.purrsi.gram.feature.instaview.icon.InstaSearchIcon
import dev.purrsi.gram.feature.instaview.icon.InstaShareIcon
import dev.purrsi.gram.feature.instaview.likes.InstaLikesScreen
import dev.purrsi.gram.feature.instaview.post.InstaPostDetailScreen
import dev.purrsi.gram.feature.instaview.post.InstaPostDetailViewModel
import dev.purrsi.gram.feature.instaview.profile.InstaProfileTab
import dev.purrsi.gram.feature.instaview.profile.InstaProfileViewModel
import dev.purrsi.gram.feature.instaview.reels.InstaReelsTab
import dev.purrsi.gram.feature.instaview.reels.InstaReelsViewModel
import dev.purrsi.gram.feature.instaview.search.InstaSearchTab
import dev.purrsi.gram.feature.instaview.settings.InstaSavedScreen
import dev.purrsi.gram.feature.instaview.settings.InstaSettingsScreen
import dev.purrsi.gram.feature.instaview.share.InstaShareSheet
import dev.purrsi.gram.feature.instaview.share.InstaShareViewModel
import dev.purrsi.gram.feature.instaview.story.InstaStoryScreen

/**
 * The InstaView shell (owner decision 2026-12-21, `docs/INSTAVIEW.md`): the whole UI dressed as the photo-sharing
 * client's — feed, messages, reels and profile — over the messenger, which keeps every feature. Its five tabs run
 * left-to-right as the owner's screenshots have them: profile, search, messages, reels, home, with home at the end.
 */
@Composable
fun InstaViewShell(
    onOpenChat: (Long) -> Unit,
    onOpenMedia: (chatId: Long, messageId: Long) -> Unit,
    onOpenSettings: (SettingsPage) -> Unit = {},
    modifier: Modifier = Modifier,
    feedViewModel: InstaFeedViewModel = hiltViewModel(),
    dmViewModel: InstaDmViewModel = hiltViewModel(),
    reelsViewModel: InstaReelsViewModel = hiltViewModel(),
    profileViewModel: InstaProfileViewModel = hiltViewModel(),
    actionsViewModel: InstaActionsViewModel = hiltViewModel(),
    postDetailViewModel: InstaPostDetailViewModel = hiltViewModel(),
    shareViewModel: InstaShareViewModel = hiltViewModel(),
) {
    val colors = LocalInstaColors.current
    var tab by rememberSaveable { mutableStateOf(InstaTab.Home) }
    val subScreens = remember { mutableStateListOf<InstaSubScreen>() }
    var sharePost by remember { mutableStateOf<InstaPost?>(null) }
    BackHandler(enabled = sharePost != null || subScreens.isNotEmpty()) {
        if (sharePost != null) sharePost = null else subScreens.removeLastOrNull()
    }
    Box(modifier.fillMaxSize().background(colors.page)) {
        when (tab) {
            InstaTab.Home -> {
                InstaFeedTab(
                    onOpenStory = { subScreens.add(InstaSubScreen.Story(it)) },
                    onOpenActivity = { subScreens.add(InstaSubScreen.Activity) },
                    viewModel = feedViewModel,
                    actionsViewModel = actionsViewModel,
                    onOpenPost = { subScreens.add(InstaSubScreen.PostDetail(it)) },
                    onSharePost = { sharePost = it },
                )
            }

            InstaTab.Search -> {
                InstaSearchTab()
            }

            InstaTab.Dm -> {
                InstaDmTab(onOpenChat = onOpenChat, viewModel = dmViewModel)
            }

            InstaTab.Reels -> {
                InstaReelsTab(
                    onOpenMedia = onOpenMedia,
                    viewModel = reelsViewModel,
                    actionsViewModel = actionsViewModel,
                    onOpenComments = { subScreens.add(InstaSubScreen.PostDetail(it)) },
                    onSharePost = { sharePost = it },
                )
            }

            InstaTab.Profile -> {
                InstaProfileTab(
                    viewModel = profileViewModel,
                    onEditProfile = { subScreens.add(InstaSubScreen.EditProfile) },
                    onOpenSettings = { subScreens.add(InstaSubScreen.Settings) },
                    onOpenFollows = { subScreens.add(InstaSubScreen.Follows) },
                )
            }
        }
        InstaBottomNav(
            selected = tab,
            onSelect = { tab = it },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
        InstaSubScreenHost(subScreens, onOpenChat, onOpenSettings, postDetailViewModel)
        sharePost?.let { post ->
            InstaShareSheet(
                post = post,
                onDismiss = { sharePost = null },
                viewModel = shareViewModel,
            )
        }
    }
}

/** A page the shell pushes over its tabs (owner Track-6): the post and people pages of the photo-sharing look. */
internal sealed interface InstaSubScreen {
    data class PostDetail(
        val post: InstaPost,
    ) : InstaSubScreen

    /** The likers of a post's message. */
    data class Likes(
        val chatId: Long,
        val messageId: Long,
    ) : InstaSubScreen

    /** The account's followers and following. */
    data object Follows : InstaSubScreen

    /** The edit-profile page. */
    data object EditProfile : InstaSubScreen

    /** The settings-and-activity page. */
    data object Settings : InstaSubScreen

    /** The activity page. */
    data object Activity : InstaSubScreen

    /** The saved-posts page. */
    data object Saved : InstaSubScreen

    data class Story(
        val chatId: Long,
    ) : InstaSubScreen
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
            InstaNavItem(
                selected = selected == InstaTab.Search,
                label = stringResource(R.string.insta_tab_search),
                onClick = { onSelect(InstaTab.Search) },
            ) { color -> InstaSearchIcon(color = color) }
            InstaNavItem(
                selected = selected == InstaTab.Dm,
                label = stringResource(R.string.insta_tab_dm),
                onClick = { onSelect(InstaTab.Dm) },
            ) { color -> InstaShareIcon(color = color) }
            InstaNavItem(
                selected = selected == InstaTab.Reels,
                label = stringResource(R.string.insta_tab_reels),
                onClick = { onSelect(InstaTab.Reels) },
            ) { color -> InstaReelsIcon(color = color) }
            InstaNavItem(
                selected = selected == InstaTab.Home,
                label = stringResource(R.string.insta_tab_home),
                onClick = { onSelect(InstaTab.Home) },
            ) { color -> InstaHomeIcon(color = color) }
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

/** One tab button: its icon, the picked one wearing the pill behind it — the label stays its spoken name. */
@Composable
private fun InstaNavItem(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    icon: @Composable (Color) -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Box(
        modifier =
            Modifier
                .padding(dim.xSmall)
                .clip(CircleShape)
                .clickable(onClick = onClick)
                .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .clip(CircleShape)
                    .then(
                        if (selected) {
                            Modifier.background(colors.chip)
                        } else {
                            Modifier
                        },
                    ).padding(dim.smallPlus),
            contentAlignment = Alignment.Center,
        ) {
            icon(if (selected) colors.text else colors.text.copy(alpha = NAV_FADED_ALPHA))
        }
    }
}

/** The un-picked tabs' faded icons ([InstaNavProfile], [InstaNavItem]). */
private const val NAV_FADED_ALPHA = 0.5f

/**
 * The page the shell shows over its tabs: the pushed sub-screen's own page with its real back. Split out so the shell
 * itself stays small (detekt's method length and complexity gates).
 */
@Composable
private fun InstaSubScreenHost(
    subScreens: MutableList<InstaSubScreen>,
    onOpenChat: (Long) -> Unit,
    onOpenSettings: (SettingsPage) -> Unit,
    postDetailViewModel: InstaPostDetailViewModel,
) {
    val sub = subScreens.lastOrNull() ?: return
    val onBack: () -> Unit = {
        subScreens.removeLastOrNull()
        Unit
    }
    when (sub) {
        is InstaSubScreen.PostDetail -> {
            InstaPostDetailScreen(
                onOpenLikes = { subScreens.add(InstaSubScreen.Likes(sub.post.chatId, sub.post.messageId)) },
                post = sub.post,
                onBack = onBack,
                viewModel = postDetailViewModel,
            )
        }

        is InstaSubScreen.Story -> {
            InstaStoryScreen(chatId = sub.chatId, onBack = onBack)
        }

        else -> {
            PeopleSubScreen(sub, subScreens, onOpenChat, onOpenSettings)
        }
    }
}

/** The people pages the shell pushes: likes, follows, edit profile, settings, activity and saved. */
@Composable
private fun PeopleSubScreen(
    sub: InstaSubScreen,
    subScreens: MutableList<InstaSubScreen>,
    onOpenChat: (Long) -> Unit,
    onOpenSettings: (SettingsPage) -> Unit,
) {
    val onBack: () -> Unit = {
        subScreens.removeLastOrNull()
        Unit
    }
    when (sub) {
        is InstaSubScreen.Likes -> {
            InstaLikesScreen(
                chatId = sub.chatId,
                messageId = sub.messageId,
                onBack = onBack,
                onOpenChat = onOpenChat,
            )
        }

        InstaSubScreen.Follows -> {
            InstaFollowsScreen(onBack = onBack, onOpenChat = onOpenChat)
        }

        InstaSubScreen.EditProfile -> {
            InstaEditProfileScreen(onBack = onBack)
        }

        InstaSubScreen.Settings -> {
            InstaSettingsScreen(
                onBack = onBack,
                onActivity = { subScreens.add(InstaSubScreen.Activity) },
                onSaved = { subScreens.add(InstaSubScreen.Saved) },
                onOpenSettings = onOpenSettings,
            )
        }

        InstaSubScreen.Activity -> {
            InstaActivityScreen(onBack = onBack, onOpenChat = onOpenChat)
        }

        InstaSubScreen.Saved -> {
            InstaSavedScreen(onBack = onBack, onOpenChat = onOpenChat)
        }

        else -> {
            Unit
        }
    }
}
