package dev.purrsi.gram.core.ui.wallpaper

import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext

/**
 * The Purrsi doodle tile (a white line drawing), where the theme's wallpaper asks for the brand pattern: a one-time
 * decode of a nodpi PNG, whose bytes never change with the configuration.
 */
@Suppress("LocalContextResourcesRead")
@Composable
internal fun purrsiWallpaperTile(): ImageBitmap? {
    val resources = LocalContext.current.resources
    return remember(resources) {
        BitmapFactory
            .decodeResource(resources, dev.purrsi.gram.core.ui.R.drawable.purrsi_wallpaper_tile)
            ?.asImageBitmap()
    }
}

/** How faint the pattern's doodles draw over the surface, as Telegram's quiet motifs. */
internal const val PATTERN_ALPHA = 0.07f

/** The density the tile PNG was drawn at: 720 px read as 360 dp. */
internal const val TILE_DESIGN_DENSITY = 2f

/**
 * The Purrsi doodles over [area]: the white [tile] repeated, tinted in `onSurface` at [PATTERN_ALPHA], one tile
 * 360 dp wide whatever the density.
 */
internal fun DrawScope.drawPurrsiPattern(
    tile: ImageBitmap,
    colors: ColorScheme,
    area: Size,
) {
    val scale = density / TILE_DESIGN_DENSITY
    val shader =
        BitmapShader(
            tile.asAndroidBitmap(),
            android.graphics.Shader.TileMode.REPEAT,
            android.graphics.Shader.TileMode.REPEAT,
        )
    val brush = ShaderBrush(shader)
    scale(scale, scale) {
        drawRect(
            brush = brush,
            size = Size(area.width / scale, area.height / scale),
            colorFilter = ColorFilter.tint(colors.onSurface.copy(alpha = PATTERN_ALPHA), BlendMode.SrcIn),
        )
    }
}

/** The brand pattern over whatever it lays on: a preview of the pattern wallpaper, e.g. its cell in the picker. */
@Composable
fun PurrsiPattern(modifier: Modifier = Modifier) {
    val tile = purrsiWallpaperTile() ?: return
    val colors = MaterialTheme.colorScheme
    Spacer(modifier.drawWithCache { onDrawBehind { drawPurrsiPattern(tile, colors, size) } })
}
