package dev.purrsi.gram.feature.instaview.story

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.domain.model.ProfilePhoto
import dev.purrsi.gram.core.domain.model.Story
import dev.purrsi.gram.core.domain.model.StoryContent
import dev.purrsi.gram.core.domain.repository.FileStreamRepository
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.component.MediaThumb
import dev.purrsi.gram.core.ui.media.StreamVideoPlayer
import dev.purrsi.gram.core.ui.theme.InstaDarkColors
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.InstaFaTime
import dev.purrsi.gram.feature.instaview.R
import dev.purrsi.gram.feature.instaview.icon.InstaCloseIcon
import dev.purrsi.gram.feature.instaview.icon.InstaHeartIcon
import dev.purrsi.gram.feature.instaview.icon.InstaShareIcon
import dev.purrsi.gram.feature.instaview.pickFor

/**
 * The full-screen story viewer (owner Track-6, mock `ui-previews/instaview-story.svg`): the story fills the page, the
 * segments run right-to-left (owner rule: the stories go right-to-left), and the bottom row's heart and reply really
 * work (the view model reacts and sends). The page always wears the dark palette, as the reference client's viewer
 * does over the media.
 */
@Composable
internal fun InstaStoryScreen(
    chatId: Long,
    onBack: () -> Unit,
    viewModel: InstaStoryViewModel = hiltViewModel(),
) {
    CompositionLocalProvider(LocalInstaColors provides InstaDarkColors) {
        val colors = LocalInstaColors.current
        val dim = LocalInstaDim.current
        val ui by viewModel.ui.collectAsStateWithLifecycle()
        LaunchedEffect(chatId) { viewModel.open(chatId) }
        DisposableEffect(Unit) { onDispose { viewModel.close() } }
        Box(Modifier.fillMaxSize().background(colors.page)) {
            StoryMedia(ui?.story, viewModel.streams, { viewModel.endSegment() }, Modifier.matchParentSize())
            if (ui == null) {
                CircularProgressIndicator(
                    color = colors.text,
                    modifier = Modifier.align(Alignment.Center),
                )
            } else if (ui?.story == null) {
                Text(
                    text = stringResource(R.string.insta_story_empty),
                    color = colors.text,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxHeight().clickable { viewModel.previous() })
                Box(Modifier.weight(1f).fillMaxHeight().clickable { viewModel.next(onEnd = onBack) })
            }
            Column(Modifier.align(Alignment.TopCenter).fillMaxWidth()) {
                StoryBars(count = ui?.count ?: 0, index = ui?.index ?: 0, progress = ui?.progress ?: 0f)
                StoryHeader(
                    chatId = chatId,
                    photo = ui?.photo,
                    title = ui?.title ?: "",
                    time = ui?.story?.date ?: 0L,
                    onClose = onBack,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            StoryReplyRow(
                reply = ui?.reply ?: "",
                hearted = ui?.story?.chosenReaction != null,
                onReply = viewModel::updateReply,
                onSend = viewModel::sendReply,
                onHeart = viewModel::toggleHeart,
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
            )
        }
    }
}

/** Story photos fetch the phone-sized rendition, never the full original. */
private const val STORY_WIDTH = 1_080

/**
 * The story's picture filling the page behind the chrome; a video story plays as it arrives ([StreamVideoPlayer],
 * `docs/adr/0028-streaming-media.md`) over its own thumbnail — no download stands before the first frame.
 */
@Composable
private fun StoryMedia(
    story: Story?,
    streams: FileStreamRepository,
    onVideoEnded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dim = LocalInstaDim.current
    when (val content = story?.content) {
        is StoryContent.Video -> {
            MediaThumb(
                fileId = content.thumbnail?.file?.id,
                decodeSize = dim.gridTile * 4,
                modifier = modifier,
                minithumbnail = content.minithumbnail,
            )
            StreamVideoPlayer(
                fileId = content.file.id,
                streams = streams,
                modifier = modifier,
                onEnded = onVideoEnded,
            )
        }

        is StoryContent.Photo -> {
            MediaThumb(
                fileId =
                    content.photo.sizes
                        .pickFor(STORY_WIDTH)
                        ?.file
                        ?.id,
                decodeSize = dim.gridTile * 4,
                modifier = modifier,
                minithumbnail = content.photo.minithumbnail,
            )
        }

        else -> {
            MediaThumb(fileId = null, decodeSize = dim.gridTile * 4, modifier = modifier)
        }
    }
}

/**
 * The segments' bars (top): one per story, the current one filling leftward as the stories run right-to-left (owner
 * rule), a past one full and a coming one faint — the mock's measures.
 */
@Composable
private fun StoryBars(
    count: Int,
    index: Int,
    progress: Float,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    if (count <= 0) return
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dim.smallPlus, vertical = dim.largePlus),
        horizontalArrangement = Arrangement.spacedBy(dim.storyBarGap),
    ) {
        repeat(count) { i ->
            val fill =
                when {
                    i < index -> 1f
                    i == index -> progress
                    else -> 0f
                }
            Box(
                Modifier
                    .weight(1f)
                    .height(dim.storyBar)
                    .clip(CircleShape)
                    .background(colors.text.copy(alpha = 0.45f)),
            ) {
                Box(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth(fill)
                        .height(dim.storyBar)
                        .clip(CircleShape)
                        .background(colors.text),
                )
            }
        }
    }
}

/** The story's head: the poster's ringed avatar and name at the start (right), the close at the end (left). */
@Composable
private fun StoryHeader(
    chatId: Long,
    photo: ProfilePhoto?,
    title: String,
    time: Long,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = modifier.padding(start = dim.medium, end = dim.large, top = dim.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .background(Brush.linearGradient(colors.ringGradient), CircleShape)
                .padding(dim.hairline),
        ) {
            Avatar(photo = photo, name = title, id = chatId, size = dim.badge, modifier = Modifier)
        }
        Spacer(Modifier.width(dim.small))
        Column {
            Text(title, color = colors.text, style = MaterialTheme.typography.labelLarge)
            Text(InstaFaTime.relative(time), color = colors.secondary, style = MaterialTheme.typography.labelMedium)
        }
        Spacer(Modifier.weight(1f))
        Box(Modifier.clickable(onClick = onClose).padding(dim.small)) {
            InstaCloseIcon(color = colors.text)
        }
    }
}

/**
 * The bottom row (the mock): the reply pill with the send beside its start (right), the heart at the end (left) —
 * the heart is a real story reaction and the send really sends the reply.
 */
@Composable
@Suppress("DEPRECATION") // TODO: migrate to TextFieldState with explicit external-state synchronization.
private fun StoryReplyRow(
    reply: String,
    hearted: Boolean,
    onReply: (String) -> Unit,
    onSend: () -> Unit,
    onHeart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = modifier.padding(horizontal = dim.badge, vertical = dim.badge),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.clickable(onClick = onSend).padding(dim.small)) {
            InstaShareIcon(color = colors.text)
        }
        Spacer(Modifier.width(dim.badge + dim.xSmall))
        Row(
            modifier =
                Modifier
                    .weight(1f)
                    .border(dim.pillBorder, colors.text, CircleShape)
                    .padding(horizontal = dim.medium, vertical = dim.xSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = reply,
                onValueChange = onReply,
                modifier = Modifier.weight(1f),
                textStyle = MaterialTheme.typography.labelMedium.copy(color = colors.text),
                singleLine = true,
                cursorBrush = SolidColor(colors.text),
                decorationBox = { inner ->
                    if (reply.isEmpty()) {
                        Text(
                            stringResource(R.string.insta_story_reply),
                            color = colors.secondary,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                    inner()
                },
            )
        }
        Spacer(Modifier.width(dim.large))
        Box(Modifier.clickable(onClick = onHeart).padding(dim.small)) {
            InstaHeartIcon(color = if (hearted) colors.heart else colors.text, filled = hearted)
        }
    }
}
