package dev.purrsi.gram.core.ui.component

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The bottom of the window reserved for the compact navigation bar on top-level screens, as insets
 * (`docs/DESIGN_SYSTEM.md` §6–7). The shell draws the bar above the system navigation area; none where there is no
 * compact bar: the login flow, the navigation rail of larger windows. Screens pushed on top of a tab, which hide the
 * bar, do not read them: they stay the same whatever the destination, because changing this static local recomposes
 * every screen. A screen that hides the bar ([HideNavigationBar]) keeps these insets, as its own floating toolbar takes
 * the bar's place.
 */
val LocalNavigationBarInsets = staticCompositionLocalOf { WindowInsets(0, 0, 0, 0) }

/**
 * A `Scaffold`'s `contentWindowInsets` on a top-level screen: the system bars and the floating navigation bar, so the
 * inner padding keeps the end of scrolling content clear of the bar.
 */
@Composable
fun screenContentWindowInsets(): WindowInsets =
    ScaffoldDefaults.contentWindowInsets.union(LocalNavigationBarInsets.current)

/**
 * The bottom that a floating toolbar takes at the bottom of the window, placed as the floating navigation bar is
 * (`FloatingToolbarDefaults.ScreenOffset` above the system navigation bar): the system navigation bar, the toolbar and
 * the margin below it, and the same margin again above it, so the end of a list rests clear of the toolbar.
 */
@Composable
fun floatingToolbarInsets(): WindowInsets = floatingInsets(FloatingToolbarDefaults.ContainerSize)

/**
 * The bottom space reserved by the compact Material navigation bar: the system navigation bar plus the bar's
 * 80 dp container. Unlike the old floating pill, it is flush to the system navigation area.
 */
@Composable
fun floatingNavigationBarInsets(): WindowInsets =
    WindowInsets.navigationBars.add(WindowInsets(bottom = floatingNavigationBarHeight()))

/**
 * The compact Material navigation bar's container height (64 dp, as compact as the reference client's bar; owner
 * decision 2026-12-20). The adjacent circular action keeps its separate 56 dp `sizes.floatingNavigationBar` token.
 */
@Composable
fun floatingNavigationBarHeight(): Dp = 64.dp

/**
 * The system navigation bar, something [height] tall at `FloatingToolbarDefaults.ScreenOffset` above it, and as much
 * above.
 */
@Composable
private fun floatingInsets(height: Dp): WindowInsets =
    WindowInsets.navigationBars.add(
        WindowInsets(bottom = height + FloatingToolbarDefaults.ScreenOffset * 2),
    )
