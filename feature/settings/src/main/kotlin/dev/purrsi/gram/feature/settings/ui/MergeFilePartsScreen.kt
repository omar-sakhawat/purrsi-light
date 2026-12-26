package dev.purrsi.gram.feature.settings.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.ui.file.ExternalFileResult
import dev.purrsi.gram.core.ui.file.mimeTypeOfFile
import dev.purrsi.gram.core.ui.file.viewTdlibFile
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R
import kotlinx.coroutines.launch

/** The «Merge file parts» page, with its view model. */
@Composable
internal fun MergeFilePartsRoute(
    onBack: () -> Unit,
    viewModel: MergeFilePartsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MergeFilePartsScreen(state = state, onEvent = viewModel::onEvent, onBack = onBack)
}

/**
 * Choose every part of one split file, merge them in order, and save the result on this device. [onEvent] only asks
 * the view model; opening the saved file goes through the app's FileProvider with a read grant for that file alone.
 */
@Composable
@Suppress("LongMethod") // The picker, the merge action, and the saved-file action belong to this one page.
internal fun MergeFilePartsScreen(
    state: MergeFilePartsUiState,
    onEvent: (MergeFilePartsEvent) -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val openFileLabel = stringResource(R.string.merge_parts_open)
    val noAppMessage = stringResource(R.string.merge_parts_no_app)
    val unavailableMessage = stringResource(R.string.merge_parts_unavailable)
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
            onEvent(MergeFilePartsEvent.PartsPicked(uris.map { it.toString() }))
        }
    SettingsPageScaffold(
        title = stringResource(R.string.merge_parts_title),
        onBack = onBack,
        snackbarHostState = snackbarHostState,
    ) {
        Text(
            text = stringResource(R.string.merge_parts_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = MaterialTheme.spacing.large),
        )
        SettingsGroup {
            item { shapes ->
                PageItem(
                    title = stringResource(R.string.merge_parts_choose),
                    summary = stringResource(R.string.merge_parts_choose_summary),
                    shapes = shapes,
                    onClick = {
                        if (!state.merging) picker.launch(arrayOf("*/*"))
                    },
                )
            }
        }
        if (state.partUris.isNotEmpty()) {
            Text(
                text = stringResource(R.string.merge_parts_selected, state.partUris.size),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = MaterialTheme.spacing.large),
            )
        }
        if (state.merging) {
            Text(
                text = stringResource(R.string.merge_parts_merging),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = MaterialTheme.spacing.large),
            )
        }
        if (state.error != null) {
            Text(
                text = stringResource(R.string.merge_parts_error),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = MaterialTheme.spacing.large),
            )
        }
        if (state.mergedPath != null) {
            Text(
                text = stringResource(R.string.merge_parts_ready),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = MaterialTheme.spacing.large),
            )
        }
        FilledTonalButton(
            onClick = { onEvent(MergeFilePartsEvent.Merge) },
            enabled = state.partUris.isNotEmpty() && !state.merging,
            shapes = ButtonDefaults.shapes(),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = MaterialTheme.spacing.large),
        ) {
            Text(
                text =
                    stringResource(
                        if (state.merging) R.string.merge_parts_merging else R.string.merge_parts_merge,
                    ),
            )
        }
        val mergedPath = state.mergedPath
        if (mergedPath != null) {
            FilledTonalButton(
                onClick = {
                    val result =
                        with(context) {
                            viewTdlibFile(
                                mergedPath,
                                mimeTypeOfFile(mergedPath),
                                openFileLabel,
                            )
                        }
                    when (result) {
                        ExternalFileResult.Started -> {}

                        ExternalFileResult.NoApp -> {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    noAppMessage,
                                )
                            }
                        }

                        ExternalFileResult.Unavailable -> {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    unavailableMessage,
                                )
                            }
                        }
                    }
                },
                shapes = ButtonDefaults.shapes(),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(top = MaterialTheme.spacing.large),
            ) {
                Text(stringResource(R.string.merge_parts_open))
            }
        }
    }
}
