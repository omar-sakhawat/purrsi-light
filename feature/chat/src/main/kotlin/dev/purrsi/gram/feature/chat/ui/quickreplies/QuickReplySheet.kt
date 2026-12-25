package dev.purrsi.gram.feature.chat.ui.quickreplies

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.ui.component.PurrsiBottomSheet
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.chat.R

/** The quick replies sheet of [viewModel] while it shows; a picked reply's text goes to [onPick]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun QuickReplySheetHost(
    viewModel: QuickReplyViewModel,
    onPick: (String) -> Unit,
) {
    val showing by viewModel.sheet.collectAsStateWithLifecycle()
    if (!showing) return
    val replies by viewModel.replies.collectAsStateWithLifecycle()
    PurrsiBottomSheet(onDismissRequest = viewModel::close) {
        Text(
            text = stringResource(R.string.quick_replies_sheet_title),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(MaterialTheme.spacing.large),
        )
        if (replies.isEmpty()) {
            Text(
                text = stringResource(R.string.quick_replies_sheet_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = MaterialTheme.spacing.large),
            )
        } else {
            LazyColumn(Modifier.fillMaxWidth()) {
                items(replies, key = { it.id }) { reply ->
                    Text(
                        text = reply.text,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onPick(reply.text)
                                    viewModel.close()
                                }.padding(
                                    horizontal = MaterialTheme.spacing.large,
                                    vertical = MaterialTheme.spacing.medium,
                                ),
                    )
                }
            }
        }
    }
}

/** [QuickReplySheetHost] with its own view model, keyed to chat [chatId] so it survives recreation. */
@Composable
internal fun QuickReplySheetOnDemand(
    chatId: Long,
    onPick: (String) -> Unit,
) {
    val viewModel: QuickReplyViewModel = hiltViewModel(key = "quick-replies-$chatId")
    QuickReplySheetHost(viewModel, onPick)
}
