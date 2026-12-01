package com.bistrio.app.menu.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.core.domain.time.BoliviaDate
import com.bistrio.app.core.presentation.toUiError
import com.bistrio.app.menu.domain.model.Product
import com.bistrio.app.menu.domain.model.PromotionException
import com.bistrio.app.menu.domain.model.PromotionInput
import com.bistrio.app.menu.domain.usecase.RemoveProductPromotionUseCase
import com.bistrio.app.menu.domain.usecase.SetProductPromotionUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PromotionViewModel(
    private val setPromotion: SetProductPromotionUseCase,
    private val removePromotion: RemoveProductPromotionUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(PromotionState())
    val state = _state.asStateFlow()

    private val _effect = Channel<PromotionEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onEvent(event: PromotionEvent) {
        when (event) {
            is PromotionEvent.OnOpen -> _state.update { it.copy(dialog = dialogFor(event.product)) }
            is PromotionEvent.OnDiscountChange -> edit { it.copy(discountText = event.value) }
            is PromotionEvent.OnFromChange -> edit { it.copy(fromText = event.value) }
            is PromotionEvent.OnToChange -> edit { it.copy(toText = event.value) }
            is PromotionEvent.OnActiveChange -> edit { it.copy(active = event.value) }
            PromotionEvent.OnSave -> save()
            PromotionEvent.OnRemove -> remove()
            PromotionEvent.OnDismiss -> _state.update { it.copy(dialog = null) }
        }
    }

    private fun dialogFor(product: Product): PromotionDialogState {
        val promotion = product.promotion
        return PromotionDialogState(
            productId = product.id,
            productName = product.name,
            discountText = promotion?.discountPct?.toString().orEmpty(),
            fromText = promotion?.let { BoliviaDate.format(it.from) }.orEmpty(),
            toText = promotion?.let { BoliviaDate.format(it.to) }.orEmpty(),
            active = promotion?.active ?: true,
            hasPromotion = promotion != null
        )
    }

    private fun edit(change: (PromotionDialogState) -> PromotionDialogState) {
        _state.update { s -> s.copy(dialog = s.dialog?.let { change(it).copy(errors = emptySet()) }) }
    }

    private fun save() {
        val dialog = _state.value.dialog ?: return
        if (dialog.saving) return
        _state.update { it.copy(dialog = dialog.copy(saving = true, errors = emptySet())) }
        viewModelScope.launch {
            val input = PromotionInput(dialog.discountText, dialog.fromText, dialog.toText, dialog.active)
            setPromotion(dialog.productId, input)
                .onSuccess { _state.update { it.copy(dialog = null) } }
                .onFailure { e ->
                    val errors = (e as? PromotionException)?.errors
                    _state.update { s -> s.copy(dialog = s.dialog?.copy(saving = false, errors = errors.orEmpty())) }
                    if (errors == null) _effect.send(PromotionEffect.ShowError(e.toUiError()))
                }
        }
    }

    private fun remove() {
        val dialog = _state.value.dialog ?: return
        if (dialog.saving) return
        _state.update { it.copy(dialog = dialog.copy(saving = true)) }
        viewModelScope.launch {
            removePromotion(dialog.productId)
                .onSuccess { _state.update { it.copy(dialog = null) } }
                .onFailure { e ->
                    _state.update { s -> s.copy(dialog = s.dialog?.copy(saving = false)) }
                    _effect.send(PromotionEffect.ShowError(e.toUiError()))
                }
        }
    }
}
