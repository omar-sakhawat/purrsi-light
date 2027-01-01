package dev.purrsi.gram.feature.calls.ui.invite

import android.app.UiModeManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.github.takahirom.roborazzi.captureRoboImage
import dev.purrsi.gram.core.domain.model.Contrast
import dev.purrsi.gram.core.domain.model.ThemeMode
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import dev.purrsi.gram.core.ui.theme.spacing
import dev.purrsi.gram.feature.calls.ui.COMPACT
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Goldens of "Add people" (`docs/TESTING.md`), its content on the sheet's container as `ModalBottomSheet` draws it:
 * contacts with two picked in light, dark, AMOLED, high contrast, right to left, 200% font scale and a 700 dp window;
 * then nobody matching, no contacts to invite and a failure. Brand colors.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = COMPACT)
class InvitePeopleScreenshotTest {
    @Test
    fun contactsLight() = capture(InvitePeoplePreviewStates.contacts)

    @Test
    fun contactsDark() = capture(InvitePeoplePreviewStates.contacts, ThemeMode.Dark)

    @Test
    fun contactsAmoled() = capture(InvitePeoplePreviewStates.contacts, ThemeMode.Dark, amoled = true)

    @Test
    fun contactsHighContrast() = capture(InvitePeoplePreviewStates.contacts, contrast = Contrast.High)

    @Test
    fun contactsRtl() = capture(InvitePeoplePreviewStates.contacts, layoutDirection = LayoutDirection.Rtl)

    @Test
    @Config(fontScale = 2f)
    fun contactsFontScale200() = capture(InvitePeoplePreviewStates.contacts)

    @Test
    @Config(qualifiers = "w700dp-h891dp-xxhdpi")
    fun contactsMedium() = capture(InvitePeoplePreviewStates.contacts)

    @Test
    fun noMatchesLight() = capture(InvitePeoplePreviewStates.noMatches, query = "zz")

    @Test
    fun noContactsLight() = capture(InvitePeoplePreviewStates.noContacts)

    @Test
    fun errorLight() = capture(InvitePeoplePreviewStates.error)

    @Suppress("LongParameterList") // One golden per theme variant and state.
    private fun capture(
        state: InvitePeopleUiState,
        themeMode: ThemeMode = ThemeMode.Light,
        amoled: Boolean = false,
        contrast: Contrast = Contrast.Standard,
        layoutDirection: LayoutDirection = LayoutDirection.Ltr,
        query: String = "",
    ) = captureRoboImage {
        if (contrast == Contrast.High) {
            // Android 14+ takes the system's contrast instead of the theme parameter; set it before the theme reads it.
            val uiModeManager = RuntimeEnvironment.getApplication().getSystemService(UiModeManager::class.java)
            shadowOf(uiModeManager).setContrast(1f)
        }
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            PurrsiTheme(themeMode = themeMode, dynamicColor = false, amoled = amoled, contrast = contrast) {
                SheetSurface { InvitePeopleContent(state, query) {} }
            }
        }
    }
}

/** [content] on a bottom sheet's container, its top corners and padding, as in the sheet's window. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetSurface(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = BottomSheetDefaults.ExpandedShape,
        color = BottomSheetDefaults.ContainerColor,
    ) {
        Box(Modifier.padding(top = MaterialTheme.spacing.extraLarge)) { content() }
    }
}
