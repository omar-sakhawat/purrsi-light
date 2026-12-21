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
import androidx.compose.ui.graphics.Color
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.component.MediaThumb
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.InstaFaTime
import dev.purrsi.gram.feature.instaview.PersianCount
import dev.purrsi.gram.feature.instaview.R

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
    viewModel: InstaFeedViewModel = hiltViewModel(),
) {
    val colors = LocalInstaColors.current
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val liked = remember { mutableStateMapOf<Long, Boolean>() }
    Column(modifier.fillMaxSize().background(colors.page)) {
        InstaFeedTopBar()
        LazyColumn(Modifier.weight(1f)) {
            item(key = "stories") {
                InstaStoriesTray(stories = stories, onOpenStory = onOpenStory)
            }
            items(posts, key = { it.messageId }) { post ->
                InstaPostCard(
                    post = post,
                    liked = liked[post.messageId] ?: false,
                    onDoubleTap = { liked[post.messageId] = true },
                )
            }
        }
    }
}

/** The feed's top bar: heart at the end (left), the italic logo centered, the new-post plus at the start (right). */
@Composable
private fun InstaFeedTopBar() {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("＋", color = colors.text, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.weight(1f))
        Text(
            "PurrsiGram",
            color = colors.text,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            fontStyle = FontStyle.Italic,
        )
        Spacer(Modifier.weight(1f))
        Text("♡", color = colors.text, style = MaterialTheme.typography.headlineSmall)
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
                        Text("＋", color = colors.text, style = MaterialTheme.typography.titleLarge)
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
                .background(Brush.linearGradient(if (seen) listOf(colors.ring, colors.ring) else UNSEEN_RING))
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
                Text("＋", color = colors.page, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

/** One feed post: the header, the picture, the actions with their counts and the caption (docs/INSTAVIEW.md §4). */
@Composable
private fun InstaPostCard(
    post: InstaPost,
    liked: Boolean,
    onDoubleTap: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Column(Modifier.fillMaxWidth().padding(bottom = dim.largePlus)) {
        InstaPostHeader(post)
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio((post.photoRatio ?: PHOTO_RATIO_FALLBACK).coerceIn(PHOTO_RATIO_MIN, PHOTO_RATIO_MAX))
                .background(colors.chip)
                .pointerInput(post.messageId) { detectTapGestures(onDoubleTap = { onDoubleTap() }) },
            contentAlignment = Alignment.Center,
        ) {
            MediaThumb(
                fileId = post.thumbFileId,
                decodeSize = dim.gridTile * 4,
                modifier = Modifier.matchParentSize(),
            )
            if (liked) {
                Text(
                    "♥",
                    color = colors.heart,
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        InstaPostActions(post, liked)
        InstaPostCaption(post)
    }
}

/** The post's header: the avatar and name at the start (the right), the age under the name, the menu at its end. */
@Composable
private fun InstaPostHeader(post: InstaPost) {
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
            Text(
                InstaFaTime.relative(post.time),
                color = colors.secondary,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
            )
        }
        Spacer(Modifier.weight(1f))
        Text("⋮", color = colors.text, style = MaterialTheme.typography.titleMedium)
    }
}

/** The post's actions with the counts beside them: heart, comments and views at the start, bookmark at the end. */
@Composable
private fun InstaPostActions(
    post: InstaPost,
    liked: Boolean,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dim.medium, vertical = dim.smallPlus),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            if (liked) "♥" else "♡",
            color = if (liked) colors.heart else colors.text,
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(Modifier.width(dim.small))
        CountLabel(PersianCount.format(post.likeCount + if (liked) 1 else 0))
        Spacer(Modifier.width(dim.large))
        Text("▭", color = colors.text, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.width(dim.small))
        CountLabel(PersianCount.format(post.commentCount))
        Spacer(Modifier.width(dim.large))
        Text("➤", color = colors.text, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.width(dim.small))
        CountLabel(PersianCount.format(post.viewCount))
        Spacer(Modifier.weight(1f))
        Text("🔖", color = colors.text, style = MaterialTheme.typography.headlineSmall)
    }
}

/** One count of the actions row ([InstaPostActions]), small beside its icon. */
@Composable
private fun CountLabel(count: String) {
    val colors = LocalInstaColors.current
    Text(count, color = colors.text, style = MaterialTheme.typography.labelLarge)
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
}

/** The unseen story ring's gradient, the reference client's own (docs/INSTAVIEW.md §2). */
private val UNSEEN_RING: List<Color> =
    listOf(
        Color(0xFFFEDA75),
        Color(0xFFFA7E1E),
        Color(0xFFD62976),
        Color(0xFF962FBF),
    )

/** The post picture's fallback width/height (the owner's screenshots show wide pictures). */
private const val PHOTO_RATIO_FALLBACK = 1.5f

/** The narrowest the post picture may shrink to (the reference client caps portraits at 4:5). */
private const val PHOTO_RATIO_MIN = 0.8f

/** The widest the post picture may stretch to (the reference client caps landscapes at 1.91:1). */
private const val PHOTO_RATIO_MAX = 1.91f
