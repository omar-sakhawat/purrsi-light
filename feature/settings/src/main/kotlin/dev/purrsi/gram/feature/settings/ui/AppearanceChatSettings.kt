package dev.purrsi.gram.feature.settings.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import dev.purrsi.gram.core.domain.model.BubbleCorners
import dev.purrsi.gram.core.domain.model.ChatAppearance
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.settings.R
import java.text.NumberFormat
import kotlin.math.roundToInt

// The chat look's sliders, on the Appearance page since phase 5 (owner decision 2026-12-16: Telegram 12.4's one Chat
// Settings page, with the old Chat appearance page merged into it).

/** Message text size: "Message text size" over the size in percent ("110%"), and a slider through its steps. */
@Composable
internal fun TextSizeSegment(
    scale: Float,
    shapes: ListItemShapes,
    onChange: (Float) -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    val labels =
        remember(locale) {
            val percent = NumberFormat.getPercentInstance(locale)
            TextScaleSteps.map { percent.format(it.toDouble()) }
        }
    StepSlider(
        title = stringResource(R.string.settings_chat_text_size),
        labels = labels,
        index = TextScaleSteps.indexOfFirst { it >= scale - TEXT_SCALE_TOLERANCE }.coerceAtLeast(0),
        shapes = shapes,
        onStep = { onChange(TextScaleSteps[it]) },
    )
}

/** Bubble corners: "Bubble corners" over how round they are ("Very rounded"), and a slider through the shape scale. */
@Composable
internal fun BubbleCornersSegment(
    corners: BubbleCorners,
    shapes: ListItemShapes,
    onChange: (BubbleCorners) -> Unit,
) {
    StepSlider(
        title = stringResource(R.string.settings_chat_bubble_corners),
        labels = BubbleCorners.entries.map { it.label() },
        index = corners.ordinal,
        shapes = shapes,
        onStep = { onChange(BubbleCorners.entries[it]) },
    )
}

/**
 * A setting with steps, a row of its group ([shapes]): [title] over the label of step [index] in a list item, and
 * below them a [Slider] through as many steps as [labels], calling [onStep] with each step it reaches, which ticks.
 * Screen readers hear the slider by [title] with the step's label as its state.
 */
@Composable
internal fun StepSlider(
    title: String,
    labels: List<String>,
    index: Int,
    shapes: ListItemShapes,
    onStep: (Int) -> Unit,
    onSettled: () -> Unit = {},
) {
    val haptics = LocalHapticFeedback.current
    val value = labels[index]
    // One step per label. The state follows the setting while the finger does not hold it.
    val sliderState =
        remember(labels.size) {
            SliderState(
                index.toFloat(),
                labels.size - 2,
                0f..labels.lastIndex.toFloat(),
            )
        }
    LaunchedEffect(index) { if (!sliderState.isDragging) sliderState.value = index.toFloat() }
    SettingsSegment(shapes) {
        SettingsListItem(shapes = shapes, supportingContent = { Text(value) }, colors = nestedItemColors()) {
            Text(title)
        }
        Slider(
            state = sliderState,
            onValueChange = { position ->
                sliderState.value = position
                val step = position.roundToInt().coerceIn(labels.indices)
                if (step != index) {
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onStep(step)
                }
            },
            // Once a drag ends, or after a screen reader's or a key's step.
            onValueChangeFinished = onSettled,
            modifier =
                Modifier
                    .padding(
                        start = MaterialTheme.spacing.large,
                        end = MaterialTheme.spacing.large,
                        bottom = MaterialTheme.spacing.small,
                    ).semantics {
                        contentDescription = title
                        stateDescription = value
                    },
        )
    }
}

/** Every step of message text's scale, smallest first. */
private val TextScaleSteps: List<Float> =
    generateSequence(ChatAppearance.MIN_TEXT_SCALE) { it + ChatAppearance.TEXT_SCALE_STEP }
        .takeWhile { it <= ChatAppearance.MAX_TEXT_SCALE + TEXT_SCALE_TOLERANCE }
        .map(ChatAppearance::textScaleOf)
        .toList()

// Steps add up in floating point: a hundredth tells them apart.
private const val TEXT_SCALE_TOLERANCE = 0.01f
