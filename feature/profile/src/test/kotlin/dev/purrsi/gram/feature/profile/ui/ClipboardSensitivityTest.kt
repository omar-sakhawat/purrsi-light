package dev.purrsi.gram.feature.profile.ui

import android.content.ClipboardManager
import android.os.Build
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** The profile copy helper must hide private text from the system clipboard preview. */
@RunWith(RobolectricTestRunner::class)
class ClipboardSensitivityTest {
    @Test
    @Config(sdk = [Build.VERSION_CODES.S_V2])
    fun `copied text is marked sensitive before Android 13`() = assertSensitiveCopy()

    @Test
    @Config(sdk = [Build.VERSION_CODES.TIRAMISU])
    fun `copied text is marked sensitive on Android 13`() = assertSensitiveCopy()

    private fun assertSensitiveCopy() {
        val context = RuntimeEnvironment.getApplication()

        context.copyPlainText("private profile")

        val clip = context.getSystemService(ClipboardManager::class.java).primaryClip
        assertEquals("private profile", clip?.getItemAt(0)?.text)
        assertTrue(clip?.description?.extras?.getBoolean(SENSITIVE_KEY) == true)
    }

    private companion object {
        const val SENSITIVE_KEY = "android.content.extra.IS_SENSITIVE"
    }
}
