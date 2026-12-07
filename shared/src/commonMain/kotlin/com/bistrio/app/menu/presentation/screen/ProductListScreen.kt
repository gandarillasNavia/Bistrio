package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import com.bistrio.app.menu.domain.model.currentPrice
import com.bistrio.app.core.domain.time.BoliviaDate
import com.bistrio.app.core.domain.time.currentTimeMillis
import com.bistrio.app.core.presentation.LocalIsOnline
import com.bistrio.app.core.presentation.UiError
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.model.Promotion
import com.bistrio.app.menu.domain.model.PromotionStatus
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
import com.bistrio.app.core.presentation.CardsSkeleton
import com.bistrio.ds.components.BistrioBackButton
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.EmptyView
import com.bistrio.app.core.presentation.ProductImage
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
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            val addLabel = stringResource(Res.string.products_add)
            FloatingActionButton(
                onClick = { viewModel.onEvent(ProductListEvent.OnAddClick) },
                modifier = Modifier.semantics { contentDescription = addLabel }
            ) { Text("+", style = MaterialTheme.typography.headlineMedium) }
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            ViewStateContent(
                state = state.products,
                onRetry = { viewModel.onEvent(ProductListEvent.OnRetry) },
                loading = { CardsSkeleton(count = 6, lines = 3) },
                isEmpty = { it.isEmpty() },
                empty = {
                    EmptyView(
                        title = stringResource(Res.string.products_empty_title),
                        message = stringResource(Res.string.products_empty_message)
                    )
                }
            ) { products ->
                ProductList(products, state.categoryNames, now, viewModel::onEvent, promotionViewModel::onEvent)
            }
        }
    }

    state.pendingDeactivation?.let { DeactivateDialog(viewModel::onEvent) }
    promotionState.dialog?.let { PromotionDialog(it, promotionViewModel::onEvent) }
}

@Composable
private fun ProductList(
    products: List<Product>,
    categoryNames: Map<String, String>,
    now: Long,
    onEvent: (ProductListEvent) -> Unit,
    onPromotionEvent: (PromotionEvent) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(bottom = FabClearance)) {
        items(products, key = { it.id }) { product ->
            ProductRow(product, categoryNames[product.categoryId], now, onEvent, onPromotionEvent)
            HorizontalDivider()
        }
    }
}

@Composable
private fun ProductRow(
    product: Product,
    categoryName: String?,
    now: Long,
    onEvent: (ProductListEvent) -> Unit,
    onPromotionEvent: (PromotionEvent) -> Unit
) {
    val online = LocalIsOnline.current
    val spacing = BistrioTheme.spacing
    Column(
        Modifier.fillMaxWidth().padding(horizontal = spacing.large, vertical = spacing.medium),
        verticalArrangement = Arrangement.spacedBy(spacing.small)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductImage(product.thumbnailUrl, null, Modifier.size(RowImageSize))
            Column(Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium)
                val price = product.currentPrice(now).format()
                Text(
                    if (categoryName != null) "$price · $categoryName" else price,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                PromotionLabel(product.promotion, now)
                if (!product.active) {
                    Text(
                        stringResource(Res.string.products_inactive_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            TextButton(onClick = { onEvent(ProductListEvent.OnEditClick(product)) }) {
                Text(stringResource(Res.string.products_edit))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
            TextButton(onClick = { onPromotionEvent(PromotionEvent.OnOpen(product)) }) {
                Text(stringResource(Res.string.promotion_button))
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

private val RowImageSize = 56.dp
private val FabClearance = 88.dp
