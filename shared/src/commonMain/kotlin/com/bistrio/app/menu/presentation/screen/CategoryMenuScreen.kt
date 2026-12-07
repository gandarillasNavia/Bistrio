package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bistrio.app.core.presentation.CardGridCells
import com.bistrio.app.core.presentation.CardsSkeleton
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.core.presentation.rememberNow
import com.bistrio.app.menu.domain.model.CategoryIconKey
import com.bistrio.app.menu.domain.model.MenuSection
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.presentation.icons.CategoryIcon
import com.bistrio.app.menu.presentation.viewmodel.MenuEvent
import com.bistrio.app.menu.presentation.viewmodel.MenuViewModel
import com.bistrio.app.order.domain.model.Cart
import com.bistrio.app.order.presentation.screen.CartBar
import com.bistrio.app.order.presentation.viewmodel.CartEvent
import com.bistrio.app.order.presentation.viewmodel.CartViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.guest_login_required_cancel
import com.bistrio.app.resources.guest_login_required_confirm
import com.bistrio.app.resources.guest_login_required_message
import com.bistrio.app.resources.guest_login_required_title
import com.bistrio.app.resources.menu_empty_message
import com.bistrio.app.resources.menu_empty_title
import com.bistrio.app.resources.menu_title
import com.bistrio.app.resources.menu_uncategorized
import com.bistrio.app.resources.nav_back
import com.bistrio.ds.components.BistrioBackButton
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.EmptyView
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val HeaderIconSize = 40.dp

internal class OrderActions(
    val cart: Cart,
    val onAdd: (Product) -> Unit,
    val onIncrement: (String) -> Unit,
    val onDecrement: (String) -> Unit
)

@Composable
fun CustomerCategoryScreen(
    categoryId: String,
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    cartViewModel: CartViewModel
) {
    val cartState by cartViewModel.state.collectAsState()
    val order = OrderActions(
        cart = cartState.cart,
        onAdd = { cartViewModel.onEvent(CartEvent.OnAdd(it)) },
        onIncrement = { cartViewModel.onEvent(CartEvent.OnIncrement(it)) },
        onDecrement = { cartViewModel.onEvent(CartEvent.OnDecrement(it)) }
    )
    CategoryMenuScreen(
        categoryId = categoryId,
        onBack = onBack,
        order = order,
        bottomBar = { if (!order.cart.isEmpty) CartBar(order.cart, onOpenCart) }
    )
}

@Composable
fun GuestCategoryScreen(categoryId: String, onBack: () -> Unit, onSignIn: () -> Unit) {
    var showSignInRequired by rememberSaveable { mutableStateOf(false) }
    CategoryMenuScreen(
        categoryId = categoryId,
        onBack = onBack,
        order = OrderActions(Cart(), onAdd = { showSignInRequired = true }, onIncrement = {}, onDecrement = {})
    )
    if (showSignInRequired) GuestSignInDialog(onSignIn = onSignIn, onDismiss = { showSignInRequired = false })
}

@Composable
private fun GuestSignInDialog(onSignIn: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.guest_login_required_title)) },
        text = { Text(stringResource(Res.string.guest_login_required_message)) },
        confirmButton = {
            TextButton(onClick = onSignIn) { Text(stringResource(Res.string.guest_login_required_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(Res.string.guest_login_required_cancel)) }
        }
    )
}

@Composable
private fun CategoryMenuScreen(
    categoryId: String,
    onBack: () -> Unit,
    order: OrderActions,
    bottomBar: @Composable () -> Unit = {},
    viewModel: MenuViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    Scaffold(
        topBar = {
            BistrioTopBar(
                title = stringResource(Res.string.menu_title),
                navigationIcon = { BistrioBackButton(onBack, stringResource(Res.string.nav_back)) }
            )
        },
        bottomBar = bottomBar
    ) { padding ->
        ViewStateContent(
            state = state.sections,
            onRetry = { viewModel.onEvent(MenuEvent.OnRetry) },
            modifier = Modifier.padding(padding),
            loading = { CardsSkeleton(Modifier.padding(padding), count = 4, lines = 4) },
            isEmpty = { sections -> sections.none { it.routeKey() == categoryId } },
            empty = {
                EmptyView(
                    title = stringResource(Res.string.menu_empty_title),
                    message = stringResource(Res.string.menu_empty_message),
                    modifier = Modifier.padding(padding)
                )
            }
        ) { sections ->
            sections.firstOrNull { it.routeKey() == categoryId }
                ?.let { CategoryProducts(it, order, Modifier.padding(padding)) }
        }
    }
}

@Composable
private fun CategoryProducts(section: MenuSection, order: OrderActions, modifier: Modifier) {
    val now = rememberNow()
    val spacing = BistrioTheme.spacing
    val name = section.category?.name ?: stringResource(Res.string.menu_uncategorized)
    LazyVerticalGrid(
        columns = CardGridCells,
        modifier = modifier,
        contentPadding = PaddingValues(spacing.large),
        verticalArrangement = Arrangement.spacedBy(spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
    ) {
        item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryIcon(section.category?.iconKey ?: CategoryIconKey.OTHER, size = HeaderIconSize)
                SectionTitle(name)
            }
        }
        items(section.products, key = { it.id }) { product ->
            MenuProductCard(
                product = product,
                now = now,
                quantity = order.cart.quantityOf(product.id),
                onAdd = { order.onAdd(product) },
                onIncrement = { order.onIncrement(product.id) },
                onDecrement = { order.onDecrement(product.id) }
            )
        }
    }
}
