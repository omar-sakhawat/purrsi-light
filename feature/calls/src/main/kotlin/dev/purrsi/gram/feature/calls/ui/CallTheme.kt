package dev.purrsi.gram.feature.calls.ui

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import dev.purrsi.gram.core.domain.model.AppearanceSettings
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import dev.purrsi.gram.core.ui.theme.isDark
import dev.purrsi.gram.core.ui.theme.themeWallpaperSeeds

/**
 * The theme of the call screens ([CallActivity], [GroupCallActivity]), activities of their own: the user's Appearance
 * settings, edge to edge with the system bars' icons for the theme. While power saving turns the call screens'
 * animations off ([stillAnimations], `PowerSaving.stillCalls`), [LocalStillCallAnimations] tells the screens.
 */
@Composable
internal fun ComponentActivity.CallTheme(
    settings: AppearanceSettings,
    stillAnimations: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dark = settings.themeMode.isDark()
    LaunchedEffect(dark) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
        )
    }
    PurrsiTheme(
        themeMode = settings.themeMode,
        dynamicColor = settings.dynamicColor,
        palette = settings.palette,
        contrast = settings.contrast,
        amoled = settings.amoled,
        // The call screen follows the app, chat wallpaper colors included (ADR 0045).
        chatWallpaperSeeds = settings.themeWallpaperSeeds,
    ) {
        CompositionLocalProvider(LocalStillCallAnimations provides stillAnimations, content = content)
    }
}

/**
 * Whether power saving holds the call screens' animations still: the ringing avatar's turn and the speaking rings'
 * fades. Reduced motion stays the system's (`isReducedMotion`); this adds to it.
 */
internal val LocalStillCallAnimations = compositionLocalOf { false }
