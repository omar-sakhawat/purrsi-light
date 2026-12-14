package dev.purrsi.gram.feature.chat.ui.inline

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.domain.model.InlineResultsButton
import dev.purrsi.gram.core.domain.model.SendOptions
import dev.purrsi.gram.core.ui.component.DelayedLoadingIndicator
import dev.purrsi.gram.core.ui.component.LoadingIndicatorDelay
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews
import dev.purrsi.gram.core.ui.text.errorText
import dev.purrsi.gram.core.ui.text.userContent
import dev.purrsi.gram.core.ui.theme.sizes
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.chat.R
import dev.purrsi.gram.feature.chat.ui.InlineBotEvent
import dev.purrsi.gram.feature.chat.ui.bot.isHardwareEnter
import dev.purrsi.gram.feature.chat.ui.composer.ScheduleDialog
import dev.purrsi.gram.feature.chat.ui.content.PreviewImages
import dev.purrsi.gram.feature.chat.ui.preview.InlinePreviewData
import java.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import dev.purrsi.gram.core.ui.R as UiR

/** [bot]'s panel with the preview images, for the previews of each state. */
@Composable
private fun InlinePanelPreview(
    bot: InlineBotUiState,
    highlighted: Int = -1,
) {
    PurrsiPreview { PreviewImages { InlineResultsPanel(bot, highlighted, canSchedule = true, onEvent = {}) } }
}

@PurrsiPreviews
@Composable
private fun InlineResultsGifsPreview() = InlinePanelPreview(InlinePreviewData.gifResults)

@PurrsiPreviews
@Composable
private fun InlineResultsStickersPreview() = InlinePanelPreview(InlinePreviewData.stickerResults)

@PurrsiPreviews
@Composable
private fun InlineResultsRowsPreview() = InlinePanelPreview(InlinePreviewData.rowResults, highlighted = 1)

@PurrsiPreviews
@Composable
private fun InlineResultsButtonPreview() = InlinePanelPreview(InlinePreviewData.placeResults)

@PurrsiPreviews
@Composable
private fun InlineResultsLoadingPreview() = InlinePanelPreview(InlinePreviewData.loading)

@PurrsiPreviews
@Composable
private fun InlineResultsEmptyPreview() = InlinePanelPreview(InlinePreviewData.empty)

@PurrsiPreviews
@Composable
private fun InlineResultsFloodWaitPreview() = InlinePanelPreview(InlinePreviewData.floodWait)
