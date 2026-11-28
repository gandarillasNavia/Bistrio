package com.bistrio.app.config.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import com.bistrio.app.config.domain.model.UpdateStatus
import com.bistrio.app.config.presentation.viewmodel.AppUpdateEvent
import com.bistrio.app.config.presentation.viewmodel.AppUpdateViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.update_action
import com.bistrio.app.resources.update_later
import com.bistrio.app.resources.update_recommended_message
import com.bistrio.app.resources.update_recommended_title
import com.bistrio.app.resources.update_required_message
import com.bistrio.app.resources.update_required_title
import com.bistrio.ds.components.PrimaryButton
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppUpdateGate(
    viewModel: AppUpdateViewModel = koinViewModel(),
    content: @Composable () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val uriHandler = LocalUriHandler.current
    val openStore = { if (state.updateUrl.isNotBlank()) uriHandler.openUri(state.updateUrl) }

    when {
        state.checking -> CheckingScreen()
        state.status == UpdateStatus.REQUIRED -> UpdateRequiredScreen(onUpdate = openStore)
        else -> {
            content()
            if (state.status == UpdateStatus.RECOMMENDED && !state.recommendedDismissed) {
                UpdateRecommendedDialog(
                    onUpdate = openStore,
                    onLater = { viewModel.onEvent(AppUpdateEvent.OnDismissRecommended) }
                )
            }
        }
    }
}

@Composable
private fun CheckingScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) { CircularProgressIndicator() }
}

@Composable
private fun UpdateRequiredScreen(onUpdate: () -> Unit) {
    val spacing = BistrioTheme.spacing
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(spacing.extraLarge),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(Res.string.update_required_title), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(spacing.large))
        Text(stringResource(Res.string.update_required_message))
        Spacer(Modifier.height(spacing.extraLarge))
        PrimaryButton(text = stringResource(Res.string.update_action), onClick = onUpdate)
    }
}

@Composable
private fun UpdateRecommendedDialog(onUpdate: () -> Unit, onLater: () -> Unit) {
    AlertDialog(
        onDismissRequest = onLater,
        title = { Text(stringResource(Res.string.update_recommended_title)) },
        text = { Text(stringResource(Res.string.update_recommended_message)) },
        confirmButton = { TextButton(onClick = onUpdate) { Text(stringResource(Res.string.update_action)) } },
        dismissButton = { TextButton(onClick = onLater) { Text(stringResource(Res.string.update_later)) } }
    )
}
