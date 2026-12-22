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
 * The action icons of the InstaView cards and rails (docs/INSTAVIEW.md §4): outline strokes like the reference
 * client's own, drawn on the canvas so no emoji font can mangle them.
 */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaHeartIcon(
    color: Color,
    filled: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        val path =
            Path().apply {
                moveTo(12f * u, 21.35f * u)
                lineTo(10.55f * u, 20.03f * u)
                cubicTo(5.4f * u, 15.36f * u, 2f * u, 12.28f * u, 2f * u, 8.5f * u)
                cubicTo(2f * u, 5.42f * u, 4.42f * u, 3f * u, 7.5f * u, 3f * u)
                cubicTo(9.24f * u, 3f * u, 10.91f * u, 3.81f * u, 12f * u, 5.09f * u)
                cubicTo(13.09f * u, 3.81f * u, 14.76f * u, 3f * u, 16.5f * u, 3f * u)
                cubicTo(19.58f * u, 3f * u, 22f * u, 5.42f * u, 22f * u, 8.5f * u)
                cubicTo(22f * u, 12.28f * u, 18.6f * u, 15.36f * u, 13.45f * u, 20.04f * u)
                close()
            }
        if (filled) {
            drawPath(path, color)
        } else {
            drawPath(path, color, style = Stroke(width = 1.9f * u, cap = StrokeCap.Round))
        }
    }
}

/** The comment bubble of the cards and reels: a rounded speech rectangle with its tail. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaCommentIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        val stroke = Stroke(width = 1.9f * u, cap = StrokeCap.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(3.2f * u, 3.6f * u),
            size = Size(17.6f * u, 12.8f * u),
            cornerRadius = CornerRadius(4.2f * u),
            style = stroke,
        )
        drawLine(color, Offset(8.2f * u, 16.4f * u), Offset(8.2f * u, 20.6f * u), 1.9f * u, StrokeCap.Round)
        drawLine(color, Offset(8.2f * u, 20.6f * u), Offset(12.6f * u, 16.4f * u), 1.9f * u, StrokeCap.Round)
    }
}

/** The views eye of the cards' counts and the grid overlays. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaEyeIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        val path =
            Path().apply {
                moveTo(2.6f * u, 12f * u)
                quadraticTo(12f * u, 4.6f * u, 21.4f * u, 12f * u)
                quadraticTo(12f * u, 19.4f * u, 2.6f * u, 12f * u)
                close()
            }
        drawPath(path, color, style = Stroke(width = 1.9f * u, cap = StrokeCap.Round))
        drawCircle(color, 3.1f * u, Offset(12f * u, 12f * u), style = Stroke(width = 1.9f * u))
    }
}

/** The bookmark of the cards and reels, far end of the action row. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaBookmarkIcon(
    color: Color,
    filled: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        val path =
            Path().apply {
                moveTo(6f * u, 3.4f * u)
                lineTo(18f * u, 3.4f * u)
                lineTo(18f * u, 20.6f * u)
                lineTo(12f * u, 15.6f * u)
                lineTo(6f * u, 20.6f * u)
                close()
            }
        if (filled) {
            drawPath(path, color)
        } else {
            drawPath(path, color, style = Stroke(width = 1.9f * u, cap = StrokeCap.Round))
        }
    }
}

/** The paper plane of shares and the messages tab. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaShareIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        val path =
            Path().apply {
                moveTo(21.6f * u, 3.2f * u)
                lineTo(2.6f * u, 10.4f * u)
                lineTo(10.4f * u, 13.6f * u)
                lineTo(13.6f * u, 21.2f * u)
                close()
            }
        drawPath(path, color, style = Stroke(width = 1.9f * u, cap = StrokeCap.Round))
    }
}

/** The plus of the header, the story badge and "add" buttons. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaAddIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        drawLine(color, Offset(12f * u, 4f * u), Offset(12f * u, 20f * u), 1.9f * u, StrokeCap.Round)
        drawLine(color, Offset(4f * u, 12f * u), Offset(20f * u, 12f * u), 1.9f * u, StrokeCap.Round)
    }
}

/** The vertical ellipsis of the post menus. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaMoreIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        drawCircle(color, 1.7f * u, Offset(12f * u, 5.6f * u))
        drawCircle(color, 1.7f * u, Offset(12f * u, 12f * u))
        drawCircle(color, 1.7f * u, Offset(12f * u, 18.4f * u))
    }
}

/** The small chevron of the account switchers. */
@Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
@Composable
internal fun InstaChevronIcon(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier.size(LocalInstaDim.current.icon)) {
        val u = this.size.minDimension / 24f
        val path =
            Path().apply {
                moveTo(6.8f * u, 9.6f * u)
                lineTo(12f * u, 14.8f * u)
                lineTo(17.2f * u, 9.6f * u)
            }
        drawPath(path, color, style = Stroke(width = 1.9f * u, cap = StrokeCap.Round))
    }

/**
     * The repost arrows of the actions row (docs/INSTAVIEW.md §4): two looping arrows, drawn on the canvas so no
     * emoji font can mangle them.
     */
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
                    moveTo(9.5f * u, 4.2f * u)
                    arcToRelative(7.6f * u, 7.6f * u, 0f, true, true, -6.9f * u, 4.6f * u)
                    moveTo(4.2f * u, 3.0f * u)
                    lineTo(4.2f * u, 8.8f * u)
                    lineTo(10.0f * u, 8.8f * u)
                }
            val bottom =
                Path().apply {
                    moveTo(14.5f * u, 19.8f * u)
                    arcToRelative(7.6f * u, 7.6f * u, 0f, true, true, 6.9f * u, -4.6f * u)
                    moveTo(19.8f * u, 21.0f * u)
                    lineTo(19.8f * u, 15.2f * u)
                    lineTo(14.0f * u, 15.2f * u)
                }
            drawPath(top, color, style = stroke)
            drawPath(bottom, color, style = stroke)
        }
    }

/**
     * The music note of the reels audio row (docs/INSTAVIEW.md §4): a beamed double note, drawn on the canvas so no
     * emoji font can mangle it.
     */
    @Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
    @Composable
    internal fun InstaMusicIcon(
        color: Color,
        modifier: Modifier = Modifier,
    ) {
        Canvas(modifier.size(LocalInstaDim.current.icon)) {
            val u = this.size.minDimension / 24f
            val stroke = Stroke(width = 1.9f * u, cap = StrokeCap.Round)
            val beam =
                Path().apply {
                    moveTo(8f * u, 17f * u)
                    lineTo(8f * u, 5.5f * u)
                    lineTo(19f * u, 3.2f * u)
                    lineTo(19f * u, 14.5f * u)
                }
            drawPath(beam, color, style = stroke)
            drawCircle(color, radius = 2.9f * u, center = Offset(5.4f * u, 17.2f * u))
            drawCircle(color, radius = 2.9f * u, center = Offset(16.4f * u, 14.7f * u))
        }
    }

/**
     * The threads-ish mark of the profile's top bar (docs/INSTAVIEW.md §5): a ringed spiral, drawn on the canvas so
     * no emoji font can mangle it.
     */
    @Suppress("MagicNumber") // Icon geometry, in a 24-unit viewport scaled to the canvas.
    @Composable
    internal fun InstaThreadsIcon(
        color: Color,
        modifier: Modifier = Modifier,
    ) {
        Canvas(modifier.size(LocalInstaDim.current.icon)) {
            val u = this.size.minDimension / 24f
            val stroke = Stroke(width = 1.7f * u, cap = StrokeCap.Round)
            drawCircle(color, radius = 10f * u, center = center, style = stroke)
            val hook =
                Path().apply {
                    moveTo(8.6f * u, 9.2f * u)
                    cubicTo(9.6f * u, 6.6f * u, 13.4f * u, 6.2f * u, 15.2f * u, 8.4f * u)
                    cubicTo(17.0f * u, 10.6f * u, 16.6f * u, 14.6f * u, 13.6f * u, 15.6f * u)
                    cubicTo(11.4f * u, 16.3f * u, 9.2f * u, 15.6f * u, 8.8f * u, 14.2f * u)
                }
            drawPath(hook, color, style = stroke)
        }
    }
}
