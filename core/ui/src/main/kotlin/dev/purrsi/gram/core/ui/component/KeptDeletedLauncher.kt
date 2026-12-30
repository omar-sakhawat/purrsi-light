package dev.purrsi.gram.core.ui.component

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Opens the kept deleted messages page (`:feature:chat`, the owner's 2026-12-23 free-Premium decision) from
 * Settings › Purrsi Premium, which cannot depend on it — exactly as [LocalBookmarksLauncher] opens Bookmarks.
 * Settings shows its row only where the app provides one. Null in previews and tests.
 */
val LocalKeptDeletedLauncher = staticCompositionLocalOf<(() -> Unit)?> { null }
