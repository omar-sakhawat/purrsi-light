package dev.purrsi.gram.feature.chat.ui.edits

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.feature.chat.ui.EditHistoryEvent
import dev.purrsi.gram.feature.chat.ui.OnDemand
import dev.purrsi.gram.feature.chat.ui.viewModelOrNull

/** The edit-history sheet of [viewModel] while it shows. */
@Composable
internal fun EditHistorySheetHost(viewModel: EditHistoryViewModel) {
    val sheet by viewModel.sheet.collectAsStateWithLifecycle()
    sheet?.let { EditHistorySheet(it, viewModel::onEvent) }
}

/**
 * [EditHistorySheetHost] for chat [chatId], its view model made once an edit-history event first asks for it
 * ([OnDemand]).
 */
@Composable
internal fun EditHistorySheetOnDemand(
    edits: OnDemand<EditHistoryEvent>,
    chatId: Long,
) {
    val viewModel =
        edits.viewModelOrNull(
            create = {
                hiltViewModel<EditHistoryViewModel, EditHistoryViewModel.Factory>(key = "edit-history-$chatId") {
                    it.create(chatId)
                }
            },
            deliver = EditHistoryViewModel::onEvent,
        )
    viewModel?.let { EditHistorySheetHost(it) }
}
