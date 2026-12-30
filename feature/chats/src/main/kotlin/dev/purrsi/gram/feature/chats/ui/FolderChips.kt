package dev.purrsi.gram.feature.chats.ui

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ToggleButtonColors
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// The folder tabs' colors and chip shapes (FolderTabs, docs/DESIGN_SYSTEM.md §13.3).

/**
 * The subtle pill behind a picked chip or the search field (look parity A3–A5): `surfaceContainerHighest`, the one
 * step the flat dark page keeps off its floor for exactly this fill.
 */
@Composable
internal fun chipPillColor(): Color = MaterialTheme.colorScheme.surfaceContainerHighest

/**
 * The tabs' colors in the floating bar, as the floating navigation bar's tabs (`docs/DESIGN_SYSTEM.md` §13.3), on
 * Telegram 12.4's look: an unselected label sits on the bar without a container, the selected one in a subtle
 * pill.
 */
@Composable
internal fun folderButtonColors(): ToggleButtonColors {
    val scheme = MaterialTheme.colorScheme
    return ToggleButtonDefaults.colors(
        containerColor = Color.Transparent,
        contentColor = scheme.onSurface,
        checkedContainerColor = chipPillColor(),
        checkedContentColor = scheme.onSurface,
    )
}

/**
 * The folder chips (`docs/DESIGN_SYSTEM.md` §13.3): apart rather than connected, the selected one a full pill
 * (Telegram 12.4's rounded folder labels), the rest without a shape to show.
 */
@Composable
internal fun chipShapes(): ToggleButtonShapes =
    ToggleButtonShapes(
        shape = CircleShape,
        pressedShape = CircleShape,
        checkedShape = CircleShape,
    )
