package com.bistrio.app.menu.presentation.screen

import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.guest_sign_in
import com.bistrio.app.resources.home_sign_out
import com.bistrio.app.resources.menu_empty_message
import com.bistrio.app.resources.menu_empty_title
import com.bistrio.app.resources.menu_promo_until
import com.bistrio.app.resources.menu_promotions_title
import com.bistrio.app.resources.menu_sold_out
import com.bistrio.app.resources.menu_title
import com.bistrio.app.resources.menu_uncategorized
import com.bistrio.ds.components.BistrioCard
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.EmptyView
import com.bistrio.ds.theme.BistrioTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val PromotionCardWidth = 260.dp

@Composable
fun CustomerMenuScreen(onSignedOut: () -> Unit, homeViewModel: HomeViewModel = koinViewModel()) {
    LaunchedEffect(Unit) {
        homeViewModel.effect.collect { effect ->
            when (effect) {
                HomeEffect.SignedOut -> onSignedOut()
            }
        }
    }
    MenuScreen(
        actionText = stringResource(Res.string.home_sign_out),
        onAction = { homeViewModel.onEvent(HomeEvent.OnSignOut) }
    )
}

@Composable
fun GuestMenuScreen(onSignIn: () -> Unit) {
    MenuScreen(actionText = stringResource(Res.string.guest_sign_in), onAction = onSignIn)
}

@Composable
private fun MenuScreen(actionText: String, onAction: () -> Unit, viewModel: MenuViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    Scaffold(
        topBar = {
            BistrioTopBar(
                title = stringResource(Res.string.menu_title),
                actions = {
                    TextButton(
                        onClick = onAction,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) { Text(actionText) }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            ViewStateContent(
                state = state.sections,
                onRetry = { viewModel.onEvent(MenuEvent.OnRetry) },
                isEmpty = { it.isEmpty() },
                empty = {
                    EmptyView(
                        title = stringResource(Res.string.menu_empty_title),
                        message = stringResource(Res.string.menu_empty_message)
                    )
                }
            ) { sections -> MenuContent(sections) }
        }
    }
}

@Composable
private fun MenuContent(sections: List<MenuSection>) {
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
                    is MenuRow.Item -> MenuProductCard(row.product, now)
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
private fun MenuProductCard(product: Product, now: Long) {
    val spacing = BistrioTheme.spacing
    BistrioCard(Modifier.fillMaxWidth()) {
        Text(product.name, style = MaterialTheme.typography.titleMedium)
        if (product.description.isNotBlank()) {
            Text(product.description, style = MaterialTheme.typography.bodyMedium)
        }
        ProductPrice(product, now, Modifier.padding(top = spacing.small))
        if (product.isSoldOut) SoldOutLabel(Modifier.padding(top = spacing.small))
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
