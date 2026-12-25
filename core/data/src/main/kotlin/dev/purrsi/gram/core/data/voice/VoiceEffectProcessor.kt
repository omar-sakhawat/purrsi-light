package dev.purrsi.gram.core.data.voice

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import dev.purrsi.gram.core.domain.model.VoiceEffect
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Gives a recorded voice message an effect on the device, before it is sent: the decode-change-encode seam, so the
 * repository is tested on the JVM; [MediaVoiceEffectProcessor] on Android's media framework.
 */
internal fun interface VoiceNoteEffectProcessor {
    /**
     * Reads the recording at [source], applies [effect] and writes a new `.m4a` at [target]; false when it cannot,
     * leaving [target] for the caller to delete and the recording untouched. Blocking IO: call it off the main thread.
     */
    fun apply(
        source: String,
        target: String,
        effect: VoiceEffect,
    ): Boolean
}

/**
 * [VoiceNoteEffectProcessor] on the platform's [MediaExtractor], [MediaCodec] and [MediaMuxer], no library: the
 * recording is decoded to 16-bit PCM, its samples are changed — resampled for the chipmunk and the deep voices,
 * mixed with delayed copies of themselves for the echo — and encoded again as mono AAC in an `.m4a` file, which every
 * Android since 4.1 can encode and Telegram plays. Any failure at any step answers false, so the caller sends the
 * recording as it was rather than losing it.
 */
internal object MediaVoiceEffectProcessor : VoiceNoteEffectProcessor {
    private const val TIMEOUT_US = 10_000L
    private const val AAC_BIT_RATE = 64_000
    private const val ECHO_DELAY_MS = 130
    private const val ECHO_FIRST = 0.45
    private const val ECHO_SECOND = 0.22
    private const val DEFAULT_SAMPLE_RATE = 44_100
    private const val INITIAL_SAMPLE_CAPACITY = 1 shl 16
    private const val MILLIS_PER_SECOND = 1_000
    private const val MICROS_PER_SECOND = 1_000_000L

    override fun apply(
        source: String,
        target: String,
        effect: VoiceEffect,
    ): Boolean =
        try {
            val pcm = decodeToPcm(source) ?: return false
            val changed = change(pcm.samples, effect, pcm.sampleRate)
            encodeAac(changed, pcm.sampleRate, target)
        } catch (_: Exception) {
            false
        }

    /** Decoded 16-bit mono PCM samples and the sample rate they were recorded at. */
    private class Pcm(
        val samples: ShortArray,
        val sampleRate: Int,
    )

    @Suppress("ReturnCount") // Each missing piece of the audio pipeline answers null, the whole of it at once.
    private fun decodeToPcm(source: String): Pcm? {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(source)
            val track =
                (0 until extractor.trackCount).firstOrNull { index ->
                    extractor.getTrackFormat(index).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
                } ?: return null
            extractor.selectTrack(track)
            val format = extractor.getTrackFormat(track)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return null
            val sampleRate =
                if (format.containsKey(
                        MediaFormat.KEY_SAMPLE_RATE,
                    )
                ) {
                    format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                } else {
                    DEFAULT_SAMPLE_RATE
                }
            val channels =
                if (format.containsKey(
                        MediaFormat.KEY_CHANNEL_COUNT,
                    )
                ) {
                    format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                } else {
                    1
                }
            val decoder = MediaCodec.createDecoderByType(mime)
            decoder.configure(format, null, null, 0)
            decoder.start()
            val samples = readDecodedSamples(decoder, extractor, channels)
            decoder.stop()
            decoder.release()
            return if (samples.isEmpty()) null else Pcm(samples, sampleRate)
        } finally {
            extractor.release()
        }
    }

    @Suppress("LongMethod", "NestedBlockDepth") // The platform's drain loop, as every MediaCodec sample writes it.
    private fun readDecodedSamples(
        decoder: MediaCodec,
        extractor: MediaExtractor,
        channels: Int,
    ): ShortArray {
        val collected = ArrayList<Short>(INITIAL_SAMPLE_CAPACITY)
        val info = MediaCodec.BufferInfo()
        var inputDone = false
        var outputDone = false
        while (!outputDone) {
            if (!inputDone) {
                val inputIndex = decoder.dequeueInputBuffer(TIMEOUT_US)
                if (inputIndex >= 0) {
                    val buffer = decoder.getInputBuffer(inputIndex)!!
                    val size = extractor.readSampleData(buffer, 0)
                    if (size < 0) {
                        decoder.queueInputBuffer(inputIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                        inputDone = true
                    } else {
                        decoder.queueInputBuffer(inputIndex, 0, size, extractor.sampleTime, 0)
                        extractor.advance()
                    }
                }
            }
            val outputIndex = decoder.dequeueOutputBuffer(info, TIMEOUT_US)
            if (outputIndex >= 0) {
                if (info.size > 0) {
                    val buffer = decoder.getOutputBuffer(outputIndex)!!
                    buffer.position(info.offset)
                    buffer.limit(info.offset + info.size)
                    val shorts = buffer.order(ByteOrder.nativeOrder()).asShortBuffer()
                    while (shorts.hasRemaining()) {
                        // Every channel of the same instant averaged down to mono.
                        var sum = 0
                        var count = 0
                        var channel = 0
                        while (channel < channels && shorts.hasRemaining()) {
                            sum += shorts.get().toInt()
                            count++
                            channel++
                        }
                        collected.add((sum / count).toShort())
                    }
                }
                decoder.releaseOutputBuffer(outputIndex, false)
                if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
            }
        }
        return ShortArray(collected.size) { collected[it] }
    }

    /** The samples as [effect] changes them: resampled for speed and pitch, or mixed with delayed echoes. */
    private fun change(
        samples: ShortArray,
        effect: VoiceEffect,
        sampleRate: Int,
    ): ShortArray =
        when (effect) {
            VoiceEffect.Original -> samples
            VoiceEffect.Chipmunk, VoiceEffect.Deep -> resample(samples, effect.speedFactor)
            VoiceEffect.Echo -> echo(samples, sampleRate)
        }

    /**
     * Reads the samples at [factor] times their pace: below 1 the result is shorter and higher (the chipmunk),
     * above 1 longer and deeper, the pitch and the speed changing together as a tape played wrong would.
     */
    private fun resample(
        samples: ShortArray,
        factor: Double,
    ): ShortArray {
        val target = ShortArray((samples.size * factor).toInt().coerceAtLeast(1))
        for (index in target.indices) {
            val position = (index / factor).toInt().coerceIn(0, samples.size - 1)
            target[index] = samples[position]
        }
        return target
    }

    /** The samples with two fading, delayed copies of themselves mixed in, the room's echo. */
    private fun echo(
        samples: ShortArray,
        sampleRate: Int,
    ): ShortArray {
        val delay = sampleRate * ECHO_DELAY_MS / MILLIS_PER_SECOND
        val result = ShortArray(samples.size + delay * 2)
        for (index in result.indices) {
            var value = 0.0
            if (index < samples.size) value += samples[index]
            if (index >= delay && index - delay < samples.size) value += samples[index - delay] * ECHO_FIRST
            if (index >= delay * 2 &&
                index - delay * 2 < samples.size
            ) {
                value += samples[index - delay * 2] * ECHO_SECOND
            }
            result[index] = value.coerceIn(Short.MIN_VALUE.toDouble(), Short.MAX_VALUE.toDouble()).toInt().toShort()
        }
        return result
    }

    @Suppress("LongMethod") // One drain loop of the platform's buffers, as every MediaCodec sample writes it.
    private fun encodeAac(
        samples: ShortArray,
        sampleRate: Int,
        target: String,
    ): Boolean {
        val format =
            MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, 1).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, AAC_BIT_RATE)
            }
        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
        encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        encoder.start()
        val muxer = MediaMuxer(target, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        try {
            return writeAacSamples(encoder, muxer, samples, sampleRate)
        } finally {
            encoder.stop()
            encoder.release()
        }
    }

    @Suppress("NestedBlockDepth") // The encoder's drain loop, as every MediaCodec sample writes it.
    private fun writeAacSamples(
        encoder: MediaCodec,
        muxer: MediaMuxer,
        samples: ShortArray,
        sampleRate: Int,
    ): Boolean {
        val info = MediaCodec.BufferInfo()
        var muxerTrack = -1
        var muxerStarted = false
        var offset = 0
        var inputDone = false
        var outputDone = false
        val bytesPerSecond = sampleRate * 2
        while (!outputDone) {
            if (!inputDone) {
                val inputIndex = encoder.dequeueInputBuffer(TIMEOUT_US)
                if (inputIndex >= 0) {
                    val buffer = encoder.getInputBuffer(inputIndex)!!
                    buffer.clear()
                    val remaining = samples.size - offset
                    if (remaining <= 0) {
                        encoder.queueInputBuffer(inputIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                        inputDone = true
                    } else {
                        buffer.order(ByteOrder.nativeOrder())
                        val count = minOf(remaining, buffer.capacity() / 2)
                        for (index in 0 until count) buffer.putShort(samples[offset + index])
                        val presentationUs = offset.toLong() * MICROS_PER_SECOND / bytesPerSecond
                        encoder.queueInputBuffer(inputIndex, 0, count * 2, presentationUs, 0)
                        offset += count
                    }
                }
            }
            val outputIndex = encoder.dequeueOutputBuffer(info, TIMEOUT_US)
            if (outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                muxerTrack = muxer.addTrack(encoder.outputFormat)
                muxer.start()
                muxerStarted = true
            } else if (outputIndex >= 0) {
                val buffer = encoder.getOutputBuffer(outputIndex)!!
                if (info.size > 0 && muxerStarted) {
                    buffer.position(info.offset)
                    buffer.limit(info.offset + info.size)
                    muxer.writeSampleData(muxerTrack, buffer, info)
                }
                encoder.releaseOutputBuffer(outputIndex, false)
                if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
            }
        }
        muxer.stopSafely(muxerStarted)
        muxer.release()
        return true
    }

    private fun MediaMuxer.stopSafely(started: Boolean) {
        if (started) stop()
    }

    /** Deletes [path] quietly; for a half-written target after a failure. */
    fun deleteQuietly(path: String) {
        try {
            File(path).delete()
        } catch (_: SecurityException) {
            // Nothing to do: the caller reports its own failure.
        }
    }
}
