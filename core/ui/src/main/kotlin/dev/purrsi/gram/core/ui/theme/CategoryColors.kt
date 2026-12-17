package dev.purrsi.gram.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import dev.purrsi.gram.core.domain.model.Contrast

/**
 * A row's icon colors (`docs/DESIGN_SYSTEM.md` §2.2): its [content] glyph on its [container]. Settings home's rows
 * take Telegram 12.4's solid gradient squares ([SolidIconHue], white glyph on the hue's gradient); the pages above
 * them a tonal pair, e.g. a destructive row's `errorContainer` circle.
 */
@Immutable
data class CategoryColors(
    val container: Color,
    val content: Color,
)

/**
 * The solid Settings icon hues, in the order Telegram 12.4's Settings rows take them (`IconBackgroundColors` in
 * `org.telegram.ui.Components`): blue, orange, green, red, blue deep, blue alt, cyan, orange deep, purple, gray. Each
 * is a vertical gradient, [top] to [bottom], behind a white glyph.
 *
 * Telegram's own values, as its source sets them (0xAARRGGBB); the purple and the gray are this app's additions for
 * the rows Telegram has no hue for. White on these fills is below 3:1 in the lighter hues, as Telegram ships them
 * (owner decision 2026-12-16: the exact colors, with no contrast rule for these badges — `ThemeContrastTest`).
 */
enum class SolidIconHue(
    private val topArgb: Long,
    private val bottomArgb: Long,
) {
    Blue(0xFF1CA5ED, 0xFF1488E1),
    BlueAlt(0xFF1CA5ED, 0xFF1387E1),
    BlueDeep(0xFF4F85F6, 0xFF3568E8),
    Orange(0xFFF09F1B, 0xFFE18A11),
    OrangeDeep(0xFFF28B31, 0xFFE26314),
    Green(0xFF55CA47, 0xFF27B434),
    Red(0xFFF45255, 0xFFDF3955),
    Cyan(0xFF32C0CE, 0xFF1D9CC6),
    Purple(0xFFC46EF4, 0xFF9F55DF),
    Gray(0xFF8699AA, 0xFF6E8397),
    ;

    /** The gradient's color at the top of the square. */
    val top: Color get() = Color(topArgb)

    /** The gradient's color at the bottom of the square. */
    val bottom: Color get() = Color(bottomArgb)
}

/**
 * The tonal category palette (`docs/DESIGN_SYSTEM.md` §2.2, owner decision 2026-11-18): pairs that tell groups apart
 * — a light [CategoryColors.container] and its deep [CategoryColors.content] in light theme, the other way round in
 * dark theme. Since Telegram 12.4's Settings redesign (phase 5, 2026-12-16) nothing on screen reads it: Settings home's
 * icons are [SolidIconHue] gradient squares. It is kept for the destructive row's badge.
 */
@Immutable
class CategoryPalette internal constructor(
    private val pairs: List<CategoryColors>,
) {
    /** How many category colors there are. */
    val size: Int get() = pairs.size

    /** The colors at [index], from the start again after the last. */
    operator fun get(index: Int): CategoryColors = pairs[index.mod(pairs.size)]
}

/** The [CategoryPalette] of [colorScheme], [dark] or not, at [contrast]; harmonized toward `primary`. */
internal fun categoryPalette(
    colorScheme: ColorScheme,
    dark: Boolean,
    contrast: Contrast = Contrast.Standard,
): CategoryPalette {
    val containerTone = if (dark) DARK_CONTAINER_TONE else LIGHT_CONTAINER_TONE
    val contentTone = if (contrast == Contrast.High) HIGH_CONTRAST_CONTENT_TONE else CONTENT_TONE
    return CategoryPalette(
        TONAL_HUES.map { hue ->
            CategoryColors(
                container = harmonizedHueAtTone(hue, CATEGORY_CHROMA, containerTone, colorScheme.primary),
                content = harmonizedHueAtTone(hue, FULL_CHROMA, contentTone, colorScheme.primary),
            )
        },
    )
}

/**
 * The tonal palette's hues (CAM16 hue): pink, green, orange, blue, purple, teal.
 * Listed in the order used by a page's groups.
 */
private val TONAL_HUES = listOf(350.0, 145.0, 55.0, 265.0, 305.0, 190.0)

// The chroma a hue's container asks for; sRGB caps it at the lightest tones.
private const val CATEGORY_CHROMA = 40.0

// More than sRGB holds at any tone, so the content takes all it can.
private const val FULL_CHROMA = 150.0

// The tones (HCT) of the containers and their content (owner decision 2026-11-19).
private const val LIGHT_CONTAINER_TONE = 90.0
private const val DARK_CONTAINER_TONE = 80.0
private const val CONTENT_TONE = 30.0
private const val HIGH_CONTRAST_CONTENT_TONE = 20.0
