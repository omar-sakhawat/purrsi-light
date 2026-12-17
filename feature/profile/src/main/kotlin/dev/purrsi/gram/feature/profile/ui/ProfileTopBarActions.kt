package dev.purrsi.gram.feature.profile.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.purrsi.gram.core.ui.component.CallButtonMenu
import dev.purrsi.gram.core.ui.component.LocalCallStarter
import dev.purrsi.gram.feature.profile.R
import dev.purrsi.gram.core.ui.R as UiR

/**
 * The profile's top bar actions (owner decisions 2026-11-15, board 24): "Call" once the bar collapsed past half way,
 * where the user can be called (not a bot, oneself or a deleted account; the voice and video menu where both are
 * possible, [CallButtonMenu]), fading in and out on the effects springs; then "More options" (⋮), an expressive
 * [DropdownMenuPopup] with "Secret chat", where the user may start one.
 */
@Composable
internal fun ProfileTopBarActions(
    actions: ProfileActions,
    collapsed: Boolean,
    onEvent: (ProfileEvent) -> Unit,
    onEditProfile: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
) {
    val calls = LocalCallStarter.current
    val callUserId = actions.callUserId
    val motion = MaterialTheme.motionScheme
    if (calls != null && callUserId != null) {
        AnimatedVisibility(
            visible = collapsed,
            enter = fadeIn(motion.defaultEffectsSpec()),
            exit = fadeOut(motion.fastEffectsSpec()),
        ) {
            CallButtonMenu(userId = callUserId, calls = calls) { onClick, menu ->
                IconButton(onClick = onClick, modifier = menu, shapes = IconButtonDefaults.shapes()) {
                    Icon(
                        painter = painterResource(UiR.drawable.ic_call),
                        contentDescription = stringResource(R.string.profile_action_call),
                    )
                }
            }
        }
    }
    val hasMoreOptions =
        actions.canStartSecretChat || (actions.isSelf && (onEditProfile != null || onOpenSettings != null))
    if (hasMoreOptions) {
        MoreOptions(
            actions,
            onEvent,
            onEditProfile = onEditProfile,
            onOpenSettings = onOpenSettings,
        )
    }
}

/** "More options" (⋮): "Secret chat" for another user, profile shortcuts for oneself. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MoreOptions(
    actions: ProfileActions,
    onEvent: (ProfileEvent) -> Unit,
    onEditProfile: (() -> Unit)?,
    onOpenSettings: (() -> Unit)?,
) {
    var open by rememberSaveable { mutableStateOf(false) }
    val count =
        (if (actions.canStartSecretChat) 1 else 0) +
            (if (actions.isSelf && onEditProfile != null) 1 else 0) +
            (if (actions.isSelf && onOpenSettings != null) 1 else 0)
    Box {
        IconButton(onClick = { open = true }, shapes = IconButtonDefaults.shapes()) {
            Icon(
                painter = painterResource(UiR.drawable.ic_more_vert),
                contentDescription = stringResource(R.string.profile_more_options),
            )
        }
        DropdownMenuPopup(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuGroup(shapes = MenuDefaults.groupShape(index = 0, count = count)) {
                var index = 0
                if (actions.canStartSecretChat) {
                    DropdownMenuItem(
                        onClick = {
                            open = false
                            onEvent(ProfileEvent.StartSecretChat)
                        },
                        text = { Text(stringResource(R.string.profile_action_secret_chat)) },
                        leadingIcon = { Icon(painterResource(UiR.drawable.ic_lock), contentDescription = null) },
                        enabled = !actions.isStartingSecretChat,
                        shape = MenuDefaults.itemShape(index++, count).shape,
                    )
                }
                if (actions.isSelf && onEditProfile != null) {
                    DropdownMenuItem(
                        onClick = {
                            open = false
                            onEditProfile()
                        },
                        text = { Text(stringResource(R.string.profile_action_edit_info)) },
                        leadingIcon = { Icon(painterResource(UiR.drawable.ic_edit), contentDescription = null) },
                        shape = MenuDefaults.itemShape(index++, count).shape,
                    )
                }
                if (actions.isSelf && onOpenSettings != null) {
                    DropdownMenuItem(
                        onClick = {
                            open = false
                            onOpenSettings()
                        },
                        text = { Text(stringResource(R.string.profile_action_settings)) },
                        leadingIcon = { Icon(painterResource(UiR.drawable.ic_settings), contentDescription = null) },
                        shape = MenuDefaults.itemShape(index, count).shape,
                    )
                }
            }
        }
    }
}
