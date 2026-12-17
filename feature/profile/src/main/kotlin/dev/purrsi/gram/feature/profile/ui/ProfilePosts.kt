package dev.purrsi.gram.feature.profile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import dev.purrsi.gram.core.ui.component.LeftToRightLayout
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.profile.R
import dev.purrsi.gram.core.ui.R as UiR

/** The self-profile's post and archived-post tabs; the post feed is not implemented yet. */
@Composable
internal fun ProfilePostsEmpty(modifier: Modifier = Modifier) {
    var archived by rememberSaveable { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val spacing = MaterialTheme.spacing
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LeftToRightLayout {
            Row(
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(colors.surfaceContainerHigh)
                        .selectableGroup()
                        .padding(spacing.extraSmall),
                horizontalArrangement = Arrangement.spacedBy(spacing.extraSmall),
            ) {
                PostTab(
                    selected = archived,
                    label = stringResource(R.string.profile_posts_archived),
                    onClick = { archived = true },
                )
                PostTab(
                    selected = !archived,
                    label = stringResource(R.string.profile_posts_tab),
                    onClick = { archived = false },
                )
            }
        }
        Spacer(Modifier.size(spacing.extraExtraLarge))
        Text(
            text = stringResource(R.string.profile_posts_empty_title),
            color = colors.onSurface,
            style = MaterialTheme.typography.headlineSmallEmphasized,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.size(spacing.small))
        Text(
            text = stringResource(R.string.profile_posts_empty_body),
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Button(onClick = {}, enabled = false, modifier = Modifier.padding(top = spacing.large)) {
            Icon(
                painter = painterResource(UiR.drawable.ic_photo_camera_filled),
                contentDescription = null,
                modifier = Modifier.size(MaterialTheme.sizes.inlineIcon),
            )
            Spacer(Modifier.size(spacing.small))
            Text(stringResource(R.string.profile_posts_add))
        }
    }
}

@Composable
private fun PostTab(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val spacing = MaterialTheme.spacing
    Box(
        modifier =
            Modifier
                .clip(CircleShape)
                .background(if (selected) colors.surfaceContainerHighest else colors.surfaceContainerHigh)
                .selectable(selected = selected, onClick = onClick, role = Role.Tab)
                .padding(horizontal = spacing.large, vertical = spacing.small),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) colors.onSurface else colors.onSurfaceVariant,
            style =
                if (selected) {
                    MaterialTheme.typography.labelLargeEmphasized
                } else {
                    MaterialTheme.typography.labelLarge
                },
            maxLines = 1,
        )
    }
}
