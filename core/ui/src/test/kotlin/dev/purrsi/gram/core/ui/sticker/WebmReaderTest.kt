package dev.purrsi.gram.core.ui.sticker

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** [WebmReader] on compact, generated Matroska samples; no binary video assets are stored in the repository. */
class WebmReaderTest {
    @Test
    fun `reads a sticker's dimensions, frame rate and timestamps`() {
        val video = read(transparent = true)

        assertEquals(listOf(64, 64, 30), listOf(video.width, video.height, video.frames.size))
        assertEquals(33_333L, video.frameDurationUs)
        assertEquals(listOf(0L, 1_000L, 29_000L), listOf(0, 1, 29).map { video.frames[it].timeUs })
    }

    @Test
    fun `gives each transparent frame its alpha stream`() {
        val video = read(transparent = true)

        assertTrue(video.hasAlpha)
        assertTrue(video.frames.all { it.alpha != null })
        assertArrayEquals(byteArrayOf(0x80.toByte(), 0), requireNotNull(video.frames.first().alpha))
    }

    @Test
    fun `reads opaque frames without alpha`() {
        val video = read(transparent = false)

        assertFalse(video.hasAlpha)
        assertEquals(30, video.frames.size)
        assertNull(video.frames.first().alpha)
        assertArrayEquals(byteArrayOf(0x80.toByte(), 0), video.frames.first().data)
    }

    @Test
    fun `marks only the first frame as a keyframe`() {
        for (transparent in listOf(false, true)) {
            val frames = read(transparent).frames
            assertEquals(listOf(0), frames.indices.filter { frames[it].keyframe })
        }
    }

    @Test
    fun `hands over each generated VP9 frame and alpha payload intact`() {
        val video = read(transparent = true)
        val payloads = video.frames.map { it.data } + video.frames.mapNotNull { it.alpha }
        val markers = payloads.map { it[0].toInt() and FRAME_MARKER_BITS }.toIntArray()

        assertArrayEquals(IntArray(payloads.size) { VP9_FRAME_MARKER }, markers)
        assertEquals(60, payloads.size)
    }

    @Test
    fun `reads a damaged file as null`() {
        val bytes = syntheticWebm(transparent = true)

        assertNull(WebmReader.read(bytes.copyOf(bytes.size / 2)))
    }

    @Test
    fun `reads a file that is not WebM as null`() {
        assertNull(WebmReader.read("not a WebM".toByteArray()))
        assertNull(WebmReader.read(ByteArray(0)))
    }

    private fun read(transparent: Boolean): WebmVideo =
        requireNotNull(WebmReader.read(syntheticWebm(transparent))) { "generated WebM read as null" }

    private companion object {
        const val FRAME_MARKER_BITS = 0xC0
        const val VP9_FRAME_MARKER = 0x80
    }
}
