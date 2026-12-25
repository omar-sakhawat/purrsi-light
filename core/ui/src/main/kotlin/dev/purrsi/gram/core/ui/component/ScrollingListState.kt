package dev.purrsi.gram.core.ui.component

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable

/**
 * The state of a long list that the user flings through, the chat list and the conversation (`docs/PERFORMANCE.md`
 * §4). Since Compose 1.13 the prefetching comes from the list's own `cacheWindow` (a [androidx.compose.foundation.lazy
 * .layout.LazyLayoutCacheWindow], whose default prefetches a clamped share of the viewport ahead and keeps nothing
 * behind it); pass `cacheWindow =` on the `LazyColumn` when a list of tall rows needs a wider window. Saved like
 * [rememberLazyListState].
 */
@Composable
fun rememberScrollingListState(
    initialFirstVisibleItemIndex: Int = 0,
    initialFirstVisibleItemScrollOffset: Int = 0,
): LazyListState =
    rememberLazyListState(
        initialFirstVisibleItemIndex = initialFirstVisibleItemIndex,
        initialFirstVisibleItemScrollOffset = initialFirstVisibleItemScrollOffset,
    )

/**
 * A [rememberScrollingListState] made outside composition, at [firstVisibleItemIndex] scrolled
 * [firstVisibleItemScrollOffset] past it: for a list whose holder keeps its state, such as each chat folder's (not
 * saved by itself).
 */
fun scrollingListState(
    firstVisibleItemIndex: Int = 0,
    firstVisibleItemScrollOffset: Int = 0,
): LazyListState = LazyListState(firstVisibleItemIndex, firstVisibleItemScrollOffset)
