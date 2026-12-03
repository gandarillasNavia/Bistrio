package com.bistrio.app.order.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.menu.domain.usecase.ObserveMenuUseCase
import com.bistrio.app.order.domain.model.Cart
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CartViewModel(observeMenu: ObserveMenuUseCase) : ViewModel() {
    private val _state = MutableStateFlow(CartState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            observeMenu()
                .catch { /* The menu screen reports the failure; the cart keeps its last known contents. */ }
                .collect { sections ->
                    val products = sections.flatMap { it.products }
                    _state.update { it.copy(cart = it.cart.reconcile(products)) }
                }
        }
    }

    fun onEvent(event: CartEvent) {
        _state.update { current ->
            val cart = current.cart
            current.copy(
                cart = when (event) {
                    is CartEvent.OnAdd -> cart.add(event.product)
                    is CartEvent.OnIncrement -> cart.increment(event.productId)
                    is CartEvent.OnDecrement -> cart.decrement(event.productId)
                    is CartEvent.OnRemove -> cart.remove(event.productId)
                    is CartEvent.OnNoteChange -> cart.withNote(event.text)
                    CartEvent.OnClear -> Cart()
                }
            )
        }
    }
}
