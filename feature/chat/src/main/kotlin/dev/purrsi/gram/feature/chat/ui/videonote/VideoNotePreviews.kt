package dev.purrsi.gram.feature.chat.ui.videonote

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.feature.chat.ui.composer.ChatBottomBar
import dev.purrsi.gram.feature.chat.ui.composer.ComposerText
import dev.purrsi.gram.feature.chat.ui.composer.ComposerUiState
import dev.purrsi.gram.feature.chat.ui.voice.CameraRationale
import dev.purrsi.gram.feature.chat.ui.voice.RecordModeUiState
import dev.purrsi.gram.feature.chat.ui.voice.VideoRecordingUiState
import dev.purrsi.gram.feature.chat.ui.voice.VoiceRecordingUiState
import dev.purrsi.gram.feature.chat.ui.voice.previewMeter

// Round video messages (docs/adr/0032-round-video-messages.md): the composer's camera button, its recording held,
// locked and stopped, the round preview on its placeholder frame, and the rationale before Android asks and once it
// no longer does.

private val VIDEO = RecordModeUiState(video = true, canSwitch = true)

@Composable
private fun VideoComposer(recording: VoiceRecordingUiState?) {
    ChatBottomBar(
        composer = ComposerUiState.Available(canSchedule = true),
        text = remember { ComposerText() },
        onSend = {},
        onFocusChanged = {},
        recording = recording?.copy(meter = previewMeter()),
        recordMode = VIDEO,
    )
}

@PurrsiPreviews
@Composable
private fun ComposerCameraPreview() {
    PurrsiPreview { VideoComposer(recording = null) }
}

@PurrsiPreviews
@Composable
private fun ComposerVideoHeldPreview() {
    PurrsiPreview { VideoComposer(VoiceRecordingUiState(video = VideoRecordingUiState(canFlip = true))) }
}

@PurrsiPreviews
@Composable
private fun ComposerVideoLockedPreview() {
    PurrsiPreview {
        VideoComposer(VoiceRecordingUiState(isLocked = true, video = VideoRecordingUiState(canFlip = true)))
    }
}

@PurrsiPreviews
@Composable
private fun ComposerVideoStoppedPreview() {
    PurrsiPreview {
        VideoComposer(
            VoiceRecordingUiState(isLocked = true, isPaused = true, video = VideoRecordingUiState(isStopped = true)),
        )
    }
}

@PurrsiPreviews
@Composable
private fun RoundVideoFramePreview() {
    PurrsiPreview {
        RoundVideoFrame(
            recording = VoiceRecordingUiState(meter = previewMeter(), video = VideoRecordingUiState()),
            surfaceRequest = null,
            side = MaterialTheme.sizes.illustrationMaxSize,
        )
    }
}

@PurrsiPreviews
@Composable
private fun VideoNotePermissionPreview() {
    PurrsiPreview { VideoNotePermissionContent(CameraRationale(), onNotNow = {}, onContinue = {}) }
}

@PurrsiPreviews
@Composable
private fun VideoNotePermissionDeniedPreview() {
    PurrsiPreview {
        VideoNotePermissionContent(CameraRationale(deniedForGood = true), onNotNow = {}, onContinue = {})
    }
}
