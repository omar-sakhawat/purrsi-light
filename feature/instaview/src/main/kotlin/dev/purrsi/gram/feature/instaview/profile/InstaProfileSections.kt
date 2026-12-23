package dev.purrsi.gram.feature.instaview.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import dev.purrsi.gram.core.ui.component.MediaThumb
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.PersianCount
import dev.purrsi.gram.feature.instaview.R
import dev.purrsi.gram.feature.instaview.icon.InstaAddIcon
import dev.purrsi.gram.feature.instaview.icon.InstaEyeIcon
import dev.purrsi.gram.feature.instaview.icon.InstaGridIcon
import dev.purrsi.gram.feature.instaview.icon.InstaReelsIcon
import dev.purrsi.gram.feature.instaview.icon.InstaRepostIcon
import dev.purrsi.gram.feature.instaview.icon.InstaTaggedIcon

/**
 * The profile's sections under its identity (docs/INSTAVIEW.md §5, from the owner's screenshots): the bio, the
 * highlights button, the dashboard card, the two buttons and the media grid.
 */
@Composable
internal fun InstaProfileSections(
    me: InstaProfileUi,
    onEditProfile: () -> Unit = {},
    onShareProfile: () -> Unit = {},
) {
    InstaProfileBio(me.bio)
    InstaHighlightsRow(onClick = onEditProfile)
    InstaProfileDashboard(views30d = me.views30d)
    InstaProfileButtons(onEditProfile = onEditProfile, onShareProfile = onShareProfile)
    InstaProfileTabs()
    InstaProfileGrid(me)
}

/** The bio line, right-aligned like the screenshots (docs/INSTAVIEW.md §5). */
@Composable
private fun InstaProfileBio(bio: String) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    if (bio.isNotBlank()) {
        Text(
            bio,
            color = colors.text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.small),
        )
    }
}

/**
 * The outlined «افزودن برچسب‌ها» pill at the start (right), as the screenshots have it — it really opens the profile
 * editor where the labels live (no dead buttons, owner rule).
 */
@Composable
private fun InstaHighlightsRow(onClick: () -> Unit = {}) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.small)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .clip(RoundedCornerShape(dim.medium))
                    .clickable(onClick = onClick)
                    .border(dim.hairline, colors.ring, RoundedCornerShape(dim.medium))
                    .padding(horizontal = dim.largePlus, vertical = dim.medium),
        ) {
            InstaAddIcon(color = colors.text, modifier = Modifier.size(dim.smallPlus))
            Spacer(Modifier.width(dim.small))
            Text(
                stringResource(R.string.insta_add_highlights),
                color = colors.text,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

/** The dashboard card: the real views of the account's posts in the last month (docs/INSTAVIEW.md §5). */
@Composable
private fun InstaProfileDashboard(views30d: Int) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = dim.large, vertical = dim.small),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(colors.elevated, RoundedCornerShape(dim.medium))
                .padding(dim.large),
        ) {
            Text(
                stringResource(R.string.insta_dashboard),
                color = colors.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "${PersianCount.format(views30d)} ${stringResource(R.string.insta_dashboard_views)}",
                color = colors.secondary,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** The two buttons of the reference's place (under the dashboard): edit and share — both really work. */
@Composable
private fun InstaProfileButtons(
    onEditProfile: () -> Unit,
    onShareProfile: () -> Unit,
) {
    val dim = LocalInstaDim.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.small),
        horizontalArrangement = Arrangement.spacedBy(dim.small),
    ) {
        InstaPillButton(
            text = stringResource(R.string.insta_edit_profile),
            modifier = Modifier.weight(1f),
            onClick = onEditProfile,
        )
        InstaPillButton(
            text = stringResource(R.string.insta_share_profile),
            modifier = Modifier.weight(1f),
            onClick = onShareProfile,
        )
    }
}

/** One of the profile's two filled buttons (docs/INSTAVIEW.md §5) — really clickable. */
@Composable
private fun InstaPillButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Box(
        modifier
            .clip(RoundedCornerShape(dim.medium))
            .background(colors.chip, RoundedCornerShape(dim.medium))
            .clickable(onClick = onClick)
            .padding(vertical = dim.mediumPlus),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = colors.text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

/** The grid/reels/remix/tagged tabs, first at the right (docs/INSTAVIEW.md §5), the grid picked. */
@Composable
private fun InstaProfileTabs() {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(Modifier.fillMaxWidth().padding(vertical = dim.smallPlus)) {
        for (index in PROFILE_TABS.indices) {
            val color = if (index == GRID_TAB) colors.text else colors.secondary
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f),
            ) {
                when (index) {
                    GRID_TAB -> InstaGridIcon(color = color)
                    REELS_TAB -> InstaReelsIcon(color = color)
                    REPOSTS_TAB -> InstaRepostIcon(color = color)
                    else -> InstaTaggedIcon(color = color)
                }
                Box(
                    Modifier
                        .width(dim.badge)
                        .height(dim.hairline)
                        .background(if (index == GRID_TAB) colors.text else colors.page),
                )
            }
        }
    }
}

/** The media grid's tiles with their view counts at the bottom-left (docs/INSTAVIEW.md §5). */
@Composable
private fun InstaProfileGrid(me: InstaProfileUi) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    LazyVerticalGrid(
        columns = GridCells.Fixed(GRID_COLUMNS),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(me.tiles, key = { it.thumbFileId ?: it.views }) { tile ->
            Box(
                Modifier
                    .padding(dim.tileGap)
                    .height(dim.gridTile)
                    .fillMaxWidth()
                    .background(colors.chip),
                contentAlignment = Alignment.BottomStart,
            ) {
                MediaThumb(
                    fileId = tile.thumbFileId,
                    minithumbnail = tile.minithumbnail,
                    decodeSize = dim.gridTile * 2,
                    modifier = Modifier.fillMaxSize(),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(dim.xSmall),
                ) {
                    InstaEyeIcon(color = colors.text, modifier = Modifier.size(dim.smallPlus))
                    Spacer(Modifier.width(dim.xSmall))
                    Text(
                        PersianCount.format(tile.views),
                        color = colors.text,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}

/** The picked tab of the profile ([InstaProfileTabs]): the grid, first at the right. */
private const val GRID_TAB = 0

/** The reels tab of [InstaProfileTabs]. */
private const val REELS_TAB = 1

/** The reposts tab of [InstaProfileTabs]. */
private const val REPOSTS_TAB = 2

/** The tagged tab of [InstaProfileTabs]. */
private const val TAGGED_TAB = 3

/** The tabs of [InstaProfileTabs], left to right after mirroring: grid, reels, reposts, tagged. */
private val PROFILE_TABS = listOf(GRID_TAB, REELS_TAB, REPOSTS_TAB, TAGGED_TAB)

/** The grid's columns ([InstaProfileGrid]). */
private const val GRID_COLUMNS = 3
