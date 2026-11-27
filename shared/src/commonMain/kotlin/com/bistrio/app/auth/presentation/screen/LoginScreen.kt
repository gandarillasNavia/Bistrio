package com.bistrio.app.auth.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.bistrio.app.auth.domain.model.LoginError
import com.bistrio.app.auth.presentation.viewmodel.LoginEffect
import com.bistrio.app.auth.presentation.viewmodel.LoginEvent
import com.bistrio.app.auth.presentation.viewmodel.LoginViewModel
import com.bistrio.app.core.presentation.LocalIsOnline
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.login_create_account
import com.bistrio.app.resources.login_email
import com.bistrio.app.resources.login_error_empty_fields
import com.bistrio.app.resources.login_error_invalid_credentials
import com.bistrio.app.resources.login_error_no_role
import com.bistrio.app.resources.login_error_unavailable
import com.bistrio.app.resources.login_guest
import com.bistrio.app.resources.login_password
import com.bistrio.app.resources.login_submit
import com.bistrio.app.resources.login_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = koinViewModel(),
    onSignedIn: () -> Unit = {},
    onRegister: () -> Unit = {},
    onGuest: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                LoginEffect.SignedIn -> onSignedIn()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(Res.string.login_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = state.email,
            onValueChange = { viewModel.onEvent(LoginEvent.OnEmailChange(it)) },
            label = { Text(stringResource(Res.string.login_email)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = state.password,
            onValueChange = { viewModel.onEvent(LoginEvent.OnPasswordChange(it)) },
            label = { Text(stringResource(Res.string.login_password)) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        state.error?.let { error ->
            Spacer(Modifier.height(12.dp))
            Text(errorText(error), color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { viewModel.onEvent(LoginEvent.OnSigIn) },
            enabled = !state.loading && LocalIsOnline.current,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.loading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(Res.string.login_submit))
            }
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onRegister) { Text(stringResource(Res.string.login_create_account)) }
        TextButton(onClick = onGuest) { Text(stringResource(Res.string.login_guest)) }
    }
}

@Composable
private fun errorText(error: LoginError): String = stringResource(
    when (error) {
        LoginError.EMPTY_FIELDS -> Res.string.login_error_empty_fields
        LoginError.INVALID_CREDENTIALS -> Res.string.login_error_invalid_credentials
        LoginError.UNAVAILABLE -> Res.string.login_error_unavailable
        LoginError.NO_ROLE -> Res.string.login_error_no_role
    }
)
