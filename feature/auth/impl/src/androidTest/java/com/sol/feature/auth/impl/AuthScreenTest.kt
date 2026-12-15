package com.sol.feature.auth.impl

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.sol.feature.auth.impl.presentation.AuthError
import com.sol.feature.auth.impl.presentation.AuthIntent
import com.sol.feature.auth.impl.presentation.AuthScreen
import com.sol.feature.auth.impl.presentation.AuthScreenUiState
import com.sol.feature.auth.impl.presentation.AuthViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AuthScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private fun fakeViewModel(
        state: AuthScreenUiState = AuthScreenUiState(),
        authenticated: kotlinx.coroutines.flow.Flow<Unit> = flowOf(),
    ): AuthViewModel = mockk<AuthViewModel>(relaxed = true).also { viewModel ->
        every { viewModel.state } returns MutableStateFlow(state)
        every { viewModel.authenticated } returns authenticated
    }

    @Test
    fun authScreen_displaysOnboardingContent() {
        composeTestRule.setContent {
            AuthScreen(onAuthenticated = {}, onShowMessage = {}, viewModel = fakeViewModel())
        }

        val context = composeTestRule.activity
        composeTestRule.onNodeWithText(context.getString(R.string.auth_welcome_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.auth_welcome_subtitle)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.auth_create_wallet)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.auth_import_action)).assertIsDisplayed()
    }

    @Test
    fun authScreen_clickingCreate_invokesCreateWallet() {
        val viewModel = fakeViewModel()
        composeTestRule.setContent {
            AuthScreen(onAuthenticated = {}, onShowMessage = {}, viewModel = viewModel)
        }

        composeTestRule
            .onNodeWithText(composeTestRule.activity.getString(R.string.auth_create_wallet))
            .performClick()

        verify { viewModel.onIntent(AuthIntent.CreateWallet) }
    }

    @Test
    fun authScreen_typingImportText_invokesOnImportTextChange() {
        val viewModel = fakeViewModel(state = AuthScreenUiState(importText = "seed words here"))
        composeTestRule.setContent {
            AuthScreen(onAuthenticated = {}, onShowMessage = {}, viewModel = viewModel)
        }

        composeTestRule
            .onNodeWithText("seed words here")
            .performTextInput("more")

        verify { viewModel.onIntent(any<AuthIntent.ChangeImportText>()) }
    }

    @Test
    fun authScreen_clickingImport_invokesImportWallet() {
        val viewModel = fakeViewModel()
        composeTestRule.setContent {
            AuthScreen(onAuthenticated = {}, onShowMessage = {}, viewModel = viewModel)
        }

        composeTestRule
            .onNodeWithText(composeTestRule.activity.getString(R.string.auth_import_action))
            .performClick()

        verify { viewModel.onIntent(AuthIntent.ImportWallet) }
    }

    @Test
    fun authScreen_invalidMnemonicError_showsMessageAndClearsError() {
        val viewModel = fakeViewModel(state = AuthScreenUiState(error = AuthError.InvalidMnemonic))
        var shownMessage: String? = null
        composeTestRule.setContent {
            AuthScreen(onAuthenticated = {}, onShowMessage = { shownMessage = it }, viewModel = viewModel)
        }

        composeTestRule.waitForIdle()

        assertEquals(
            composeTestRule.activity.getString(R.string.auth_error_invalid_mnemonic),
            shownMessage,
        )
        verify { viewModel.onIntent(AuthIntent.ClearError) }
    }

    @Test
    fun authScreen_plainError_showsRawMessage() {
        val viewModel = fakeViewModel(state = AuthScreenUiState(error = AuthError.Plain("boom")))
        var shownMessage: String? = null
        composeTestRule.setContent {
            AuthScreen(onAuthenticated = {}, onShowMessage = { shownMessage = it }, viewModel = viewModel)
        }

        composeTestRule.waitForIdle()

        assertEquals("boom", shownMessage)
    }

    @Test
    fun authScreen_withMnemonic_showsDialogAndConfirms() {
        val viewModel = fakeViewModel(
            state = AuthScreenUiState(mnemonic = listOf("alpha", "bravo", "charlie")),
        )
        composeTestRule.setContent {
            AuthScreen(onAuthenticated = {}, onShowMessage = {}, viewModel = viewModel)
        }

        val context = composeTestRule.activity
        composeTestRule.onNodeWithText(context.getString(R.string.auth_mnemonic_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.auth_mnemonic_body)).assertIsDisplayed()
        composeTestRule.onNodeWithText("alpha bravo charlie").assertIsDisplayed()

        composeTestRule
            .onNodeWithText(context.getString(R.string.auth_mnemonic_confirm))
            .performClick()

        verify { viewModel.onIntent(AuthIntent.ConfirmMnemonicSaved) }
    }

    @Test
    fun authScreen_authenticatedEmission_invokesOnAuthenticated() {
        var authenticated = false
        composeTestRule.setContent {
            AuthScreen(
                onAuthenticated = { authenticated = true },
                onShowMessage = {},
                viewModel = fakeViewModel(authenticated = flowOf(Unit)),
            )
        }

        composeTestRule.waitForIdle()

        assertTrue(authenticated)
    }
}
