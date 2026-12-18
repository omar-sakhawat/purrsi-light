package dev.purrsi.gram.core.ui.sticker

/** Small in-memory Matroska samples for parser tests; no binary video fixtures are kept in the repository. */
internal fun syntheticWebm(
    transparent: Boolean = false,
    frameCount: Int = 30,
): ByteArray {
    val info = element(0x1549A966, element(0x2AD7B1, uint(1_000_000)))
    val video = element(0xE0, element(0xB0, uint(64)) + element(0xBA, uint(64)))
    val track =
        element(
            0xAE,
            element(0xD7, uint(1)) +
                element(0x86, "V_VP9".toByteArray()) +
                element(0x23E383, uint(33_333_333)) +
                video,
        )
    val tracks = element(0x1654AE6B, track)
    val frames =
        ByteArray(0).let {
            (0 until frameCount).fold(it) { content, index ->
                content + if (transparent) transparentBlock(index) else simpleBlock(index)
            }
        }
    val cluster = element(0x1F43B675, element(0xE7, uint(0)) + frames)
    val header = element(0x1A45DFA3, byteArrayOf())
    return header + element(0x18538067, info + tracks + cluster)
}

private fun simpleBlock(index: Int): ByteArray =
    element(0xA3, blockPayload(index) + byteArrayOf(if (index == 0) 0x80.toByte() else 0) + vp9Frame(index))

private fun transparentBlock(index: Int): ByteArray {
    val block = element(0xA1, blockPayload(index) + byteArrayOf(0) + vp9Frame(index))
    val reference = if (index == 0) byteArrayOf() else element(0xFB, byteArrayOf(1))
    val additional = element(0xA5, vp9Frame(index))
    val more = element(0xA6, element(0xEE, uint(1)) + additional)
    val additions = element(0x75A1, more)
    return element(0xA0, block + reference + additions)
}

private fun blockPayload(index: Int): ByteArray = byteArrayOf(0x81.toByte(), (index shr 8).toByte(), index.toByte())

private fun vp9Frame(index: Int): ByteArray = byteArrayOf(0x80.toByte(), index.toByte())

private fun element(
    id: Int,
    content: ByteArray,
): ByteArray = idBytes(id) + sizeVint(content.size) + content

private fun idBytes(id: Int): ByteArray =
    when {
        id <= 0xFF -> byteArrayOf(id.toByte())
        id <= 0xFFFF -> byteArrayOf((id shr 8).toByte(), id.toByte())
        id <= 0xFFFFFF -> byteArrayOf((id shr 16).toByte(), (id shr 8).toByte(), id.toByte())
        else -> byteArrayOf((id shr 24).toByte(), (id shr 16).toByte(), (id shr 8).toByte(), id.toByte())
    }

private fun sizeVint(value: Int): ByteArray {
    require(value >= 0)
    for (length in 1..8) {
        val maximum = (1L shl (length * 7)) - 2
        if (value.toLong() <= maximum) {
            val bytes = ByteArray(length)
            var remaining = value
            for (index in length - 1 downTo 0) {
                bytes[index] = remaining.toByte()
                remaining = remaining ushr 8
            }
            bytes[0] = (bytes[0].toInt() or (0x80 ushr (length - 1))).toByte()
            return bytes
        }
    }
    error("EBML element too large: $value")
}

private fun uint(value: Long): ByteArray {
    require(value >= 0)
    val count = maxOf(1, (Long.SIZE_BITS - value.countLeadingZeroBits() + 7) / 8)
    return ByteArray(count) { index -> (value ushr ((count - index - 1) * 8)).toByte() }
}
