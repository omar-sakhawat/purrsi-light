package dev.purrsi.gram.feature.instaview

import androidx.compose.ui.graphics.Color

/**
 * The unseen story ring's gradient, the reference client's own (docs/INSTAVIEW.md §2): the feed's trays and the
 * profile avatar wear it until the story is seen, then the flat gray of `colors.ring`.
 */
internal val INSTA_UNSEEN_RING: List<Color> =
    listOf(
        Color(0xFFFEDA75),
        Color(0xFFFA7E1E),
        Color(0xFFD62976),
        Color(0xFF962FBF),
    )
