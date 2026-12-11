package com.bistrio.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.bistrio.app.auth.domain.repository.AuthRepository
import com.bistrio.app.auth.domain.usecase.SignInUseCase
import com.bistrio.app.auth.presentation.screen.LoginScreen
import com.bistrio.app.auth.presentation.viewmodel.LoginViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.login_email
import com.bistrio.app.resources.login_error_empty_fields
import com.bistrio.app.resources.login_password
import com.bistrio.app.resources.login_submit
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LoginScreenUiTest {
    @get:Rule
    val rule = createComposeRule()

    private class FakeAuthRepository : AuthRepository {
        var calls = 0
        override suspend fun signIn(email: String, password: String): Result<Unit> {
            calls++
            return Result.success(Unit)
        }
    }

    @Test
    fun emptyFieldsShowTheErrorAndDoNotCallTheRepository() {
        val repository = FakeAuthRepository()
        rule.setContent { LoginScreen(viewModel = LoginViewModel(SignInUseCase(repository))) }

        rule.clickable(text(Res.string.login_submit)).performClick()

        rule.onNodeWithText(text(Res.string.login_error_empty_fields)).assertIsDisplayed()
        assertEquals(0, repository.calls)
    }

    @Test
    fun validCredentialsSignInAndLeaveTheScreen() {
        val repository = FakeAuthRepository()
        var signedIn = false
        rule.setContent {
            LoginScreen(
                viewModel = LoginViewModel(SignInUseCase(repository)),
                onSignedIn = { signedIn = true }
            )
        }

        rule.onNodeWithText(text(Res.string.login_email)).performTextInput("cliente@bistrio.test")
        rule.onNodeWithText(text(Res.string.login_password)).performTextInput("secreto123")
        rule.clickable(text(Res.string.login_submit)).performClick()
        rule.waitUntil(timeoutMillis = 5_000) { signedIn }

        assertEquals(1, repository.calls)
    }
}
