package com.bistrio.app.core.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.bistrio.app.core.presentation.viewmodel.ConnectivityViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.offline_banner
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ConnectivityGate(
    viewModel: ConnectivityViewModel = koinViewModel(),
    content: @Composable () -> Unit
) {
    val state by viewModel.state.collectAsState()

    CompositionLocalProvider(LocalIsOnline provides state.isOnline) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (!state.isOnline) OfflineBanner()
            Box(modifier = Modifier.weight(1f)) { content() }
        }
    }
}

@Composable
private fun OfflineBanner() {
    val status = BistrioTheme.statusColors.voided
    val spacing = BistrioTheme.spacing
    Text(
        text = stringResource(Res.string.offline_banner),
        color = status.content,
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .fillMaxWidth()
            .background(status.container)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(vertical = spacing.medium, horizontal = spacing.large)
    )
}
