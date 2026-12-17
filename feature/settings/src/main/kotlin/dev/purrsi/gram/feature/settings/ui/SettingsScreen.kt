package dev.purrsi.gram.feature.settings.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Transition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.ui.component.LocalBookmarksLauncher
import dev.purrsi.gram.core.ui.component.LocalIsDemo
import dev.purrsi.gram.core.ui.component.screenContentWindowInsets
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.preview.PurrsiVariantPreviews
import dev.purrsi.gram.core.ui.text.errorMessage
import dev.purrsi.gram.core.ui.text.isDebuggable
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.core.ui.theme.stateCrossfade
import dev.purrsi.gram.core.ui.transition.rememberSeekableSteps
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.feature.settings.ui.home.HomeDestination
import dev.purrsi.gram.feature.settings.ui.home.SettingsHomeViewModel
import dev.purrsi.gram.feature.settings.ui.home.SettingsHomeSummaries
import dev.purrsi.gram.feature.settings.ui.home.SettingsTopBar
import dev.purrsi.gram.feature.settings.ui.home.SettingsSearch
import dev.purrsi.gram.feature.settings.ui.home.SettingsSearchBar
import dev.purrsi.gram.feature.settings.ui.home.SettingsSearchResults
import dev.purrsi.gram.feature.settings.ui.home.rememberSettingsSearch
import dev.purrsi.gram.feature.settings.ui.preview.SettingsPreviewData
import kotlinx.coroutines.launch

/**
 * The Settings tab: hoists [SettingsViewModel] and shows its errors in snackbars. A row calls [onOpenPage] with the
 * page it opens; a result of settings search that is a page above one of them, [onOpenSubPage]. [profileSaved] says
 * that Edit profile just saved the profile, shown in a snackbar once: [onProfileSavedShown] clears it. Beside a page
 * on an expanded window, [selection] says which page is open.
 */
@Composable
internal fun SettingsRoute(
    onOpenPage: (SettingsPage) -> Unit,
    modifier: Modifier = Modifier,
    onOpenSubPage: (SettingsSubPage) -> Unit = {},
    selection: SettingsPageSelection? = null,
    profileSaved: Boolean = false,
    onProfileSavedShown: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // The home's values: active sessions, the storage used, the language.
    val homeViewModel: SettingsHomeViewModel = hiltViewModel()
    val summaries by homeViewModel.summaries.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val showErrorDetails = isDebuggable()
    val scope = rememberCoroutineScope()
    val currentOnProfileSavedShown by rememberUpdatedState(onProfileSavedShown)
    LaunchedEffect(profileSaved) {
        if (!profileSaved) return@LaunchedEffect
        // Cleared first, so it shows once; the snackbar outlives this effect, which clearing restarts.
        currentOnProfileSavedShown()
        scope.launch { snackbarHostState.showSnackbar(resources.getString(R.string.settings_profile_saved)) }
    }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                // Snackbars queue up; later effects must not wait for them.
                is SettingsEffect.ShowError -> {
                    launch { snackbarHostState.showSnackbar(errorMessage(resources, effect.error, showErrorDetails)) }
                }
            }
        }
    }
    SettingsScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onOpenPage = onOpenPage,
        modifier = modifier,
        onOpenSubPage = onOpenSubPage,
        selection = selection,
        snackbarHostState = snackbarHostState,
        summaries = summaries,
    )
}

/**
 * Settings (`REQUIREMENTS.md` FR-S1; `docs/DESIGN_SYSTEM.md` §13.9; Telegram 12.4's layout, phase 5): the top bar with
 * the QR code and the search and ⋮ pill ([SettingsTopBar]), the search turning it into settings search
 * ([SettingsSearchBar], [SettingsSearchResults]); then Settings home ([SettingsHome]): the account's header on the
 * page's own background, the Accounts card that switches and adds accounts, and the cards of pages with their values
 * ([summaries]). "Log out" is the ⋮ menu's item, which asks for confirmation first (FR-A8). In the demo
 * ([LocalIsDemo]) the header says "Demo", no account can be switched or added, and "Leave demo" replaces "Log out"
 * (`docs/adr/0034-demo-mode-for-store-review.md`).
 * The page draws behind the floating navigation bar and ends clear of it ([screenContentWindowInsets]). As the list of
 * a list-detail layout, its page rows are selectable, and the [selection]'s open page reads as selected.
 */
@Suppress("LongParameterList") // The state, its events, the list-detail's selection and the home's values.
@Composable
internal fun SettingsScreen(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    onOpenPage: (SettingsPage) -> Unit,
    modifier: Modifier = Modifier,
    onOpenSubPage: (SettingsSubPage) -> Unit = {},
    selection: SettingsPageSelection? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    summaries: SettingsHomeSummaries = SettingsHomeSummaries(),
) {
    val search = rememberSettingsSearch()
    // Closing search (back, or the bar's back) follows the predictive back gesture: home cross-fades back in with its
    // progress (docs/DESIGN_SYSTEM.md §5.1, Q-08).
    // One transition for both: the top bar and the body move together.
    val searching =
        rememberSeekableSteps(
            current = search.isOpen,
            backTo = false.takeIf { search.isOpen },
            key = { it },
            onBack = search::close,
        ).transition
    val motionScheme = MaterialTheme.motionScheme
    val crossfade = remember(motionScheme) { stateCrossfade<Boolean>(motionScheme) }
    val onOpen = homeOpener(onOpenPage, onOpenSubPage)
    Scaffold(
        modifier = modifier.testTag(SETTINGS_HOME_TEST_TAG),
        // The page's color, which the top bar shares.
        containerColor = settingsPageColor(),
        // The top bar and the search bar cross-fade on the effects springs, so the page below moves rather than jumps.
        topBar = {
            SettingsHomeTopBar(
                searching = searching,
                crossfade = crossfade,
                search = search,
                onQrCode = { onOpenPage(SettingsPage.MyQrCode) },
                onLogOut = { onEvent(SettingsEvent.LogOut) },
                isDemo = LocalIsDemo.current,
                loggingOut = state.isLoggingOut,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        // The floating navigation bar covers the bottom of top-level screens.
        contentWindowInsets = screenContentWindowInsets(),
    ) { innerPadding ->
        // Without headings between them the cards sit closer, as Telegram 12.4's Settings draws them (phase 4).
        SettingsContent(innerPadding, groupSpacing = MaterialTheme.spacing.medium) {
            // Home and the results cross-fade as search opens and closes; typing changes the results in place.
            searching.AnimatedContent(
                modifier = Modifier.fillMaxWidth(),
                transitionSpec = crossfade,
                contentAlignment = Alignment.TopCenter,
            ) { open ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                ) {
                    if (open) {
                        SettingsSearchResults(search.query.text.toString(), summaries, onOpen)
                    } else {
                        SettingsHome(state, onEvent, onOpen, selection, summaries)
                    }
                }
            }
        }
    }
    if (state.isLogOutDialogOpen) {
        LogOutDialog(
            onConfirm = { onEvent(SettingsEvent.ConfirmLogOut) },
            onDismiss = { onEvent(SettingsEvent.DismissLogOut) },
            isDemo = LocalIsDemo.current,
        )
    }
}

/** The top bar, or the search bar while [searching], cross-fading on [crossfade]. */
@Suppress("LongParameterList") // The two bars' state, callbacks and logout flags, passed through without hidden state.
@Composable
private fun SettingsHomeTopBar(
    searching: Transition<Boolean>,
    crossfade: AnimatedContentTransitionScope<Boolean>.() -> ContentTransform,
    search: SettingsSearch,
    onQrCode: () -> Unit,
    onLogOut: () -> Unit,
    isDemo: Boolean,
    loggingOut: Boolean,
) {
    searching.AnimatedContent(transitionSpec = crossfade, contentAlignment = Alignment.TopCenter) { open ->
        if (open) {
            SettingsSearchBar(search.query, focus = search.focusOnShow, onClose = search::close)
        } else {
            SettingsTopBar(
                onQrCode = onQrCode,
                onSearch = search::open,
                onLogOut = onLogOut,
                isDemo = isDemo,
                loggingOut = loggingOut,
            )
        }
    }
}

/** Opens where an entry of the home leads: a page, a page above one ([onOpenSubPage]), Bookmarks. */
@Composable
private fun homeOpener(
    onOpenPage: (SettingsPage) -> Unit,
    onOpenSubPage: (SettingsSubPage) -> Unit,
): (HomeDestination) -> Unit {
    val onOpenBookmarks = LocalBookmarksLauncher.current
    return { destination ->
        when (destination) {
            is HomeDestination.Page -> onOpenPage(destination.page)
            HomeDestination.Bookmarks -> onOpenBookmarks?.invoke()
            is HomeDestination.SubPage -> onOpenSubPage(destination.subPage)
        }
    }
}

@PurrsiPreviews
@PurrsiVariantPreviews
@Composable
private fun SettingsScreenPreview() {
    PurrsiPreview { SettingsScreen(state = SettingsPreviewData.content, onEvent = {}, onOpenPage = {}) }
}

@Preview(name = "Expanded", widthDp = 840, heightDp = 891)
@Composable
private fun SettingsScreenExpandedPreview() {
    PurrsiPreview { SettingsScreen(state = SettingsPreviewData.content, onEvent = {}, onOpenPage = {}) }
}

@PurrsiPreviews
@Composable
private fun SettingsScreenOtherAccountsPreview() {
    PurrsiPreview { SettingsScreen(state = SettingsPreviewData.withOtherAccounts, onEvent = {}, onOpenPage = {}) }
}

@PurrsiPreviews
@Composable
private fun SettingsScreenNoAccountPreview() {
    PurrsiPreview { SettingsScreen(state = SettingsUiState(), onEvent = {}, onOpenPage = {}) }
}

@PurrsiPreviews
@Composable
private fun SettingsScreenLogOutDialogPreview() {
    PurrsiPreview {
        SettingsScreen(
            state = SettingsPreviewData.content.copy(isLogOutDialogOpen = true),
            onEvent = {},
            onOpenPage = {},
        )
    }
}

@PurrsiPreviews
@Composable
private fun SettingsScreenLoggingOutPreview() {
    PurrsiPreview {
        SettingsScreen(state = SettingsPreviewData.content.copy(isLoggingOut = true), onEvent = {}, onOpenPage = {})
    }
}

/** The Settings tab's home, for the Baseline Profile's journeys. */
internal const val SETTINGS_HOME_TEST_TAG = "settings_home"
