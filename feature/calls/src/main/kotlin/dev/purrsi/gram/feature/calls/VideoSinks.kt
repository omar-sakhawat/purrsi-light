package dev.purrsi.gram.feature.calls

import dev.purrsi.gram.feature.calls.engine.VideoFrameSink

/** The call screen's sinks for the self-view ([local]) and the other side's video ([remote]); null where none shows. */
internal data class VideoSinks(
    val local: VideoFrameSink? = null,
    val remote: VideoFrameSink? = null,
)
