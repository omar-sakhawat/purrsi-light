package dev.purrsi.gram.feature.instaview.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.R

/**
 * The feed's empty state: while the account's posts arrive — or where there are none yet — the page says so with a
 * spinner and a line, never a black void (the owner's 2026-12-23 black-screen report).
 */
@Composable
internal fun InstaFeedEmpty(modifier: Modifier = Modifier) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Column(
        modifier.fillMaxSize().padding(dim.largePlus),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(color = colors.text)
        Text(
            text = stringResource(R.string.insta_feed_empty),
            color = colors.text,
            modifier = Modifier.padding(top = dim.medium),
        )
    }
}
