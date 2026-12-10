package com.sol.feature.receive.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.sol.feature.receive.impl.presentation.ReceiveScreenContent
import com.sol.feature.receive.impl.presentation.ReceiveScreenUiState

class ReceiveScreenScreenshotTest {

    @PreviewTest
    @Preview(showBackground = true)
    @Composable
    fun ReceiveScreenPreviewTest() {
        ReceiveScreenContent(
            state = ReceiveScreenUiState(publicKey = "7xKXtg2CW87d97TXJSDpbD5jBkheTqA83TZRuJosgAsU"),
            onBack = {},
            onCopy = {},
        )
    }

    @PreviewTest
    @Preview(showBackground = true)
    @Composable
    fun ReceiveScreenEmptyKeyPreviewTest() {
        ReceiveScreenContent(
            state = ReceiveScreenUiState(publicKey = ""),
            onBack = {},
            onCopy = {},
        )
    }
}
