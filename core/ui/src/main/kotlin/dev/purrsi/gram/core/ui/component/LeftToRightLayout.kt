package dev.purrsi.gram.core.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

/**
 * Keeps interface chrome in English's physical left-to-right order without forcing the text itself LTR. Text styles
 * that use `TextDirection.Content` continue to render right-to-left when their content is Persian or Arabic. The
 * [modifier] sizes the wrapped [content], which fills it.
 */
@Composable
fun LeftToRightLayout(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr, content = content)
    }
}
