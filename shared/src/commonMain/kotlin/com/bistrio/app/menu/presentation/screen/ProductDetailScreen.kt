package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.bistrio.app.core.presentation.CardImageHeight
import com.bistrio.app.core.presentation.ProductImage
import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.core.presentation.rememberNow
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.model.isSoldOut
import com.bistrio.app.menu.presentation.viewmodel.MenuEvent
import com.bistrio.app.menu.presentation.viewmodel.MenuViewModel
import com.bistrio.app.order.domain.model.maxOrderQuantity
import com.bistrio.app.order.presentation.screen.CartBar
import com.bistrio.app.order.presentation.screen.QuantityStepper
import com.bistrio.app.order.presentation.viewmodel.CartEvent
import com.bistrio.app.order.presentation.viewmodel.CartViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.guest_login_required_cancel
import com.bistrio.app.resources.guest_login_required_confirm
import com.bistrio.app.resources.guest_login_required_message
import com.bistrio.app.resources.guest_login_required_title
import com.bistrio.app.resources.menu_empty_message
import com.bistrio.app.resources.menu_empty_title
import com.bistrio.app.resources.menu_product_information
import com.bistrio.app.resources.nav_back
import com.bistrio.app.resources.order_add_to_order
import com.bistrio.ds.components.BistrioBackButton
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.EmptyView
import com.bistrio.ds.components.PrimaryButton
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CustomerProductScreen(
    productId: String,
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    cartViewModel: CartViewModel
) {
    val cartState by cartViewModel.state.collectAsState()
    ProductDetailScreen(
        productId = productId,
        onBack = onBack,
        quantity = { id -> cartState.cart.quantityOf(id) },
        onAdd = { cartViewModel.onEvent(CartEvent.OnAdd(it)) },
        onIncrement = { cartViewModel.onEvent(CartEvent.OnIncrement(it)) },
        onDecrement = { cartViewModel.onEvent(CartEvent.OnDecrement(it)) },
        bottomBar = { if (!cartState.cart.isEmpty) CartBar(cartState.cart, onOpenCart) }
    )
}

@Composable
fun GuestProductScreen(productId: String, onBack: () -> Unit, onSignIn: () -> Unit) {
    var showSignInRequired by rememberSaveable { mutableStateOf(false) }
    ProductDetailScreen(
        productId = productId,
        onBack = onBack,
        quantity = { 0 },
        onAdd = { showSignInRequired = true },
        onIncrement = {},
        onDecrement = {}
    )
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

@Composable
private fun ProductDetailScreen(
    productId: String,
    onBack: () -> Unit,
    quantity: (String) -> Int,
    onAdd: (Product) -> Unit,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    bottomBar: @Composable () -> Unit = {},
    viewModel: MenuViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val product = (state.sections as? ViewState.Success)
        ?.data?.flatMap { it.products }?.firstOrNull { it.id == productId }
    Scaffold(
        topBar = {
            BistrioTopBar(
                title = product?.name.orEmpty(),
                navigationIcon = { BistrioBackButton(onBack, stringResource(Res.string.nav_back)) }
            )
        },
        bottomBar = bottomBar
    ) { padding ->
        ViewStateContent(
            state = state.sections,
            onRetry = { viewModel.onEvent(MenuEvent.OnRetry) },
            modifier = Modifier.padding(padding),
            isEmpty = { sections -> sections.none { s -> s.products.any { it.id == productId } } },
            empty = {
                EmptyView(
                    title = stringResource(Res.string.menu_empty_title),
                    message = stringResource(Res.string.menu_empty_message),
                    modifier = Modifier.padding(padding)
                )
            }
        ) {
            if (product != null) {
                ProductDetail(
                    product = product,
                    quantity = quantity(product.id),
                    onAdd = { onAdd(product) },
                    onIncrement = { onIncrement(product.id) },
                    onDecrement = { onDecrement(product.id) },
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
internal fun ProductDetail(
    product: Product,
    quantity: Int,
    onAdd: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier
) {
    val now = rememberNow()
    val spacing = BistrioTheme.spacing
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(spacing.large),
        verticalArrangement = Arrangement.spacedBy(spacing.medium)
    ) {
        ProductImage(
            product.imageUrl.ifBlank { product.thumbnailUrl },
            product.name,
            Modifier.fillMaxWidth().height(CardImageHeight)
        )
        Text(
            stringResource(Res.string.menu_product_information),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() }
        )
        if (product.description.isNotBlank()) {
            Text(product.description, style = MaterialTheme.typography.bodyLarge)
        }
        ProductPrice(product, now)
        when {
            product.isSoldOut -> SoldOutLabel()
            quantity == 0 -> PrimaryButton(
                text = stringResource(Res.string.order_add_to_order),
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth()
            )
            else -> QuantityStepper(
                productName = product.name,
                quantity = quantity,
                canIncrease = quantity < product.maxOrderQuantity,
                onDecrement = onDecrement,
                onIncrement = onIncrement
            )
        }
    }
}
