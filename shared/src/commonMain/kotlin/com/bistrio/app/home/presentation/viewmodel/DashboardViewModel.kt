package com.bistrio.app.home.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.core.presentation.ViewState
import com.bistrio.app.core.presentation.toUiError
import com.bistrio.app.order.domain.usecase.ObserveTodaySummaryUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DashboardViewModel(private val observeSummary: ObserveTodaySummaryUseCase) : ViewModel() {
    private val _state = MutableStateFlow(DashboardState())
    val state = _state.asStateFlow()

    private var observeJob: Job? = null

    init {
        observe()
    }

    fun onEvent(event: DashboardEvent) {
        when (event) {
            DashboardEvent.OnRetry -> observe()
        }
    }

    private fun observe() {
        observeJob?.cancel()
        _state.update { it.copy(summary = ViewState.Loading) }
        observeJob = viewModelScope.launch {
            observeSummary()
                .catch { e -> _state.update { it.copy(summary = ViewState.Error(e.toUiError())) } }
                .collect { summary -> _state.update { it.copy(summary = ViewState.Success(summary)) } }
        }
    }
}
