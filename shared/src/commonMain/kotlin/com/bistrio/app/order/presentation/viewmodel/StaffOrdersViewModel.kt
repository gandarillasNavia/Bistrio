package com.bistrio.app.order.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.core.presentation.toUiError
import com.bistrio.app.order.domain.model.Order
import com.bistrio.app.order.domain.model.StaleOrderException
import com.bistrio.app.order.domain.usecase.AdvanceOrderStatusUseCase
import com.bistrio.app.order.domain.usecase.ObserveActiveOrdersUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StaffOrdersViewModel(
    private val observeActiveOrders: ObserveActiveOrdersUseCase,
    private val advanceOrder: AdvanceOrderStatusUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(StaffOrdersState())
    val state = _state.asStateFlow()

    private val _effect = Channel<StaffOrdersEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var observeJob: Job? = null

    init {
        observe()
    }

    fun onEvent(event: StaffOrdersEvent) {
        when (event) {
            StaffOrdersEvent.OnRetry -> observe()
            is StaffOrdersEvent.OnAdvance -> advance(event.order)
        }
    }

    private fun observe() {
        observeJob?.cancel()
        _state.update { it.copy(orders = ViewState.Loading) }
        observeJob = viewModelScope.launch {
            observeActiveOrders()
                .catch { e -> _state.update { it.copy(orders = ViewState.Error(e.toUiError())) } }
                .collect { orders -> _state.update { it.copy(orders = ViewState.Success(orders)) } }
        }
    }

    private fun advance(order: Order) {
        if (order.id in _state.value.updatingIds) return
        _state.update { it.copy(updatingIds = it.updatingIds + order.id) }
        viewModelScope.launch {
            advanceOrder(order).onFailure { error ->
                _effect.send(
                    if (error is StaleOrderException) StaffOrdersEffect.OrderAlreadyChanged
                    else StaffOrdersEffect.ShowError(error.toUiError())
                )
            }
            _state.update { it.copy(updatingIds = it.updatingIds - order.id) }
        }
    }
}
