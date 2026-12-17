package dev.purrsi.gram.feature.settings.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.purrsi.gram.core.ui.component.windowMargin
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.core.ui.R as UiR

/**
 * Settings home's top bar as Telegram 12.4 draws it (phase 5, 2026-12-16, the owner's screenshot): no title, two pills
 * on the page's own background — the QR code at the leading side (a tonal circle, "QR code", [onQrCode]), and at the
 * trailing side one tonal pill holding search ("Search settings", [onSearch]) and the overflow menu (⋮), whose one
 * item is "Log out" ("Leave demo" in the demo, [onLogOut]) as Telegram's own Settings has it.
 */
@Composable
internal fun SettingsTopBar(
    onQrCode: () -> Unit,
    onSearch: () -> Unit,
    onLogOut: () -> Unit,
    modifier: Modifier = Modifier,
    isDemo: Boolean = false,
    loggingOut: Boolean = false,
) {
    val spacing = MaterialTheme.spacing
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(vertical = spacing.small),
        contentAlignment = Alignment.TopCenter,
    ) {
        Row(
            modifier =
                Modifier
                    .widthIn(max = MaterialTheme.sizes.contentMaxWidth)
                    .fillMaxWidth()
                    .padding(horizontal = windowMargin()),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalIconButton(onClick = onQrCode, shapes = IconButtonDefaults.shapes()) {
                Icon(
                    painter = painterResource(UiR.drawable.ic_qr_code),
                    contentDescription = stringResource(R.string.settings_home_qr_code),
                )
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SearchButton(onClick = onSearch)
                    OverflowMenu(onLogOut = onLogOut, isDemo = isDemo, loggingOut = loggingOut)
                }
            }
        }
    }
}

/** The pill's search button: an icon button with its tooltip ("Search settings"). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchButton(onClick: () -> Unit) {
    val label = stringResource(R.string.settings_home_search)
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Below),
        tooltip = { PlainTooltip { Text(label) } },
        state = rememberTooltipState(),
    ) {
        IconButton(onClick = onClick, shapes = IconButtonDefaults.shapes()) {
            Icon(painter = painterResource(UiR.drawable.ic_search), contentDescription = label)
        }
    }
}

/** The ⋮ button and its menu: "Log out" in `error` ("Leave demo" in the demo), disabled while logging out. */
@Composable
private fun OverflowMenu(
    onLogOut: () -> Unit,
    isDemo: Boolean,
    loggingOut: Boolean,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val more = stringResource(R.string.settings_home_more)
    Box {
        IconButton(
            onClick = { expanded = true },
            shapes = IconButtonDefaults.shapes(),
        ) {
            Icon(
                painter = painterResource(UiR.drawable.ic_more_vert),
                contentDescription = more,
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            val error = MaterialTheme.colorScheme.error
            DropdownMenuItem(
                text = {
                    Text(stringResource(if (isDemo) R.string.settings_leave_demo else R.string.settings_log_out))
                },
                onClick = {
                    expanded = false
                    onLogOut()
                },
                enabled = !loggingOut,
                colors = MenuDefaults.itemColors(textColor = error, leadingIconColor = error),
                leadingIcon = { Icon(painterResource(UiR.drawable.ic_logout), contentDescription = null) },
            )
        }
    }
}
