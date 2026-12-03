package com.bistrio.app.order.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.core.domain.time.currentTimeMillis
import com.bistrio.app.core.presentation.toUiError
import com.bistrio.app.menu.domain.usecase.ObserveMenuUseCase
import com.bistrio.app.order.domain.model.Cart
import com.bistrio.app.order.domain.usecase.PlaceOrderUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CartViewModel(
    observeMenu: ObserveMenuUseCase,
    private val placeOrder: PlaceOrderUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(CartState())
    val state = _state.asStateFlow()

    private val _effect = Channel<CartEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            observeMenu()
                .catch { }
                .collect { sections ->
                    val products = sections.flatMap { it.products }
                    _state.update { it.copy(cart = it.cart.reconcile(products)) }
                }
        }
    }

    fun onEvent(event: CartEvent) {
        when (event) {
            CartEvent.OnConfirm -> confirm()
            else -> _state.update { it.copy(cart = edit(it.cart, event)) }
        }
    }

    private fun edit(cart: Cart, event: CartEvent): Cart = when (event) {
        is CartEvent.OnAdd -> cart.add(event.product)
        is CartEvent.OnIncrement -> cart.increment(event.productId)
        is CartEvent.OnDecrement -> cart.decrement(event.productId)
        is CartEvent.OnRemove -> cart.remove(event.productId)
        is CartEvent.OnNoteChange -> cart.withNote(event.text)
        CartEvent.OnClear -> Cart()
        CartEvent.OnConfirm -> cart
    }

    private fun confirm() {
        val current = _state.value
        if (current.placing || current.cart.isEmpty) return
        _state.update { it.copy(placing = true) }
        viewModelScope.launch {
            placeOrder(current.cart, currentTimeMillis())
                .onSuccess { orderId ->
                    _state.update { it.copy(cart = Cart()) }
                    _effect.send(CartEffect.OrderPlaced(orderId))
                }
                .onFailure { _effect.send(CartEffect.ShowError(it.toUiError())) }
            _state.update { it.copy(placing = false) }
        }
    }
}
