package dev.purrsi.gram.feature.chat.ui.quickreplies

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.domain.model.QuickReply
import dev.purrsi.gram.core.ui.component.PurrsiBottomSheet
import dev.purrsi.gram.core.ui.text.userContent
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.chat.R
import kotlinx.collections.immutable.ImmutableList

/** Shows this account's replies while requested; a pick inserts text but cannot send the message. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickReplySheetHost(
    viewModel: QuickReplyViewModel,
    onInsert: (String) -> Unit,
) {
    val showing by viewModel.showing.collectAsStateWithLifecycle()
    if (!showing) return
    val replies by viewModel.replies.collectAsStateWithLifecycle()
    PurrsiBottomSheet(onDismissRequest = viewModel::close) {
        QuickReplySheetContent(
            replies = replies,
            onInsert = { text ->
                onInsert(text)
                viewModel.close()
            },
        )
    }
}

/** Content apart from its sheet window, for previews and intentional visual tests. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun QuickReplySheetContent(
    replies: ImmutableList<QuickReply>,
    onInsert: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier =
                Modifier
                    .widthIn(max = MaterialTheme.sizes.contentMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.quick_replies_sheet_title),
                modifier = Modifier.fillMaxWidth().semantics { heading() },
                style = MaterialTheme.typography.titleLargeEmphasized,
            )
            Text(
                text = stringResource(R.string.quick_replies_sheet_explanation),
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (replies.isEmpty()) {
                Text(
                    text = stringResource(R.string.quick_replies_sheet_empty),
                    modifier = Modifier.fillMaxWidth().padding(vertical = MaterialTheme.spacing.extraLarge),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = MAX_LIST_HEIGHT),
                    contentPadding = PaddingValues(bottom = MaterialTheme.spacing.large),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
                ) {
                    items(replies, key = { it.id }) { reply -> QuickReplyRow(reply, onInsert) }
                }
            }
        }
    }
}

@Composable
private fun QuickReplyRow(
    reply: QuickReply,
    onInsert: (String) -> Unit,
) {
    Surface(
        onClick = { onInsert(reply.text) },
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Text(
            text = reply.text,
            modifier = Modifier.padding(MaterialTheme.spacing.large),
            style = MaterialTheme.typography.bodyLarge.userContent,
        )
    }
}

private val MAX_LIST_HEIGHT = 480.dp
