package dev.purrsi.gram.feature.settings.ui.passkeys

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

@PurrsiPreviews
@Composable
private fun PasskeysScreenPreview() {
    PurrsiPreview {
        PasskeysScreen(
            state = PasskeysPreviewStates.content,
            canAdd = true,
            onEvent = {},
            onOpen = {},
            onBack = {},
        )
    }
}

@PurrsiPreviews
@Composable
private fun PasskeysScreenRemovingPreview() {
    PurrsiPreview {
        PasskeysScreen(
            state = PasskeysPreviewStates.removing,
            canAdd = true,
            onEvent = {},
            onOpen = {},
            onBack = {},
        )
    }
}

@PurrsiPreviews
@Composable
private fun PasskeysScreenAddingPreview() {
    PurrsiPreview {
        PasskeysScreen(
            state = PasskeysPreviewStates.adding,
            canAdd = true,
            onEvent = {},
            onOpen = {},
            onBack = {},
        )
    }
}

@PurrsiPreviews
@Composable
private fun PasskeysScreenDialogPreview() {
    PurrsiPreview {
        PasskeysScreen(
            state = PasskeysPreviewStates.dialog,
            canAdd = true,
            onEvent = {},
            onOpen = {},
            onBack = {},
        )
    }
}

@PurrsiPreviews
@Composable
private fun PasskeysScreenEmptyPreview() {
    PurrsiPreview {
        PasskeysScreen(
            state = PasskeysPreviewStates.empty,
            canAdd = true,
            onEvent = {},
            onOpen = {},
            onBack = {},
        )
    }
}

@PurrsiPreviews
@Composable
private fun PasskeysScreenOldAndroidPreview() {
    PurrsiPreview {
        PasskeysScreen(
            state = PasskeysPreviewStates.content,
            canAdd = false,
            onEvent = {},
            onOpen = {},
            onBack = {},
        )
    }
}

@PurrsiPreviews
@Composable
private fun PasskeysScreenLoadingPreview() {
    PurrsiPreview {
        PasskeysScreen(
            state = PasskeysPreviewStates.loading,
            canAdd = true,
            onEvent = {},
            onOpen = {},
            onBack = {},
        )
    }
}

@PurrsiPreviews
@Composable
private fun PasskeysScreenErrorPreview() {
    PurrsiPreview {
        PasskeysScreen(
            state = PasskeysPreviewStates.error,
            canAdd = true,
            onEvent = {},
            onOpen = {},
            onBack = {},
        )
    }
}
