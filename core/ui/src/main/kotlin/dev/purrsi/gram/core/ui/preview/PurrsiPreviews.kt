package dev.purrsi.gram.core.ui.preview

import android.content.res.Configuration
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.tooling.preview.PreviewWrapperProvider
import dev.purrsi.gram.core.domain.model.ChatAppearance
import dev.purrsi.gram.core.domain.model.Contrast
import dev.purrsi.gram.core.ui.theme.PurrsiTheme

/**
 * Light, dark and 200% font scale previews (`docs/DESIGN_SYSTEM.md` §12, `REQUIREMENTS.md` §6.3).
 * Wrap the previewed content in [PurrsiPreview].
 */
@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL)
@Preview(name = "Font scale 200%", fontScale = 2f)
annotation class PurrsiPreviews

/**
 * The other variants of the per-screen audit (`docs/DESIGN_SYSTEM.md` §12): AMOLED, high contrast, right to left and
 * a 700 dp (medium) window. Add it beside [PurrsiPreviews] on a screen's preview; the content must be wrapped in
 * [PurrsiPreview], which applies the AMOLED and contrast variants.
 */
@PurrsiAmoledPreview
@PurrsiHighContrastPreview
@Preview(name = "RTL", locale = "ar")
@Preview(name = "Width 700 dp", widthDp = MEDIUM_WIDTH_DP)
annotation class PurrsiVariantPreviews

/**
 * The dark theme with AMOLED black. A preview's configuration has no setting for it, so [AmoledPreviewWrapper] tells
 * [PurrsiPreview]; a tool that ignores the wrapper shows the plain dark theme.
 */
@Preview(name = "AMOLED", uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL)
@PreviewWrapper(AmoledPreviewWrapper::class)
annotation class PurrsiAmoledPreview

/**
 * The high contrast scheme, through [HighContrastPreviewWrapper] as for [PurrsiAmoledPreview]. On API 33, as from
 * Android 14 the theme follows the system's contrast setting, which a preview cannot set.
 */
@Preview(name = "High contrast", apiLevel = Build.VERSION_CODES.TIRAMISU)
@PreviewWrapper(HighContrastPreviewWrapper::class)
annotation class PurrsiHighContrastPreview

/** A medium window between the compact phone and the expanded list-detail layout (`docs/DESIGN_SYSTEM.md` §7). */
private const val MEDIUM_WIDTH_DP = 700

/** What [PurrsiPreview] shows besides light and dark: set by the preview wrappers of the variants. */
private enum class PreviewThemeVariant { Default, Amoled, HighContrast }

private val LocalPreviewThemeVariant = staticCompositionLocalOf { PreviewThemeVariant.Default }

/** Shows [PurrsiAmoledPreview] with AMOLED black. */
class AmoledPreviewWrapper : PreviewWrapperProvider {
    @Composable
    override fun Wrap(content: @Composable () -> Unit) {
        CompositionLocalProvider(LocalPreviewThemeVariant provides PreviewThemeVariant.Amoled, content = content)
    }
}

/** Shows [PurrsiHighContrastPreview] with the high contrast scheme. */
class HighContrastPreviewWrapper : PreviewWrapperProvider {
    @Composable
    override fun Wrap(content: @Composable () -> Unit) {
        CompositionLocalProvider(LocalPreviewThemeVariant provides PreviewThemeVariant.HighContrast, content = content)
    }
}

/**
 * [PurrsiTheme] on the theme's background for previews. Brand colors by default so previews do
 * not depend on the preview wallpaper; the light or dark theme follows the preview's `uiMode`, AMOLED black and the
 * high contrast scheme the variants of [PurrsiVariantPreviews]. [chat] is the conversations' appearance.
 */
@Composable
fun PurrsiPreview(
    dynamicColor: Boolean = false,
    chat: ChatAppearance = ChatAppearance(),
    content: @Composable () -> Unit,
) {
    val variant = LocalPreviewThemeVariant.current
    PurrsiTheme(
        dynamicColor = dynamicColor,
        contrast = if (variant == PreviewThemeVariant.HighContrast) Contrast.High else Contrast.Standard,
        amoled = variant == PreviewThemeVariant.Amoled,
        chat = chat,
    ) {
        Surface(color = MaterialTheme.colorScheme.background, content = content)
    }
}
