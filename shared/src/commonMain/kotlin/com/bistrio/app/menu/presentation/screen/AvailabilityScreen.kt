package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.bistrio.app.core.presentation.CardGridCells
import com.bistrio.app.core.presentation.LocalIsOnline
import com.bistrio.app.core.presentation.UiError
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.menu.domain.model.MenuSection
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.presentation.viewmodel.AvailabilityEffect
import com.bistrio.app.menu.presentation.viewmodel.AvailabilityEvent
import com.bistrio.app.menu.presentation.viewmodel.AvailabilityViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.availability_available
import com.bistrio.app.resources.availability_empty_message
import com.bistrio.app.resources.availability_empty_title
import com.bistrio.app.resources.availability_sold_out
import com.bistrio.app.resources.availability_title
import com.bistrio.app.resources.availability_uncategorized
import com.bistrio.app.resources.nav_back
import com.bistrio.app.resources.state_error_generic
import com.bistrio.app.resources.state_error_offline
import com.bistrio.ds.components.BistrioCard
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.EmptyView
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AvailabilityScreen(
    onBack: () -> Unit,
    viewModel: AvailabilityViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val offlineMessage = stringResource(Res.string.state_error_offline)
    val genericMessage = stringResource(Res.string.state_error_generic)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is AvailabilityEffect.ShowError ->
                    snackbar.showSnackbar(if (effect.error == UiError.OFFLINE) offlineMessage else genericMessage)
            }
        }
    }

    Scaffold(
        topBar = {
            BistrioTopBar(
                title = stringResource(Res.string.availability_title),
                navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(Res.string.nav_back)) } }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        ViewStateContent(
            state = state.sections,
            onRetry = { viewModel.onEvent(AvailabilityEvent.OnRetry) },
            isEmpty = { it.isEmpty() },
            empty = {
                EmptyView(
                    title = stringResource(Res.string.availability_empty_title),
                    message = stringResource(Res.string.availability_empty_message)
                )
            },
            modifier = Modifier.padding(padding)
        ) { sections ->
            AvailabilityGrid(sections, state.updatingIds, viewModel::onEvent, Modifier.padding(padding))
        }
    }
}

@Composable
private fun AvailabilityGrid(
    sections: List<MenuSection>,
    updatingIds: Set<String>,
    onEvent: (AvailabilityEvent) -> Unit,
    modifier: Modifier
) {
    val spacing = BistrioTheme.spacing
    LazyVerticalGrid(
        columns = CardGridCells,
        modifier = modifier,
        contentPadding = PaddingValues(spacing.large),
        verticalArrangement = Arrangement.spacedBy(spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
    ) {
        sections.forEach { section ->
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    section.category?.name ?: stringResource(Res.string.availability_uncategorized),
                    style = MaterialTheme.typography.titleLarge
                )
            }
            items(section.products, key = { it.id }) { product ->
                AvailabilityCard(product, product.id in updatingIds, onEvent)
            }
        }
    }
}

@Composable
private fun AvailabilityCard(product: Product, updating: Boolean, onEvent: (AvailabilityEvent) -> Unit) {
    BistrioCard(Modifier.fillMaxWidth()) {
        Text(product.name, style = MaterialTheme.typography.titleMedium)
        Text(product.price.format(), style = MaterialTheme.typography.bodyMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val label = if (product.available) Res.string.availability_available else Res.string.availability_sold_out
            Text(stringResource(label), style = MaterialTheme.typography.labelLarge)
            Switch(
                checked = product.available,
                onCheckedChange = { onEvent(AvailabilityEvent.OnToggle(product.id, it)) },
                enabled = LocalIsOnline.current && !updating
            )
        }
    }
}
