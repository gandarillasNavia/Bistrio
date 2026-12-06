package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bistrio.app.core.domain.time.BoliviaDate
import com.bistrio.app.core.presentation.CardGridCells
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.core.presentation.rememberNow
import com.bistrio.app.home.presentation.viewmodel.HomeEffect
import com.bistrio.app.home.presentation.viewmodel.HomeEvent
import com.bistrio.app.home.presentation.viewmodel.HomeViewModel
import com.bistrio.app.menu.domain.model.MenuSection
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.model.isSoldOut
import com.bistrio.app.menu.domain.model.runningPromotion
import com.bistrio.app.menu.domain.model.runningPromotions
import com.bistrio.app.menu.presentation.viewmodel.MenuEvent
import com.bistrio.app.menu.presentation.viewmodel.MenuViewModel
import com.bistrio.app.order.domain.model.Cart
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
import com.bistrio.app.resources.guest_sign_in
import com.bistrio.app.resources.home_sign_out
import com.bistrio.app.resources.menu_empty_message
import com.bistrio.app.resources.menu_empty_title
import com.bistrio.app.resources.menu_promo_until
import com.bistrio.app.resources.menu_promotions_title
import com.bistrio.app.resources.menu_sold_out
import com.bistrio.app.resources.menu_my_orders
import com.bistrio.app.resources.menu_title
import com.bistrio.app.resources.menu_uncategorized
import com.bistrio.app.resources.order_add
import com.bistrio.app.core.presentation.CardsSkeleton
import com.bistrio.app.core.presentation.ChipsSkeleton
import com.bistrio.ds.components.BistrioCard
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.EmptyView
import com.bistrio.ds.components.PrimaryButton
import com.bistrio.app.core.presentation.CardImageHeight
import com.bistrio.app.core.presentation.ProductImage
import com.bistrio.ds.theme.BistrioTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val PromotionCardWidth = 260.dp

private class TopBarAction(val text: String, val onClick: () -> Unit)

private class OrderActions(
    val cart: Cart,
    val onAdd: (Product) -> Unit,
    val onIncrement: (String) -> Unit,
    val onDecrement: (String) -> Unit
)

@Composable
fun CustomerMenuScreen(
    onSignedOut: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrders: () -> Unit,
    cartViewModel: CartViewModel,
    homeViewModel: HomeViewModel = koinViewModel()
) {
    val cartState by cartViewModel.state.collectAsState()
    LaunchedEffect(Unit) {
        homeViewModel.effect.collect { effect ->
            when (effect) {
                HomeEffect.SignedOut -> onSignedOut()
            }
        }
    }
    val order = OrderActions(
        cart = cartState.cart,
        onAdd = { cartViewModel.onEvent(CartEvent.OnAdd(it)) },
        onIncrement = { cartViewModel.onEvent(CartEvent.OnIncrement(it)) },
        onDecrement = { cartViewModel.onEvent(CartEvent.OnDecrement(it)) }
    )
    MenuScreen(
        actions = listOf(
            TopBarAction(stringResource(Res.string.menu_my_orders), onOpenOrders),
            TopBarAction(stringResource(Res.string.home_sign_out)) { homeViewModel.onEvent(HomeEvent.OnSignOut) }
        ),
        order = order,
        bottomBar = { if (!order.cart.isEmpty) CartBar(order.cart, onOpenCart) }
    )
}

@Composable
fun GuestMenuScreen(onSignIn: () -> Unit) {
    var showSignInRequired by rememberSaveable { mutableStateOf(false) }
    MenuScreen(
        actions = listOf(TopBarAction(stringResource(Res.string.guest_sign_in), onSignIn)),
        order = OrderActions(Cart(), onAdd = { showSignInRequired = true }, onIncrement = {}, onDecrement = {})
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
private fun MenuScreen(
    actions: List<TopBarAction>,
    order: OrderActions,
    bottomBar: @Composable () -> Unit = {},
    viewModel: MenuViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    Scaffold(
        topBar = {
            BistrioTopBar(
                title = stringResource(Res.string.menu_title),
                actions = {
                    actions.forEach { action ->
                        TextButton(
                            onClick = action.onClick,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) { Text(action.text) }
                    }
                }
            )
        },
        bottomBar = bottomBar
    ) { padding ->
        Column(Modifier.padding(padding)) {
            ViewStateContent(
                state = state.sections,
                onRetry = { viewModel.onEvent(MenuEvent.OnRetry) },
                loading = { CardsSkeleton(header = { ChipsSkeleton() }) },
                isEmpty = { it.isEmpty() },
                empty = {
                    EmptyView(
                        title = stringResource(Res.string.menu_empty_title),
                        message = stringResource(Res.string.menu_empty_message)
                    )
                }
            ) { sections -> MenuContent(sections, order) }
        }
    }
}

@Composable
private fun MenuContent(sections: List<MenuSection>, order: OrderActions) {
    val now = rememberNow()
    val promotions = remember(sections, now) { sections.runningPromotions(now) }
    val layout = remember(sections, promotions) { menuLayout(sections, promotions) }
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val selected by remember(layout) {
        derivedStateOf { layout.headerIndexes.indexOfLast { it <= gridState.firstVisibleItemIndex } }
    }
    val uncategorized = stringResource(Res.string.menu_uncategorized)
    val scrollTo: (Int) -> Unit = { index -> scope.launch { gridState.animateScrollToItem(index) } }
    val spacing = BistrioTheme.spacing

    Column {
        CategoryChips(
            names = sections.map { it.category?.name ?: uncategorized },
            selected = selected,
            onSelect = { scrollTo(layout.headerIndexes[it]) }
        )
        LazyVerticalGrid(
            columns = CardGridCells,
            state = gridState,
            contentPadding = PaddingValues(spacing.large),
            verticalArrangement = Arrangement.spacedBy(spacing.medium),
            horizontalArrangement = Arrangement.spacedBy(spacing.medium)
        ) {
            items(
                items = layout.rows,
                key = { it.key },
                span = { row -> if (row is MenuRow.Item) GridItemSpan(1) else GridItemSpan(maxLineSpan) }
            ) { row ->
                when (row) {
                    is MenuRow.Promotions -> PromotionCarousel(
                        products = row.products,
                        now = now,
                        onClick = { product -> layout.sectionStartByProduct[product.id]?.let(scrollTo) }
                    )
                    is MenuRow.Header -> SectionTitle(row.category?.name ?: uncategorized)
                    is MenuRow.Item -> MenuProductCard(
                        product = row.product,
                        now = now,
                        quantity = order.cart.quantityOf(row.product.id),
                        onAdd = { order.onAdd(row.product) },
                        onIncrement = { order.onIncrement(row.product.id) },
                        onDecrement = { order.onDecrement(row.product.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChips(names: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val spacing = BistrioTheme.spacing
    LazyRow(
        contentPadding = PaddingValues(horizontal = spacing.large, vertical = spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
    ) {
        items(names.size) { index ->
            FilterChip(
                selected = index == selected,
                onClick = { onSelect(index) },
                label = { Text(names[index]) }
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
}

@Composable
private fun PromotionCarousel(products: List<Product>, now: Long, onClick: (Product) -> Unit) {
    val spacing = BistrioTheme.spacing
    val listState = rememberLazyListState()
    Column(verticalArrangement = Arrangement.spacedBy(spacing.medium)) {
        SectionTitle(stringResource(Res.string.menu_promotions_title))
        LazyRow(
            state = listState,
            flingBehavior = rememberSnapFlingBehavior(listState),
            horizontalArrangement = Arrangement.spacedBy(spacing.medium)
        ) {
            items(products, key = { it.id }) { product ->
                PromotionCard(product, now, onClick = { onClick(product) })
            }
        }
    }
}

@Composable
private fun PromotionCard(product: Product, now: Long, onClick: () -> Unit) {
    val promotion = product.runningPromotion(now) ?: return
    val spacing = BistrioTheme.spacing
    BistrioCard(Modifier.width(PromotionCardWidth), onClick = onClick) {
        Surface(
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = MaterialTheme.shapes.small
        ) {
            Text(
                "-${promotion.discountPct}%",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = spacing.medium, vertical = spacing.small)
            )
        }
        ProductImage(product.thumbnailUrl, product.name, Modifier.fillMaxWidth().height(CardImageHeight))
        Text(
            product.name,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = spacing.medium)
        )
        ProductPrice(product, now)
        Text(
            stringResource(Res.string.menu_promo_until, BoliviaDate.format(promotion.to)),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MenuProductCard(
    product: Product,
    now: Long,
    quantity: Int,
    onAdd: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    val spacing = BistrioTheme.spacing
    BistrioCard(Modifier.fillMaxWidth()) {
        ProductImage(product.thumbnailUrl, product.name, Modifier.fillMaxWidth().height(CardImageHeight))
        Text(product.name, style = MaterialTheme.typography.titleMedium)
        if (product.description.isNotBlank()) {
            Text(product.description, style = MaterialTheme.typography.bodyMedium)
        }
        ProductPrice(product, now, Modifier.padding(top = spacing.small))
        when {
            product.isSoldOut -> SoldOutLabel(Modifier.padding(top = spacing.small))
            quantity == 0 -> PrimaryButton(
                text = stringResource(Res.string.order_add),
                onClick = onAdd,
                modifier = Modifier.padding(top = spacing.small)
            )
            else -> QuantityStepper(
                productName = product.name,
                quantity = quantity,
                canIncrease = quantity < product.maxOrderQuantity,
                onDecrement = onDecrement,
                onIncrement = onIncrement,
                modifier = Modifier.padding(top = spacing.small)
            )
        }
    }
}

@Composable
private fun SoldOutLabel(modifier: Modifier = Modifier) {
    val colors = BistrioTheme.statusColors.voided
    val spacing = BistrioTheme.spacing
    Surface(
        color = colors.container,
        contentColor = colors.content,
        shape = MaterialTheme.shapes.small,
        modifier = modifier
    ) {
        Text(
            stringResource(Res.string.menu_sold_out),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = spacing.medium, vertical = spacing.small)
        )
    }
}
