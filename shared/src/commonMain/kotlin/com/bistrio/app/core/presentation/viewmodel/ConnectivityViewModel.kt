package com.bistrio.app.core.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bistrio.app.core.domain.usecase.ObserveConnectivityUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ConnectivityViewModel(observeConnectivity: ObserveConnectivityUseCase) : ViewModel() {
    val state: StateFlow<ConnectivityState> = observeConnectivity()
        .map { ConnectivityState(isOnline = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ConnectivityState())

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
