package dev.purrsi.gram.core.ui.component

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import dev.purrsi.gram.core.ui.image.TdlibFileImage

/**
 * A media thumbnail — a message's photo or video in a chat list's preview line, or a feed post's picture (look parity
 * A6–A8): the file loaded by Coil ([TdlibFileImage]) at [decodeSize], cropped into the caller's [modifier] box, in the
 * reference client's rounded square. Nothing shows where there is no file yet.
 */
@Composable
fun MediaThumb(
    fileId: Int?,
    decodeSize: Dp,
    modifier: Modifier = Modifier,
    account: Int? = null,
) {
    if (fileId == null) return
    val context = LocalPlatformContext.current
    val sizePx = with(LocalDensity.current) { decodeSize.roundToPx().coerceAtLeast(1) }
    val request =
        remember(context, fileId, sizePx, account) {
            ImageRequest
                .Builder(context)
                .data(TdlibFileImage(fileId, account = account))
                .size(sizePx)
                .build()
        }
    AsyncImage(
        model = request,
        contentDescription = null,
        modifier = modifier.clip(RoundedCornerShape(ThumbCorner)),
        contentScale = ContentScale.Crop,
    )
}

/** The thumbnail's corner radius (the reference client's rounded square). */
private val ThumbCorner = 6.dp
