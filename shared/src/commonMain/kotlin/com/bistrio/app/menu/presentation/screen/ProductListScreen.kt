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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.bistrio.app.core.domain.time.BoliviaDate
import com.bistrio.app.core.domain.time.currentTimeMillis
import com.bistrio.app.core.presentation.CardGridCells
import com.bistrio.app.core.presentation.LocalIsOnline
import com.bistrio.app.core.presentation.UiError
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.model.Promotion
import com.bistrio.app.menu.domain.model.PromotionStatus
import com.bistrio.app.menu.domain.model.currentPrice
import com.bistrio.app.menu.presentation.viewmodel.PromotionEffect
import com.bistrio.app.menu.presentation.viewmodel.PromotionEvent
import com.bistrio.app.menu.presentation.viewmodel.PromotionViewModel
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
import com.bistrio.app.resources.promotion_button
import com.bistrio.app.resources.promotion_label_expired
import com.bistrio.app.resources.promotion_label_paused
import com.bistrio.app.resources.promotion_label_running
import com.bistrio.app.resources.promotion_label_scheduled
import com.bistrio.app.resources.state_error_generic
import com.bistrio.app.resources.state_error_offline
import com.bistrio.ds.components.BistrioBackButton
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
    viewModel: ProductListViewModel = koinViewModel(),
    promotionViewModel: PromotionViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val promotionState by promotionViewModel.state.collectAsState()
    val now = remember { currentTimeMillis() }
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

    LaunchedEffect(Unit) {
        promotionViewModel.effect.collect { effect ->
            when (effect) {
                is PromotionEffect.ShowError ->
                    snackbar.showSnackbar(if (effect.error == UiError.OFFLINE) offlineMessage else genericMessage)
            }
        }
    }

    Scaffold(
        topBar = {
            BistrioTopBar(
                title = stringResource(Res.string.products_title),
                navigationIcon = {
                    BistrioBackButton(onBack, stringResource(Res.string.nav_back))
                }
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
                ProductGrid(products, state.categoryNames, now, viewModel::onEvent, promotionViewModel::onEvent)
            }
        }
    }

    state.pendingDeactivation?.let { DeactivateDialog(viewModel::onEvent) }
    promotionState.dialog?.let { PromotionDialog(it, promotionViewModel::onEvent) }
}

@Composable
private fun ProductGrid(
    products: List<Product>,
    categoryNames: Map<String, String>,
    now: Long,
    onEvent: (ProductListEvent) -> Unit,
    onPromotionEvent: (PromotionEvent) -> Unit
) {
    val spacing = BistrioTheme.spacing
    LazyVerticalGrid(
        columns = CardGridCells,
        contentPadding = PaddingValues(spacing.large),
        verticalArrangement = Arrangement.spacedBy(spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
    ) {
        items(products, key = { it.id }) { product ->
            ProductCard(product, categoryNames[product.categoryId], now, onEvent, onPromotionEvent)
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    categoryName: String?,
    now: Long,
    onEvent: (ProductListEvent) -> Unit,
    onPromotionEvent: (PromotionEvent) -> Unit
) {
    val online = LocalIsOnline.current
    BistrioCard(Modifier.fillMaxWidth()) {
        Text(product.name, style = MaterialTheme.typography.titleMedium)
        PriceLine(product, now)
        PromotionLabel(product.promotion, now)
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
        TextButton(onClick = { onPromotionEvent(PromotionEvent.OnOpen(product)) }) {
            Text(stringResource(Res.string.promotion_button))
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
private fun PriceLine(product: Product, now: Long) {
    val current = product.currentPrice(now)
    if (current == product.price) {
        Text(product.price.format(), style = MaterialTheme.typography.bodyLarge)
    } else {
        Column {
            Text(
                product.price.format(),
                style = MaterialTheme.typography.bodyMedium,
                textDecoration = TextDecoration.LineThrough,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                current.format(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun PromotionLabel(promotion: Promotion?, now: Long) {
    if (promotion == null) return
    val discount = "-${promotion.discountPct}%"
    val label = when (promotion.statusAt(now)) {
        PromotionStatus.RUNNING ->
            stringResource(Res.string.promotion_label_running, discount, BoliviaDate.format(promotion.to))
        PromotionStatus.PAUSED -> stringResource(Res.string.promotion_label_paused, discount)
        PromotionStatus.SCHEDULED ->
            stringResource(Res.string.promotion_label_scheduled, discount, BoliviaDate.format(promotion.from))
        PromotionStatus.EXPIRED -> stringResource(Res.string.promotion_label_expired, discount)
    }
    Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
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
