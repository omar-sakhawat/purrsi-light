package dev.purrsi.gram.feature.settings.ui

import app.cash.turbine.test
import dev.purrsi.gram.core.domain.model.AppInfo
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AboutViewModelTest {
    private val viewModel = AboutViewModel(AppInfo(versionName = "1.2.3"))

    @Test
    fun `shows the app's version`() {
        assertEquals(AboutUiState(versionName = "1.2.3"), viewModel.uiState.value)
    }

    @Test
    fun `the source code row opens the GitHub repository`() =
        runTest {
            viewModel.effects.test {
                viewModel.onEvent(AboutEvent.OpenSourceCode)

                assertEquals(AboutEffect.OpenUrl("https://github.com/omar-sakhawat/purrsi-light"), awaitItem())
            }
        }

    @Test
    fun `the privacy policy row opens Purrsi's privacy policy`() =
        runTest {
            viewModel.effects.test {
                viewModel.onEvent(AboutEvent.OpenPrivacyPolicy)

                assertEquals(
                    AboutEffect.OpenUrl("https://github.com/omar-sakhawat/purrsi-light/blob/main/PRIVACY.md"),
                    awaitItem(),
                )
            }
        }

    @Test
    fun `what's new opens this version's release and check for updates the latest one, in the browser`() =
        runTest {
            viewModel.effects.test {
                viewModel.onEvent(AboutEvent.OpenReleaseNotes)
                viewModel.onEvent(AboutEvent.OpenLatestRelease)

                assertEquals(
                    AboutEffect.OpenUrl("https://github.com/omar-sakhawat/purrsi-light/releases/tag/v1.2.3"),
                    awaitItem(),
                )
                assertEquals(
                    AboutEffect.OpenUrl("https://github.com/omar-sakhawat/purrsi-light/releases/latest"),
                    awaitItem(),
                )
            }
        }

    @Test
    fun `check for updates shows for a build installed from a file or GitHub`() {
        val fromFile = AboutViewModel(AppInfo(versionName = "1.2.3", installer = null))
        val fromBrowser = AboutViewModel(AppInfo(versionName = "1.2.3", installer = "com.android.chrome"))

        assertTrue(fromFile.uiState.value.showsCheckForUpdates)
        assertTrue(fromBrowser.uiState.value.showsCheckForUpdates)
    }

    @Test
    fun `check for updates hides for a build installed from Google Play, AppGallery or Galaxy Store`() {
        for (store in listOf("com.android.vending", "com.huawei.appmarket", "com.sec.android.app.samsungapps")) {
            val viewModel = AboutViewModel(AppInfo(versionName = "1.2.3", installer = store))

            assertFalse(viewModel.uiState.value.showsCheckForUpdates, store)
        }
    }
}
