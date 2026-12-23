package dev.purrsi.gram.core.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import dev.purrsi.gram.core.domain.model.Minithumbnail
import dev.purrsi.gram.core.ui.image.BlurredMinithumbnail
import dev.purrsi.gram.core.ui.image.TdlibFileImage

/**
 * A media thumbnail — a message's photo or video in a chat list's preview line, or a feed post's picture (look parity
 * A6–A8): the file loaded by Coil ([TdlibFileImage]) at [decodeSize], cropped into the caller's [modifier] box, in the
 * reference client's rounded square. Where the file has not arrived yet, its tiny inline [minithumbnail] blurs up at
 * once (the reference client's own trick) and steps aside the moment the sharp image covers it — a picture opens as
 * fast as the eye can see (the owner's speed ask 2026-12-23).
 */
@Composable
fun MediaThumb(
    fileId: Int?,
    decodeSize: Dp,
    modifier: Modifier = Modifier,
    account: Int? = null,
    minithumbnail: Minithumbnail? = null,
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
    var covered by remember(fileId, account) { mutableStateOf(false) }
    Box(modifier.clip(RoundedCornerShape(ThumbCorner))) {
        BlurredMinithumbnail(
            minithumbnail = minithumbnail,
            fallback = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.matchParentSize(),
            covered = { covered },
        )
        AsyncImage(
            model = request,
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
            onSuccess = { covered = true },
        )
    }
}

/** The thumbnail's corner radius (the reference client's rounded square). */
private val ThumbCorner = 6.dp
