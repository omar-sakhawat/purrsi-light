package dev.purrsi.gram.core.ui.text

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

/**
 * A count in the digits of the language the app runs in: "۱۵" for Persian, "15" for English, ungrouped like every
 * `%d` in the strings. An [Int]'s toString is always Latin, which mixes the scripts in a Persian UI — a reaction
 * badge counted "15" beside the Persian "+۲".
 */
@Composable
fun localizedCount(count: Int): String =
    String.format(LocalConfiguration.current.locales[0], "%d", count)
