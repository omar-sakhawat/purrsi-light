package dev.purrsi.gram.feature.instaview

/**
 * Counts in Persian numerals with the compact words of the reference client ("۳٫۵ میلیون", "۴۸٫۴ هزار"), as the
 * owner's screenshots show them (docs/INSTAVIEW.md §2).
 */
internal object PersianCount {
    private val digits =
        charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    /** Formats [count]: "۷۶۰۰" becomes "۷٫۶ هزار", "۳۵۰۰۰۰۰" becomes "۳٫۵ میلیون", under a thousand stays as is. */
    fun format(count: Int): String =
        when {
            count >= 1_000_000 -> compact(count, 1_000_000, "میلیون")
            count >= 1_000 -> compact(count, 1_000, "هزار")
            else -> fa(count.toString())
        }

    private fun compact(
        count: Int,
        unit: Int,
        word: String,
    ): String {
        val whole = count / unit
        val tenth = (count % unit) * 10 / unit
        val number = if (tenth == 0) whole.toString() else "$whole.$tenth"
        return "${fa(number)} $word"
    }

    /** Western digits to Persian ones. */
    fun fa(text: String): String =
        buildString(text.length) {
            for (c in text) {
                append(if (c in '0'..'9') digits[c - '0'] else c)
            }
        }
}
