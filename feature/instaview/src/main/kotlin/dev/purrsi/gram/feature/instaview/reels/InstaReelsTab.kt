package dev.purrsi.gram.feature.instaview.reels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.component.MediaThumb
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.InstaActionsViewModel
import dev.purrsi.gram.feature.instaview.PersianCount
import dev.purrsi.gram.feature.instaview.R
import dev.purrsi.gram.feature.instaview.feed.InstaPost
import dev.purrsi.gram.feature.instaview.icon.InstaBookmarkIcon
import dev.purrsi.gram.feature.instaview.icon.InstaCommentIcon
import dev.purrsi.gram.feature.instaview.icon.InstaHeartIcon
import dev.purrsi.gram.feature.instaview.icon.InstaMusicIcon
import dev.purrsi.gram.feature.instaview.icon.InstaShareIcon

/**
 * The InstaView reels tab (docs/INSTAVIEW.md §6, from the owner's screenshots): one reel per swipe with the action
 * rail at the end (left), the follow button, the username and the avatar at the start (right), the audio line and
 * the caption below. The reels are the account's real videos; double-tap to like one.
 */
@Composable
internal fun InstaReelsTab(
    modifier: Modifier = Modifier,
    onOpenMedia: (chatId: Long, messageId: Long) -> Unit = { _, _ -> },
    viewModel: InstaReelsViewModel = hiltViewModel(),
    actionsViewModel: InstaActionsViewModel = hiltViewModel(),
    onOpenComments: (InstaPost) -> Unit = {},
    onSharePost: (InstaPost) -> Unit = {},
) {
    val colors = LocalInstaColors.current
    val reels by viewModel.reels.collectAsStateWithLifecycle()
    if (reels.isEmpty()) {
        Box(modifier.fillMaxSize().background(colors.page), contentAlignment = Alignment.Center) {
            Text(
                stringResource(R.string.insta_empty_reels),
                color = colors.secondary,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        return
    }
    val pagerState = rememberPagerState { reels.size }
    val liked = remember { mutableStateMapOf<Long, Boolean>() }
    val saved = remember { mutableStateMapOf<Long, Boolean>() }
    VerticalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize().background(colors.page),
    ) { page ->
        val reel = reels[page]
        val isLiked = liked[reel.messageId] ?: false
        val isSaved = saved[reel.messageId] ?: false
        InstaReelCard(
            reel = reel,
            liked = isLiked,
            saved = isSaved,
            onDoubleTap = {
                if (!isLiked) {
                    liked[reel.messageId] = true
                    actionsViewModel.toggleLike(reel, liked = true) { ok -> if (!ok) liked[reel.messageId] = false }
                }
            },
            onOpenMedia = onOpenMedia,
            onLike = {
                val now = !isLiked
                liked[reel.messageId] = now
                actionsViewModel.toggleLike(reel, now) { ok -> if (!ok) liked[reel.messageId] = !now }
            },
            onSave = {
                val now = !isSaved
                saved[reel.messageId] = now
                actionsViewModel.toggleSave(reel, now) { ok -> if (!ok) saved[reel.messageId] = !now }
            },
            onComment = { onOpenComments(reel) },
            onSend = { onSharePost(reel) },
        )
    }
}

/**
 * One reel: the video's area with the heart fly-over, the rail at the end (left), the info at the start (right). The
 * video itself plays in the real viewer (which streams it as it plays — docs/adr/0028), opened by a tap.
 */
@Suppress("LongParameterList") // The row's callbacks are the UI contract of this page.
@Composable
private fun InstaReelCard(
    reel: InstaPost,
    liked: Boolean,
    saved: Boolean,
    onDoubleTap: () -> Unit,
    onOpenMedia: (chatId: Long, messageId: Long) -> Unit,
    onLike: () -> Unit,
    onSave: () -> Unit,
    onComment: () -> Unit,
    onSend: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Box(
        Modifier
            .fillMaxSize()
            .background(colors.elevated)
            .pointerInput(reel.messageId) {
                detectTapGestures(
                    onTap = { onOpenMedia(reel.chatId, reel.messageId) },
                    onDoubleTap = { onDoubleTap() },
                )
            },
    ) {
        MediaThumb(
            fileId = reel.thumbFileId,
            decodeSize = dim.gridTile * 5,
            modifier = Modifier.fillMaxSize(),
        )
        if (liked) {
            InstaHeartIcon(
                color = colors.heart,
                filled = true,
                modifier = Modifier.align(Alignment.Center).size(dim.heartSplash),
            )
        }
        InstaReelRail(
            reel = reel,
            liked = liked,
            saved = saved,
            onLike = onLike,
            onSave = onSave,
            onComment = onComment,
            onSend = onSend,
            modifier = Modifier.align(Alignment.BottomEnd),
        )
        InstaReelInfo(reel, Modifier.align(Alignment.BottomStart))
    }
}

/**
 * The reel's action rail at the end (left) like the reference: like and comments with their counts below
 * (zero counts hidden) — counts under all four of them (owner decision 2026-12-18: rail_4).
 */
@Suppress("LongParameterList") // The row's callbacks are the UI contract of this page.
@Composable
private fun InstaReelRail(
    reel: InstaPost,
    liked: Boolean,
    saved: Boolean,
    onLike: () -> Unit,
    onSave: () -> Unit,
    onComment: () -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    val likes = reel.likeCount + if (liked) 1 else 0
    Column(
        modifier =
            modifier
                .padding(
                    start = dim.large,
                    end = dim.large,
                    top = dim.large,
                    bottom = dim.large + dim.tabBar,
                ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dim.largePlus),
    ) {
        Column(
            Modifier.clickable(onClick = onLike),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dim.xSmall),
        ) {
            InstaHeartIcon(color = if (liked) colors.heart else colors.text, filled = liked)
            RailCount(likes)
        }
        Column(
            Modifier.clickable(onClick = onComment),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dim.xSmall),
        ) {
            InstaCommentIcon(color = colors.text)
            RailCount(reel.commentCount)
        }
        Column(
            Modifier.clickable(onClick = onSend),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dim.xSmall),
        ) {
            InstaShareIcon(color = colors.text)
            RailCount(reel.forwardCount)
        }
        Column(
            Modifier.clickable(onClick = onSave),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dim.xSmall),
        ) {
            InstaBookmarkIcon(color = colors.text, filled = saved)
            RailCount(reel.saveCount)
        }
    }
}

/** One count under a rail icon ([InstaReelRail]); hidden when zero so no stray «۰» dot shows. */
@Composable
private fun RailCount(count: Int) {
    if (count <= 0) return
    val colors = LocalInstaColors.current
    Text(PersianCount.format(count), color = colors.text, style = MaterialTheme.typography.labelSmall)
}

/** The reel's info at the start (right): the follow button, the username and the avatar, the audio and caption. */
@Composable
private fun InstaReelInfo(
    reel: InstaPost,
    modifier: Modifier = Modifier,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Column(
        modifier =
            modifier
                .padding(start = dim.large, end = dim.large, top = dim.large, bottom = dim.large + dim.tabBar)
                .fillMaxWidth(CAPTION_WIDTH_FRACTION),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(photo = reel.photo, name = reel.title, id = reel.chatId, size = dim.reelAvatar)
            Spacer(Modifier.size(dim.smallPlus))
            Text(
                reel.title,
                color = colors.text,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.size(dim.smallPlus))
            Box(
                Modifier
                    .clip(CircleShape)
                    .border(dim.pillBorder, colors.text, CircleShape)
                    .padding(horizontal = dim.mediumPlus, vertical = dim.xSmall),
            ) {
                Text(
                    stringResource(R.string.insta_follow),
                    color = colors.text,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
        Spacer(Modifier.height(dim.smallPlus))
        ReelMusicAndCaption(reel)
    }
}

/** The reel's title with its music note and the caption line under it. */
@Composable
private fun ReelMusicAndCaption(reel: InstaPost) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            reel.title,
            color = colors.text,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.size(dim.small))
        InstaMusicIcon(color = colors.text)
    }
    if (reel.caption.isNotBlank()) {
        Text(
            reel.caption,
            color = colors.text,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
        )
    }
}

/** How much of the reel's width its info takes ([InstaReelInfo]). */
private const val CAPTION_WIDTH_FRACTION = 0.72f
