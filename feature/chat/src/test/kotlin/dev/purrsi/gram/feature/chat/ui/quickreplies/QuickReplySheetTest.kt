package dev.purrsi.gram.feature.chat.ui.quickreplies

import androidx.activity.ComponentActivity
import androidx.compose.material3.Surface
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.purrsi.gram.core.domain.model.QuickReply
import dev.purrsi.gram.core.testing.assertAccessible
import dev.purrsi.gram.core.ui.theme.PurrsiTheme
import dev.purrsi.gram.feature.chat.ui.COMPACT
import dev.purrsi.gram.feature.chat.ui.ComponentActivityRegistration
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Picking is accessible and returns exact local text through the insertion-only callback. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = COMPACT)
class QuickReplySheetTest {
    @get:Rule(order = 0)
    val componentActivity = ComponentActivityRegistration()

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `a pick returns exact text`() {
        val text = "  First line\nsecond line  "
        val inserted = mutableListOf<String>()
        composeRule.setContent {
            PurrsiTheme(dynamicColor = false) {
                Surface {
                    QuickReplySheetContent(
                        replies = persistentListOf(QuickReply(1, text)),
                        onInsert = { inserted += it },
                    )
                }
            }
        }

        composeRule.onNodeWithText(text).performClick()

        assertEquals(listOf(text), inserted)
        composeRule.assertAccessible()
    }
}
