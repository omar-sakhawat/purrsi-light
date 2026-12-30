package dev.purrsi.gram.core.ui.media

import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import dev.purrsi.gram.core.domain.repository.FileStreamRepository

/**
 * A video surface that plays a TDLib file as it arrives (`docs/adr/0028-streaming-media.md`): the file streams through
 * [TdlibDataSource] — no full download stands between the tap and the first frame, as on the photo-sharing client and
 * the video site. [onEnded] fires when the video runs out; the surface frees its player when it leaves the screen.
 */
@OptIn(UnstableApi::class)
@Composable
fun StreamVideoPlayer(
    fileId: Int,
    streams: FileStreamRepository,
    modifier: Modifier = Modifier,
    playing: Boolean = true,
    onEnded: () -> Unit = {},
) {
    val context = LocalContext.current
    val ended by rememberUpdatedState(onEnded)
    val player =
        remember(fileId) {
            ExoPlayer
                .Builder(context)
                .setMediaSourceFactory(DefaultMediaSourceFactory(TdlibDataSource.Factory(streams)))
                .build()
                .apply {
                    setMediaItem(MediaItem.fromUri(TdlibDataSource.uriOf(fileId)))
                    playWhenReady = true
                    prepare()
                }
        }
    DisposableEffect(player) {
        val listener =
            object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) ended()
                }
            }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }
    LaunchedEffect(playing) { player.playWhenReady = playing }
    PlayerSurface(player = player, modifier = modifier, surfaceType = SURFACE_TYPE_TEXTURE_VIEW)
}
