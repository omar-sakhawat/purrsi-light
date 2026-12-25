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
    Original("original", UNCHANGED_SPEED),
    Chipmunk("chipmunk", CHIPMUNK_SPEED),
    Deep("deep", DEEP_SPEED),
    Echo("echo", UNCHANGED_SPEED),
    ;

    /**
     * How many seconds a recording of [recordedSeconds] lasts once this effect changed it, at least 1: only the
     * effects that change the speed change the duration.
     */
    fun adjustedDuration(recordedSeconds: Int): Int =
        if (this == Original || this == Echo) {
            recordedSeconds.coerceAtLeast(MINIMUM_SECONDS)
        } else {
            (recordedSeconds * speedFactor).roundToInt().coerceAtLeast(MINIMUM_SECONDS)
        }
}

// The speeds, file-level so the entries above can read them; and the shortest voice message Telegram takes.
private const val UNCHANGED_SPEED = 1.0
private const val CHIPMUNK_SPEED = 0.72
private const val DEEP_SPEED = 1.38
private const val MINIMUM_SECONDS = 1
