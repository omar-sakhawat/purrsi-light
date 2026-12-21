package dev.purrsi.gram.feature.instaview.icon

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import dev.purrsi.gram.core.ui.theme.LocalInstaDim

/**
 * The tab and chrome icons of the InstaView shell (docs/INSTAVIEW.md §3): the bottom bar's search, messages, reels
 * and home, the camera and pencil of the inbox, the grid of the profile — outlined like the reference client's.
 */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaSearchIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        drawCircle(color, 6.4f * u, Offset(10.6f * u, 10.6f * u), style = Stroke(width = 1.9f * u))
        drawLine(color, Offset(15.4f * u, 15.4f * u), Offset(20.2f * u, 20.2f * u), 1.9f * u, StrokeCap.Round)
    }
}

/** The home tab of the bottom bar. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaHomeIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        val stroke = Stroke(width = 1.9f * u, cap = StrokeCap.Round)
        val roof =
            Path().apply {
                moveTo(3.6f * u, 10.6f * u)
                lineTo(12f * u, 3.6f * u)
                lineTo(20.4f * u, 10.6f * u)
            }
        drawPath(roof, color, style = stroke)
        val body =
            Path().apply {
                moveTo(5.8f * u, 10.6f * u)
                lineTo(5.8f * u, 20.4f * u)
                lineTo(18.2f * u, 20.4f * u)
                lineTo(18.2f * u, 10.6f * u)
            }
        drawPath(body, color, style = stroke)
        val door =
            Path().apply {
                moveTo(9.8f * u, 20.4f * u)
                lineTo(9.8f * u, 14.4f * u)
                lineTo(14.2f * u, 14.4f * u)
                lineTo(14.2f * u, 20.4f * u)
            }
        drawPath(door, color, style = stroke)
    }
}

/** The reels tab of the bottom bar and the profile's tab row: a rounded frame with its play triangle. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaReelsIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        drawRoundRect(
            color = color,
            topLeft = Offset(3.2f * u, 3.2f * u),
            size = Size(17.6f * u, 17.6f * u),
            cornerRadius = CornerRadius(5f * u),
            style = Stroke(width = 1.9f * u),
        )
        val play =
            Path().apply {
                moveTo(10f * u, 8.6f * u)
                lineTo(15.6f * u, 12f * u)
                lineTo(10f * u, 15.4f * u)
                close()
            }
        drawPath(play, color)
    }
}

/** The camera of the inbox header. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaCameraIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        val stroke = Stroke(width = 1.9f * u, cap = StrokeCap.Round)
        val body =
            Path().apply {
                moveTo(8.4f * u, 6.6f * u)
                lineTo(9.8f * u, 4.2f * u)
                lineTo(14.2f * u, 4.2f * u)
                lineTo(15.6f * u, 6.6f * u)
                lineTo(19.6f * u, 6.6f * u)
                cubicTo(20.7f * u, 6.6f * u, 21.4f * u, 7.4f * u, 21.4f * u, 8.5f * u)
                lineTo(21.4f * u, 18.2f * u)
                cubicTo(21.4f * u, 19.3f * u, 20.7f * u, 20f * u, 19.6f * u, 20f * u)
                lineTo(4.4f * u, 20f * u)
                cubicTo(3.3f * u, 20f * u, 2.6f * u, 19.3f * u, 2.6f * u, 18.2f * u)
                lineTo(2.6f * u, 8.5f * u)
                cubicTo(2.6f * u, 7.4f * u, 3.3f * u, 6.6f * u, 4.4f * u, 6.6f * u)
                close()
            }
        drawPath(body, color, style = stroke)
        drawCircle(color, 3.8f * u, Offset(12f * u, 13.2f * u), style = stroke)
    }
}

/** The pencil of the inbox header. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaPencilIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        val stroke = Stroke(width = 1.9f * u, cap = StrokeCap.Round)
        val body =
            Path().apply {
                moveTo(4.2f * u, 19.8f * u)
                lineTo(5.1f * u, 15.6f * u)
                lineTo(16.4f * u, 4.3f * u)
                lineTo(19.7f * u, 7.6f * u)
                lineTo(8.4f * u, 18.9f * u)
                close()
            }
        drawPath(body, color, style = stroke)
        drawLine(color, Offset(5.1f * u, 15.6f * u), Offset(8.4f * u, 18.9f * u), 1.9f * u, StrokeCap.Round)
    }
}

/** The hamburger of the profile header. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaMenuIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        drawLine(color, Offset(4.2f * u, 7.4f * u), Offset(19.8f * u, 7.4f * u), 1.9f * u, StrokeCap.Round)
        drawLine(color, Offset(4.2f * u, 12f * u), Offset(19.8f * u, 12f * u), 1.9f * u, StrokeCap.Round)
        drawLine(color, Offset(4.2f * u, 16.6f * u), Offset(19.8f * u, 16.6f * u), 1.9f * u, StrokeCap.Round)
    }
}

/** The posts grid of the profile's tab row. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaGridIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        for (row in 0..2) {
            for (column in 0..2) {
                drawRoundRect(
                    color = color,
                    topLeft = Offset((4.4f + column * 5.6f) * u, (4.4f + row * 5.6f) * u),
                    size = Size(3.4f * u, 3.4f * u),
                    cornerRadius = CornerRadius(0.9f * u),
                )
            }
        }
    }
}

/** The reposts of the profile's tab row: two arrows closing a loop. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaRepostIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        val stroke = Stroke(width = 1.9f * u, cap = StrokeCap.Round)
        val top =
            Path().apply {
                moveTo(5.4f * u, 7.8f * u)
                lineTo(18.6f * u, 7.8f * u)
                moveTo(15.4f * u, 4.6f * u)
                lineTo(18.6f * u, 7.8f * u)
                lineTo(15.4f * u, 11f * u)
            }
        drawPath(top, color, style = stroke)
        val bottom =
            Path().apply {
                moveTo(18.6f * u, 16.2f * u)
                lineTo(5.4f * u, 16.2f * u)
                moveTo(8.6f * u, 13f * u)
                lineTo(5.4f * u, 16.2f * u)
                lineTo(8.6f * u, 19.4f * u)
            }
        drawPath(bottom, color, style = stroke)
    }
}

/** The tagged posts of the profile's tab row: a person inside a frame. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaTaggedIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        val stroke = Stroke(width = 1.9f * u, cap = StrokeCap.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(3.4f * u, 4.2f * u),
            size = Size(17.2f * u, 15.6f * u),
            cornerRadius = CornerRadius(3.2f * u),
            style = stroke,
        )
        drawCircle(color, 2.2f * u, Offset(12f * u, 10.2f * u), style = stroke)
        val shoulders =
            Path().apply {
                moveTo(7.8f * u, 16.6f * u)
                quadraticTo(12f * u, 13.4f * u, 16.2f * u, 16.6f * u)
            }
        drawPath(shoulders, color, style = stroke)
    }
}
