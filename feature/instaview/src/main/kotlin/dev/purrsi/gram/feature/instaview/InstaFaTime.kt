package dev.purrsi.gram.feature.instaview

import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * The clock behind InstaView's relative times and month windows, overridable so screenshot tests stay deterministic
 * (docs/INSTAVIEW.md §5).
 */
internal object InstaClock {
    var nowSeconds: () -> Long = { Instant.now().epochSecond }
}

/**
 * The Persian relative times of InstaView («دیروز»، «۲ ساعت پیش»), as the reference client's post headers have
 * them (docs/INSTAVIEW.md §4, from the owner's screenshots).
 */
private internal const val MINUTES_IN_HOUR = 60L
private const val HOURS_IN_DAY = 24L

object InstaFaTime {
    private val zone: ZoneId = ZoneId.systemDefault()

    fun relative(epochSeconds: Long): String {
        val now = Instant.ofEpochSecond(InstaClock.nowSeconds())
        val then = Instant.ofEpochSecond(epochSeconds)
        val minutes = ChronoUnit.MINUTES.between(then, now)
        val hours = ChronoUnit.HOURS.between(then, now)
        val days = ChronoUnit.DAYS.between(then.atZone(zone).toLocalDate(), now.atZone(zone).toLocalDate())
        return when {
            minutes < 1 -> "همین حالا"
            minutes < MINUTES_IN_HOUR -> fa(minutes.toInt()) + " دقیقه پیش"
            hours < HOURS_IN_DAY -> fa(hours.toInt()) + " ساعت پیش"
            days == 1L -> "دیروز"
            else -> fa(days.toInt()) + " روز پیش"
        }
    }

    private fun fa(value: Int): String = PersianCount.fa(value.toString())
}
