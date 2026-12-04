package com.bistrio.app.order.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.core.presentation.toUiError
import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.usecase.ObserveMyOrdersUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrdersState(val orders: ViewState<List<Order>> = ViewState.Loading)

sealed interface OrdersEvent {
    data object OnRetry : OrdersEvent
}

class OrdersViewModel(private val observeMyOrders: ObserveMyOrdersUseCase) : ViewModel() {
    private val _state = MutableStateFlow(OrdersState())
    val state = _state.asStateFlow()

    private var observeJob: Job? = null

    init {
        observe()
    }

    fun onEvent(event: OrdersEvent) {
        when (event) {
            OrdersEvent.OnRetry -> observe()
        }
    }

    private fun observe() {
        observeJob?.cancel()
        _state.update { it.copy(orders = ViewState.Loading) }
        observeJob = viewModelScope.launch {
            observeMyOrders()
                .catch { e -> _state.update { it.copy(orders = ViewState.Error(e.toUiError())) } }
                .collect { orders -> _state.update { it.copy(orders = ViewState.Success(orders)) } }
        }
    }
}
