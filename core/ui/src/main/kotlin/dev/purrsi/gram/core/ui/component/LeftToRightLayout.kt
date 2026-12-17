package dev.purrsi.gram.core.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

/**
 * Keeps interface chrome in English's physical left-to-right order without forcing the text itself LTR. Text styles
 * that use `TextDirection.Content` continue to render right-to-left when their content is Persian or Arabic.
 */
@Composable
fun LeftToRightLayout(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr, content = content)
}
