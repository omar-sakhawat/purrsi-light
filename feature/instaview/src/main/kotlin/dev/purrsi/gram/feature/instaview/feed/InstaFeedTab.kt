package dev.purrsi.gram.feature.instaview.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.component.MediaThumb
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.InstaActionsViewModel
import dev.purrsi.gram.feature.instaview.InstaFaTime
import dev.purrsi.gram.feature.instaview.PersianCount
import dev.purrsi.gram.feature.instaview.R
import dev.purrsi.gram.feature.instaview.icon.InstaAddIcon
import dev.purrsi.gram.feature.instaview.icon.InstaBookmarkIcon
import dev.purrsi.gram.feature.instaview.icon.InstaCommentIcon
import dev.purrsi.gram.feature.instaview.icon.InstaHeartIcon
import dev.purrsi.gram.feature.instaview.icon.InstaMoreIcon
import dev.purrsi.gram.feature.instaview.icon.InstaRepostIcon
import dev.purrsi.gram.feature.instaview.icon.InstaShareIcon

/**
 * The InstaView home feed (docs/INSTAVIEW.md §4, from the owner's screenshots): the top bar (heart left, the
 * PurrsiGram logo centered, new post right), the stories tray reading right-to-left with "your story" rightmost,
 * then the post cards — double-tap to like, the counts beside their icons like the reference client's. Every post
 * is a real channel post.
 */
@Composable
internal fun InstaFeedTab(
    onOpenStory: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onOpenActivity: () -> Unit = {},
    viewModel: InstaFeedViewModel = hiltViewModel(),
    actionsViewModel: InstaActionsViewModel = hiltViewModel(),
    onOpenPost: (InstaPost) -> Unit = {},
    onSharePost: (InstaPost) -> Unit = {},
) {
    val colors = LocalInstaColors.current
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val liked = remember { mutableStateMapOf<Long, Boolean>() }
    val saved = remember { mutableStateMapOf<Long, Boolean>() }
    val followed = remember { mutableStateMapOf<Long, Boolean>() }
    Column(modifier.fillMaxSize().background(colors.page)) {
        InstaFeedTopBar(onOpenActivity = onOpenActivity)
        LazyColumn(Modifier.weight(1f)) {
            item(key = "stories") {
                InstaStoriesTray(stories = stories, onOpenStory = onOpenStory)
            }
            items(posts, key = { it.messageId }) { post ->
                val isLiked = liked[post.messageId] ?: false
                val isSaved = saved[post.messageId] ?: false
                InstaPostCard(
                    post = if (followed[post.messageId] == true) post.copy(suggested = false) else post,
                    liked = isLiked,
                    saved = isSaved,
                    onDoubleTap = {
                        if (!isLiked) {
                            liked[post.messageId] = true
                            actionsViewModel.toggleLike(post, liked = true) { ok ->
                                if (!ok) {
                                    liked[post.messageId] =
                                        false
                                }
                            }
                        }
                    },
                    onOpen = { onOpenPost(post) },
                    onLike = {
                        val now = !isLiked
                        liked[post.messageId] = now
                        actionsViewModel.toggleLike(post, now) { ok -> if (!ok) liked[post.messageId] = !now }
                    },
                    onSave = {
                        val now = !isSaved
                        saved[post.messageId] = now
                        actionsViewModel.toggleSave(post, now) { ok -> if (!ok) saved[post.messageId] = !now }
                    },
                    onComment = { onOpenPost(post) },
                    onRepost = { actionsViewModel.repost(post) },
                    onSend = { onSharePost(post) },
                    onFollow = {
                        followed[post.messageId] = true
                        actionsViewModel.followChat(post.chatId) { ok ->
                            if (!ok) {
                                followed[post.messageId] = false
                            }
                        }
                    },
                )
            }
        }
    }
}

/** The feed's top bar: heart at the end (left), the italic logo centered, the new-post plus at the start (right). */
@Composable
private fun InstaFeedTopBar(onOpenActivity: () -> Unit = {}) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InstaAddIcon(color = colors.text)
        Spacer(Modifier.weight(1f))
        Text(
            "PurrsiGram",
            color = colors.text,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            fontStyle = FontStyle.Italic,
        )
        Spacer(Modifier.weight(1f))
        InstaHeartIcon(color = colors.text, filled = false, modifier = Modifier.clickable(onClick = onOpenActivity))
    }
}

/**
 * The stories tray: always right-to-left (owner decision 2026-12-21: «داستان شما» stays rightmost), then the
 * friends' stories to its left. Tapping one opens the story.
 */
@Composable
private fun InstaStoriesTray(
    stories: List<InstaStoryItem>,
    onOpenStory: (Long) -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(vertical = dim.smallPlus),
            horizontalArrangement = Arrangement.spacedBy(dim.mediumPlus),
        ) {
            item(key = "mine") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(start = dim.large),
                ) {
                    InstaStoryRing(seen = true, badge = true) {
                        InstaAddIcon(color = colors.text)
                    }
                    StoryLabel(stringResource(R.string.insta_your_story))
                }
            }
            items(stories, key = { it.chatId }) { story ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onOpenStory(story.chatId) },
                ) {
                    InstaStoryRing(seen = story.seen, badge = false) {
                        Avatar(
                            photo = story.photo,
                            name = story.title,
                            id = story.chatId,
                            size = dim.storyRing - dim.ringPadding - dim.ringPadding,
                        )
                    }
                    StoryLabel(story.title)
                }
            }
        }
    }
}

/** The one-line, ellipsized name under a story (docs/INSTAVIEW.md §4). */
@Composable
private fun StoryLabel(title: String) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Text(
        title,
        color = colors.text,
        style = MaterialTheme.typography.labelSmall,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.width(dim.storyRing),
    )
}

/**
 * The story ring's frame: the reference client's gradient for an unseen story, flat gray once it is seen, and the
 * blue plus on "your story" (docs/INSTAVIEW.md §2, from the owner's screenshots).
 */
@Composable
private fun InstaStoryRing(
    seen: Boolean,
    badge: Boolean,
    content: @Composable () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Box(Modifier.size(dim.storyRing)) {
        Box(
            Modifier
                .size(dim.storyRing)
                .clip(CircleShape)
                .background(Brush.linearGradient(if (seen) listOf(colors.ring, colors.ring) else colors.ringGradient))
                .padding(dim.ringPadding)
                .clip(CircleShape)
                .background(colors.page),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
        if (badge) {
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .size(dim.badge)
                    .clip(CircleShape)
                    .background(colors.blue),
                contentAlignment = Alignment.Center,
            ) {
                InstaAddIcon(color = colors.page, modifier = Modifier.size(dim.badge))
            }
        }
    }
}

/** One feed post: the header, the picture, the actions with their counts and the caption (docs/INSTAVIEW.md §4). */
@Suppress("LongParameterList") // The row's callbacks are the UI contract of this page.
@Composable
private fun InstaPostCard(
    post: InstaPost,
    liked: Boolean,
    saved: Boolean,
    onDoubleTap: () -> Unit,
    onOpen: () -> Unit,
    onLike: () -> Unit,
    onSave: () -> Unit,
    onComment: () -> Unit,
    onRepost: () -> Unit,
    onSend: () -> Unit,
    onFollow: () -> Unit = {},
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Column(Modifier.fillMaxWidth().padding(bottom = dim.largePlus)) {
        InstaPostHeader(post, onFollow = onFollow)
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio((post.photoRatio ?: PHOTO_RATIO_FALLBACK).coerceIn(PHOTO_RATIO_MIN, PHOTO_RATIO_MAX))
                .background(colors.chip)
                .pointerInput(
                    post.messageId,
                ) { detectTapGestures(onTap = { onOpen() }, onDoubleTap = { onDoubleTap() }) },
            contentAlignment = Alignment.Center,
        ) {
            MediaThumb(
                fileId = post.thumbFileId,
                minithumbnail = post.minithumbnail,
                decodeSize = dim.gridTile * 4,
                modifier = Modifier.matchParentSize(),
            )
            if (liked) {
                InstaHeartIcon(color = colors.heart, filled = true, modifier = Modifier.size(dim.heartSplash))
            }
        }
        InstaPostActions(
            post = post,
            liked = liked,
            saved = saved,
            onLike = onLike,
            onSave = onSave,
            onComment = onComment,
            onRepost = onRepost,
            onSend = onSend,
        )
        InstaPostCaption(post)
    }
}

/**
 * The post's header: the avatar and name at the start (the right), the age under the name, the menu at its end. A
 * suggested post (a channel the account has not joined) wears the reference's «پیشنهادشده برای شما» line and its
 * «دنبال‌کردن» pill, which really joins the channel.
 */
@Composable
private fun InstaPostHeader(
    post: InstaPost,
    onFollow: () -> Unit = {},
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dim.medium, vertical = dim.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(photo = post.photo, name = post.title, id = post.chatId, size = dim.postAvatar)
        Spacer(Modifier.width(dim.smallPlus))
        Column {
            Text(
                post.title,
                color = colors.text,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (post.suggested) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        stringResource(R.string.insta_suggested_for_you),
                        color = colors.secondary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                    )
                }
            } else {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        InstaFaTime.relative(post.time),
                        color = colors.secondary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        if (post.suggested) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(dim.medium))
                        .background(colors.chip)
                        .clickable(onClick = onFollow)
                        .padding(horizontal = dim.large, vertical = dim.small),
            ) {
                Text(
                    stringResource(R.string.insta_follow),
                    color = colors.text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.width(dim.smallPlus))
        }
        InstaMoreIcon(color = colors.text)
    }
}

/**
 * The post's actions like the reference screenshot: heart, comments, repost (forwards) and share at the start
 * heart, comments and share with their counts beside them (share = forwards), the repost count-less, bookmark
 * at the end.
 */
@Suppress("LongParameterList") // The row's callbacks are the UI contract of this page.
@Composable
private fun InstaPostActions(
    post: InstaPost,
    liked: Boolean,
    saved: Boolean,
    onLike: () -> Unit,
    onSave: () -> Unit,
    onComment: () -> Unit,
    onRepost: () -> Unit,
    onSend: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dim.medium, vertical = dim.smallPlus),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.clickable(onClick = onLike), verticalAlignment = Alignment.CenterVertically) {
            InstaHeartIcon(color = if (liked) colors.heart else colors.text, filled = liked)
            CountLabel(post.likeCount + if (liked) 1 else 0)
        }
        Spacer(Modifier.width(dim.large))
        Row(Modifier.clickable(onClick = onComment), verticalAlignment = Alignment.CenterVertically) {
            InstaCommentIcon(color = colors.text)
            CountLabel(post.commentCount)
        }
        Spacer(Modifier.width(dim.large))
        Row(Modifier.clickable(onClick = onRepost), verticalAlignment = Alignment.CenterVertically) {
            InstaRepostIcon(color = colors.text)
        }
        Spacer(Modifier.width(dim.large))
        Row(Modifier.clickable(onClick = onSend), verticalAlignment = Alignment.CenterVertically) {
            InstaShareIcon(color = colors.text)
            CountLabel(post.forwardCount)
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.clickable(onClick = onSave), verticalAlignment = Alignment.CenterVertically) {
            InstaBookmarkIcon(color = colors.text, filled = saved)
        }
    }
}

/** One count of the actions row ([InstaPostActions]), small beside its icon; hidden when zero (no stray «۰»). */
@Composable
private fun CountLabel(count: Int) {
    if (count <= 0) return
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Spacer(Modifier.width(dim.small))
    Text(
        PersianCount.format(count),
        color = colors.text,
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
    )
}

/** The post's caption: the bold username then the text, with «بیشتر» at the end (left), as the screenshots show. */
@Composable
private fun InstaPostCaption(post: InstaPost) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    if (post.caption.isNotBlank()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = dim.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(post.title) }
                    append(" " + post.caption)
                },
                color = colors.text,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(dim.small))
            Text("بیشتر", color = colors.secondary, style = MaterialTheme.typography.bodyMedium)
        }
    }
    if (post.viewCount > 0) {
        Text(
            PersianCount.format(post.viewCount) + " " + stringResource(R.string.insta_views),
            color = colors.secondary,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.fillMaxWidth().padding(horizontal = dim.medium),
        )
    }
}

/** The post picture's fallback width/height (the owner's screenshots show wide pictures). */
private const val PHOTO_RATIO_FALLBACK = 1.5f

/** The narrowest the post picture may shrink to (the reference client caps portraits at 4:5). */
private const val PHOTO_RATIO_MIN = 0.8f

/** The widest the post picture may stretch to (the reference client caps landscapes at 1.91:1). */
private const val PHOTO_RATIO_MAX = 1.91f
