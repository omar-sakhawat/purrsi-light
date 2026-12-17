package dev.purrsi.gram.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import dev.purrsi.gram.core.domain.model.Contrast
import dev.purrsi.gram.core.domain.model.ThemePalette
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.cbrt

/**
 * The icon colors (`docs/DESIGN_SYSTEM.md` §2.2): Settings home's solid hues are Telegram 12.4's own gradient pairs
 * (`SolidIconHue`, `IconBackgroundColors` — phase 5, owner decision 2026-12-16), and the tonal category palette kept
 * for destructive rows still holds its tones (owner decision 2026-11-19): containers at tone 90 in light theme and 80
 * in dark, the icon on them at tone 30 (20 with high contrast).
 */
class CategoryColorsTest {
    private val light = themeColorScheme(ThemePalette.Purrsi, dark = false, Contrast.Standard)
    private val dark = themeColorScheme(ThemePalette.Purrsi, dark = true, Contrast.Standard)

    @Test
    fun `solid icon hues are Telegram's own gradient pairs`() {
        assertEquals(Color(0xFF1CA5ED), SolidIconHue.Blue.top)
        assertEquals(Color(0xFF1488E1), SolidIconHue.Blue.bottom)
        assertEquals(Color(0xFFF09F1B), SolidIconHue.Orange.top)
        assertEquals(Color(0xFFE18A11), SolidIconHue.Orange.bottom)
        assertEquals(Color(0xFF55CA47), SolidIconHue.Green.top)
        assertEquals(Color(0xFF27B434), SolidIconHue.Green.bottom)
        assertEquals(Color(0xFFF45255), SolidIconHue.Red.top)
        assertEquals(Color(0xFFDF3955), SolidIconHue.Red.bottom)
        assertEquals(Color(0xFF4F85F6), SolidIconHue.BlueDeep.top)
        assertEquals(Color(0xFF3568E8), SolidIconHue.BlueDeep.bottom)
        assertEquals(Color(0xFF32C0CE), SolidIconHue.Cyan.top)
        assertEquals(Color(0xFF1D9CC6), SolidIconHue.Cyan.bottom)
        assertEquals(Color(0xFFF28B31), SolidIconHue.OrangeDeep.top)
        assertEquals(Color(0xFFE26314), SolidIconHue.OrangeDeep.bottom)
        assertEquals(Color(0xFFC46EF4), SolidIconHue.Purple.top)
        assertEquals(Color(0xFF9F55DF), SolidIconHue.Purple.bottom)
    }

    @Test
    fun `light theme takes containers at tone 90 and icons at tone 30`() {
        val categories = categoryPalette(light, dark = false)
        for (index in 0 until categories.size) {
            assertTone(LIGHT_CONTAINER, categories[index].container, "category $index container")
            assertTone(CONTENT, categories[index].content, "category $index icon")
        }
    }

    @Test
    fun `dark theme and AMOLED black take bright containers at tone 80 with the same dark icons`() {
        for (scheme in listOf(dark, dark.withAmoledSurfaces())) {
            val categories = categoryPalette(scheme, dark = true)
            for (index in 0 until categories.size) {
                assertTone(DARK_CONTAINER, categories[index].container, "category $index container")
                assertTone(CONTENT, categories[index].content, "category $index icon")
            }
        }
    }

    @Test
    fun `high contrast keeps the containers and takes the icons to tone 20`() {
        val standard = categoryPalette(light, dark = false)
        val high = categoryPalette(light, dark = false, Contrast.High)
        for (index in 0 until standard.size) {
            assertEquals(standard[index].container, high[index].container, "category $index container")
            assertTone(HIGH_CONTRAST_CONTENT, high[index].content, "category $index icon")
        }
    }

    @Test
    fun `the icons are colorful, not grey`() {
        val categories = categoryPalette(light, dark = false)
        for (index in 0 until categories.size) {
            val icon = categories[index].content
            val spread = maxOf(icon.red, icon.green, icon.blue) - minOf(icon.red, icon.green, icon.blue)
            assertTrue(spread >= MIN_CHANNEL_SPREAD, "category $index icon $icon")
        }
    }

    private fun assertTone(
        expected: Double,
        color: Color,
        what: String,
    ) {
        val y = color.luminance().toDouble()
        val tone = if (y > LAB_E) 116 * cbrt(y) - 16 else LAB_KAPPA * y
        assertEquals(expected, tone, TONE_TOLERANCE, what)
    }

    private companion object {
        const val LIGHT_CONTAINER = 90.0
        const val DARK_CONTAINER = 80.0
        const val CONTENT = 30.0
        const val HIGH_CONTRAST_CONTENT = 20.0
        const val TONE_TOLERANCE = 1.0
        const val LAB_E = 216.0 / 24389.0
        const val LAB_KAPPA = 24389.0 / 27.0

        // The reference's tone 30 icons (#8d0053, #004d68, #753403) spread their channels by 0.45 and more.
        const val MIN_CHANNEL_SPREAD = 0.3f
    }
}
