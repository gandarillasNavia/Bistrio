package com.bistrio.app.order.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bistrio.app.core.domain.time.BoliviaDate
import com.bistrio.app.core.presentation.LocalIsOnline
import com.bistrio.app.core.presentation.ViewStateContent
import com.bistrio.app.order.domain.model.ORDER_PROGRESS
import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.model.OrderStatus
import com.bistrio.app.order.domain.model.progressIndex
import com.bistrio.app.order.presentation.viewmodel.OrderTrackingEvent
import com.bistrio.app.order.presentation.viewmodel.OrderTrackingViewModel
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.nav_back
import com.bistrio.app.resources.order_placed_on
import com.bistrio.app.resources.tracking_cancelled_message
import com.bistrio.app.resources.tracking_items
import com.bistrio.app.resources.tracking_note
import com.bistrio.app.resources.tracking_pay_now
import com.bistrio.app.resources.tracking_pending_payment_hint
import com.bistrio.app.resources.tracking_ready_hint
import com.bistrio.app.resources.tracking_title
import com.bistrio.app.resources.tracking_total
import com.bistrio.ds.components.BistrioBackButton
import com.bistrio.ds.components.BistrioCard
import com.bistrio.ds.components.BistrioTopBar
import com.bistrio.ds.components.PrimaryButton
import com.bistrio.ds.theme.BistrioTheme
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val StepDotSize = 14.dp

@Composable
fun OrderTrackingScreen(
    orderId: String,
    onBack: () -> Unit,
    onPay: () -> Unit,
    viewModel: OrderTrackingViewModel = koinViewModel(key = orderId, parameters = { parametersOf(orderId) })
) {
    val state by viewModel.state.collectAsState()
    Scaffold(
        topBar = {
            BistrioTopBar(
                title = stringResource(Res.string.tracking_title),
                navigationIcon = { BistrioBackButton(onBack, stringResource(Res.string.nav_back)) }
            )
        }
    ) { padding ->
        ViewStateContent(
            state = state.order,
            onRetry = { viewModel.onEvent(OrderTrackingEvent.OnRetry) },
            modifier = Modifier.padding(padding)
        ) { order ->
            TrackingContent(order, onPay, Modifier.padding(padding))
        }
    }
}

@Composable
private fun TrackingContent(order: Order, onPay: () -> Unit, modifier: Modifier) {
    val spacing = BistrioTheme.spacing
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(spacing.large),
        verticalArrangement = Arrangement.spacedBy(spacing.large)
    ) {
        Text(
            stringResource(Res.string.order_placed_on, BoliviaDate.format(order.createdAt)),
            style = MaterialTheme.typography.bodyMedium
        )
        StatusCard(order.status)
        if (order.status == OrderStatus.PENDING_PAYMENT) {
            Text(stringResource(Res.string.tracking_pending_payment_hint), style = MaterialTheme.typography.bodyMedium)
            PrimaryButton(
                text = stringResource(Res.string.tracking_pay_now),
                onClick = onPay,
                enabled = LocalIsOnline.current,
                modifier = Modifier.fillMaxWidth()
            )
        }
        ItemsCard(order)
    }
}

@Composable
private fun StatusCard(status: OrderStatus) {
    BistrioCard(Modifier.fillMaxWidth()) {
        if (status == OrderStatus.CANCELLED) {
            Text(status.label(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(stringResource(Res.string.tracking_cancelled_message), style = MaterialTheme.typography.bodyMedium)
        } else {
            val current = status.progressIndex()
            ORDER_PROGRESS.forEachIndexed { index, step ->
                StepRow(step, reached = index <= current, current = index == current)
            }
            if (status == OrderStatus.READY) {
                Text(stringResource(Res.string.tracking_ready_hint), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun StepRow(step: OrderStatus, reached: Boolean, current: Boolean) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.padding(vertical = BistrioTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BistrioTheme.spacing.medium)
    ) {
        Spacer(
            Modifier.size(StepDotSize)
                .background(if (reached) colors.primary else colors.outlineVariant, CircleShape)
        )
        Text(
            step.label(),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (current) FontWeight.Bold else FontWeight.Normal,
            color = if (reached) colors.onSurface else colors.onSurfaceVariant
        )
    }
}

@Composable
private fun ItemsCard(order: Order) {
    BistrioCard(Modifier.fillMaxWidth()) {
        Text(stringResource(Res.string.tracking_items), style = MaterialTheme.typography.titleMedium)
        order.items.forEach { item ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${item.quantity} × ${item.name}", style = MaterialTheme.typography.bodyMedium)
                Text((item.unitPrice * item.quantity).format(), style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (order.note.isNotBlank()) {
            Text(
                stringResource(Res.string.tracking_note, order.note),
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(Res.string.tracking_total), style = MaterialTheme.typography.titleMedium)
            Text(order.total.format(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}
