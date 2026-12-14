package dev.purrsi.gram.feature.chats.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import dev.purrsi.gram.core.navigation.AddMembersRoute
import dev.purrsi.gram.feature.chats.ui.create.AddMembersScreen

/**
 * Adds adding people to a group or channel (`REQUIREMENTS.md` FR-P3), [AddMembersRoute], to the graph: [onBack] leaves
 * it without adding, [onDone] once the people were added, so the page below reads its members again.
 */
fun NavGraphBuilder.addMembersScreen(
    onBack: () -> Unit,
    onDone: () -> Unit,
) {
    composable<AddMembersRoute> { entry ->
        AddMembersScreen(isChannel = entry.toRoute<AddMembersRoute>().isChannel, onBack = onBack, onDone = onDone)
    }
}
