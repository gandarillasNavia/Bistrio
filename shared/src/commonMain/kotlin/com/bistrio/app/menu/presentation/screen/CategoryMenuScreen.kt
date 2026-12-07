package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.bistrio.app.core.presentation.CardsSkeleton
import com.bistrio.app.core.presentation.ProductImage
import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.core.presentation.rememberNow
import com.bistrio.app.menu.domain.model.MenuSection
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.model.currentPrice
import com.bistrio.app.menu.domain.model.isSoldOut
import com.bistrio.app.menu.presentation.viewmodel.MenuEvent
import com.bistrio.app.menu.presentation.viewmodel.MenuViewModel
import com.bistrio.app.order.presentation.screen.CartBar
import com.bistrio.app.order.presentation.viewmodel.CartViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.menu_available
import com.bistrio.app.resources.menu_empty_message
import com.bistrio.app.resources.menu_empty_title
import com.bistrio.app.resources.menu_sold_out
import com.bistrio.app.resources.menu_uncategorized
import com.bistrio.app.resources.nav_back
import com.bistrio.ds.components.BistrioBackButton
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.EmptyView
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val RowImageSize = 56.dp

@Composable
fun CustomerCategoryScreen(
    categoryId: String,
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenProduct: (String) -> Unit,
    cartViewModel: CartViewModel
) {
    val cartState by cartViewModel.state.collectAsState()
    CategoryMenuScreen(
        categoryId = categoryId,
        onBack = onBack,
        onOpenProduct = onOpenProduct,
        bottomBar = { if (!cartState.cart.isEmpty) CartBar(cartState.cart, onOpenCart) }
    )
}

@Composable
fun GuestCategoryScreen(categoryId: String, onBack: () -> Unit, onOpenProduct: (String) -> Unit) {
    CategoryMenuScreen(categoryId = categoryId, onBack = onBack, onOpenProduct = onOpenProduct)
}

@Composable
private fun CategoryMenuScreen(
    categoryId: String,
    onBack: () -> Unit,
    onOpenProduct: (String) -> Unit,
    bottomBar: @Composable () -> Unit = {},
    viewModel: MenuViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val uncategorized = stringResource(Res.string.menu_uncategorized)
    val title = (state.sections as? ViewState.Success)
        ?.data?.firstOrNull { it.routeKey() == categoryId }?.category?.name ?: uncategorized
    Scaffold(
        topBar = {
            BistrioTopBar(
                title = title.uppercase(),
                navigationIcon = { BistrioBackButton(onBack, stringResource(Res.string.nav_back)) }
            )
        },
        bottomBar = bottomBar
    ) { padding ->
        ViewStateContent(
            state = state.sections,
            onRetry = { viewModel.onEvent(MenuEvent.OnRetry) },
            modifier = Modifier.padding(padding),
            loading = { CardsSkeleton(Modifier.padding(padding), count = 6, lines = 2) },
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
                ?.let { CategoryProducts(it, uncategorized, onOpenProduct, Modifier.padding(padding)) }
        }
    }
}

@Composable
private fun CategoryProducts(
    section: MenuSection,
    uncategorized: String,
    onOpenProduct: (String) -> Unit,
    modifier: Modifier
) {
    val now = rememberNow()
    val categoryName = section.category?.name ?: uncategorized
    LazyColumn(modifier, contentPadding = PaddingValues(vertical = BistrioTheme.spacing.small)) {
        items(section.products, key = { it.id }) { product ->
            MenuProductRow(product, categoryName, now, onClick = { onOpenProduct(product.id) })
            HorizontalDivider()
        }
    }
}

@Composable
private fun MenuProductRow(product: Product, categoryName: String, now: Long, onClick: () -> Unit) {
    val spacing = BistrioTheme.spacing
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = spacing.large, vertical = spacing.medium),
        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProductImage(product.thumbnailUrl, null, Modifier.size(RowImageSize))
        Column(Modifier.weight(1f)) {
            Text(product.name, style = MaterialTheme.typography.titleMedium)
            Text(
                "${product.currentPrice(now).format()} · $categoryName",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (product.isSoldOut) {
            Text(stringResource(Res.string.menu_sold_out), style = MaterialTheme.typography.labelLarge)
        } else {
            Text(
                stringResource(Res.string.menu_available),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
