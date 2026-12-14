package dev.purrsi.gram.core.ui.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.github.takahirom.roborazzi.captureRoboImage
import dev.purrsi.gram.core.domain.model.ThemeMode
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Goldens of [SelectableLeadingShowcase]: a circle and a rounded square, at rest and morphed into the check. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class SelectableLeadingScreenshotTest {
    @Test
    fun selectableLeadingLight() = capture(ThemeMode.Light)

    @Test
    fun selectableLeadingDark() = capture(ThemeMode.Dark)

    private fun capture(themeMode: ThemeMode) =
        captureRoboImage {
            PurrsiTheme(themeMode = themeMode, dynamicColor = false) {
                Surface(color = MaterialTheme.colorScheme.background) { SelectableLeadingShowcase() }
            }
        }
}
