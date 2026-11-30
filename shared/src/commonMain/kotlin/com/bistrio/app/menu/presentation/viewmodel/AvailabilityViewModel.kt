package com.bistrio.app.menu.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.core.presentation.toUiError
import com.bistrio.app.menu.domain.usecase.ObserveMenuUseCase
import com.bistrio.app.menu.domain.usecase.SetProductAvailableUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AvailabilityViewModel(
    private val observeMenu: ObserveMenuUseCase,
    private val setAvailable: SetProductAvailableUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(AvailabilityState())
    val state = _state.asStateFlow()

    private val _effect = Channel<AvailabilityEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var observeJob: Job? = null

    init {
        observe()
    }

    fun onEvent(event: AvailabilityEvent) {
        when (event) {
            AvailabilityEvent.OnRetry -> observe()
            is AvailabilityEvent.OnToggle -> toggle(event.productId, event.available)
        }
    }

    private fun observe() {
        observeJob?.cancel()
        _state.update { it.copy(sections = ViewState.Loading) }
        observeJob = viewModelScope.launch {
            observeMenu()
                .catch { e -> _state.update { it.copy(sections = ViewState.Error(e.toUiError())) } }
                .collect { sections -> _state.update { it.copy(sections = ViewState.Success(sections)) } }
        }
    }

    private fun toggle(id: String, available: Boolean) {
        if (id in _state.value.updatingIds) return
        _state.update { it.copy(updatingIds = it.updatingIds + id) }
        viewModelScope.launch {
            setAvailable(id, available).onFailure { _effect.send(AvailabilityEffect.ShowError(it.toUiError())) }
            _state.update { it.copy(updatingIds = it.updatingIds - id) }
        }
    }
}
