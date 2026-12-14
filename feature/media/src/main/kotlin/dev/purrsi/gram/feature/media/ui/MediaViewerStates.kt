package dev.purrsi.gram.feature.media.ui

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.ui.component.EmptyState
import dev.purrsi.gram.core.ui.illustration.Illustrations
import dev.purrsi.gram.core.ui.text.errorText
import dev.purrsi.gram.feature.media.R
import dev.purrsi.gram.core.ui.R as UiR

// What the viewer shows instead of media: empty states (docs/DESIGN_SYSTEM.md §6) in its dark theme.

/** The first media could not be loaded because of [error]: "Try again" calls [onRetry]. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ViewerError(
    error: DomainError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EmptyState(
        scene = Illustrations.s06,
        title = stringResource(R.string.media_error_title),
        body = errorText(error),
        modifier = modifier,
        action = {
            Button(onClick = onRetry, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(R.string.media_retry), style = MaterialTheme.typography.labelLargeEmphasized)
            }
        },
    )
}

/** The media was deleted, or cannot be shown: "This media is no longer available". */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ViewerUnavailable(modifier: Modifier = Modifier) {
    EmptyState(
        scene = Illustrations.s06,
        title = stringResource(R.string.media_unavailable_title),
        body = stringResource(R.string.media_unavailable_body),
        modifier = modifier,
    )
}
