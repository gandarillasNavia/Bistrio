package com.bistrio.app.menu.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.core.presentation.toUiError
import com.bistrio.app.menu.domain.model.InvalidStockException
import com.bistrio.app.menu.domain.model.MAX_STOCK
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.usecase.SetProductStockUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StockViewModel(private val setStock: SetProductStockUseCase) : ViewModel() {
    private val _state = MutableStateFlow(StockState())
    val state = _state.asStateFlow()

    private val _effect = Channel<StockEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onEvent(event: StockEvent) {
        when (event) {
            is StockEvent.OnTrackChange -> changeTracking(event.product, event.track)
            is StockEvent.OnOpen -> _state.update {
                it.copy(dialog = StockDialogState(event.product.id, event.product.name, event.product.stock.toString()))
            }
            is StockEvent.OnQuantityChange -> {
                val digits = event.value.filter(Char::isDigit).take(DIGITS)
                edit { it.copy(quantityText = digits) }
            }
            StockEvent.OnSave -> save()
            StockEvent.OnDismiss -> _state.update { it.copy(dialog = null) }
        }
    }

    private fun changeTracking(product: Product, track: Boolean) {
        if (product.id in _state.value.updatingIds) return
        _state.update { it.copy(updatingIds = it.updatingIds + product.id) }
        viewModelScope.launch {
            setStock(product.id, track, product.stock.toString())
                .onFailure { _effect.send(StockEffect.ShowError(it.toUiError())) }
            _state.update { it.copy(updatingIds = it.updatingIds - product.id) }
        }
    }

    private fun edit(change: (StockDialogState) -> StockDialogState) {
        _state.update { s -> s.copy(dialog = s.dialog?.let { change(it).copy(invalid = false) }) }
    }

    private fun save() {
        val dialog = _state.value.dialog ?: return
        if (dialog.saving) return
        _state.update { it.copy(dialog = dialog.copy(saving = true, invalid = false)) }
        viewModelScope.launch {
            setStock(dialog.productId, true, dialog.quantityText)
                .onSuccess { _state.update { it.copy(dialog = null) } }
                .onFailure { e ->
                    val invalid = e is InvalidStockException
                    _state.update { s -> s.copy(dialog = s.dialog?.copy(saving = false, invalid = invalid)) }
                    if (!invalid) _effect.send(StockEffect.ShowError(e.toUiError()))
                }
        }
    }

    private companion object {
        val DIGITS = MAX_STOCK.toString().length
    }
}
