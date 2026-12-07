package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bistrio.app.core.domain.time.BoliviaDate
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.home.presentation.viewmodel.HomeEffect
import com.bistrio.app.home.presentation.viewmodel.HomeEvent
import com.bistrio.app.home.presentation.viewmodel.HomeViewModel
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.model.isSoldOut
import com.bistrio.app.menu.domain.model.runningPromotion
import com.bistrio.app.menu.presentation.viewmodel.MenuEvent
import com.bistrio.app.menu.presentation.viewmodel.MenuViewModel
import com.bistrio.app.order.domain.model.maxOrderQuantity
import com.bistrio.app.order.presentation.screen.CartBar
import com.bistrio.app.order.presentation.screen.QuantityStepper
import com.bistrio.app.order.presentation.viewmodel.CartViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.guest_sign_in
import com.bistrio.app.resources.home_sign_out
import com.bistrio.app.resources.menu_empty_message
import com.bistrio.app.resources.menu_empty_title
import com.bistrio.app.resources.menu_promo_until
import com.bistrio.app.resources.menu_promotions_title
import com.bistrio.app.resources.menu_sold_out
import com.bistrio.app.resources.menu_my_orders
import com.bistrio.app.resources.menu_title
import com.bistrio.app.resources.order_add
import com.bistrio.app.core.presentation.CardsSkeleton
import com.bistrio.ds.components.BistrioCard
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.EmptyView
import com.bistrio.ds.components.PrimaryButton
import com.bistrio.app.core.presentation.CardImageHeight
import com.bistrio.app.core.presentation.ProductImage
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val PromotionCardWidth = 260.dp

internal class TopBarAction(val text: String, val onClick: () -> Unit)

@Composable
fun CustomerMenuScreen(
    onSignedOut: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenCategory: (String) -> Unit,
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
    MenuScreen(
        actions = listOf(
            TopBarAction(stringResource(Res.string.menu_my_orders), onOpenOrders),
            TopBarAction(stringResource(Res.string.home_sign_out)) { homeViewModel.onEvent(HomeEvent.OnSignOut) }
        ),
        onOpenCategory = onOpenCategory,
        bottomBar = { if (!cartState.cart.isEmpty) CartBar(cartState.cart, onOpenCart) }
    )
}

@Composable
fun GuestMenuScreen(onSignIn: () -> Unit, onOpenCategory: (String) -> Unit) {
    MenuScreen(
        actions = listOf(TopBarAction(stringResource(Res.string.guest_sign_in), onSignIn)),
        onOpenCategory = onOpenCategory
    )
}

@Composable
private fun MenuScreen(
    actions: List<TopBarAction>,
    onOpenCategory: (String) -> Unit,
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
                loading = { CardsSkeleton(count = 6, lines = 2) },
                isEmpty = { it.isEmpty() },
                empty = {
                    EmptyView(
                        title = stringResource(Res.string.menu_empty_title),
                        message = stringResource(Res.string.menu_empty_message)
                    )
                }
            ) { sections -> MenuHome(sections, onOpenCategory) }
        }
    }
}

@Composable
internal fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
}

@Composable
internal fun PromotionCarousel(products: List<Product>, now: Long, onClick: (Product) -> Unit) {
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
internal fun MenuProductCard(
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
