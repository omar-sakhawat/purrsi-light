package dev.purrsi.gram.feature.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.domain.model.AppIcon
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * «App icon» on the Appearance page (the owner's 2026-12-24 order): the five launcher icons, each a row with its
 * colors, the one in use marked, and a tap really switching the launcher's icon.
 */
@Composable
internal fun AppIconGroup(viewModel: AppIconViewModel = hiltViewModel()) {
    val current by viewModel.current.collectAsStateWithLifecycle()
    SettingsGroup(title = stringResource(R.string.settings_app_icon_section)) {
        AppIcon.entries.forEach { icon ->
            item { shapes ->
                RadioItem(
                    label = stringResource(icon.title),
                    selected = current == icon,
                    enabled = true,
                    shapes = shapes,
                    onClick = { viewModel.choose(icon) },
                    trailingContent = { IconSwatch(icon) },
                )
            }
        }
    }
}

/** The icon's two colors as a small circle on the row. */
@Composable
private fun IconSwatch(icon: AppIcon) {
    val (background, plane) = icon.colors()
    Box(
        Modifier
            .size(MaterialTheme.spacing.extraLarge)
            .clip(CircleShape)
            .background(background),
    ) {
        Box(
            Modifier
                .size(MaterialTheme.spacing.large)
                .clip(CircleShape)
                .background(plane),
        )
    }
}

/** The launcher icons' colors, as the manifest's adaptive icons hold them. */
@Suppress("PurrsiHardcodedToken") // Each launcher icon's own fixed colors, shown as the manifest holds them.
@Composable
private fun AppIcon.colors(): Pair<Color, Color> =
    when (this) {
        AppIcon.Default -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
        AppIcon.Gold -> GOLD_BACKGROUND to GOLD_PLANE
        AppIcon.Green -> GREEN_BACKGROUND to GREEN_PLANE
        AppIcon.Purple -> PURPLE_BACKGROUND to PURPLE_PLANE
        AppIcon.Night -> NIGHT_BACKGROUND to NIGHT_PLANE
    }

// The same colors as app/src/main/res/values/app_icon_colors.xml.
private val GOLD_BACKGROUND = Color(0xFF1B2A4A)
private val GOLD_PLANE = Color(0xFFFFC24D)
private val GREEN_BACKGROUND = Color(0xFF123527)
private val GREEN_PLANE = Color(0xFF7BE495)
private val PURPLE_BACKGROUND = Color(0xFF2B1B4A)
private val PURPLE_PLANE = Color(0xFFC9A0FF)
private val NIGHT_BACKGROUND = Color(0xFF000000)
private val NIGHT_PLANE = Color(0xFFFFFFFF)

/** The name each launcher icon goes by. */
private val AppIcon.title: Int
    get() =
        when (this) {
            AppIcon.Default -> R.string.settings_app_icon_default
            AppIcon.Gold -> R.string.settings_app_icon_gold
            AppIcon.Green -> R.string.settings_app_icon_green
            AppIcon.Purple -> R.string.settings_app_icon_purple
            AppIcon.Night -> R.string.settings_app_icon_night
        }
