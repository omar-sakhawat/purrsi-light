package dev.purrsi.gram.feature.instaview.icon

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import dev.purrsi.gram.core.ui.theme.LocalInstaDim

/*
 * The icons the new InstaView pages need (owner Track-6): back, close and confirm, drawn as vectors like every
 * other icon of the mode — no emoji, no text glyphs (owner rule: drawn icons only).
 */

/** The back arrow of the pushed pages (left-pointing; the RTL layout mirrors it to the right). */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaBackIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        val path =
            Path().apply {
                moveTo(15f * u, 5f * u)
                lineTo(8f * u, 12f * u)
                lineTo(15f * u, 19f * u)
            }
        drawPath(path, color, style = Stroke(width = 1.9f * u, cap = StrokeCap.Round))
    }
}

/** The close mark (×) of the full-screen pages. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaCloseIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        drawLine(color, Offset(6f * u, 6f * u), Offset(18f * u, 18f * u), 1.9f * u, StrokeCap.Round)
        drawLine(color, Offset(18f * u, 6f * u), Offset(6f * u, 18f * u), 1.9f * u, StrokeCap.Round)
    }
}

/** The confirm mark (✓) of the edit pages. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaCheckIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        val path =
            Path().apply {
                moveTo(5f * u, 12.5f * u)
                lineTo(10f * u, 18f * u)
                lineTo(19f * u, 6.5f * u)
            }
        drawPath(path, color, style = Stroke(width = 1.9f * u, cap = StrokeCap.Round))
    }
}
