package com.bistrio.app.order.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.bistrio.app.core.domain.time.BoliviaDate
import com.bistrio.app.core.presentation.CardGridCells
import com.bistrio.app.core.presentation.LocalIsOnline
import com.bistrio.app.core.presentation.UiError
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.model.OrderStatus
import com.bistrio.app.order.domain.model.STAFF_BOARD_STATUSES
import com.bistrio.app.order.presentation.viewmodel.StaffOrdersEffect
import com.bistrio.app.order.presentation.viewmodel.StaffOrdersEvent
import com.bistrio.app.order.presentation.viewmodel.StaffOrdersViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.nav_back
import com.bistrio.app.resources.order_placed_on
import com.bistrio.app.resources.staff_orders_action_deliver
import com.bistrio.app.resources.staff_orders_action_ready
import com.bistrio.app.resources.staff_orders_action_start
import com.bistrio.app.resources.staff_orders_empty_message
import com.bistrio.app.resources.staff_orders_empty_title
import com.bistrio.app.resources.staff_orders_item
import com.bistrio.app.resources.staff_orders_phone
import com.bistrio.app.resources.staff_orders_section
import com.bistrio.app.resources.staff_orders_stale
import com.bistrio.app.resources.staff_orders_title
import com.bistrio.app.resources.state_error_generic
import com.bistrio.app.resources.state_error_offline
import com.bistrio.app.resources.tracking_note
import com.bistrio.app.core.presentation.CardsSkeleton
import com.bistrio.ds.components.BistrioBackButton
import com.bistrio.ds.components.BistrioCard
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.EmptyView
import com.bistrio.ds.components.PrimaryButton
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun StaffOrdersScreen(onBack: () -> Unit, viewModel: StaffOrdersViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val offlineMessage = stringResource(Res.string.state_error_offline)
    val genericMessage = stringResource(Res.string.state_error_generic)
    val staleMessage = stringResource(Res.string.staff_orders_stale)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is StaffOrdersEffect.ShowError ->
                    snackbar.showSnackbar(if (effect.error == UiError.OFFLINE) offlineMessage else genericMessage)
                StaffOrdersEffect.OrderAlreadyChanged -> snackbar.showSnackbar(staleMessage)
            }
        }
    }

    Scaffold(
        topBar = {
            BistrioTopBar(
                title = stringResource(Res.string.staff_orders_title),
                navigationIcon = { BistrioBackButton(onBack, stringResource(Res.string.nav_back)) }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        ViewStateContent(
            state = state.orders,
            onRetry = { viewModel.onEvent(StaffOrdersEvent.OnRetry) },
            modifier = Modifier.padding(padding),
            loading = { CardsSkeleton(Modifier.padding(padding), count = 4, lines = 5) },
            isEmpty = { it.isEmpty() },
            empty = {
                EmptyView(
                    title = stringResource(Res.string.staff_orders_empty_title),
                    message = stringResource(Res.string.staff_orders_empty_message),
                    modifier = Modifier.padding(padding)
                )
            }
        ) { orders ->
            StaffOrdersGrid(orders, state.updatingIds, viewModel::onEvent, Modifier.padding(padding))
        }
    }
}

@Composable
private fun StaffOrdersGrid(
    orders: List<Order>,
    updatingIds: Set<String>,
    onEvent: (StaffOrdersEvent) -> Unit,
    modifier: Modifier
) {
    val spacing = BistrioTheme.spacing
    val byStatus = orders.groupBy { it.status }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val status = STAFF_BOARD_STATUSES[selected]
    val group = byStatus[status].orEmpty()
    Column(modifier) {
        TabRow(selectedTabIndex = selected) {
            STAFF_BOARD_STATUSES.forEachIndexed { index, tabStatus ->
                Tab(
                    selected = index == selected,
                    onClick = { selected = index },
                    text = {
                        Text(
                            stringResource(
                                Res.string.staff_orders_section,
                                tabStatus.label(),
                                byStatus[tabStatus].orEmpty().size
                            )
                        )
                    }
                )
            }
        }
        if (group.isEmpty()) {
            EmptyView(
                title = stringResource(Res.string.staff_orders_empty_title),
                message = stringResource(Res.string.staff_orders_empty_message)
            )
        } else {
            LazyVerticalGrid(
                columns = CardGridCells,
                contentPadding = PaddingValues(spacing.large),
                verticalArrangement = Arrangement.spacedBy(spacing.medium),
                horizontalArrangement = Arrangement.spacedBy(spacing.medium)
            ) {
                items(group, key = { it.id }) { order ->
                    StaffOrderCard(order, order.id in updatingIds, onEvent)
                }
            }
        }
    }
}

@Composable
private fun StaffOrderCard(order: Order, updating: Boolean, onEvent: (StaffOrdersEvent) -> Unit) {
    BistrioCard(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(order.customerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(order.total.format(), style = MaterialTheme.typography.titleMedium)
        }
        order.customerPhone?.takeIf { it.isNotBlank() }?.let {
            Text(stringResource(Res.string.staff_orders_phone, it), style = MaterialTheme.typography.bodyMedium)
        }
        Text(
            stringResource(Res.string.order_placed_on, BoliviaDate.format(order.createdAt)),
            style = MaterialTheme.typography.bodyMedium
        )
        order.items.forEach { item ->
            Text(
                stringResource(Res.string.staff_orders_item, item.quantity, item.name),
                style = MaterialTheme.typography.bodyLarge
            )
        }
        if (order.note.isNotBlank()) {
            Text(stringResource(Res.string.tracking_note, order.note), style = MaterialTheme.typography.bodyMedium)
        }
        PrimaryButton(
            text = stringResource(order.status.actionText()),
            onClick = { onEvent(StaffOrdersEvent.OnAdvance(order)) },
            enabled = LocalIsOnline.current && !updating
        )
    }
}

private fun OrderStatus.actionText() = when (this) {
    OrderStatus.CONFIRMED -> Res.string.staff_orders_action_start
    OrderStatus.IN_PREPARATION -> Res.string.staff_orders_action_ready
    else -> Res.string.staff_orders_action_deliver
}
