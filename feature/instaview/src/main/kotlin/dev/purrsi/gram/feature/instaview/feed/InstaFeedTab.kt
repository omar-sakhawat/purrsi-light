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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.feature.instaview.LocalInstaColors
import dev.purrsi.gram.feature.instaview.PersianCount
import dev.purrsi.gram.feature.instaview.R

/**
 * The InstaView home feed (docs/INSTAVIEW.md §4, from the owner's screenshots): the top bar (heart, the PurrsiGram
 * logo, new post), the stories tray with "your story" first at the right, then the post cards — double-tap to like,
 * the heart flies over the post, the counts read like the reference client's. Every post is a real channel post.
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
                InstaStoriesTray(
                    stories = stories,
                    onOpenStory = onOpenStory,
                )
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

/** The feed's top bar: heart at the end (left), the logo centered, the new-post plus at the start (right). */
@Composable
private fun InstaFeedTopBar() {
    val colors = LocalInstaColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("＋", color = colors.text, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.weight(1f))
        Text(
            "PurrsiGram",
            color = colors.text,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.weight(1f))
        Text("♡", color = colors.text, style = MaterialTheme.typography.headlineSmall)
    }
}

/**
 * The stories tray: "your story" first at the right (owner decision 2026-12-21: the tray reads right-to-left), then
 * the friends' stories to its left. Tapping one opens the story.
 */
@Composable
private fun InstaStoriesTray(
    stories: List<InstaStoryItem>,
    onOpenStory: (Long) -> Unit,
) {
    val colors = LocalInstaColors.current
    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "mine") {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(start = 16.dp)) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(colors.ring)
                            .padding(3.dp)
                            .clip(CircleShape)
                            .background(colors.page),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("＋", color = colors.text, style = MaterialTheme.typography.titleLarge)
                    }
                }
                Text(
                    stringResource(R.string.insta_your_story),
                    color = colors.text,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                )
            }
        }
        items(stories, key = { it.chatId }) { story ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onOpenStory(story.chatId) },
            ) {
                Box(
                    Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(colors.ring)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(colors.page),
                ) {
                    Avatar(photo = story.photo, name = story.title, id = story.chatId, size = 66.dp)
                }
                Text(
                    story.title,
                    color = colors.text,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                )
            }
        }
    }
}

/** One feed post: header, the post's area, the action row, the counts and the caption (docs/INSTAVIEW.md §4). */
@Composable
private fun InstaPostCard(
    post: InstaPost,
    liked: Boolean,
    onDoubleTap: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val likes = post.likeCount + if (liked) 1 else 0
    Column(Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(photo = post.photo, name = post.title, id = post.chatId, size = 36.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                post.title,
                color = colors.text,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            Text("⋮", color = colors.text, style = MaterialTheme.typography.titleMedium)
        }
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(colors.chip)
                .pointerInput(post.messageId) {
                    detectTapGestures(onDoubleTap = { onDoubleTap() })
                },
            contentAlignment = Alignment.Center,
        ) {
            if (post.isVideo) {
                Text("▶", color = colors.secondary, style = MaterialTheme.typography.displaySmall)
            }
            if (liked) {
                Text(
                    "♥",
                    color = colors.heart,
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (liked) "♥" else "♡",
                color = if (liked) colors.heart else colors.text,
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.width(16.dp))
            Text("▭", color = colors.text, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.width(16.dp))
            Text("➤", color = colors.text, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.weight(1f))
            Text("🔖", color = colors.text, style = MaterialTheme.typography.headlineSmall)
        }
        Column(Modifier.padding(horizontal = 12.dp)) {
            Text(
                "${PersianCount.format(likes)} ${stringResource(R.string.insta_likes)} · " +
                    "👁 ${PersianCount.format(post.viewCount)}",
                color = colors.text,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
            )
            if (post.caption.isNotBlank()) {
                Text(
                    post.caption,
                    color = colors.text,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                )
            }
        }
    }
}
