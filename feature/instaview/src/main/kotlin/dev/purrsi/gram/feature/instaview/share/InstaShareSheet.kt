package dev.purrsi.gram.feature.instaview.share

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.R
import dev.purrsi.gram.feature.instaview.feed.InstaPost
import dev.purrsi.gram.feature.instaview.icon.InstaCheckIcon
import dev.purrsi.gram.feature.instaview.icon.InstaShareIcon

/**
 * The share sheet (owner Track-6, mock `ui-previews/instaview-share.svg`): a bottom sheet over a dimmed page with
 * the account's chats to pick and a send button that really forwards the post to every picked chat.
 */
@Composable
internal fun InstaShareSheet(
    post: InstaPost,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InstaShareViewModel = hiltViewModel(),
) {
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    LaunchedEffect(ui.sent) { if (ui.sent) onDismiss() }
    Box(modifier.fillMaxSize().background(colors.scrim)) {
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(dim.large))
                .background(colors.elevated)
                .padding(horizontal = dim.medium, vertical = dim.large),
        ) {
            Box(
                Modifier
                    .align(
                        Alignment.CenterHorizontally,
                    ).width(dim.gridTile)
                    .height(dim.xSmall)
                    .background(colors.ring, RoundedCornerShape(dim.xSmall)),
            )
            ShareHeader(query = query, onQuery = { query = it })
            Spacer(Modifier.height(dim.medium))
            ShareLinkRow(post = post, viewModel = viewModel)
            Spacer(Modifier.height(dim.medium))
            val found =
                chats.filter { query.isBlank() || it.title.contains(query, ignoreCase = true) }
            LazyColumn(Modifier.weight(1f, fill = false)) {
                items(found, key = { it.id }) { chat ->
                    ShareChatRow(
                        title = chat.title,
                        photo = chat.photo,
                        chatId = chat.id,
                        picked = chat.id in ui.picked,
                        onToggle = { viewModel.toggle(chat.id) },
                    )
                }
            }
            ShareFooter(ui = ui, post = post, viewModel = viewModel)
        }
    }
}

/** The sheet's search box; it really filters the chat list. */
@Composable
@Suppress("DEPRECATION") // TODO: migrate to TextFieldState with explicit external-state synchronization.
private fun ShareSearchField(
    query: String,
    onQuery: (String) -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Box(
        Modifier
            .fillMaxWidth()
            .height(dim.tabBar)
            .clip(RoundedCornerShape(dim.medium))
            .background(colors.chip)
            .padding(horizontal = dim.medium),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (query.isEmpty()) {
            Text(
                stringResource(R.string.insta_search),
                color = colors.secondary,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        BasicTextField(
            value = query,
            onValueChange = onQuery,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.text),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** One chat row with its check circle at the end; tapping really picks the chat. */
@Composable
private fun ShareChatRow(
    title: String,
    photo: dev.purrsi.gram.core.domain.model.ProfilePhoto?,
    chatId: Long,
    picked: Boolean,
    onToggle: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(dim.medium),
            ).clickable(onClick = onToggle)
            .padding(vertical = dim.smallPlus),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(dim.tabBar)
                .height(dim.tabBar)
                .clip(CircleShape)
                .background(if (picked) colors.blue else colors.chip),
            contentAlignment = Alignment.Center,
        ) {
            if (picked) InstaCheckIcon(color = colors.onBlue)
        }
        Spacer(Modifier.width(dim.medium))
        Avatar(photo = photo, name = title, id = chatId, size = dim.rowAvatar)
        Spacer(Modifier.width(dim.medium))
        Text(
            title,
            color = colors.text,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

/** The sheet's real link chip: «ایجاد پیوند» makes the post's real link, a tap after that copies it. */
@Composable
@Suppress("DEPRECATION") // LocalClipboardManager still copies fine; LocalClipboard migration comes later.
private fun ShareLinkRow(
    post: InstaPost,
    viewModel: InstaShareViewModel,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    var link by remember { mutableStateOf<String?>(null) }
    var copied by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable {
                    val made = link
                    if (made == null) {
                        viewModel.createLink(post) { link = it }
                    } else {
                        clipboard.setText(AnnotatedString(made))
                        copied = true
                    }
                }.padding(horizontal = dim.medium, vertical = dim.smallPlus),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dim.medium),
    ) {
        InstaShareIcon(color = colors.text)
        Text(
            link ?: stringResource(R.string.insta_create_link),
            color = if (link == null) colors.text else colors.secondary,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        if (copied) {
            Text(
                stringResource(R.string.insta_copied),
                color = colors.blue,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

/** The sheet's head: «ارسال به…» over the filter box. */
@Composable
private fun ShareHeader(
    query: String,
    onQuery: (String) -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Column(Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(dim.large))
        Text(
            stringResource(R.string.insta_send_to),
            color = colors.text,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
        Spacer(Modifier.height(dim.medium))
        ShareSearchField(query = query, onQuery = onQuery)
    }
}

/** The sheet's foot: the notice line over the full-width «ارسال» button. */
@Composable
private fun ShareFooter(
    ui: InstaShareUi,
    post: InstaPost,
    viewModel: InstaShareViewModel,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    if (ui.notice != null) {
        Text(ui.notice.orEmpty(), color = colors.heart, style = MaterialTheme.typography.labelLarge)
    }
    Spacer(Modifier.height(dim.medium))
    Button(
        onClick = { viewModel.send(post) },
        enabled = ui.picked.isNotEmpty() && !ui.sending,
        modifier = Modifier.fillMaxWidth().height(dim.tabBar),
        shape = RoundedCornerShape(dim.medium),
        colors = ButtonDefaults.buttonColors(containerColor = colors.blue),
    ) {
        Text(
            stringResource(R.string.insta_send),
            color = colors.onBlue,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}
