package dev.purrsi.gram.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The InstaView shell's tokens (`docs/INSTAVIEW.md` §2): the photo-sharing client's palette and the shell's own
 * measures, taken from the owner's screenshots. They live here with the app's other design tokens, so the feature's
 * code reads values by name (`PurrsiHardcodedToken`) instead of numbers.
 */
@Immutable
data class InstaColors(
    /** The page behind everything: the reference client's black or white. */
    val page: Color,
    /** The cards' and the rails' fill. */
    val elevated: Color,
    /** The pills' fill: the search field, the folder chips, the buttons. */
    val chip: Color,
    val text: Color,
    val secondary: Color,
    /** The follow buttons' and the links' blue. */
    val blue: Color,
    /** The like heart. */
    val heart: Color,
    /** The story rings. */
    val ring: Color,
    /** The unseen story ring's gradient (the reference client's warm-to-violet stops). */
    val ringGradient: List<Color>,
    val divider: Color,
    /** The dim layer over the page where a sheet is open. */
    val scrim: Color,
    /** The label color on the blue buttons and checks. */
    val onBlue: Color,
)

/** The dark palette, from the owner's screenshots: `#000000` pages, `#A8A8A8` secondary text. */
val InstaDarkColors =
    InstaColors(
        page = Color(0xFF000000),
        elevated = Color(0xFF1C1C1C),
        chip = Color(0xFF262626),
        text = Color(0xFFFFFFFF),
        secondary = Color(0xFFA8A8A8),
        blue = Color(0xFF0095F6),
        heart = Color(0xFFFF3040),
        ring = Color(0xFF4A4A4A),
        divider = Color(0xFF262626),
        scrim = Color(0xB3000000),
        onBlue = Color(0xFFFFFFFF),
        ringGradient =
            listOf(
                Color(0xFFFEDA75),
                Color(0xFFFA7E1E),
                Color(0xFFD62976),
                Color(0xFF962FBF),
            ),
    )

/** The light palette: `#FFFFFF` pages, `#737373` secondary text. */
val InstaLightColors =
    InstaColors(
        page = Color(0xFFFFFFFF),
        elevated = Color(0xFFEFEFEF),
        chip = Color(0xFFEFEFEF),
        text = Color(0xFF000000),
        secondary = Color(0xFF737373),
        blue = Color(0xFF0095F6),
        heart = Color(0xFFFF3040),
        ring = Color(0xFFDBDBDB),
        divider = Color(0xFFDBDBDB),
        scrim = Color(0xB3000000),
        onBlue = Color(0xFFFFFFFF),
        ringGradient =
            listOf(
                Color(0xFFFEDA75),
                Color(0xFFFA7E1E),
                Color(0xFFD62976),
                Color(0xFF962FBF),
            ),
    )

/** The [InstaColors] of the enclosing [InstaTheme]. */
val LocalInstaColors = staticCompositionLocalOf { InstaDarkColors }

/**
 * The InstaView shell's measures (`docs/INSTAVIEW.md` §2), in the reference client's proportions: the story ring,
 * the row's avatar, the search pill, the tab bar.
 */
@Immutable
data class InstaDim(
    val hairline: Dp,
    /** The outline icons' box. */
    val icon: Dp,
    /** The like hearts' splash on double tap and on reel tap. */
    val heartSplash: Dp,
    /** The pills' outline width. */
    val pillBorder: Dp,
    val ringPadding: Dp,
    /** The story viewer's progress bars: their thickness and the gap between them. */
    val storyBar: Dp,
    val storyBarGap: Dp,
    val tileGap: Dp,
    val xSmall: Dp,
    val small: Dp,
    val smallPlus: Dp,
    val medium: Dp,
    val mediumPlus: Dp,
    val large: Dp,
    val largePlus: Dp,
    val pillPadding: Dp,
    val badge: Dp,
    val reelAvatar: Dp,
    val postAvatar: Dp,
    val navAvatar: Dp,
    val navAvatarPicked: Dp,
    val searchPill: Dp,
    val rowAvatar: Dp,
    val tabBar: Dp,
    val storyRing: Dp,
    val profileAvatar: Dp,
    val gridTile: Dp,
)

/** The dark and light shells share their measures ([InstaDim]), only the palette changes. */
val InstaDimDefaults =
    InstaDim(
        hairline = 2.dp,
        icon = 24.dp,
        heartSplash = 96.dp,
        pillBorder = 1.dp,
        ringPadding = 3.dp,
        storyBar = 3.5.dp,
        storyBarGap = 5.dp,
        tileGap = 1.dp,
        xSmall = 6.dp,
        small = 8.dp,
        smallPlus = 10.dp,
        medium = 12.dp,
        mediumPlus = 14.dp,
        large = 16.dp,
        largePlus = 18.dp,
        pillPadding = 22.dp,
        badge = 26.dp,
        reelAvatar = 32.dp,
        postAvatar = 36.dp,
        navAvatar = 32.dp,
        navAvatarPicked = 36.dp,
        searchPill = 38.dp,
        rowAvatar = 52.dp,
        tabBar = 64.dp,
        storyRing = 72.dp,
        profileAvatar = 92.dp,
        gridTile = 130.dp,
    )

/** The [InstaDim] of the enclosing [InstaTheme]. */
val LocalInstaDim = staticCompositionLocalOf { InstaDimDefaults }
