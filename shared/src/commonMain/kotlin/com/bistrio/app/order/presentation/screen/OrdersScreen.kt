package com.bistrio.app.order.presentation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.bistrio.app.core.domain.time.BoliviaDate
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.presentation.viewmodel.OrdersEvent
import com.bistrio.app.order.presentation.viewmodel.OrdersViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.nav_back
import com.bistrio.app.resources.order_items_count
import com.bistrio.app.resources.order_placed_on
import com.bistrio.app.resources.orders_empty_message
import com.bistrio.app.resources.orders_empty_title
import com.bistrio.app.resources.orders_title
import com.bistrio.app.core.presentation.CardsSkeleton
import com.bistrio.ds.components.BistrioBackButton
import com.bistrio.ds.components.BistrioCard
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.EmptyView
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun OrdersScreen(
    onBack: () -> Unit,
    onOpenOrder: (String) -> Unit,
    viewModel: OrdersViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val spacing = BistrioTheme.spacing
    Scaffold(
        topBar = {
            BistrioTopBar(
                title = stringResource(Res.string.orders_title),
                navigationIcon = { BistrioBackButton(onBack, stringResource(Res.string.nav_back)) }
            )
        }
    ) { padding ->
        ViewStateContent(
            state = state.orders,
            onRetry = { viewModel.onEvent(OrdersEvent.OnRetry) },
            modifier = Modifier.padding(padding),
            loading = { CardsSkeleton(Modifier.padding(padding), count = 4, lines = 3) },
            isEmpty = { it.isEmpty() },
            empty = {
                EmptyView(
                    title = stringResource(Res.string.orders_empty_title),
                    message = stringResource(Res.string.orders_empty_message),
                    modifier = Modifier.padding(padding)
                )
            }
        ) { orders ->
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(spacing.large),
                verticalArrangement = Arrangement.spacedBy(spacing.medium)
            ) {
                items(orders, key = { it.id }) { order -> OrderCard(order, onClick = { onOpenOrder(order.id) }) }
            }
        }
    }
}

@Composable
private fun OrderCard(order: Order, onClick: () -> Unit) {
    BistrioCard(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(order.status.label(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(order.total.format(), style = MaterialTheme.typography.titleMedium)
        }
        Text(
            stringResource(Res.string.order_placed_on, BoliviaDate.format(order.createdAt)),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            stringResource(Res.string.order_items_count, order.items.sumOf { it.quantity }),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
