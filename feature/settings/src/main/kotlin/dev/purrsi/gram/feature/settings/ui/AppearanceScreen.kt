package dev.purrsi.gram.feature.settings.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.domain.model.AppearanceSettings
import dev.purrsi.gram.core.domain.model.ColorSource
import dev.purrsi.gram.core.domain.model.Contrast
import dev.purrsi.gram.core.domain.model.ThemeMode
import dev.purrsi.gram.core.ui.component.DelayedLoadingIndicator
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.text.errorMessage
import dev.purrsi.gram.core.ui.text.isDebuggable
import dev.purrsi.gram.core.ui.theme.systemContrastOrNull
import dev.purrsi.gram.feature.settings.R
import kotlinx.coroutines.launch

/**
 * The Appearance page ("Chat Settings"): hoists [AppearanceViewModel], shows in snackbars the changes that could not
 * be saved, and tells the page what this device supports: wallpaper colors from Android 12, and from Android 14 the
 * system's contrast level, which the theme follows instead of the app's. [onOpenColorTheme] opens the Theme page,
 * [onOpenWallpaper] the account's wallpaper page; [onBack] leaves.
 */
@Composable
internal fun AppearanceRoute(
    onOpenColorTheme: () -> Unit,
    onOpenWallpaper: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AppearanceViewModel = hiltViewModel(),
    appIconViewModel: AppIconViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val appIcon by appIconViewModel.current.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val showErrorDetails = isDebuggable()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                // Snackbars queue up; later effects must not wait for them.
                is AppearanceEffect.ShowError -> {
                    launch { snackbarHostState.showSnackbar(errorMessage(resources, effect.error, showErrorDetails)) }
                }

                AppearanceEffect.ResetDone -> {
                    launch {
                        val result =
                            snackbarHostState.showSnackbar(
                                message = resources.getString(R.string.settings_appearance_reset_done),
                                actionLabel = resources.getString(R.string.settings_appearance_reset_undo),
                                duration = SnackbarDuration.Long,
                            )
                        if (result == SnackbarResult.ActionPerformed) viewModel.onEvent(AppearanceEvent.UndoReset)
                    }
                }
            }
        }
    }
    LaunchedEffect(appIconViewModel) {
        appIconViewModel.errors.collect { error ->
            launch { snackbarHostState.showSnackbar(errorMessage(resources, error, showErrorDetails)) }
        }
    }
    AppearanceScreen(
        state = state,
        onEvent = viewModel::onEvent,
        pages = AppearancePages(onOpenColorTheme, onOpenWallpaper),
        onBack = onBack,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
        systemContrast = systemContrastOrNull(),
        wallpaperSchemes = rememberWallpaperSchemes(),
        appIcon = AppIconSelection(appIcon, appIconViewModel::choose),
    )
}

/**
 * Appearance (`REQUIREMENTS.md` FR-S2; `docs/DESIGN_SYSTEM.md` §13.10): [AppearanceContent], with "Reset" at the top
 * bar's end. [pages] opens the pages above it: the color themes' row the Theme page, the wallpaper's colors first where
 * [wallpaperSchemes] has them, and the wallpaper row the account's wallpaper page (the old Chat appearance page is
 * merged into this one, phase 5).
 * With a [systemContrast] (Android 14+) the contrast follows the system: its buttons show the system's level, disabled.
 * The app's theme follows each change at once, cross-fading its colors (`PurrsiTheme`).
 */
@Composable
internal fun AppearanceScreen(
    state: AppearanceUiState,
    onEvent: (AppearanceEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    pages: AppearancePages = AppearancePages(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    systemContrast: Contrast? = null,
    wallpaperSchemes: WallpaperSchemes? = null,
    appIcon: AppIconSelection = AppIconSelection(),
) {
    SettingsPageScaffold(
        title = stringResource(R.string.settings_appearance),
        onBack = onBack,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
        actions = {
            if (state is AppearanceUiState.Content) {
                ResetAppearanceButton { onEvent(AppearanceEvent.Reset) }
            }
        },
    ) {
        when (state) {
            AppearanceUiState.Loading -> {
                AppearanceLoading()
            }

            is AppearanceUiState.Content -> {
                AppearanceContent(
                    state = state,
                    onEvent = onEvent,
                    pages = pages,
                    environment =
                        AppearanceContentEnvironment(wallpaperSchemes, systemContrast, appIcon),
                )
            }
        }
    }
}

@Composable
private fun AppearanceLoading() {
    val loading = stringResource(R.string.settings_appearance_loading)
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        DelayedLoadingIndicator(Modifier.semantics { contentDescription = loading })
    }
}

/** What opens the pages above Appearance. */
internal class AppearancePages(
    val onOpenColorTheme: () -> Unit = {},
    val onOpenWallpaper: () -> Unit = {},
)

@PurrsiPreviews
@Composable
private fun AppearanceScreenPreview() {
    PurrsiPreview {
        AppearanceScreen(state = AppearanceUiState.Content(AppearanceSettings()), onEvent = {}, onBack = {})
    }
}

@PurrsiPreviews
@Composable
private fun AppearanceScreenContrastFollowsSystemPreview() {
    PurrsiPreview {
        AppearanceScreen(
            state = AppearanceUiState.Content(AppearanceSettings(themeMode = ThemeMode.Dark, amoled = true)),
            onEvent = {},
            onBack = {},
            systemContrast = Contrast.Medium,
        )
    }
}

@PurrsiPreviews
@Composable
private fun AppearanceScreenWithoutDynamicColorPreview() {
    PurrsiPreview {
        AppearanceScreen(
            state =
                AppearanceUiState.Content(
                    AppearanceSettings(colorSource = ColorSource.Basic, contrast = Contrast.High),
                ),
            onEvent = {},
            onBack = {},
        )
    }
}

@PurrsiPreviews
@Composable
private fun AppearanceScreenLoadingPreview() {
    PurrsiPreview { AppearanceScreen(state = AppearanceUiState.Loading, onEvent = {}, onBack = {}) }
}
