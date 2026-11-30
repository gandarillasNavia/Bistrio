package com.bistrio.app.menu.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.core.presentation.toUiError
import com.bistrio.app.menu.domain.usecase.ObserveMenuUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel(private val observeMenu: ObserveMenuUseCase) : ViewModel() {
    private val _state = MutableStateFlow(MenuState())
    val state = _state.asStateFlow()

    private var observeJob: Job? = null

    init {
        observe()
    }

    fun onEvent(event: MenuEvent) {
        when (event) {
            MenuEvent.OnRetry -> observe()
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
}
