package dev.purrsi.gram.feature.instaview.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.purrsi.gram.core.common.result.Outcome
import dev.purrsi.gram.core.domain.model.SettingsPage
import dev.purrsi.gram.core.domain.repository.BookmarkRepository
import dev.purrsi.gram.core.domain.repository.StoryPostRepository
import dev.purrsi.gram.core.ui.component.Avatar
import dev.purrsi.gram.core.ui.theme.LocalInstaColors
import dev.purrsi.gram.core.ui.theme.LocalInstaDim
import dev.purrsi.gram.feature.instaview.PersianCount
import dev.purrsi.gram.feature.instaview.R
import dev.purrsi.gram.feature.instaview.icon.InstaBackIcon
import dev.purrsi.gram.feature.instaview.icon.InstaChevronIcon
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The settings page's live facts: how many close friends the account has and how much it has saved. */
data class InstaSettingsUi(
    val closeFriends: Int = 0,
    val savedCount: Int = 0,
)

/**
 * The settings page's worker (owner Track-6, mock `ui-previews/instaview-settings.svg`): the real counts behind the
 * informational rows — the close-friends list's real size and the real saved board — and the rows that go places open
 * the messenger's own settings pages.
 */
@HiltViewModel
class InstaSettingsViewModel
    @Inject
    constructor(
        stories: StoryPostRepository,
        bookmarks: BookmarkRepository,
    ) : ViewModel() {
        private val _ui = mutableStateOf(InstaSettingsUi())

        /** The page's facts. */
        val ui: MutableState<InstaSettingsUi> = _ui

        init {
            viewModelScope.launch {
                _ui.value = _ui.value.copy(closeFriends = (stories.closeFriendCount() as? Outcome.Success)?.value ?: 0)
            }
            viewModelScope.launch {
                bookmarks.bookmarks.collect { list -> _ui.value = _ui.value.copy(savedCount = list.size) }
            }
        }
    }

/**
 * The settings page («تنظیمات و فعالیت‌ها»): the mock's rows over the real messenger — the account row and the
 * language, privacy and security rows open the messenger's own settings pages, «فعالیت شما» and «ذخیره‌شده‌ها» are
 * the real pages of this mode, and «دوستان نزدیک» and «درباره» are honest information rows. The mock's «تبلیغات»
 * and «راهنما» rows are dropped — nothing real stands behind them (owner rule ②).
 */
@Composable
internal fun InstaSettingsScreen(
    onBack: () -> Unit,
    onActivity: () -> Unit,
    onSaved: () -> Unit,
    onOpenSettings: (SettingsPage) -> Unit,
    viewModel: InstaSettingsViewModel = hiltViewModel(),
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    val ui by viewModel.ui
    var query by rememberSaveable { mutableStateOf("") }
    Column(
        Modifier
            .fillMaxSize()
            .background(colors.page)
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(dim.large),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dim.medium),
        ) {
            InstaBackIcon(color = colors.text, modifier = Modifier.clickable(onClick = onBack))
            Text(
                stringResource(R.string.insta_settings_title),
                color = colors.text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        SettingsSearch(query = query, onQuery = { query = it }, modifier = Modifier.fillMaxWidth().padding(dim.large))
        SettingsRows(
            query = query,
            ui = ui,
            onActivity = onActivity,
            onSaved = onSaved,
            onOpenSettings = onOpenSettings,
        )
    }
}

/** The settings page's rows: the account row and the rest, narrowed by the filter box. */
@Composable
private fun SettingsRows(
    query: String,
    ui: InstaSettingsUi,
    onActivity: () -> Unit,
    onSaved: () -> Unit,
    onOpenSettings: (SettingsPage) -> Unit,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    val accountLabel = stringResource(R.string.insta_accounts_center)
    val activityLabel = stringResource(R.string.insta_your_activity)
    val savedLabel = stringResource(R.string.insta_saved)
    val closeLabel = stringResource(R.string.insta_close_friends)
    val languageLabel = stringResource(R.string.insta_language)
    val privacyLabel = stringResource(R.string.insta_privacy)
    val securityLabel = stringResource(R.string.insta_security)
    val aboutLabel = stringResource(R.string.insta_about)

    fun shown(label: String) = query.isBlank() || label.contains(query.trim())

    if (shown(accountLabel)) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable { onOpenSettings(SettingsPage.PrivacyAndSecurity) }
                    .padding(horizontal = dim.large, vertical = dim.medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dim.medium),
        ) {
            Avatar(photo = null, name = "", id = 0L, size = dim.rowAvatar)
            Column {
                Text(
                    accountLabel,
                    color = colors.text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    stringResource(R.string.insta_accounts_center_sub),
                    color = colors.secondary,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
    if (shown(activityLabel)) {
        SettingsRow(activityLabel, onClick = onActivity)
    }
    if (shown(savedLabel)) {
        SettingsRow(savedLabel, info = ui.savedCount.toString(), onClick = onSaved)
    }
    if (shown(closeLabel)) {
        SettingsRow(closeLabel, info = PersianCount.format(ui.closeFriends))
    }
    if (shown(languageLabel)) {
        SettingsRow(languageLabel, onClick = { onOpenSettings(SettingsPage.Language) })
    }
    if (shown(privacyLabel)) {
        SettingsRow(privacyLabel, onClick = { onOpenSettings(SettingsPage.PrivacyAndSecurity) })
    }
    if (shown(securityLabel)) {
        SettingsRow(securityLabel, onClick = { onOpenSettings(SettingsPage.ActiveSessions) })
    }
    if (shown(aboutLabel)) {
        SettingsRow(aboutLabel, info = rememberAppVersion())
    }
}

/** One settings row: the label at the start (right), its honest info or the chevron at the end (left). */
@Composable
internal fun SettingsRow(
    label: String,
    info: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = dim.large, vertical = dim.mediumPlus),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dim.medium),
    ) {
        Text(label, color = colors.text, style = MaterialTheme.typography.bodyLarge)
        if (info != null) {
            Text(
                info,
                color = colors.secondary,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f),
            )
        } else {
            Spacer(Modifier.weight(1f))
        }
        if (onClick != null) {
            InstaChevronIcon(color = colors.secondary)
        }
    }
}

/** The settings page's real filter box: a rounded pill that narrows the rows as the user types. */
@Composable
@Suppress("DEPRECATION") // TODO: migrate to TextFieldState with explicit external-state synchronization.
private fun SettingsSearch(
    query: String,
    onQuery: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalInstaColors.current
    val dim = LocalInstaDim.current
    BasicTextField(
        value = query,
        onValueChange = onQuery,
        modifier =
            modifier
                .height(dim.searchPill)
                .clip(CircleShape)
                .background(colors.chip)
                .padding(horizontal = dim.medium),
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

/** The app's own version for «درباره»'s row. */
@Composable
private fun rememberAppVersion(): String {
    val context = LocalContext.current
    return remember {
        context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName
            .orEmpty()
    }
}
