package dev.purrsi.gram.feature.settings.ui

import androidx.compose.material3.ListItemColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.stringResource
import dev.purrsi.gram.core.ui.component.ConfirmationDialog
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.core.ui.R as UiR

// The log out confirmation (REQUIREMENTS.md FR-A8), the "Log out" item of Settings home's overflow menu; "Leave
// demo" in its place while the demo shows (docs/adr/0034-demo-mode-for-store-review.md).

/**
 * The colors of a destructive row in a [SettingsGroup]: its text in the error role, on its container; its icon, if
 * any, takes [SettingsIconTone.Error]. The container takes a tint of the error role too (`docs/DESIGN_SYSTEM.md`
 * §13.10), so the row reads as a warning before its text is read.
 */
@Composable
internal fun destructiveItemColors(): ListItemColors {
    val error = MaterialTheme.colorScheme.error
    val container = settingsRowContainerColor()
    return settingsRowColors(
        contentColor = error,
        leadingContentColor = error,
        containerColor = error.copy(alpha = DESTRUCTIVE_TINT).compositeOver(container),
    )
}

/** How much of the error role tints a destructive row's container. */
private const val DESTRUCTIVE_TINT = 0.12f

/** The destructive confirmation ([ConfirmationDialog]). */
@Composable
internal fun LogOutDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDemo: Boolean = false,
) {
    ConfirmationDialog(
        icon = UiR.drawable.ic_logout,
        title =
            stringResource(
                if (isDemo) R.string.settings_leave_demo_dialog_title else R.string.settings_log_out_dialog_title,
            ),
        text =
            stringResource(
                if (isDemo) R.string.settings_leave_demo_dialog_text else R.string.settings_log_out_dialog_text,
            ),
        confirm =
            stringResource(
                if (isDemo) R.string.settings_leave_demo_dialog_confirm else R.string.settings_log_out_dialog_confirm,
            ),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}
