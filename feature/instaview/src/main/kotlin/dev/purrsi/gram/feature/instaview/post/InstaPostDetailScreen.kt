package dev.purrsi.gram.feature.instaview.post

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.component.MediaThumb
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.InstaFaTime
import dev.purrsi.gram.feature.instaview.PersianCount
import dev.purrsi.gram.feature.instaview.R
import dev.purrsi.gram.feature.instaview.feed.InstaPost
import dev.purrsi.gram.feature.instaview.icon.InstaBackIcon
import dev.purrsi.gram.feature.instaview.icon.InstaBookmarkIcon
import dev.purrsi.gram.feature.instaview.icon.InstaChevronIcon
import dev.purrsi.gram.feature.instaview.icon.InstaCommentIcon
import dev.purrsi.gram.feature.instaview.icon.InstaHeartIcon
import dev.purrsi.gram.feature.instaview.icon.InstaMoreIcon
import dev.purrsi.gram.feature.instaview.icon.InstaRepostIcon
import dev.purrsi.gram.feature.instaview.icon.InstaShareIcon

private const val PHOTO_RATIO_FALLBACK = 1.25f
private const val PHOTO_RATIO_MIN = 0.8f
private const val PHOTO_RATIO_MAX = 1.9f

/**
 * The post's comments page (owner Track-6, mock `ui-previews/instaview-post.svg`): the post with its real actions
 * on top, its comment thread under it, and the composer that really sends a comment of the thread.
 */
@Composable
internal fun InstaPostDetailScreen(
    post: InstaPost,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenLikes: () -> Unit = {},
    viewModel: InstaPostDetailViewModel = hiltViewModel(),
) {
    LaunchedEffect(post) { viewModel.open(post) }
    DisposableEffect(Unit) { onDispose { viewModel.close() } }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val ui = state ?: InstaPostDetailUi(post, kotlinx.collections.immutable.persistentListOf(), "", null, false, false)
    var draft by remember { mutableStateOf("") }
    var topComments by remember { mutableStateOf(true) }
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Column(modifier.fillMaxSize().background(colors.page)) {
        PostDetailBar(onBack = onBack)
        LazyColumn(Modifier.weight(1f)) {
            item {
                InstaDetailHead(post = post, ui = ui, onOpenLikes = onOpenLikes, viewModel = viewModel)
            }
            item {
                CommentsHeader(
                    topFirst = topComments,
                    onToggleSort = { topComments = !topComments },
                )
            }
            val comments =
                if (topComments) {
                    ui.comments.sortedWith(
                        compareByDescending<InstaCommentUi> { it.likes }.thenByDescending { it.time },
                    )
                } else {
                    ui.comments.sortedByDescending { it.time }
                }
            items(comments, key = { it.messageId }) { comment ->
                CommentRow(comment = comment, onLike = { viewModel.toggleCommentLike(comment) }, onReply = {
                    draft =
                        comment.name + " "
                })
            }
        }
        ui.notice?.let {
            Text(
                it,
                color = colors.heart,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(dim.medium),
            )
        }
        CommentBar(
            selfName = ui.selfName,
            selfPhoto = ui.selfPhoto,
            draft = draft,
            onDraft = { draft = it },
            sending = ui.sending,
            onSend = {
                viewModel.sendComment(draft)
                draft = ""
            },
        )
    }
}

/** The page's top bar: the back arrow at the start (the right), «پست» centered. */
@Composable
private fun PostDetailBar(onBack: () -> Unit) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = dim.medium, vertical = dim.smallPlus),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) { InstaBackIcon(color = colors.text) }
        Text(
            stringResource(R.string.insta_post),
            color = colors.text,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(Modifier.width(dim.icon))
    }
}

/** The post's media block, the feed card's shape. */
@Composable
private fun InstaPostMedia(post: InstaPost) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio((post.photoRatio ?: PHOTO_RATIO_FALLBACK).coerceIn(PHOTO_RATIO_MIN, PHOTO_RATIO_MAX))
            .background(colors.chip),
        contentAlignment = Alignment.Center,
    ) {
        MediaThumb(
            fileId = post.thumbFileId,
            minithumbnail = post.minithumbnail,
            decodeSize = dim.gridTile * 4,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

/** The action row of the detail page: heart, comments, repost, share with their counts, bookmark at the end. */
@Suppress("LongParameterList") // The row's callbacks are the UI contract of this page.
@Composable
private fun InstaDetailActions(
    post: InstaPost,
    liked: Boolean,
    saved: Boolean,
    onOpenLikes: () -> Unit = {},
    onLike: () -> Unit,
    onSave: () -> Unit,
    onComment: () -> Unit,
    onRepost: () -> Unit,
    onSend: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = dim.medium, vertical = dim.smallPlus),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onLike,
        ) { InstaHeartIcon(color = if (liked) colors.heart else colors.text, filled = liked) }
        CountText(
            post.likeCount + if (liked) 1 else 0,
            modifier = Modifier.clickable(onClick = onOpenLikes),
        )
        Spacer(Modifier.width(dim.large))
        IconButton(onClick = onComment) { InstaCommentIcon(color = colors.text) }
        CountText(post.commentCount)
        Spacer(Modifier.width(dim.large))
        IconButton(onClick = onRepost) { InstaRepostIcon(color = colors.text) }
        Spacer(Modifier.width(dim.large))
        IconButton(onClick = onSend) { InstaShareIcon(color = colors.text) }
        CountText(post.forwardCount)
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onSave) { InstaBookmarkIcon(color = colors.text, filled = saved) }
    }
}

/** The detail page's head: the media, the action row and the caption. */
@Composable
private fun InstaDetailHead(
    post: InstaPost,
    ui: InstaPostDetailUi,
    onOpenLikes: () -> Unit,
    viewModel: InstaPostDetailViewModel,
) {
    InstaPostMedia(post)
    InstaDetailActions(
        post = ui.post,
        onOpenLikes = onOpenLikes,
        liked = ui.liked,
        saved = ui.saved,
        onLike = viewModel::toggleLike,
        onSave = viewModel::toggleSave,
        onComment = {},
        onRepost = {},
        onSend = {},
    )
    InstaDetailCaption(post)
}

/** One count of the action row; hidden when zero (no stray «۰»). */
@Composable
private fun CountText(
    count: Int,
    modifier: Modifier = Modifier,
) {
    if (count <= 0) return
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Text(
        PersianCount.format(count),
        modifier = modifier.padding(start = dim.small),
        color = colors.text,
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
    )
}

/** The caption block: the bold name then the text with «بیشتر», the age and the views line under it. */
@Composable
private fun InstaDetailCaption(post: InstaPost) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Column(Modifier.fillMaxWidth().padding(horizontal = dim.medium, vertical = dim.smallPlus)) {
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(post.title) }
                append(" ")
                append(post.caption)
                append(" ")
                withStyle(SpanStyle(color = colors.secondary)) { append(stringResource(R.string.insta_more)) }
            },
            color = colors.text,
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            InstaFaTime.relative(post.time) + " · " + PersianCount.format(post.viewCount) + " " +
                stringResource(R.string.insta_views),
            color = colors.secondary,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(top = dim.xSmall),
        )
    }
}

/** The comments header: the title and the sort chip, which really sorts the list. */
@Composable
private fun CommentsHeader(
    topFirst: Boolean,
    onToggleSort: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = dim.medium, vertical = dim.smallPlus),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.insta_comments),
            color = colors.text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.weight(1f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable(onClick = onToggleSort).padding(dim.small),
        ) {
            Text(
                stringResource(if (topFirst) R.string.insta_top_comments else R.string.insta_newest),
                color = colors.secondary,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
            )
            InstaChevronIcon(color = colors.secondary)
        }
    }
}

/** One comment row: the face and name at the start, the text under it, the reply link and the heart at the end. */
@Composable
private fun CommentRow(
    comment: InstaCommentUi,
    onLike: () -> Unit,
    onReply: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(Modifier.fillMaxWidth().padding(horizontal = dim.medium, vertical = dim.smallPlus)) {
        Avatar(photo = comment.photo, name = comment.name, id = comment.messageId, size = dim.rowAvatar)
        Spacer(Modifier.width(dim.medium))
        Column(Modifier.weight(1f)) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(comment.name) }
                    append("  ")
                    withStyle(SpanStyle(color = colors.secondary)) { append(InstaFaTime.relative(comment.time)) }
                },
                color = colors.text,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(comment.text, color = colors.text, style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(R.string.insta_reply),
                color = colors.secondary,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.clip(RoundedCornerShape(dim.xSmall)).clickable(onClick = onReply),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = onLike) {
                InstaHeartIcon(color = if (comment.liked) colors.heart else colors.secondary, filled = comment.liked)
            }
            if (comment.likes > 0) {
                Text(
                    PersianCount.format(comment.likes),
                    color = colors.secondary,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

/** The composer bar: the account's face, the pill of the text and the send button that really sends. */
@Suppress("LongParameterList") // The row's callbacks are the UI contract of this page.
@Composable
@Suppress("DEPRECATION") // TODO: migrate to TextFieldState with explicit draft synchronization.
private fun CommentBar(
    selfName: String,
    selfPhoto: dev.purrsi.gram.core.domain.model.ProfilePhoto?,
    draft: String,
    onDraft: (String) -> Unit,
    sending: Boolean,
    onSend: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = dim.medium, vertical = dim.smallPlus),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(photo = selfPhoto, name = selfName, id = 0L, size = dim.rowAvatar)
        Spacer(Modifier.width(dim.medium))
        Box(
            Modifier
                .weight(1f)
                .height(dim.tabBar)
                .clip(CircleShape)
                .background(colors.chip)
                .padding(horizontal = dim.medium),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (draft.isEmpty()) {
                Text(
                    stringResource(R.string.insta_comment_placeholder),
                    color = colors.secondary,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            BasicTextField(
                value = draft,
                onValueChange = onDraft,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.text),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.width(dim.medium))
        IconButton(onClick = onSend, enabled = !sending && draft.isNotBlank()) {
            InstaShareIcon(color = if (draft.isBlank()) colors.secondary else colors.blue)
        }
    }
}
