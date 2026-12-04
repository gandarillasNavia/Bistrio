package com.bistrio.app.order.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.core.presentation.UiError
import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.core.presentation.toUiError
import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.usecase.ObserveOrderUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderTrackingState(val order: ViewState<Order> = ViewState.Loading)

sealed interface OrderTrackingEvent {
    data object OnRetry : OrderTrackingEvent
}

class OrderTrackingViewModel(
    private val orderId: String,
    private val observeOrder: ObserveOrderUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(OrderTrackingState())
    val state = _state.asStateFlow()

    private var observeJob: Job? = null

    init {
        observe()
    }

    fun onEvent(event: OrderTrackingEvent) {
        when (event) {
            OrderTrackingEvent.OnRetry -> observe()
        }
    }

    private fun observe() {
        observeJob?.cancel()
        _state.update { it.copy(order = ViewState.Loading) }
        observeJob = viewModelScope.launch {
            observeOrder(orderId)
                .catch { e -> _state.update { it.copy(order = ViewState.Error(e.toUiError())) } }
                .collect { order ->
                    val next = if (order == null) ViewState.Error(UiError.GENERIC) else ViewState.Success(order)
                    _state.update { it.copy(order = next) }
                }
        }
    }
}
