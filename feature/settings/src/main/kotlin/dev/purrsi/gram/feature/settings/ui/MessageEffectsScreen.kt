package dev.purrsi.gram.feature.settings.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.domain.model.MessageEffectStyle
import dev.purrsi.gram.core.domain.model.MessageEffectsSettings
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.core.ui.R as UiR

/** The message effects page, with its view model. */
@Composable
internal fun MessageEffectsRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MessageEffectsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    MessageEffectsScreen(
        settings = settings,
        onEnabledChange = viewModel::setEnabled,
        onStyleChange = viewModel::setStyle,
        onBack = onBack,
        modifier = modifier,
    )
}

/**
 * The local message effects (the owner's 2026-12-24 order): whether a small animation plays when a message arrives
 * in an open conversation, which one — sparks rising or one wave — and a «Try it» that really plays it here. It
 * plays on this phone alone and never changes what the other side sees. [onBack] leaves the page.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("LongMethod") // The page declares its groups, its try-it button and their preview together.
@Suppress("PurrsiHardcodedToken") // The preview replays the overlay's own timed sweep, not a theme transition.
@Composable
internal fun MessageEffectsScreen(
    settings: MessageEffectsSettings,
    onEnabledChange: (Boolean) -> Unit,
    onStyleChange: (MessageEffectStyle) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val preview = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.message_effects_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(UiR.drawable.ic_arrow_back), stringResource(R.string.message_effects_back))
                    }
                },
            )
        },
    ) { padding ->
        androidx.compose.foundation.layout.Column(Modifier.padding(padding)) {
            SettingsGroup {
                item { shapes ->
                    SwitchItem(
                        title = stringResource(R.string.message_effects_switch),
                        summary = stringResource(R.string.message_effects_switch_summary),
                        checked = settings.enabled,
                        shapes = shapes,
                        onCheckedChange = onEnabledChange,
                    )
                }
            }
            SettingsGroup(title = stringResource(R.string.message_effects_style_section)) {
                MessageEffectStyle.entries.forEach { style ->
                    item { shapes ->
                        RadioItem(
                            label =
                                stringResource(
                                    when (style) {
                                        MessageEffectStyle.Sparkle -> R.string.message_effects_sparkle
                                        MessageEffectStyle.Ripple -> R.string.message_effects_ripple
                                    },
                                ),
                            selected = settings.style == style,
                            enabled = true,
                            shapes = shapes,
                            onClick = { onStyleChange(style) },
                        )
                    }
                }
            }
            TextButton(
                onClick = {
                    scope.launch {
                        preview.snapTo(0f)
                        preview.animateTo(1f, tween(PREVIEW_MILLIS))
                    }
                },
                modifier = Modifier.padding(horizontal = MaterialTheme.spacing.large),
            ) {
                Text(stringResource(R.string.message_effects_try))
            }
            val value = preview.value
            if (value < 1f) {
                val color = MaterialTheme.colorScheme.primary
                Canvas(
                    Modifier
                        .fillMaxWidth()
                        .height(MaterialTheme.spacing.extraExtraLarge * 2),
                ) {
                    drawCircle(
                        color = color,
                        radius = size.minDimension / 2f * value,
                        alpha = 1f - value,
                    )
                }
            }
        }
    }
    LaunchedEffect(settings.style) { preview.snapTo(1f) }
}

private const val PREVIEW_MILLIS = 1_200
