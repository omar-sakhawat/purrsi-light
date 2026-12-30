package dev.purrsi.gram.feature.instaview.follows

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.User
import dev.purrsi.gram.core.domain.repository.ContactRepository
import dev.purrsi.gram.core.domain.repository.UserRepository
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.R
import dev.purrsi.gram.feature.instaview.icon.InstaBackIcon
import dev.purrsi.gram.feature.instaview.likes.userSubtitle
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The follows page's rows: those who follow the account (mutual contacts) and those it follows (all contacts). */
data class InstaFollowsUi(
    val followers: ImmutableList<InstaPersonRow> = persistentListOf(),
    val following: ImmutableList<InstaPersonRow> = persistentListOf(),
    val username: String = "",
)

/**
 * The follows page's worker (owner Track-6, mock `ui-previews/instaview-follows.svg`): the account's real contacts,
 * split into those who follow it back and those it follows, with real follow toggles and a real filter.
 */
@HiltViewModel
class InstaFollowsViewModel
    @Inject
    constructor(
        contacts: ContactRepository,
        users: UserRepository,
        private val follow: InstaFollowInteractions,
    ) : ViewModel() {
        private val _ui = mutableStateOf(InstaFollowsUi())

        /** The page's rows. */
        val ui: MutableState<InstaFollowsUi> = _ui

        init {
            viewModelScope.launch {
                val username = (users.myUserId.value?.let { users.knownUser(it) })?.usernames?.firstOrNull().orEmpty()
                contacts.contacts().collect { outcome ->
                    if (outcome !is Outcome.Success) return@collect
                    val people =
                        outcome.value.map {
                            InstaPersonRow(user = it, following = it.isContact)
                        }
                    _ui.value =
                        InstaFollowsUi(
                            followers = people.filter { p -> p.user.isMutualContact }.toImmutableList(),
                            following = people.toImmutableList(),
                            username = username,
                        )
                }
            }
        }

        /** Toggles the follow pill of [row]; the pill turns where the contact stands after. */
        fun toggleFollow(row: InstaPersonRow) {
            val wanted = !row.following
            swap(row, InstaPersonRow(row.user, wanted))
            viewModelScope.launch {
                val after = follow.setFollowing(row.user, wanted)
                swap(row, InstaPersonRow(row.user, after))
            }
        }

        /** Opens the private chat of [row], where the messenger has one. */
        fun openChat(
            row: InstaPersonRow,
            onOpen: (Long) -> Unit,
        ) {
            viewModelScope.launch {
                val id = follow.privateChatId(row.user)
                if (id != null) onOpen(id)
            }
        }

        private fun swap(
            row: InstaPersonRow,
            next: InstaPersonRow,
        ) {
            val current = _ui.value
            _ui.value =
                current.copy(
                    followers = current.followers.map { if (it == row) next else it }.toImmutableList(),
                    following = current.following.map { if (it == row) next else it }.toImmutableList(),
                )
        }
    }

/**
 * The follows page: the two counted tabs of the mock, a real filter and the person rows with working follow pills.
 * Tapping a tab switches the list; the search box narrows it by name or handle.
 */
@Composable
internal fun InstaFollowsScreen(
    onBack: () -> Unit,
    onOpenChat: (Long) -> Unit,
    viewModel: InstaFollowsViewModel = hiltViewModel(),
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    val ui by viewModel.ui
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(colors.page)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(dim.large),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dim.medium),
        ) {
            InstaBackIcon(color = colors.text, modifier = Modifier.clickable(onClick = onBack))
            Text(
                ui.username,
                color = colors.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = dim.large)) {
            FollowsTab(
                label = stringResource(R.string.insta_followers),
                count = ui.followers.size,
                picked = tab == 0,
                onClick = { tab = 0 },
            )
            Spacer(Modifier.weight(1f))
            FollowsTab(
                label = stringResource(R.string.insta_following),
                count = ui.following.size,
                picked = tab == 1,
                onClick = { tab = 1 },
            )
        }
        FollowsSearch(
            query = query,
            onQuery = { query = it },
            modifier = Modifier.fillMaxWidth().padding(dim.large),
        )
        val rows = (if (tab == 0) ui.followers else ui.following).filter { matches(it.user, query) }
        LazyColumn(Modifier.fillMaxSize()) {
            items(rows, key = { it.user.id }) { row ->
                InstaUserRow(
                    user = row.user,
                    subtitle = userSubtitle(row.user),
                    following = row.following,
                    onToggleFollow = { viewModel.toggleFollow(row) },
                    onOpenChat = { viewModel.openChat(row, onOpenChat) },
                )
            }
        }
    }
}

/** One counted tab of the follows page; the picked one wears the text's full color. */
@Composable
private fun FollowsTab(
    label: String,
    count: Int,
    picked: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Text(
        "$label $count",
        color = if (picked) colors.text else colors.secondary,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (picked) FontWeight.Bold else FontWeight.Normal,
        modifier = Modifier.clickable(onClick = onClick).padding(vertical = dim.xSmall),
    )
}

/** The page's real filter box: a rounded pill whose text narrows the rows by name or handle. */
@Composable
@Suppress("DEPRECATION") // TODO: migrate to TextFieldState with explicit external-state synchronization.
private fun FollowsSearch(
    query: String,
    onQuery: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier =
            modifier
                .height(dim.searchPill)
                .border(dim.pillBorder, colors.secondary, CircleShape)
                .padding(horizontal = dim.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.weight(1f),
            textStyle = MaterialTheme.typography.labelLarge.copy(color = colors.text),
            singleLine = true,
            cursorBrush = SolidColor(colors.text),
            decorationBox = { inner ->
                if (query.isEmpty()) {
                    Text(
                        stringResource(R.string.insta_search),
                        color = colors.secondary,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                inner()
            },
        )
    }
}

/** Whether [user] matches the filter [query]: a name, a handle, or a Persian-friendly case-insensitive part. */
private fun matches(
    user: User,
    query: String,
): Boolean {
    if (query.isBlank()) return true
    val q = query.trim().lowercase()
    return user.firstName.lowercase().contains(q) ||
        user.lastName.lowercase().contains(q) ||
        user.usernames.any { it.lowercase().contains(q) }
}
