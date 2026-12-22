package dev.purrsi.gram.feature.instaview.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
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
import dev.purrsi.gram.core.domain.model.ChatListType
import dev.purrsi.gram.core.domain.model.MessageSender
import dev.purrsi.gram.core.domain.repository.ChatRepository
import dev.purrsi.gram.core.domain.repository.MentionRepository
import dev.purrsi.gram.core.domain.repository.UserRepository
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.InstaClock
import dev.purrsi.gram.feature.instaview.R
import dev.purrsi.gram.feature.instaview.follows.InstaFollowInteractions
import dev.purrsi.gram.feature.instaview.follows.InstaPersonRow
import dev.purrsi.gram.feature.instaview.follows.InstaUserRow
import dev.purrsi.gram.feature.instaview.icon.InstaBackIcon
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The age groups' spans, in seconds. */
private const val WEEK_SECONDS = 7 * 24 * 3_600L

private const val MONTH_SECONDS = 30 * 24 * 3_600L

/** One real event of the activity page: who (where a person stands behind it), what happened, and when. */
data class InstaActivityRow(
    val person: InstaPersonRow? = null,
    val chatId: Long,
    val chatTitle: String,
    val kind: Kind,
    val date: Long,
) {
    enum class Kind { MENTION, REACTION }
}

/** The activity page's events, newest first. */
data class InstaActivityUi(
    val rows: ImmutableList<InstaActivityRow> = persistentListOf(),
)

/**
 * The activity page's worker (owner Track-6, mock `ui-previews/instaview-activity.svg`): the account's real events —
 * the mentions the messenger holds (`MentionRepository`) and the chats with unread reactions — grouped by age on the
 * page. Where a person stands behind an event their follow pill really works; every row opens its real chat.
 */
@HiltViewModel
class InstaActivityViewModel
    @Inject
    constructor(
        private val mentions: MentionRepository,
        private val chats: ChatRepository,
        private val users: UserRepository,
        private val follow: InstaFollowInteractions,
    ) : ViewModel() {
        private val _ui = mutableStateOf(InstaActivityUi())

        /** The page's events. */
        val ui: MutableState<InstaActivityUi> = _ui

        private var loaded = false

        /** Loads the account's real events; safe to call again. */
        fun open() {
            if (loaded) return
            loaded = true
            viewModelScope.launch {
                val rows = mutableListOf<InstaActivityRow>()
                val mentioned = (mentions.mentions() as? Outcome.Success)?.value.orEmpty()
                mentioned.forEach { found ->
                    val user = (found.message.sender as? MessageSender.User)?.let { users.knownUser(it.userId) }
                    rows +=
                        InstaActivityRow(
                            person = user?.let { InstaPersonRow(it, it.isContact) },
                            chatId = found.chat.id,
                            chatTitle = found.chat.title,
                            kind = InstaActivityRow.Kind.MENTION,
                            date = found.message.date,
                        )
                }
                val list = chats.chatList(ChatListType.Main).first()
                list
                    .filter { it.unreadReactionCount > 0 }
                    .forEach { chat ->
                        rows +=
                            InstaActivityRow(
                                chatId = chat.id,
                                chatTitle = chat.title,
                                kind = InstaActivityRow.Kind.REACTION,
                                date = InstaClock.nowSeconds(),
                            )
                    }
                _ui.value = InstaActivityUi(rows.sortedByDescending { it.date }.toImmutableList())
            }
        }

        /** Toggles the follow pill of a person row. */
        fun toggleFollow(row: InstaActivityRow) {
            val person = row.person ?: return
            val wanted = !person.following
            swap(row, row.copy(person = InstaPersonRow(person.user, wanted)))
            viewModelScope.launch {
                val after = follow.setFollowing(person.user, wanted)
                swap(row, row.copy(person = InstaPersonRow(person.user, after)))
            }
        }

        /** Opens the private chat of a person row, or its own chat for an event without a person. */
        fun openChat(
            row: InstaActivityRow,
            onOpen: (Long) -> Unit,
        ) {
            viewModelScope.launch {
                val person = row.person
                val id = person?.let { follow.privateChatId(it.user) } ?: row.chatId
                onOpen(id)
            }
        }

        private fun swap(
            row: InstaActivityRow,
            next: InstaActivityRow,
        ) {
            _ui.value =
                _ui.value.copy(
                    rows =
                        _ui.value.rows
                            .map { if (it == row) next else it }
                            .toImmutableList(),
                )
        }
    }

/**
 * The activity page («فعالیت‌ها»): the real events grouped «این هفته / این ماه / قدیمی‌تر», person rows with working
 * follow pills where a person stands behind the event, and every row opens its real chat.
 */
@Composable
internal fun InstaActivityScreen(
    onBack: () -> Unit,
    onOpenChat: (Long) -> Unit,
    viewModel: InstaActivityViewModel = hiltViewModel(),
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    val ui by viewModel.ui
    LaunchedEffect(Unit) { viewModel.open() }
    Column(Modifier.fillMaxSize().background(colors.page)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(dim.large),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dim.medium),
        ) {
            InstaBackIcon(color = colors.text, modifier = Modifier.clickable(onClick = onBack))
            Text(
                stringResource(R.string.insta_activity),
                color = colors.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        val now = InstaClock.nowSeconds()
        val week = ui.rows.filter { now - it.date <= WEEK_SECONDS }
        val month = ui.rows.filter { now - it.date in (WEEK_SECONDS + 1)..MONTH_SECONDS }
        val older = ui.rows.filter { now - it.date > MONTH_SECONDS }
        val weekHeader = stringResource(R.string.insta_this_week)
        val monthHeader = stringResource(R.string.insta_this_month)
        val olderHeader = stringResource(R.string.insta_older)
        LazyColumn(Modifier.fillMaxSize()) {
            activityGroup(week, weekHeader, viewModel, onOpenChat)
            activityGroup(month, monthHeader, viewModel, onOpenChat)
            activityGroup(older, olderHeader, viewModel, onOpenChat)
        }
    }
}

/** Draws one age group of events: its header, then its rows. */
private fun LazyListScope.activityGroup(
    rows: List<InstaActivityRow>,
    header: String,
    viewModel: InstaActivityViewModel,
    onOpenChat: (Long) -> Unit,
) {
    if (rows.isEmpty()) return
    item(key = "h-$header") {
        val dim = LocalInstaDim.current
        Text(
            header,
            color = LocalInstaColors.current.text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = dim.large, vertical = dim.medium),
        )
    }
    items(rows, key = { "${it.chatId}-${it.date}-${it.kind}" }) { row ->
        ActivityRow(row = row, viewModel = viewModel, onOpenChat = onOpenChat)
    }
}

/** One event row: the person's row where a person stands behind it, else the chat's row with a real «پیام» pill. */
@Composable
private fun ActivityRow(
    row: InstaActivityRow,
    viewModel: InstaActivityViewModel,
    onOpenChat: (Long) -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    val subtitle =
        stringResource(
            if (row.kind ==
                InstaActivityRow.Kind.MENTION
            ) {
                R.string.insta_mentioned_you
            } else {
                R.string.insta_reacted
            },
        )
    val person = row.person
    if (person != null) {
        InstaUserRow(
            user = person.user,
            subtitle = subtitle,
            following = person.following,
            onToggleFollow = { viewModel.toggleFollow(row) },
            onOpenChat = { viewModel.openChat(row, onOpenChat) },
        )
    } else {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = dim.large, vertical = dim.smallPlus),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dim.medium),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    row.chatTitle,
                    color = colors.text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(subtitle, color = colors.secondary, style = MaterialTheme.typography.labelMedium)
            }
            Text(
                stringResource(R.string.insta_message),
                color = colors.onBlue,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier =
                    Modifier
                        .background(colors.blue, androidx.compose.foundation.shape.CircleShape)
                        .clickable { viewModel.openChat(row, onOpenChat) }
                        .padding(horizontal = dim.mediumPlus, vertical = dim.xSmall),
            )
        }
    }
}
