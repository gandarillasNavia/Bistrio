package com.bistrio.app.order.presentation.viewmodel

import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.order.domain.model.Order

data class StaffOrdersState(
    val orders: ViewState<List<Order>> = ViewState.Loading,
    val updatingIds: Set<String> = emptySet()
)
