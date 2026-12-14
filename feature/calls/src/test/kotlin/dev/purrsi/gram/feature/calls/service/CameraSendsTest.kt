package dev.purrsi.gram.feature.calls.service

import dev.purrsi.gram.feature.calls.ActiveCall
import dev.purrsi.gram.feature.calls.ActiveGroupCall
import dev.purrsi.gram.feature.calls.CallPhase
import dev.purrsi.gram.feature.calls.CallVideo
import dev.purrsi.gram.feature.calls.CameraFacing
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

/** When the call service asks for the `camera` type ([cameraSends]). */
@OptIn(ExperimentalCoroutinesApi::class)
class CameraSendsTest {
    private val outgoingVideo =
        ActiveCall(
            userId = 42,
            callId = null,
            isOutgoing = true,
            phase = CallPhase.Requesting,
            video = CallVideo(camera = CameraFacing.Front),
        )

    @Test
    fun `an outgoing video call with the camera on before the service starts asks for the camera at once`() =
        runTest {
            val call = MutableStateFlow<ActiveCall?>(outgoingVideo)
            val seen = mutableListOf<Boolean>()
            backgroundScope.launch { cameraSends(call, MutableStateFlow<ActiveGroupCall?>(null)).toList(seen) }
            runCurrent()

            call.value = outgoingVideo.copy(video = CallVideo())
            runCurrent()

            assertEquals(listOf(true, false), seen)
        }
}
