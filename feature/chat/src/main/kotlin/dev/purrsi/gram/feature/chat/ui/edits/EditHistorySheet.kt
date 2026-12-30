package dev.purrsi.gram.feature.chat.ui.edits

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.purrsi.gram.core.ui.component.PurrsiBottomSheet
import dev.purrsi.gram.core.ui.text.resolve
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.chat.R
import dev.purrsi.gram.feature.chat.ui.EditHistoryEvent
import dev.purrsi.gram.core.ui.R as UiR

/**
 * The edit-history sheet (the owner's 2026-12-23 free-Premium decision, «تاریخچهٔ ویرایش»): a `ModalBottomSheet`
 * that opens expanded, at most `contentMaxWidth`: the history icon beside "Edit history" in `titleLarge` (a heading),
 * that the versions are kept on this phone only, the earlier versions the oldest first — each when its edit replaced
 * it and what it said, on `surfaceContainerHigh` with `large` corners — and what the message says now; or, where this
 * phone kept no earlier version, a line that says so.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditHistorySheet(
    state: EditHistorySheetUiState,
    onEvent: (EditHistoryEvent) -> Unit,
) {
    PurrsiBottomSheet(
        onDismissRequest = { onEvent(EditHistoryEvent.Dismiss) },
        sheetState =
            rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
    ) {
        EditHistorySheetContent(state)
    }
}

/** The sheet's content, apart from its window for previews and tests. */
@Composable
internal fun EditHistorySheetContent(state: EditHistorySheetUiState) {
    Box(contentAlignment = Alignment.TopCenter) {
        Column(
            modifier =
                Modifier
                    .widthIn(max = MaterialTheme.sizes.contentMaxWidth)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = MaterialTheme.spacing.large)
                    .padding(bottom = MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            EditHistoryHeader()
            if (state.versions.isEmpty()) {
                Text(
                    text = stringResource(R.string.edit_history_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                state.versions.forEach { version -> EditHistoryVersionCard(version) }
            }
            state.currentText?.let { current -> CurrentTextCard(current) }
        }
    }
}

/** The icon, "Edit history", and that the versions stay on this phone only. */
@Composable
private fun EditHistoryHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(UiR.drawable.ic_history),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.edit_history_title),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
        }
        Text(
            text = stringResource(R.string.edit_history_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** One earlier version: when its edit replaced it, and what it said. */
@Composable
private fun EditHistoryVersionCard(version: EditHistoryVersion) {
    VersionCard(
        label = version.editedAt.resolve(),
        text = version.text,
    )
}

/** What the message says now, after every kept edit. */
@Composable
private fun CurrentTextCard(current: String) {
    VersionCard(
        label = stringResource(R.string.edit_history_current),
        text = current,
    )
}

/** A labelled text on `surfaceContainerHigh` with `large` corners. */
@Composable
private fun VersionCard(
    label: String,
    text: String,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(MaterialTheme.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
