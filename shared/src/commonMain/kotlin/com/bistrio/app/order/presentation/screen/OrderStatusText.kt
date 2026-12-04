package com.bistrio.app.order.presentation.screen

import androidx.compose.runtime.Composable
import com.bistrio.app.order.domain.model.OrderStatus
import com.bistrio.app.resources.Res
import com.bistrio.app.resources.order_status_cancelled
import com.bistrio.app.resources.order_status_confirmed
import com.bistrio.app.resources.order_status_delivered
import com.bistrio.app.resources.order_status_in_preparation
import com.bistrio.app.resources.order_status_pending_payment
import com.bistrio.app.resources.order_status_ready
import org.jetbrains.compose.resources.stringResource

@Composable
fun OrderStatus.label(): String = stringResource(
    when (this) {
        OrderStatus.PENDING_PAYMENT -> Res.string.order_status_pending_payment
        OrderStatus.CONFIRMED -> Res.string.order_status_confirmed
        OrderStatus.IN_PREPARATION -> Res.string.order_status_in_preparation
        OrderStatus.READY -> Res.string.order_status_ready
        OrderStatus.DELIVERED -> Res.string.order_status_delivered
        OrderStatus.CANCELLED -> Res.string.order_status_cancelled
    }
)
