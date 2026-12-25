package dev.purrsi.gram.feature.settings.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.domain.model.VoiceEffect
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R
import dev.purrsi.gram.core.ui.R as UiR

/** The voice changer page, with its view model. */
@Composable
internal fun VoiceChangerScreenRoute(
    onBack: () -> Unit,
    viewModel: VoiceChangerViewModel = hiltViewModel(),
) {
    val effect by viewModel.effect.collectAsStateWithLifecycle()
    VoiceChangerScreen(effect = effect, onChoose = viewModel::choose, onBack = onBack)
}

/**
 * The voice changer's page (the owner's «تغییر صدا» order): one effect for every voice message recorded from now on,
 * chosen here and applied on this device as the message is sent — with the honest note that a device which cannot
 * process audio sends the recording as it was.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Suppress("LongMethod") // The page declares its scaffold, its note and its four choices together, as settings pages do.
@Composable
internal fun VoiceChangerScreen(
    effect: VoiceEffect?,
    onChoose: (VoiceEffect) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.voice_changer_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(UiR.drawable.ic_arrow_back), stringResource(R.string.voice_changer_back))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = stringResource(R.string.voice_changer_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(MaterialTheme.spacing.large),
            )
            SettingsGroup {
                VoiceEffect.entries.forEach { option ->
                    item { shapes ->
                        RadioItem(
                            label = stringResource(option.titleRes()),
                            selected = effect == option,
                            enabled = true,
                            shapes = shapes,
                            onClick = { onChoose(option) },
                        )
                    }
                }
            }
        }
    }
}

/** The name each effect goes by on this page. */
private fun VoiceEffect.titleRes(): Int =
    when (this) {
        VoiceEffect.Original -> R.string.voice_effect_original
        VoiceEffect.Chipmunk -> R.string.voice_effect_chipmunk
        VoiceEffect.Deep -> R.string.voice_effect_deep
        VoiceEffect.Echo -> R.string.voice_effect_echo
    }
