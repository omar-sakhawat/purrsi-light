package dev.purrsi.gram.feature.instaview.likes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.AddedReaction
import dev.purrsi.gram.core.domain.model.MessageSender
import dev.purrsi.gram.core.domain.model.User
import dev.purrsi.gram.core.domain.model.UserStatus
import dev.purrsi.gram.core.domain.model.UserType
import dev.purrsi.gram.core.domain.repository.MessageInteractionRepository
import dev.purrsi.gram.core.domain.repository.UserRepository
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.R
import dev.purrsi.gram.feature.instaview.follows.InstaFollowInteractions
import dev.purrsi.gram.feature.instaview.follows.InstaPersonRow
import dev.purrsi.gram.feature.instaview.follows.InstaUserRow
import dev.purrsi.gram.feature.instaview.icon.InstaBackIcon
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The likes page's state: its rows, or the honest reason there are none (owner rule ②). */
data class InstaLikesUi(
    val rows: ImmutableList<InstaPersonRow> = persistentListOf(),
    val loaded: Boolean = false,
    val listable: Boolean = true,
)

/**
 * The likes page's worker (owner Track-6, mock `ui-previews/instaview-likes.svg`): the post's real likers where the
 * messenger lists them (`addedReactions` — groups), and the honest note where it cannot (channel reactions are
 * anonymous in Telegram). The follow pills are real contacts toggles.
 */
@HiltViewModel
class InstaLikesViewModel
    @Inject
    constructor(
        private val reactions: MessageInteractionRepository,
        private val users: UserRepository,
        private val follow: InstaFollowInteractions,
    ) : ViewModel() {
        private val _ui = mutableStateOf(InstaLikesUi())

        /** The page's rows. */
        val ui: MutableState<InstaLikesUi> = _ui

        /** Loads the likers of message [messageId] of chat [chatId]; safe to call again for the same message. */
        fun open(
            chatId: Long,
            messageId: Long,
        ) {
            if (_ui.value.loaded) return
            viewModelScope.launch {
                when (val outcome = reactions.addedReactions(chatId, messageId, type = null)) {
                    is Outcome.Success -> {
                        val rows =
                            outcome.value.reactions
                                .filter { it.sender is MessageSender.User }
                                .map { like ->
                                    val id = (like.sender as MessageSender.User).userId
                                    val user = users.knownUser(id)
                                    InstaPersonRow(
                                        user = user ?: fallbackUser(id),
                                        following = user?.isContact ?: false,
                                    )
                                }.toImmutableList()
                        _ui.value = InstaLikesUi(rows = rows, loaded = true)
                    }

                    is Outcome.Failure -> {
                        _ui.value = InstaLikesUi(loaded = true, listable = false)
                    }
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
            _ui.value =
                _ui.value.copy(
                    rows =
                        _ui.value.rows
                            .map { if (it == row) next else it }
                            .toImmutableList(),
                )
        }

        private fun fallbackUser(id: Long) =
            User(
                id = id,
                firstName = "#$id",
                lastName = "",
                usernames = persistentListOf(),
                phoneNumber = "",
                status = UserStatus.Empty,
                profilePhoto = null,
                isVerified = false,
                isScam = false,
                isFake = false,
                isPremium = false,
                isContact = false,
                isMutualContact = false,
                isSupport = false,
                type = UserType.Regular,
                haveAccess = true,
            )
    }

/**
 * The likes page: the post's likers as person rows with working follow pills (the mock's layout), or the honest note
 * where Telegram keeps the likers to itself.
 */
@Composable
internal fun InstaLikesScreen(
    chatId: Long,
    messageId: Long,
    onBack: () -> Unit,
    onOpenChat: (Long) -> Unit,
    viewModel: InstaLikesViewModel = hiltViewModel(),
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    val ui by viewModel.ui
    LaunchedEffect(chatId, messageId) { viewModel.open(chatId, messageId) }
    Column(Modifier.fillMaxSize().background(colors.page)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(dim.large),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dim.medium),
        ) {
            InstaBackIcon(color = colors.text, modifier = Modifier.clickable(onClick = onBack))
            Text(
                stringResource(R.string.insta_likes_title),
                color = colors.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        if (!ui.listable) {
            Text(
                stringResource(R.string.insta_likes_private),
                color = colors.secondary,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(dim.large),
            )
            return
        }
        LazyColumn(Modifier.fillMaxSize()) {
            items(ui.rows, key = { it.user.id }) { row ->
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

/** The row's honest subtitle: «شما را دنبال می‌کند» where the user follows back, their handle where they have one. */
@Composable
internal fun userSubtitle(user: User): String =
    if (user.isMutualContact) {
        stringResource(R.string.insta_follows_you)
    } else {
        user.usernames.firstOrNull()?.let { "@$it" } ?: ""
    }
