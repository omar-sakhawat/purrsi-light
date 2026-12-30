package dev.purrsi.gram.feature.instaview.search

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.R
import dev.purrsi.gram.feature.instaview.dm.InstaDmViewModel
import dev.purrsi.gram.feature.instaview.icon.InstaSearchIcon
import dev.purrsi.gram.feature.instaview.instaRowTitle

/**
 * The InstaView search tab (docs/INSTAVIEW.md §3): the search pill over the chats, filtering them as the user
 * types — the real chats of the account, dressed as the reference client's search.
 */
@Composable
internal fun InstaSearchTab(
    modifier: Modifier = Modifier,
    viewModel: InstaDmViewModel = hiltViewModel(),
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val myUserId by viewModel.myUserId.collectAsStateWithLifecycle()
    val selfName by viewModel.selfName.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    val found = chats.filter { query.isBlank() || it.title.contains(query, ignoreCase = true) }
    Column(modifier.fillMaxSize().background(colors.page)) {
        Row(
            modifier =
                Modifier
                    .padding(dim.large)
                    .fillMaxWidth()
                    .height(dim.searchPill)
                    .clip(MaterialTheme.shapes.large)
                    .background(colors.chip)
                    .padding(horizontal = dim.large),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
        ) {
            InstaSearchIcon(color = colors.secondary)
            Spacer(Modifier.width(dim.smallPlus))
            SearchField(query = query, onQueryChange = { query = it }, modifier = Modifier.weight(1f))
        }
        LazyColumn {
            items(found, key = { it.id }) { chat ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.smallPlus),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Avatar(
                        photo = chat.photo,
                        name = chat.instaRowTitle(myUserId, selfName),
                        id = chat.id,
                        size = dim.postAvatar,
                    )
                    Spacer(Modifier.width(dim.medium))
                    Text(
                        chat.instaRowTitle(myUserId, selfName),
                        color = colors.text,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** The typed query of the search pill. */
@Composable
@Suppress("DEPRECATION") // TODO: migrate to TextFieldState with explicit external-state synchronization.
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalInstaColors.current
    Box(modifier) {
        if (query.isEmpty()) {
            Text(
                stringResource(R.string.insta_search),
                color = colors.secondary,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.text),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
