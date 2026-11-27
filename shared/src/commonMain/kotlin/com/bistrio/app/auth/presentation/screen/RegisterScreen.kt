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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.VisualTransformation
import com.bistrio.app.auth.domain.model.RegisterError
import com.bistrio.app.auth.presentation.viewmodel.RegisterViewModel
import com.bistrio.app.auth.presentation.viewmodel.RegisterEffect
import com.bistrio.app.auth.presentation.viewmodel.RegisterEvent
import com.bistrio.app.core.presentation.LocalIsOnline
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.register_confirm_password
import com.bistrio.app.resources.register_email
import com.bistrio.app.resources.register_error_email
import com.bistrio.app.resources.register_error_email_in_use
import com.bistrio.app.resources.register_error_mismatch
import com.bistrio.app.resources.register_error_name
import com.bistrio.app.resources.register_error_phone
import com.bistrio.app.resources.register_error_unavailable
import com.bistrio.app.resources.register_error_weak_password
import com.bistrio.app.resources.register_name
import com.bistrio.app.resources.register_password
import com.bistrio.app.resources.register_phone
import com.bistrio.app.resources.register_submit
import com.bistrio.app.resources.register_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    viewModel: RegisterViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                RegisterEffect.Registered -> onRegistered()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(Res.string.register_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))
        Field(state.name, Res.string.register_name) { viewModel.onEvent(RegisterEvent.OnNameChange(it)) }
        Field(state.phone, Res.string.register_phone, KeyboardType.Phone) {
            viewModel.onEvent(RegisterEvent.OnPhoneChange(it))
        }
        Field(state.email, Res.string.register_email, KeyboardType.Email) {
            viewModel.onEvent(RegisterEvent.OnEmailChange(it))
        }
        Field(state.password, Res.string.register_password, KeyboardType.Password, secret = true) {
            viewModel.onEvent(RegisterEvent.OnPasswordChange(it))
        }
        Field(state.confirmation, Res.string.register_confirm_password, KeyboardType.Password, secret = true) {
            viewModel.onEvent(RegisterEvent.OnConfirmationChange(it))
        }
        state.error?.let { error ->
            Text(errorText(error), color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(12.dp))
        }
        Button(
            onClick = { viewModel.onEvent(RegisterEvent.OnSubmit) },
            enabled = !state.loading && LocalIsOnline.current,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.loading) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(Res.string.register_submit))
            }
        }
    }
}

@Composable
private fun Field(
    value: String,
    label: org.jetbrains.compose.resources.StringResource,
    keyboardType: KeyboardType = KeyboardType.Text,
    secret: Boolean = false,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(stringResource(label)) },
        singleLine = true,
        visualTransformation = if (secret) PasswordVisualTransformation()
        else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
    )
}

@Composable
private fun errorText(error: RegisterError): String = stringResource(
    when (error) {
        RegisterError.EMPTY_NAME -> Res.string.register_error_name
        RegisterError.INVALID_PHONE -> Res.string.register_error_phone
        RegisterError.INVALID_EMAIL -> Res.string.register_error_email
        RegisterError.WEAK_PASSWORD -> Res.string.register_error_weak_password
        RegisterError.PASSWORDS_DONT_MATCH -> Res.string.register_error_mismatch
        RegisterError.EMAIL_IN_USE -> Res.string.register_error_email_in_use
        RegisterError.UNAVAILABLE -> Res.string.register_error_unavailable
    }
)
