package dev.purrsi.gram.feature.instaview.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.InstaFaTime
import dev.purrsi.gram.feature.instaview.R

/** The line under the post's name: its age, or the «پیشنهادشده برای شما» label of a suggestion. */
@Composable
internal fun InstaPostSubtitle(post: InstaPost) {
    val colors = LocalInstaColors.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            if (post.suggested) stringResource(R.string.insta_suggested_for_you) else InstaFaTime.relative(post.time),
            color = colors.secondary,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
        )
    }
}

/** The «دنبال‌کردن» pill of a suggested post — its tap really joins the channel ([InstaPostHeader.onFollow]). */
@Composable
internal fun SuggestedFollowPill(onFollow: () -> Unit) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .clip(RoundedCornerShape(dim.medium))
                .background(colors.chip)
                .clickable(onClick = onFollow)
                .padding(horizontal = dim.large, vertical = dim.small),
    ) {
        Text(
            stringResource(R.string.insta_follow),
            color = colors.text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}
