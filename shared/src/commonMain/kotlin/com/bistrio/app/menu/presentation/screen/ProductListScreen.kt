package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.bistrio.app.core.presentation.CardGridCells
import com.bistrio.app.core.presentation.LocalIsOnline
import com.bistrio.app.core.presentation.UiError
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.presentation.viewmodel.ProductListEffect
import com.bistrio.app.menu.presentation.viewmodel.ProductListEvent
import com.bistrio.app.menu.presentation.viewmodel.ProductListViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.nav_back
import com.bistrio.app.resources.products_add
import com.bistrio.app.resources.products_cancel
import com.bistrio.app.resources.products_deactivate
import com.bistrio.app.resources.products_deactivate_confirm
import com.bistrio.app.resources.products_deactivate_message
import com.bistrio.app.resources.products_deactivate_title
import com.bistrio.app.resources.products_edit
import com.bistrio.app.resources.products_empty_message
import com.bistrio.app.resources.products_empty_title
import com.bistrio.app.resources.products_inactive_label
import com.bistrio.app.resources.products_reactivate
import com.bistrio.app.resources.products_title
import com.bistrio.app.resources.state_error_generic
import com.bistrio.app.resources.state_error_offline
import com.bistrio.ds.components.BistrioCard
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.EmptyView
import com.bistrio.ds.components.PrimaryButton
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProductListScreen(
    onBack: () -> Unit,
    onOpenForm: (String?) -> Unit,
    viewModel: ProductListViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val offlineMessage = stringResource(Res.string.state_error_offline)
    val genericMessage = stringResource(Res.string.state_error_generic)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ProductListEffect.NavigateToForm -> onOpenForm(effect.productId)
                is ProductListEffect.ShowError ->
                    snackbar.showSnackbar(if (effect.error == UiError.OFFLINE) offlineMessage else genericMessage)
            }
        }
    }

    Scaffold(
        topBar = {
            BistrioTopBar(
                title = stringResource(Res.string.products_title),
                navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(Res.string.nav_back)) } }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            PrimaryButton(
                text = stringResource(Res.string.products_add),
                onClick = { viewModel.onEvent(ProductListEvent.OnAddClick) },
                modifier = Modifier.padding(BistrioTheme.spacing.large)
            )
            ViewStateContent(
                state = state.products,
                onRetry = { viewModel.onEvent(ProductListEvent.OnRetry) },
                isEmpty = { it.isEmpty() },
                empty = {
                    EmptyView(
                        title = stringResource(Res.string.products_empty_title),
                        message = stringResource(Res.string.products_empty_message)
                    )
                }
            ) { products ->
                ProductGrid(products, state.categoryNames, viewModel::onEvent)
            }
        }
    }

    state.pendingDeactivation?.let { DeactivateDialog(viewModel::onEvent) }
}

@Composable
private fun ProductGrid(
    products: List<Product>,
    categoryNames: Map<String, String>,
    onEvent: (ProductListEvent) -> Unit
) {
    val spacing = BistrioTheme.spacing
    LazyVerticalGrid(
        columns = CardGridCells,
        contentPadding = PaddingValues(spacing.large),
        verticalArrangement = Arrangement.spacedBy(spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
    ) {
        items(products, key = { it.id }) { product -> ProductCard(product, categoryNames[product.categoryId], onEvent) }
    }
}

@Composable
private fun ProductCard(product: Product, categoryName: String?, onEvent: (ProductListEvent) -> Unit) {
    val online = LocalIsOnline.current
    BistrioCard(Modifier.fillMaxWidth()) {
        Text(product.name, style = MaterialTheme.typography.titleMedium)
        Text(product.price.format(), style = MaterialTheme.typography.bodyLarge)
        if (categoryName != null) {
            Text(
                categoryName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (product.description.isNotBlank()) {
            Text(
                product.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = DESCRIPTION_MAX_LINES
            )
        }
        if (!product.active) {
            Text(
                stringResource(Res.string.products_inactive_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error
            )
        }
        TextButton(onClick = { onEvent(ProductListEvent.OnEditClick(product)) }) {
            Text(stringResource(Res.string.products_edit))
        }
        if (product.active) {
            TextButton(onClick = { onEvent(ProductListEvent.OnDeactivateClick(product)) }, enabled = online) {
                Text(stringResource(Res.string.products_deactivate))
            }
        } else {
            TextButton(onClick = { onEvent(ProductListEvent.OnReactivateClick(product)) }, enabled = online) {
                Text(stringResource(Res.string.products_reactivate))
            }
        }
    }
}

@Composable
private fun DeactivateDialog(onEvent: (ProductListEvent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onEvent(ProductListEvent.OnDeactivateDismiss) },
        title = { Text(stringResource(Res.string.products_deactivate_title)) },
        text = { Text(stringResource(Res.string.products_deactivate_message)) },
        confirmButton = {
            TextButton(onClick = { onEvent(ProductListEvent.OnDeactivateConfirm) }) {
                Text(stringResource(Res.string.products_deactivate_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = { onEvent(ProductListEvent.OnDeactivateDismiss) }) {
                Text(stringResource(Res.string.products_cancel))
            }
        }
    )
}

private const val DESCRIPTION_MAX_LINES = 3
