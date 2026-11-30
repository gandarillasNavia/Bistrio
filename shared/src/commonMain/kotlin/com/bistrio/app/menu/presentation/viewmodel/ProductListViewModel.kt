package com.bistrio.app.menu.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.core.presentation.toUiError
import com.bistrio.app.menu.domain.usecase.ObserveAllProductsUseCase
import com.bistrio.app.menu.domain.usecase.ObserveCategoriesUseCase
import com.bistrio.app.menu.domain.usecase.SetProductActiveUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProductListViewModel(
    private val observeProducts: ObserveAllProductsUseCase,
    private val observeCategories: ObserveCategoriesUseCase,
    private val setProductActive: SetProductActiveUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ProductListState())
    val state = _state.asStateFlow()

    private val _effect = Channel<ProductListEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var observeJob: Job? = null

    init {
        observe()
        observeCategoryNames()
    }

    fun onEvent(event: ProductListEvent) {
        when (event) {
            ProductListEvent.OnRetry -> observe()
            ProductListEvent.OnAddClick -> send(ProductListEffect.NavigateToForm(null))
            is ProductListEvent.OnEditClick -> send(ProductListEffect.NavigateToForm(event.product.id))
            is ProductListEvent.OnDeactivateClick -> _state.update { it.copy(pendingDeactivation = event.product) }
            ProductListEvent.OnDeactivateDismiss -> _state.update { it.copy(pendingDeactivation = null) }
            ProductListEvent.OnDeactivateConfirm -> confirmDeactivation()
            is ProductListEvent.OnReactivateClick -> setActive(event.product.id, true)
        }
    }

    private fun observe() {
        observeJob?.cancel()
        _state.update { it.copy(products = ViewState.Loading) }
        observeJob = viewModelScope.launch {
            observeProducts()
                .catch { e -> _state.update { it.copy(products = ViewState.Error(e.toUiError())) } }
                .collect { list -> _state.update { it.copy(products = ViewState.Success(list)) } }
        }
    }

    private fun observeCategoryNames() {
        viewModelScope.launch {
            observeCategories()
                .catch { emit(emptyList()) }
                .collect { list ->
                    val names = list.associate { category -> category.id to category.name }
                    _state.update { it.copy(categoryNames = names) }
                }
        }
    }

    private fun confirmDeactivation() {
        val product = _state.value.pendingDeactivation ?: return
        _state.update { it.copy(pendingDeactivation = null) }
        setActive(product.id, false)
    }

    private fun setActive(id: String, active: Boolean) {
        viewModelScope.launch {
            setProductActive(id, active).onFailure { _effect.send(ProductListEffect.ShowError(it.toUiError())) }
        }
    }

    private fun send(effect: ProductListEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
