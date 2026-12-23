package dev.purrsi.gram.feature.chat.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import dev.purrsi.gram.core.navigation.KeptDeletedRoute
import dev.purrsi.gram.feature.chat.ui.kept.KeptDeletedRoute as KeptDeletedScreenRoute

/**
 * Adds the kept deleted messages page, [KeptDeletedRoute] (the owner's 2026-12-23 free-Premium decision), to the
 * graph: pushed above Settings › Purrsi Premium through [dev.purrsi.gram.core.ui.component.LocalKeptDeletedLauncher],
 * with the shared axis on X. [onBack] leaves it.
 */
fun NavGraphBuilder.keptDeletedScreen(onBack: () -> Unit) {
    composable<KeptDeletedRoute> { KeptDeletedScreenRoute(onBack = onBack) }
}

/** Pushes the kept deleted messages page, unless it is shown already. */
fun NavController.navigateToKeptDeleted() {
    navigate(KeptDeletedRoute) { launchSingleTop = true }
}
