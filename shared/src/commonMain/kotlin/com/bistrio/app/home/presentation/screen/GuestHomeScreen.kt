package com.bistrio.app.home.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.guest_login_required_cancel
import com.bistrio.app.resources.guest_login_required_confirm
import com.bistrio.app.resources.guest_login_required_message
import com.bistrio.app.resources.guest_login_required_title
import com.bistrio.app.resources.guest_message
import com.bistrio.app.resources.guest_order
import com.bistrio.app.resources.guest_sign_in
import com.bistrio.app.resources.guest_title
import com.bistrio.ds.components.PrimaryButton
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun GuestHomeScreen(onSignIn: () -> Unit) {
    var showSignInRequired by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(BistrioTheme.spacing.extraLarge),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(Res.string.guest_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(BistrioTheme.spacing.large))
        Text(stringResource(Res.string.guest_message))
        Spacer(Modifier.height(BistrioTheme.spacing.extraLarge))
        // Provisional.
        PrimaryButton(
            text = stringResource(Res.string.guest_order),
            onClick = { showSignInRequired = true }
        )
        TextButton(onClick = onSignIn) { Text(stringResource(Res.string.guest_sign_in)) }
    }

    if (showSignInRequired) {
        AlertDialog(
            onDismissRequest = { showSignInRequired = false },
            title = { Text(stringResource(Res.string.guest_login_required_title)) },
            text = { Text(stringResource(Res.string.guest_login_required_message)) },
            confirmButton = {
                TextButton(onClick = onSignIn) { Text(stringResource(Res.string.guest_login_required_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showSignInRequired = false }) {
                    Text(stringResource(Res.string.guest_login_required_cancel))
                }
            }
        )
    }
}
