package dev.purrsi.gram.core.ui.theme

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color

/**
 * The literal colors of the local message effects (the owner's 2026-12-24 order) and of the alternate launcher
 * icons' previews. `docs/DESIGN_SYSTEM.md` §1 keeps every literal value in `:core:ui`; feature code reads these
 * instead of writing `Color(0x…)`, so the effects and the icon previews stay theme-independent on purpose: a
 * sparkle is festive on every wallpaper, and a launcher icon shows its own fixed colors in both themes.
 */
object PurrsiEffectPalette {
    val sparkleGold = Color(0xFFFFC24D)
    val sparkleGreen = Color(0xFF7BE495)
    val sparkleLilac = Color(0xFFC9A0FF)
    val sparkleBlue = Color(0xFF7EC8FF)

    /** The sparkle's four colors, one per lane, cycling. */
    val sparkleColors = listOf(sparkleGold, sparkleGreen, sparkleLilac, sparkleBlue)
}

/** The alternate launcher icons' colors, as the manifest's adaptive icons hold them, for the settings previews. */
object PurrsiAppIconPalette {
    val goldBackground = Color(0xFF1B2A4A)
    val goldPlane = Color(0xFFFFC24D)
    val greenBackground = Color(0xFF123527)
    val greenPlane = Color(0xFF7BE495)
    val purpleBackground = Color(0xFF2B1B4A)
    val purplePlane = Color(0xFFC9A0FF)
    val nightBackground = Color(0xFF000000)
    val nightPlane = Color(0xFFFFFFFF)
}

/**
 * A timed sweep of exactly [durationMillis] for the local message effects and their settings preview (the owner's
 * 2026-12-24 order): time itself as the animation, where a spring of the motion scheme would not do, linear, so the
 * sparkle and the ripple run at one honest pace. Follows the animator duration scale, as every spec here does.
 */
fun effectSweep(durationMillis: Int): FiniteAnimationSpec<Float> = tween(durationMillis, easing = LinearEasing)
