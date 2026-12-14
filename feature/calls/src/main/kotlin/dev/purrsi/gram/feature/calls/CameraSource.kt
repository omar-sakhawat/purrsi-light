package dev.purrsi.gram.feature.calls

import dev.purrsi.gram.feature.calls.engine.CallCamera
import dev.purrsi.gram.feature.calls.engine.VideoQuality

/** The camera a call (or a voice chat) sends and the most it sends. */
internal data class CameraSource(
    val camera: CallCamera,
    val quality: VideoQuality,
)
