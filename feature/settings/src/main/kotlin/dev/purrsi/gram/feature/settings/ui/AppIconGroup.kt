package dev.purrsi.gram.feature.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import dev.purrsi.gram.core.domain.model.AppIcon
import dev.purrsi.gram.core.ui.theme.PurrsiAppIconPalette
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R

/** The five launcher-icon choices, with the current one selected and each alternate icon's two colors. */
@Composable
internal fun AppIconGroup(
    current: AppIcon,
    onChoose: (AppIcon) -> Unit,
) {
    SettingsGroup(title = stringResource(R.string.settings_app_icon_section)) {
        AppIcon.entries.forEach { icon ->
            item { shapes ->
                RadioItem(
                    label = stringResource(icon.title),
                    selected = current == icon,
                    enabled = true,
                    shapes = shapes,
                    onClick = { onChoose(icon) },
                    trailingContent = { IconSwatch(icon) },
                )
            }
        }
    }
}

/** The icon's background and paper-plane colors as a compact swatch. */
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

/** The same fixed colors as the alternate adaptive-icon resources; the default follows the active app theme. */
@Composable
private fun AppIcon.colors(): Pair<Color, Color> =
    when (this) {
        AppIcon.Default -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
        AppIcon.Gold -> PurrsiAppIconPalette.goldBackground to PurrsiAppIconPalette.goldPlane
        AppIcon.Green -> PurrsiAppIconPalette.greenBackground to PurrsiAppIconPalette.greenPlane
        AppIcon.Purple -> PurrsiAppIconPalette.purpleBackground to PurrsiAppIconPalette.purplePlane
        AppIcon.Night -> PurrsiAppIconPalette.nightBackground to PurrsiAppIconPalette.nightPlane
    }

/** The localized name of this launcher icon. */
private val AppIcon.title: Int
    get() =
        when (this) {
            AppIcon.Default -> R.string.settings_app_icon_default
            AppIcon.Gold -> R.string.settings_app_icon_gold
            AppIcon.Green -> R.string.settings_app_icon_green
            AppIcon.Purple -> R.string.settings_app_icon_purple
            AppIcon.Night -> R.string.settings_app_icon_night
        }
