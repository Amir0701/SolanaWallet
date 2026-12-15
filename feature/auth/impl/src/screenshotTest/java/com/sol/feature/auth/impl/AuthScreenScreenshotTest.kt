package com.sol.feature.auth.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.sol.feature.auth.impl.presentation.AuthScreenContent
import com.sol.feature.auth.impl.presentation.AuthScreenUiState
import com.sol.feature.auth.impl.presentation.MnemonicSavedDialog

class AuthScreenScreenshotTest {

    @PreviewTest
    @Preview(showBackground = true)
    @Composable
    fun AuthScreenScreenshotTest(){
        AuthScreenContent(
            state = AuthScreenUiState(importText = "Импортировать"),
            onIntent = {},
        )
    }

    @PreviewTest
    @Preview(showBackground = true)
    @Composable
    fun AuthModalSheet(){
        MnemonicSavedDialog(
            mnemonic = listOf("test, banana, apple"),
            onConfirm = {},
        )
    }
}
