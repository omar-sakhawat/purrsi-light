package dev.purrsi.gram.feature.scanner

import androidx.compose.runtime.Composable
import dev.purrsi.gram.core.common.result.DomainError
import dev.purrsi.gram.core.ui.preview.PurrsiPreview
import dev.purrsi.gram.core.ui.preview.PurrsiPreviews

@PurrsiPreviews
@Composable
private fun QrScannerRationalePreview() {
    PurrsiPreview { QrScannerScreen(QrScannerUiState(ScanPurpose.Any, CameraAccess.Rationale()), {}, {}) }
}

@PurrsiPreviews
@Composable
private fun QrScannerDeniedPreview() {
    PurrsiPreview { QrScannerScreen(QrScannerUiState(ScanPurpose.Any, CameraAccess.Rationale(true)), {}, {}) }
}

@PurrsiPreviews
@Composable
private fun QrScannerNoCameraPreview() {
    PurrsiPreview { QrScannerScreen(QrScannerUiState(ScanPurpose.Any, CameraAccess.NoCamera), {}, {}) }
}

@PurrsiPreviews
@Composable
private fun QrScannerScanningPreview() {
    PurrsiPreview {
        QrScannerScreen(QrScannerUiState(ScanPurpose.DeviceLogin, CameraAccess.Granted), {}, {}, viewfinder = {})
    }
}

@PurrsiPreviews
@Composable
private fun QrScannerNotTelegramPreview() {
    PurrsiPreview {
        QrScannerScreen(
            QrScannerUiState(
                ScanPurpose.Any,
                CameraAccess.Granted,
                result = ScanResult.NotTelegramLink("https://example.com/menu?table=12"),
            ),
            {},
            {},
            viewfinder = {},
        )
    }
}

@PurrsiPreviews
@Composable
private fun QrScannerFailedPreview() {
    PurrsiPreview {
        QrScannerScreen(
            QrScannerUiState(ScanPurpose.Any, CameraAccess.Granted, result = ScanResult.Failed(DomainError.Network)),
            {},
            {},
            viewfinder = {},
        )
    }
}
