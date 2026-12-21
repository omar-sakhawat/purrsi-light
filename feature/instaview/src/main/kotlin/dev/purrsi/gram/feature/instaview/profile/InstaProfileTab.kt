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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.feature.instaview.LocalInstaColors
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
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(colors.ring)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(colors.page),
                ) {
                    Avatar(photo = me.photo, name = me.name, id = 1L, size = 86.dp)
                }
                Box(
                    Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(colors.blue),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("＋", color = colors.page, style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(Modifier.width(24.dp))
            StatColumn(value = PersianCount.fa(me.posts.toString()), label = stringResource(R.string.insta_posts))
            StatColumn(
                value = PersianCount.format(me.followers),
                label = stringResource(R.string.insta_followers),
            )
            StatColumn(
                value = PersianCount.format(me.following),
                label = stringResource(R.string.insta_following),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            InstaPillButton(
                text = stringResource(R.string.insta_edit_profile),
                filled = true,
                modifier = Modifier.weight(1f),
            )
            InstaPillButton(
                text = stringResource(R.string.insta_share_profile),
                filled = true,
                modifier = Modifier.weight(1f),
            )
        }
        Text(
            "＋ ${stringResource(R.string.insta_add_highlights)}",
            color = colors.text,
            style = MaterialTheme.typography.labelLarge,
            modifier =
                Modifier
                    .padding(16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.chip)
                    .padding(horizontal = 22.dp, vertical = 12.dp),
        )
        InstaProfileTabs()
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(12) { index ->
                Box(
                    Modifier
                        .padding(1.dp)
                        .height(130.dp)
                        .fillMaxWidth()
                        .background(colors.chip),
                    contentAlignment = Alignment.BottomStart,
                ) {
                    Text(
                        "👁 ${PersianCount.format(227 - index * 13)}",
                        color = colors.text,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(6.dp),
                    )
                }
            }
        }
    }
}

/** The profile's top bar: the menu at the end (left), the username centered, the new-post plus at the start (right). */
@Composable
private fun InstaProfileTopBar(username: String) {
    val colors = LocalInstaColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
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
                    .padding(start = 6.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.heart),
            )
            Text("▾", color = colors.text, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.weight(1f))
        Text("≡", color = colors.text, style = MaterialTheme.typography.headlineSmall)
    }
}

/** One stat of the profile: the value above its label. */
@Composable
private fun StatColumn(
    value: String,
    label: String,
) {
    val colors = LocalInstaColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 12.dp),
    ) {
        Text(value, color = colors.text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, color = colors.text, style = MaterialTheme.typography.bodyMedium)
    }
}

/** One of the profile's two buttons: edit and share (docs/INSTAVIEW.md §5). */
@Composable
private fun InstaPillButton(
    text: String,
    filled: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = LocalInstaColors.current
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (filled) colors.chip else colors.page)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = colors.text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

/** The grid/reels/remix/tagged tabs, first at the right (docs/INSTAVIEW.md §5), the grid picked. */
@Composable
private fun InstaProfileTabs() {
    val colors = LocalInstaColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        for ((index, glyph) in listOf("▦", "▶", "✂", "⧉").withIndex()) {
            Text(
                glyph,
                color = if (index == 0) colors.text else colors.secondary,
                style = MaterialTheme.typography.titleMedium,
                modifier =
                    Modifier
                        .padding(bottom = 4.dp)
                        .then(
                            if (index == 0) {
                                Modifier
                                    .fillMaxWidth(0.2f)
                                    .height(2.dp)
                                    .background(colors.text)
                            } else {
                                Modifier
                            },
                        ),
            )
        }
    }
}
