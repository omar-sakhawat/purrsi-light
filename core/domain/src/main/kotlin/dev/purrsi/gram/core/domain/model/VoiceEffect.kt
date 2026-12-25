package dev.purrsi.gram.core.domain.model

import kotlin.math.roundToInt

/**
 * The effect the voice changer gives a newly recorded voice message as it is sent, on this device only (the owner's
 * «تغییر صدا» order). [id] is what settings store; [speedFactor] how much longer or shorter the processed message
 * plays — below 1 faster and higher, above 1 slower and deeper — so the recorded duration can be adjusted before
 * sending. [Original] sends the recording untouched, exactly as before.
 */
enum class VoiceEffect(
    val id: String,
    val speedFactor: Double,
) {
    Original("original", 1.0),
    Chipmunk("chipmunk", 0.72),
    Deep("deep", 1.38),
    Echo("echo", 1.0),
    ;

    /**
     * How many seconds a recording of [recordedSeconds] lasts once this effect changed it, at least 1: only the
     * effects that change the speed change the duration.
     */
    fun adjustedDuration(recordedSeconds: Int): Int =
        if (this == Original || this == Echo) {
            recordedSeconds.coerceAtLeast(1)
        } else {
            (recordedSeconds * speedFactor).roundToInt().coerceAtLeast(1)
        }
}
