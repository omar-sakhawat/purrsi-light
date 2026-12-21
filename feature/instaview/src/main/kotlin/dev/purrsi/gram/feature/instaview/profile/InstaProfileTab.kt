package dev.purrsi.gram.feature.instaview.profile

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.PersianCount
import dev.purrsi.gram.feature.instaview.R

/**
 * The InstaView profile tab (docs/INSTAVIEW.md §5, from the owner's screenshots): the top bar, the avatar with its
 * ring and badge at the right, the stats (posts, followers, following), the two buttons, the highlights pill, the
 * grid/reels/remix/tagged tabs and the media grid. Every number is the account's own.
 */
@Composable
internal fun InstaProfileTab(
    modifier: Modifier = Modifier,
    viewModel: InstaProfileViewModel = hiltViewModel(),
) {
    val colors = LocalInstaColors.current
    val me by viewModel.me.collectAsStateWithLifecycle()
    Column(modifier.fillMaxSize().background(colors.page)) {
        InstaProfileTopBar(username = me.username)
        InstaProfileIdentity(me)
        InstaProfileButtons()
        InstaProfileTabs()
        InstaProfileGrid()
    }
}

/** The profile's top bar: the menu at the end (left), the username centered, the new-post plus at the start (right). */
@Composable
private fun InstaProfileTopBar(username: String) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("＋", color = colors.text, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                username.ifBlank { "purrsi" },
                color = colors.text,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Box(
                Modifier
                    .padding(start = dim.xSmall)
                    .size(dim.small)
                    .clip(CircleShape)
                    .background(colors.heart),
            )
            Text("▾", color = colors.text, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.weight(1f))
        Text("≡", color = colors.text, style = MaterialTheme.typography.headlineSmall)
    }
}

/** The avatar with its ring and "+" badge, and the stats beside it (docs/INSTAVIEW.md §5). */
@Composable
private fun InstaProfileIdentity(me: InstaProfileUi) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                Modifier
                    .size(dim.profileAvatar)
                    .clip(CircleShape)
                    .background(colors.ring)
                    .padding(dim.ringPadding)
                    .clip(CircleShape)
                    .background(colors.page),
            ) {
                Avatar(
                    photo = me.photo,
                    name = me.name,
                    id = 1L,
                    size = dim.profileAvatar - dim.ringPadding - dim.ringPadding,
                )
            }
            Box(
                Modifier
                    .size(dim.badge)
                    .clip(CircleShape)
                    .background(colors.blue),
                contentAlignment = Alignment.Center,
            ) {
                Text("＋", color = colors.page, style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(Modifier.width(dim.badge + dim.small))
        StatColumn(value = PersianCount.fa(me.posts.toString()), label = stringResource(R.string.insta_posts))
        StatColumn(value = PersianCount.format(me.followers), label = stringResource(R.string.insta_followers))
        StatColumn(value = PersianCount.format(me.following), label = stringResource(R.string.insta_following))
    }
}

/** One stat of the profile: the value above its label. */
@Composable
private fun StatColumn(
    value: String,
    label: String,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = dim.medium),
    ) {
        Text(value, color = colors.text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, color = colors.text, style = MaterialTheme.typography.bodyMedium)
    }
}

/** The two buttons and the highlights pill (docs/INSTAVIEW.md §5). */
@Composable
private fun InstaProfileButtons() {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = dim.large),
        horizontalArrangement = Arrangement.spacedBy(dim.small),
    ) {
        InstaPillButton(text = stringResource(R.string.insta_edit_profile), modifier = Modifier.weight(1f))
        InstaPillButton(text = stringResource(R.string.insta_share_profile), modifier = Modifier.weight(1f))
    }
    Text(
        "＋ ${stringResource(R.string.insta_add_highlights)}",
        color = colors.text,
        style = MaterialTheme.typography.labelLarge,
        modifier =
            Modifier
                .padding(dim.large)
                .clip(MaterialTheme.shapes.large)
                .background(colors.chip)
                .padding(horizontal = dim.pillPadding, vertical = dim.medium),
    )
}

/** One of the profile's two buttons: edit and share (docs/INSTAVIEW.md §5). */
@Composable
private fun InstaPillButton(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Box(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .background(colors.chip)
            .padding(vertical = dim.smallPlus),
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
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = dim.smallPlus),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        for ((index, glyph) in listOf("▦", "▶", "✂", "⧉").withIndex()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    glyph,
                    color = if (index == GRID_TAB) colors.text else colors.secondary,
                    style = MaterialTheme.typography.titleMedium,
                )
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

/** The media grid's tiles with their view counts, as the screenshots have them (docs/INSTAVIEW.md §5). */
@Composable
private fun InstaProfileGrid() {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    LazyVerticalGrid(
        columns = GridCells.Fixed(GRID_COLUMNS),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(GRID_TILES) { index ->
            Box(
                Modifier
                    .padding(dim.tileGap)
                    .height(dim.gridTile)
                    .fillMaxWidth()
                    .background(colors.chip),
                contentAlignment = Alignment.BottomStart,
            ) {
                Text(
                    "👁 ${PersianCount.format(GRID_VIEWS_FIRST - index * GRID_VIEWS_STEP)}",
                    color = colors.text,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(dim.xSmall),
                )
            }
        }
    }
}

/** The picked tab of the profile ([InstaProfileTabs]): the grid, first at the right. */
private const val GRID_TAB = 0

/** The grid's columns ([InstaProfileGrid]). */
private const val GRID_COLUMNS = 3

/** The tiles the grid shows for now ([InstaProfileGrid]). */
private const val GRID_TILES = 12

/** The first tile's demo view count ([InstaProfileGrid]). */
private const val GRID_VIEWS_FIRST = 227

/** How much less each next tile counts ([InstaProfileGrid]). */
private const val GRID_VIEWS_STEP = 13
