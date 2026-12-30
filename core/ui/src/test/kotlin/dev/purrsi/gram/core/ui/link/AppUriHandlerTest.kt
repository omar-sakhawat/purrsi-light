package dev.purrsi.gram.core.ui.link

import androidx.activity.ComponentActivity
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import dev.purrsi.gram.core.ui.component.ComponentActivityRegistration
import dev.purrsi.gram.core.ui.component.PurrsiBottomSheet
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * A link tapped in a dialog or a sheet, whose window Compose gives the platform's `LocalUriHandler`, opens through the
 * app's handler ([LocalAppUriHandler]) as one in the app's own window does.
 */
@RunWith(RobolectricTestRunner::class)
class AppUriHandlerTest {
    @get:Rule(order = 0)
    val activityRegistration = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    /** The app's handler as `MainActivity` provides it: the root's LocalUriHandler, carried by ProvideAppUriHandler. */
    private val app = RecordingUriHandler()

    @Test
    fun `a link in the app's own window opens through the app's handler`() {
        show { LinkText() }

        tapTheLink()

        assertEquals(listOf(URL), app.opened)
    }

    @Test
    fun `a link in an AlertDialog opens through the app's handler, not the dialog window's`() {
        show { AlertDialog(onDismissRequest = {}, confirmButton = {}, text = { LinkText() }) }

        tapTheLink()

        assertEquals(listOf(URL), app.opened)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun `a link in a bottom sheet opens through the app's handler, not the sheet window's`() {
        show {
            PurrsiBottomSheet(onDismissRequest = {}) { LinkText() }
        }

        tapTheLink()

        assertEquals(listOf(URL), app.opened)
    }

    @Test
    fun `a raw link in a dialog now reaches the app's handler too, the helpers staying as insurance`() {
        show {
            AlertDialog(
                onDismissRequest = {},
                confirmButton = {},
                text = { Text(buildAnnotatedString { withLink(LinkAnnotation.Url(URL)) { append(LABEL) } }) },
            )
        }

        tapTheLink()

        // Compose used to hand a dialog's window the platform's handler, so a raw link skipped the app's; the current
        // runtime carries the parent's LocalUriHandler into dialogs. The helpers stay as insurance across versions.
        assertEquals(listOf(URL), app.opened)
    }

    private fun show(content: @Composable () -> Unit) {
        composeRule.setContent {
            CompositionLocalProvider(LocalUriHandler provides app) {
                ProvideAppUriHandler { PurrsiTheme(dynamicColor = false) { content() } }
            }
        }
        composeRule.waitForIdle()
    }

    /** Taps the one link on screen, in whichever window, as TalkBack would. */
    private fun tapTheLink() {
        composeRule.onNode(isLink, useUnmergedTree = true).performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()
    }

    @Composable
    private fun LinkText() {
        val links = rememberAppLinkListener()
        Text(buildAnnotatedString { withLink(appLink(URL, null, links)) { append(LABEL) } })
    }

    private class RecordingUriHandler : UriHandler {
        val opened = mutableListOf<String>()

        override fun openUri(uri: String) {
            opened += uri
        }
    }

    private companion object {
        const val URL = "https://purrsi.app/?utm_source=test"
        const val LABEL = "Purrsi"

        // Compose marks each text link's node with this key, which it does not make public.
        val isLink = SemanticsMatcher("is a text link") { node -> node.config.any { it.key.name == "LinkTestMarker" } }
    }
}
