package dev.purrsi.gram.feature.chat.ui.effects

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.purrsi.gram.core.domain.model.MessageEffectStyle
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.sin

/**
 * The arrival animation over the conversation of [chatId] (the owner's 2026-12-24 order): invisible while nothing
 * plays, and one spark or wave across the messages for each arrival while the switch is on. It draws over the
 * messages and takes no touches.
 */
@Suppress("PurrsiHardcodedToken") // A festive palette and one timed sweep; theme roles would collapse the effect.
@Composable
internal fun MessageEffectOverlay(
    chatId: Long,
    modifier: Modifier = Modifier,
    viewModel: MessageEffectViewModel = hiltViewModel(key = "message-effects-$chatId"),
) {
    val plays by viewModel.plays.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    LaunchedEffect(chatId) { viewModel.listen(chatId) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(plays) {
        if (plays > 0 && settings.enabled) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(ANIMATION_MILLIS))
        }
    }
    val value = progress.value
    if (value < 1f && settings.enabled) {
        Canvas(modifier.fillMaxSize()) {
            when (settings.style) {
                MessageEffectStyle.Sparkle -> drawSparkle(value)
                MessageEffectStyle.Ripple -> drawRipple(value)
            }
        }
    }
}

private const val ANIMATION_MILLIS = 1_400
private const val SPARK_COUNT = 14
private const val SPARK_RADIUS = 18f
private const val RIPPLE_RADIUS = 900f
private const val SPARK_HEIGHT = 0.75f
private const val SPARK_WIGGLE = 40f
private const val SPARK_LANES = 3
private const val WAVE_WIDTH = 6f
private val SPARK_COLORS =
    listOf(
        Color(0xFFFFC24D),
        Color(0xFF7BE495),
        Color(0xFFC9A0FF),
        Color(0xFF7EC8FF),
    )

/** Sparks rising from the conversation's bottom and fading as [progress] runs 0 to 1. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSparkle(progress: Float) {
    val alpha = 1f - progress
    for (index in 0 until SPARK_COUNT) {
        val fraction = (index + 1f) / (SPARK_COUNT + 1f)
        val x = size.width * fraction + sin(progress * SPARK_WIGGLE + index) * SPARK_WIGGLE
        val y = size.height * (1f - progress * SPARK_HEIGHT) - (index % SPARK_LANES) * SPARK_RADIUS
        drawCircle(
            color = SPARK_COLORS[index % SPARK_COLORS.size],
            radius = SPARK_RADIUS * (1f - progress * 0.5f),
            center = Offset(x, y),
            alpha = alpha,
        )
    }
}

/** One wave spreading from the conversation's middle as [progress] runs 0 to 1. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRipple(progress: Float) {
    drawCircle(
        color = SPARK_COLORS.first(),
        radius = RIPPLE_RADIUS * progress,
        center = Offset(size.width / 2f, size.height / 2f),
        alpha = 1f - progress,
        style =
            androidx.compose.ui.graphics.drawscope
                .Stroke(width = WAVE_WIDTH),
    )
}
