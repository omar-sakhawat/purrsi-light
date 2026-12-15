package dev.purrsi.gram.core.ui.component

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.rectangle

/**
 * The shape of a chat's avatar (`docs/DESIGN_SYSTEM.md` §2.2, §4, §8), the one rule every place that shows a chat's
 * avatar follows: the chat list, search, the forward and share sheets, the conversation's title, the info page's
 * header and the home screen widget.
 *
 * Since the owner's 2026-12-15 decision to match Telegram 12.4, every chat's avatar is a **circle** —
 * [ofChat] returns [Circle] for all of them. The other values (groups' `Cookie9Sided`, channels' `Cookie6Sided',
 * Saved Messages' `Clover4Leaf`, forums' rounded square, communities' `Sunny`) stay only where code or tests still
 * name them; new places should draw [Circle].
 */
@Immutable
enum class AvatarShape {
    /** People and bots, and every chat not told apart: a circle. */
    Circle,

    /** Forums (supergroups with topics): a square with the shape scale's `large` corners at the avatar's size. */
    RoundedSquare,

    /** Basic groups and supergroups without topics: `Cookie9Sided`. */
    Group,

    /** Channels: `Cookie6Sided` (six soft lobes). */
    Channel,

    /** Saved Messages: `Clover4Leaf`. */
    SavedMessages,

    /** A community (td_api.tl `community`): `Sunny`, as the owner's board 19a draws it. */
    Community,
    ;

    companion object {
        /**
         * The shape of a chat's avatar: always a [Circle] (owner decision 2026-12-15, matching Telegram 12.4).
         * The parameters stay for their callers, describing the chat; none of them changes the shape.
         */
        @Suppress("UnusedParameter")
        fun ofChat(
            isForum: Boolean,
            isGroup: Boolean = false,
            isChannel: Boolean = false,
            isSavedMessages: Boolean = false,
        ): AvatarShape = Circle
    }
}

/**
 * This avatar shape as a Compose [Shape]: `MaterialTheme.shapes.large` for a forum, its `MaterialShapes` polygon
 * ([kindPolygon]) for a group, a channel or Saved Messages, [CircleShape] for people and bots.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AvatarShape.toShape(): Shape {
    val polygon = kindPolygon()
    return when {
        this == AvatarShape.RoundedSquare -> MaterialTheme.shapes.large

        // Material's toShape remembers the shape itself.
        polygon != null -> polygon.toShape()

        else -> CircleShape
    }
}

/**
 * This avatar shape at [size] as a polygon in the unit square, for the shape morphs that start from it (the selected
 * avatar's check, the profile header's collapse): `MaterialShapes.Circle` (or the kind of chat's shape), or a
 * square whose corners are `MaterialTheme.shapes.large`'s at [size].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AvatarShape.rememberPolygon(size: Dp): RoundedPolygon {
    if (this != AvatarShape.RoundedSquare) {
        return kindPolygon() ?: MaterialShapes.Circle
    }
    val corner = MaterialTheme.shapes.large.topStart
    val density = LocalDensity.current
    return remember(corner, density, size) {
        val sidePx = with(density) { size.toPx() }.coerceAtLeast(1f)
        val radius = corner.toPx(Size(sidePx, sidePx), density) / sidePx
        roundedSquarePolygon(radius)
    }
}

/**
 * The photo mask of this kind of chat's polygon ([AvatarMask]); null for a circle or a forum's rounded square, which
 * the GPU clips without one.
 */
internal fun AvatarShape.photoMask(): AvatarMask? = kindPolygon()?.let { AvatarMask(this, it) }

/** The shape of this kind of chat (`docs/DESIGN_SYSTEM.md` §13.2), null where it keeps a circle. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun AvatarShape.kindPolygon(): RoundedPolygon? =
    when (this) {
        AvatarShape.Group -> MaterialShapes.Cookie9Sided
        AvatarShape.Channel -> MaterialShapes.Cookie6Sided
        AvatarShape.SavedMessages -> MaterialShapes.Clover4Leaf
        AvatarShape.Community -> MaterialShapes.Sunny
        AvatarShape.Circle, AvatarShape.RoundedSquare -> null
    }

/** A square of side 1 centred in the unit square, its corners rounded by [radius] (a fraction of its side). */
internal fun roundedSquarePolygon(radius: Float): RoundedPolygon =
    RoundedPolygon.rectangle(
        width = 1f,
        height = 1f,
        rounding = CornerRounding(radius.coerceIn(0f, MAX_CORNER_FRACTION)),
        centerX = UNIT_CENTER,
        centerY = UNIT_CENTER,
    )

private const val UNIT_CENTER = 0.5f

// A corner can take at most half of the side.
private const val MAX_CORNER_FRACTION = 0.5f
